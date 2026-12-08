import AdminOverview from '../../components/AdminOverview.jsx';
import { ErrorBanner, Loading } from '../../components/Feedback.jsx';
import { useFetch } from '../../hooks/useFetch.js';
import { dashboardService } from '../../services/dashboardService.js';

/** Company owner: full overview including payroll. */
export default function OwnerDashboard() {
  const { data, error, loading } = useFetch(dashboardService.admin);
  return (
    <>
      <div className="page-head">
        <h1>Owner dashboard</h1>
        <p className="muted">The whole company at a glance, including payroll.</p>
      </div>
      <ErrorBanner message={error} />
      <Loading loading={loading} />
      {data && <AdminOverview data={data} showPayroll />}
    </>
  );
}
