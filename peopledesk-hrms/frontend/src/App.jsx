import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import Login from './pages/Login.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Employees from './pages/Employees.jsx';
import Leaves from './pages/Leaves.jsx';
import Holidays from './pages/Holidays.jsx';
import Payroll from './pages/Payroll.jsx';
import Payslips from './pages/Payslips.jsx';
import Profile from './pages/Profile.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route index element={<Dashboard />} />
        <Route path="leaves" element={<Leaves />} />
        <Route path="holidays" element={<Holidays />} />
        <Route path="profile" element={<Profile />} />

        <Route path="employees" element={<ProtectedRoute roles={['OWNER', 'HR']}><Employees /></ProtectedRoute>} />
        <Route path="payroll" element={<ProtectedRoute roles={['OWNER']}><Payroll /></ProtectedRoute>} />
        <Route path="payslips" element={<ProtectedRoute roles={['HR', 'EMPLOYEE']}><Payslips /></ProtectedRoute>} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
