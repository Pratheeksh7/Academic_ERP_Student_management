import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, domainLabel } from '../api.js';
import Alert from '../components/Alert.jsx';
import Avatar from '../components/Avatar.jsx';

const MAX_PHOTO_BYTES = 2 * 1024 * 1024;
const PHOTO_TYPES = ['image/jpeg', 'image/png'];
const NAME_RE = /^[A-Za-z][A-Za-z .'-]*$/;

/** Client-side checks give quick feedback; the server validates everything again. */
function validate(v) {
  const e = {};
  if (!/^[A-Za-z0-9]{4,20}$/.test(v.rollNumber.trim())) e.rollNumber = 'Roll number must be 4-20 letters or digits';
  if (!v.firstName.trim()) e.firstName = 'First name is required';
  else if (!NAME_RE.test(v.firstName.trim())) e.firstName = "First name can contain only letters, spaces, . ' -";
  if (v.lastName.trim() && !NAME_RE.test(v.lastName.trim())) e.lastName = "Last name can contain only letters, spaces, . ' -";
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v.email.trim())) e.email = 'Enter a valid email address';
  const cgpa = Number(v.cgpa);
  if (v.cgpa === '' || Number.isNaN(cgpa)) e.cgpa = 'CGPA is required';
  else if (cgpa < 0 || cgpa > 4) e.cgpa = 'CGPA must be between 0.00 and 4.00';
  else if (!/^\d(\.\d{1,2})?$/.test(String(v.cgpa))) e.cgpa = 'CGPA can have at most 2 decimal places';
  const credits = Number(v.totalCredits);
  if (v.totalCredits === '' || !Number.isInteger(credits) || credits < 0 || credits > 300)
    e.totalCredits = 'Total credits must be a whole number from 0 to 300';
  const year = Number(v.graduationYear);
  if (!Number.isInteger(year) || year < 2000 || year > 2100) e.graduationYear = 'Graduation year must be between 2000 and 2100';
  if (!v.domainId) e.domainId = 'Please select a domain';
  return e;
}

