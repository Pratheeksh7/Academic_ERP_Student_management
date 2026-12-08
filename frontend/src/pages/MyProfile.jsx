import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Alert from '../components/Alert.jsx';
import StudentProfile from '../components/StudentProfile.jsx';

/** Normal User: read-only view of their own record. */
export default function MyProfile() {
  const [student, setStudent] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.myProfile().then(setStudent).catch((e) => setError(e.message));
  }, []);

  if (error) return <Alert>{error}</Alert>;
  if (!student) return <p className="muted">Loading…</p>;
  return (
    <>
      <StudentProfile student={student} />
      <p className="muted small center">To correct any detail, contact the academic office (admin).</p>
    </>
  );
}
