import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { googleLogout } from '@react-oauth/google';
import { api, setUnauthorizedHandler, tokenStore } from '../api.js';

const AuthContext = createContext(null);

/**
 * Holds the logged-in user: { email, name, picture, role } where role is ADMIN, USER or NONE.
 * The role is decided by the backend (Employees in Admin dept = ADMIN, Students = USER).
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(true);
  const [authMessage, setAuthMessage] = useState('');

  const logout = useCallback((message = '') => {
    tokenStore.clear();
    googleLogout();
    setUser(null);
    setAuthMessage(message);
  }, []);

  /** Ask the backend who this token belongs to. */
  const loadUser = useCallback(async () => {
    const me = await api.me();
    if (me.role === 'NONE') {
      logout(`The Google account ${me.email} is not registered in the ERP. Ask the admin office to add it.`);
      return null;
    }
    setUser(me);
    setAuthMessage('');
    return me;
  }, [logout]);

  /** Called with the ID token (credential) returned by the Google button. */
  const loginWithGoogle = useCallback(
    async (credential) => {
      tokenStore.set(credential);
      try {
        return await loadUser();
      } catch (e) {
        logout(e.message);
        return null;
      }
    },
    [loadUser, logout]
  );

  // An expired / invalid token anywhere in the app logs the user out
  useEffect(() => {
    setUnauthorizedHandler((msg) => logout(msg));
  }, [logout]);

  // Restore the session after a page refresh
  useEffect(() => {
    if (!tokenStore.get()) {
      setChecking(false);
      return;
    }
    loadUser()
      .catch(() => logout('Your session has expired. Please sign in again.'))
      .finally(() => setChecking(false));
  }, [loadUser, logout]);

  return (
    <AuthContext.Provider value={{ user, checking, authMessage, setAuthMessage, loginWithGoogle, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
