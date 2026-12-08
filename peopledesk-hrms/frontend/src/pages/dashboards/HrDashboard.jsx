import AdminOverview from '../../components/AdminOverview.jsx';
import { ErrorBanner, Loading } from '../../components/Feedback.jsx';
import { useFetch } from '../../hooks/useFetch.js';
import { dashboardService } from '../../services/dashboardService.js';

/** HR: people, leaves and performance. Payroll is not shown. */
export default function HrDashboard() {
  const { data, error, loading } = useFetch(dashboardService.admin);
  return (
    <>
      <div className="page-head">
        <h1>HR dashboard</h1>
        <p className="muted">Employees, leave requests and performance.</p>
      </div>
      <ErrorBanner message={error} />
      <Loading loading={loading} />
      {data && <AdminOverview data={data} showPayroll={false} />}
    </>
  );
}
