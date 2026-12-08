import { Navigate, NavLink, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext.jsx';
import RequireRole from './auth/RequireRole.jsx';
import Avatar from './components/Avatar.jsx';
import Login from './pages/Login.jsx';
import StudentList from './pages/StudentList.jsx';
import StudentDetail from './pages/StudentDetail.jsx';
import StudentForm from './pages/StudentForm.jsx';
import MyProfile from './pages/MyProfile.jsx';

export default function App() {
  const { user, checking, logout } = useAuth();

  const home = !user ? '/login' : user.role === 'ADMIN' ? '/students' : '/my-profile';

  return (
    <>
      <header className="topbar">
        <div className="brand">Academic ERP</div>
        {user && (
          <nav>
            {user.role === 'ADMIN' && <NavLink to="/students">Students</NavLink>}
            {user.role === 'USER' && <NavLink to="/my-profile">My Profile</NavLink>}
          </nav>
        )}
        {user && (
          <div className="user-box">
            <Avatar src={user.picture} name={user.name || user.email} size={30} />
            <div className="user-text">
              <span>{user.name || user.email}</span>
              <span className={`role role-${user.role.toLowerCase()}`}>{user.role === 'ADMIN' ? 'Admin' : 'Student'}</span>
            </div>
            <button className="btn btn-small btn-ghost-dark" onClick={() => logout()}>Sign out</button>
          </div>
        )}
      </header>

      <main className="container">
        {checking ? (
          <p className="muted center">Loading…</p>
        ) : (
          <Routes>
            <Route path="/" element={<Navigate to={home} replace />} />
            <Route path="/login" element={user ? <Navigate to={home} replace /> : <Login />} />

            {/* Admin */}
            <Route path="/students" element={<RequireRole role="ADMIN"><StudentList /></RequireRole>} />
            <Route path="/students/:id" element={<RequireRole role="ADMIN"><StudentDetail /></RequireRole>} />
            <Route path="/students/:id/edit" element={<RequireRole role="ADMIN"><StudentForm /></RequireRole>} />

            {/* Normal user (student) */}
            <Route path="/my-profile" element={<RequireRole role="USER"><MyProfile /></RequireRole>} />

            <Route path="*" element={<p className="center">Page not found.</p>} />
          </Routes>
        )}
      </main>
    </>
  );
}
