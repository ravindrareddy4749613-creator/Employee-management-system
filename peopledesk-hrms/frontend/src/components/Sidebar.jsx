import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

/** Menu links for each role. This is the only place that decides who sees which menu item. */
export const LINKS = {
  OWNER: [
    ['/', 'Dashboard'],
    ['/employees', 'Employees'],
    ['/payroll', 'Payroll'],
    ['/leaves', 'Leave requests'],
    ['/holidays', 'Holidays'],
    ['/profile', 'Profile'],
  ],
  HR: [
    ['/', 'Dashboard'],
    ['/employees', 'Employees'],
    ['/leaves', 'Leave requests'],
    ['/holidays', 'Holidays'],
    ['/payslips', 'My payslips'],
    ['/profile', 'Profile'],
  ],
  EMPLOYEE: [
    ['/', 'Dashboard'],
    ['/leaves', 'My leaves'],
    ['/holidays', 'Holidays'],
    ['/payslips', 'Payslips'],
    ['/profile', 'Profile'],
  ],
};

export default function Sidebar({ open, onNavigate }) {
  const { user } = useAuth();

  return (
    <aside className={`sidebar ${open ? 'open' : ''}`} aria-label="Sidebar">
      <div className="brand">
        <span className="logo">P</span>
        PeopleDesk
      </div>

      <nav className="side-links" aria-label="Main">
        {LINKS[user.role].map(([to, label]) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            onClick={onNavigate}
            className={({ isActive }) => (isActive ? 'active' : '')}
          >
            {label}
          </NavLink>
        ))}
      </nav>

      <div className="side-foot muted">HR management system</div>
    </aside>
  );
}
