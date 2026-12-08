import { GoogleLogin } from '@react-oauth/google';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import Alert from '../components/Alert.jsx';

export default function Login() {
  const { loginWithGoogle, authMessage, setAuthMessage } = useAuth();
  const navigate = useNavigate();
  const missingClientId = !import.meta.env.VITE_GOOGLE_CLIENT_ID;

  const onSuccess = async ({ credential }) => {
    const user = await loginWithGoogle(credential);
    if (user) navigate(user.role === 'ADMIN' ? '/students' : '/my-profile', { replace: true });
  };

  return (
    <section className="card login-card">
      <h1>Academic ERP</h1>
      <p className="muted">Sign in with your Google account.</p>
      <ul className="muted small role-hint">
        <li><b>Admin</b> (Admin department employee): view and modify all students</li>
        <li><b>Student</b>: view your own profile</li>
      </ul>

      {missingClientId && (
        <Alert>VITE_GOOGLE_CLIENT_ID is not set. Copy frontend/.env.example to frontend/.env and add your Client ID.</Alert>
      )}
      <Alert onClose={() => setAuthMessage('')}>{authMessage}</Alert>

      <div className="google-btn">
        <GoogleLogin
          onSuccess={onSuccess}
          onError={() => setAuthMessage('Google sign-in failed or was cancelled.')}
          useOneTap={false}
        />
      </div>
    </section>
  );
}
