import { useAuth } from '../context/AuthContext.jsx';
import OwnerDashboard from './dashboards/OwnerDashboard.jsx';
import HrDashboard from './dashboards/HrDashboard.jsx';
import EmployeeDashboard from './dashboards/EmployeeDashboard.jsx';

/** Picks the dashboard that matches the signed-in role. */
export default function Dashboard() {
  const { user } = useAuth();
  if (user.role === 'OWNER') return <OwnerDashboard />;
  if (user.role === 'HR') return <HrDashboard />;
  return <EmployeeDashboard />;
}
