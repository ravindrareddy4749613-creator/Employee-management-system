import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { initials, titleCase } from '../utils/format.js';

/** Top bar: menu button (phones), greeting, who is signed in, and Sign out. */
export default function Navbar({ onMenuClick }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <button className="btn small menu-btn" onClick={onMenuClick} aria-label="Open menu">Menu</button>

      <div className="navbar-title">Welcome, {user.name.split(' ')[0]}</div>

      <div className="nav-user">
        <span className="avatar">{initials(user.name)}</span>
        <div className="who">
          <strong>{user.name}</strong>
          <span className="pill ok">{titleCase(user.role)}</span>
        </div>
        <button className="btn small" onClick={handleLogout}>Sign out</button>
      </div>
    </header>
  );
}
