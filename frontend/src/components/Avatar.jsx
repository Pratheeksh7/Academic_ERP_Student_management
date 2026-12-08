import { photoUrl } from '../api.js';

/** Shows the photograph, or the person's initials when there is none. */
export default function Avatar({ photoPath, name, size = 44, src }) {
  const url = src || photoUrl(photoPath);
  const initials = (name || '?')
    .split(/[ @.]/)
    .filter(Boolean)
    .slice(0, 2)
    .map((w) => w[0].toUpperCase())
    .join('');
  const style = { width: size, height: size, fontSize: size * 0.38 };
  return url ? (
    <img className="avatar" src={url} alt={name} style={style} referrerPolicy="no-referrer" />
  ) : (
    <div className="avatar avatar-empty" style={style} aria-label={name}>{initials}</div>
  );
}
