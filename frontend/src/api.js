// All calls to the Spring Boot API. The Google ID token is sent as a Bearer token.
// Errors come back as { status, message, fieldErrors } and are thrown as ApiError.

const TOKEN_KEY = 'erp_google_id_token';

export const tokenStore = {
  get: () => sessionStorage.getItem(TOKEN_KEY),
  set: (t) => sessionStorage.setItem(TOKEN_KEY, t),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

let onUnauthorized = () => {};
/** AuthContext registers a callback so an expired token logs the user out. */
export const setUnauthorizedHandler = (fn) => {
  onUnauthorized = fn;
};

export class ApiError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(url, options = {}) {
  const headers = { ...(options.headers || {}) };
  const token = tokenStore.get();
  if (token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(url, { ...options, headers });
  } catch {
    throw new ApiError('Cannot reach the server. Is the Spring Boot backend running on port 8080?', 0);
  }

  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    const err = new ApiError(data?.message || `Request failed (${res.status})`, res.status, data?.fieldErrors || {});
    if (res.status === 401) onUnauthorized(err.message);
    throw err;
  }
  return data;
}

export const api = {
  me: () => request('/api/auth/me'),
  myProfile: () => request('/api/me/profile'),

  // ----- Admin -----
  listStudents: (search = '', domainId = '') => {
    const p = new URLSearchParams();
    if (search) p.set('search', search);
    if (domainId) p.set('domainId', domainId);
    return request(`/api/students?${p}`);
  },
  getStudent: (id) => request(`/api/students/${encodeURIComponent(id)}`),
  lookups: () => request('/api/lookups'),
  /** Modify all details incl. roll number, photograph and domain (multipart/form-data). */
  updateStudent: (id, formData) =>
    request(`/api/students/${encodeURIComponent(id)}`, { method: 'PUT', body: formData }),
};

/** students.photograph_path is like "uploads/abc.jpg"; Spring serves it at /uploads/abc.jpg */
export const photoUrl = (path) => (path ? `/${path}` : null);

export const domainLabel = (d) => (d ? `${d.program} – ${d.batch}` : '—');
export const placementLabel = (p) => (p ? `${p.organisation} – ${p.profile}` : 'Not placed');