/** Admin: modify all details of a student, incl. roll number, photograph and domain. */
export default function StudentForm() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [original, setOriginal] = useState(null);
  const [values, setValues] = useState(null);
  const [lookups, setLookups] = useState({ domains: [], specialisations: [], placements: [] });
  const [photoFile, setPhotoFile] = useState(null);
  const [photoPreview, setPhotoPreview] = useState(null);
  const [removePhoto, setRemovePhoto] = useState(false);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [loadError, setLoadError] = useState('');
  const [saving, setSaving] = useState(false);

  // Load the student and the drop-down values together
  useEffect(() => {
    let cancelled = false;
    Promise.all([api.getStudent(id), api.lookups()])
      .then(([s, l]) => {
        if (cancelled) return;
        setOriginal(s);
        setLookups(l);
        setValues({
          rollNumber: s.rollNumber,
          firstName: s.firstName,
          lastName: s.lastName || '',
          email: s.email,
          cgpa: s.cgpa ?? '',
          totalCredits: s.totalCredits ?? '',
          graduationYear: s.graduationYear ?? '',
          domainId: String(s.domain.domainId),
          specialisationId: s.specialisation ? String(s.specialisation.specialisationId) : '',
          placementId: s.placement ? String(s.placement.id) : '',
        });
      })
      .catch((e) => !cancelled && setLoadError(e.message));
    return () => {
      cancelled = true;
    };
  }, [id]);

  useEffect(() => () => photoPreview && URL.revokeObjectURL(photoPreview), [photoPreview]);

  if (loadError) return <><Alert>{loadError}</Alert><Link to="/students" className="btn">Back to students</Link></>;
  if (!values) return <p className="muted">Loading…</p>;

  const fullName = [values.firstName, values.lastName].filter(Boolean).join(' ');
  const selectedPlacement = lookups.placements.find((p) => String(p.id) === values.placementId);
  const cgpaTooLow =
    selectedPlacement?.minimumGrade != null && values.cgpa !== '' && Number(values.cgpa) < Number(selectedPlacement.minimumGrade);
  const rollChanged = values.rollNumber.trim().toUpperCase() !== original.rollNumber;
  const domainChanged = values.domainId !== String(original.domain.domainId);

  const onChange = (e) => {
    const { name, value } = e.target;
    setValues((v) => ({ ...v, [name]: value }));
    setErrors((er) => ({ ...er, [name]: undefined }));
  };

  const onPhoto = (e) => {
    const file = e.target.files[0];
    setErrors((er) => ({ ...er, photograph: undefined }));
    if (!file) return;
    if (!PHOTO_TYPES.includes(file.type)) {
      setErrors((er) => ({ ...er, photograph: 'Photograph must be a JPG or PNG image' }));
      e.target.value = '';
      return;
    }
    if (file.size > MAX_PHOTO_BYTES) {
      setErrors((er) => ({ ...er, photograph: 'Photograph must be 2 MB or smaller' }));
      e.target.value = '';
      return;
    }
    setPhotoFile(file);
    setPhotoPreview(URL.createObjectURL(file));
    setRemovePhoto(false);
  };

  const undoPhoto = () => {
    setPhotoFile(null);
    setPhotoPreview(null);
    const input = document.getElementById('photograph');
    if (input) input.value = '';
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    setFormError('');
    const clientErrors = validate(values);
    if (Object.keys(clientErrors).length) {
      setErrors(clientErrors);
      setFormError('Please correct the highlighted fields');
      return;
    }
    if (rollChanged && !window.confirm(
      `Change roll number from ${original.rollNumber} to ${values.rollNumber.trim().toUpperCase()}?`)) {
      return;
    }

    // multipart/form-data: text fields + the photograph file (saved on disk by the server)
    const fd = new FormData();
    ['rollNumber', 'firstName', 'lastName', 'email', 'cgpa', 'totalCredits', 'graduationYear', 'domainId']
      .forEach((k) => fd.append(k, String(values[k]).trim()));
    if (values.specialisationId) fd.append('specialisationId', values.specialisationId);
    if (values.placementId) fd.append('placementId', values.placementId);
    if (photoFile) fd.append('photograph', photoFile);
    fd.append('removePhotograph', String(removePhoto && !photoFile));

    setSaving(true);
    try {
      const result = await api.updateStudent(original.studentId, fd);
      navigate(`/students/${result.student.studentId}`, { state: { result } });
    } catch (err) {
      setErrors(err.fieldErrors || {});
      setFormError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const currentPhoto = removePhoto ? null : original.photographPath;

  return (
    <section className="card">
      <div className="card-head">
        <h1>Modify Student – {original.rollNumber}</h1>
        <Link to={`/students/${original.studentId}`} className="btn btn-ghost">Cancel</Link>
      </div>

      <Alert onClose={() => setFormError('')}>{formError}</Alert>

      <form onSubmit={onSubmit} noValidate className="student-form">
        {/* ---------- Photograph ---------- */}
        <div className="photo-col">
          <Avatar size={140} name={fullName} src={photoPreview} photoPath={photoPreview ? null : currentPhoto} />
          <label className="btn btn-secondary file-btn">
            {photoPreview || currentPhoto ? 'Change photograph' : 'Upload photograph'}
            <input id="photograph" type="file" accept="image/jpeg,image/png" onChange={onPhoto} hidden />
          </label>
          {photoFile && <button type="button" className="link-btn" onClick={undoPhoto}>Undo new photograph</button>}
          {original.photographPath && !photoFile && (
            <label className="check">
              <input type="checkbox" checked={removePhoto} onChange={(e) => setRemovePhoto(e.target.checked)} />
              Remove current photograph
            </label>
          )}
          <small className="muted">JPG or PNG, max 2 MB</small>
          {errors.photograph && <small className="field-error">{errors.photograph}</small>}
        </div>

        {/* ---------- Details ---------- */}
        <div className="fields">
          <Field label="Roll number" name="rollNumber" error={errors.rollNumber}
            hint={rollChanged ? 'Records in other tables stay linked: they refer to the student id, not the roll number.' : null}>
            <input id="rollNumber" name="rollNumber" value={values.rollNumber} onChange={onChange}
              maxLength={20} style={{ textTransform: 'uppercase' }} />
          </Field>

          <div className="row">
            <Field label="First name" name="firstName" error={errors.firstName}>
              <input id="firstName" name="firstName" value={values.firstName} onChange={onChange} maxLength={50} />
            </Field>
            <Field label="Last name" name="lastName" error={errors.lastName}>
              <input id="lastName" name="lastName" value={values.lastName} onChange={onChange} maxLength={50} />
            </Field>
          </div>

          <Field label="Email" name="email" error={errors.email}>
            <input id="email" name="email" type="email" value={values.email} onChange={onChange} maxLength={120} />
          </Field>

          <div className="row row-3">
            <Field label="CGPA (0 – 4)" name="cgpa" error={errors.cgpa}>
              <input id="cgpa" name="cgpa" type="number" step="0.01" min="0" max="4" value={values.cgpa} onChange={onChange} />
            </Field>
            <Field label="Total credits" name="totalCredits" error={errors.totalCredits}>
              <input id="totalCredits" name="totalCredits" type="number" min="0" max="300" value={values.totalCredits} onChange={onChange} />
            </Field>
            <Field label="Graduation year" name="graduationYear" error={errors.graduationYear}>
              <input id="graduationYear" name="graduationYear" type="number" min="2000" max="2100" value={values.graduationYear} onChange={onChange} />
            </Field>
          </div>

          {/* Domain drop-down (from the domains table) */}
          <Field label="Domain" name="domainId" error={errors.domainId}
            hint={domainChanged ? 'The server checks that the new domain has a free seat.' : null}>
            <select id="domainId" name="domainId" value={values.domainId} onChange={onChange}>
              <option value="">-- Select domain --</option>
              {lookups.domains.map((d) => (
                <option key={d.domainId} value={d.domainId}>{domainLabel(d)} (capacity {d.capacity})</option>
              ))}
            </select>
          </Field>

          <div className="row">
            <Field label="Specialisation" name="specialisationId" error={errors.specialisationId}>
              <select id="specialisationId" name="specialisationId" value={values.specialisationId} onChange={onChange}>
                <option value="">— None —</option>
                {lookups.specialisations.map((sp) => (
                  <option key={sp.specialisationId} value={sp.specialisationId}>{sp.name} ({sp.code})</option>
                ))}
              </select>
            </Field>
            <Field label="Placement" name="placementId" error={errors.placementId}
              hint={cgpaTooLow ? `Needs CGPA ≥ ${selectedPlacement.minimumGrade}` : null} warn={cgpaTooLow}>
              <select id="placementId" name="placementId" value={values.placementId} onChange={onChange}>
                <option value="">— Not placed —</option>
                {lookups.placements.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.organisation} – {p.profile} (min {p.minimumGrade ?? '-'})
                  </option>
                ))}
              </select>
            </Field>
          </div>

          <div className="actions">
            <Link to={`/students/${original.studentId}`} className="btn btn-ghost">Cancel</Link>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving…' : 'Save changes'}
            </button>
          </div>
        </div>
      </form>
    </section>
  );
}

function Field({ label, name, error, hint, warn, children }) {
  return (
    <div className={`field ${error ? 'has-error' : ''}`}>
      <label htmlFor={name}>{label}</label>
      {children}
      {error ? <small className="field-error">{error}</small>
        : hint ? <small className={warn ? 'field-warn' : 'muted'}>{hint}</small> : null}
    </div>
  );
}
