import { domainLabel, placementLabel } from '../api.js';
import Avatar from './Avatar.jsx';

/** Read-only student card, used by the admin detail page and the student's own profile. */
export default function StudentProfile({ student: s, actions }) {
  const fullName = [s.firstName, s.lastName].filter(Boolean).join(' ');
  return (
    <section className="card profile">
      <Avatar size={140} photoPath={s.photographPath} name={fullName} />
      <div className="profile-body">
        <div className="card-head">
          <div>
            <h1>{fullName}</h1>
            <div className="mono muted">{s.rollNumber}</div>
          </div>
          {actions && <div className="nowrap">{actions}</div>}
        </div>
        <dl className="info-grid">
          <dt>Email</dt><dd>{s.email}</dd>
          <dt>Domain</dt><dd><span className="tag">{domainLabel(s.domain)}</span></dd>
          <dt>Specialisation</dt><dd>{s.specialisation ? `${s.specialisation.name} (${s.specialisation.code})` : '—'}</dd>
          <dt>CGPA</dt><dd>{s.cgpa ?? '—'}</dd>
          <dt>Total credits</dt><dd>{s.totalCredits ?? '—'}</dd>
          <dt>Graduation year</dt><dd>{s.graduationYear ?? '—'}</dd>
          <dt>Placement</dt><dd>{placementLabel(s.placement)}</dd>
          <dt>Photograph path</dt><dd className="mono small">{s.photographPath || 'No photograph'}</dd>
        </dl>
      </div>
    </section>
  );
}
