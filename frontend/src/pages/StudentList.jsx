import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, domainLabel } from '../api.js';
import Alert from '../components/Alert.jsx';
import Avatar from '../components/Avatar.jsx';

/** Admin: find a student to modify. */
export default function StudentList() {
  const [students, setStudents] = useState([]);
  const [domains, setDomains] = useState([]);
  const [search, setSearch] = useState('');
  const [domainId, setDomainId] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.lookups().then((l) => setDomains(l.domains)).catch((e) => setError(e.message));
  }, []);

  useEffect(() => {
    const t = setTimeout(() => {
      setLoading(true);
      api
        .listStudents(search, domainId)
        .then((list) => {
          setStudents(list);
          setError('');
        })
        .catch((e) => setError(e.message))
        .finally(() => setLoading(false));
    }, 250);
    return () => clearTimeout(t);
  }, [search, domainId]);

  return (
    <section className="card">
      <div className="card-head">
        <h1>Students</h1>
        <span className="muted">{students.length} found</span>
      </div>

      <div className="filters">
        <input type="search" placeholder="Search by roll number, name or email"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <select value={domainId} onChange={(e) => setDomainId(e.target.value)}>
          <option value="">All domains</option>
          {domains.map((d) => <option key={d.domainId} value={d.domainId}>{domainLabel(d)}</option>)}
        </select>
      </div>

      <Alert onClose={() => setError('')}>{error}</Alert>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Photo</th><th>Roll number</th><th>Name</th><th>Email</th><th>Domain</th>
              <th className="right">CGPA</th><th className="right">Actions</th>
            </tr>
          </thead>
          <tbody>
            {students.map((s) => {
              const name = [s.firstName, s.lastName].filter(Boolean).join(' ');
              return (
                <tr key={s.studentId}>
                  <td><Avatar photoPath={s.photographPath} name={name} /></td>
                  <td className="mono">{s.rollNumber}</td>
                  <td><Link to={`/students/${s.studentId}`}>{name}</Link></td>
                  <td>{s.email}</td>
                  <td><span className="tag">{domainLabel(s.domain)}</span></td>
                  <td className="right">{s.cgpa ?? '—'}</td>
                  <td className="right nowrap">
                    <Link className="btn btn-small" to={`/students/${s.studentId}`}>View</Link>
                    <Link className="btn btn-small btn-primary" to={`/students/${s.studentId}/edit`}>Modify</Link>
                  </td>
                </tr>
              );
            })}
            {!loading && students.length === 0 && (
              <tr><td colSpan={7} className="muted center">No students found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
