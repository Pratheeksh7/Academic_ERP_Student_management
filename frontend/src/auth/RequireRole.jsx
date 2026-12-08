import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext.jsx';

/** Route guard: only lets users with the given role through (the backend enforces this too). */
export default function RequireRole({ role, children }) {
  const { user, checking } = useAuth();
  const location = useLocation();
  if (checking) return <p className="muted center">Checking sign-in…</p>;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (user.role !== role) {
    return (
      <section className="card narrow">
        <h1>Access denied</h1>
        <p className="muted">This page needs the {role} role. You are signed in as {user.role}.</p>
      </section>
    );
  }
  return children;
}
