import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api.js';
import Alert from '../components/Alert.jsx';
import StudentProfile from '../components/StudentProfile.jsx';

/** Admin: view one student; shows the result of the last update if we came from the edit form. */
export default function StudentDetail() {
  const { id } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const [student, setStudent] = useState(null);
  const [error, setError] = useState('');
  const [result] = useState(location.state?.result || null);
  const [showResult, setShowResult] = useState(Boolean(location.state?.result));

  useEffect(() => {
    api.getStudent(id).then(setStudent).catch((e) => setError(e.message));
  }, [id]);

  // don't show the success message again after a refresh
  useEffect(() => {
    if (location.state?.result) navigate(location.pathname, { replace: true, state: null });
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  if (error) return <><Alert>{error}</Alert><Link to="/students" className="btn">Back to students</Link></>;
  if (!student) return <p className="muted">Loading…</p>;

  return (
    <>
      {showResult && (
        <Alert type="success" onClose={() => setShowResult(false)}>
          <b>{result.message}</b>
          {result.changes.length > 0 && (
            <ul className="changes">{result.changes.map((c) => <li key={c}>{c}</li>)}</ul>
          )}
        </Alert>
      )}
      <StudentProfile
        student={student}
        actions={
          <>
            <Link to="/students" className="btn btn-ghost">Back</Link>
            <Link to={`/students/${student.studentId}/edit`} className="btn btn-primary">Modify details</Link>
          </>
        }
      />
    </>
  );
}
