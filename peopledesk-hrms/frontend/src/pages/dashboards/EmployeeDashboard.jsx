import { Link } from 'react-router-dom';
import StatCard from '../../components/StatCard.jsx';
import { ErrorBanner, Loading } from '../../components/Feedback.jsx';
import PerformanceLineChart from '../../components/charts/PerformanceLineChart.jsx';
import DistributionPieChart from '../../components/charts/DistributionPieChart.jsx';
import MoneyBarChart from '../../components/charts/MoneyBarChart.jsx';
import { useFetch } from '../../hooks/useFetch.js';
import { dashboardService } from '../../services/dashboardService.js';
import { dateText, titleCase } from '../../utils/format.js';

/** Employee: own performance, working hours, pay and leave balance. */
export default function EmployeeDashboard() {
  const { data, error, loading } = useFetch(dashboardService.employee);

  return (
    <>
      <div className="page-head">
        <h1>My dashboard</h1>
        <p className="muted">Your performance, leave balance and pay.</p>
      </div>
      <ErrorBanner message={error} />
      <Loading loading={loading} />

      {data && (
        <>
          <div className="stats">
            <StatCard
              label="Leave balance"
              value={Object.values(data.leaveBalance).reduce((a, b) => a + b, 0) + ' days'}
              hint={Object.entries(data.leaveBalance).map(([k, v]) => `${titleCase(k)} ${v}`).join(' / ')}
            />
            <StatCard label="Attendance" value={`${data.attendancePercent}%`} hint="Last 6 months" />
            <StatCard
              label="Latest score"
              value={data.latestScore == null ? '-' : `${data.latestScore}%`}
              hint="Performance this month"
            />
            <StatCard
              label="Next holiday"
              value={data.nextHoliday ? dateText(data.nextHoliday.date) : '-'}
              hint={data.nextHoliday ? data.nextHoliday.name : <Link to="/holidays">View calendar</Link>}
            />
          </div>

          <div className="grid-2">
            <section className="card">
              <h2>My performance, last 6 months</h2>
              <PerformanceLineChart data={data.performanceTrend} name="My score" />
            </section>
            <section className="card">
              <h2>How my time is spent</h2>
              <DistributionPieChart data={data.workHours} />
            </section>
            <section className="card">
              <h2>My net pay by month</h2>
              <MoneyBarChart data={data.payTrend} name="Net pay" />
            </section>
          </div>
        </>
      )}
    </>
  );
}
