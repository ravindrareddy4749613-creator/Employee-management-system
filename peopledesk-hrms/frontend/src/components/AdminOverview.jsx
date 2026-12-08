import { Link } from 'react-router-dom';
import StatCard from './StatCard.jsx';
import PerformanceLineChart from './charts/PerformanceLineChart.jsx';
import DistributionPieChart from './charts/DistributionPieChart.jsx';
import MoneyBarChart from './charts/MoneyBarChart.jsx';
import { money } from '../utils/format.js';

/** Shared layout for the Owner and HR dashboards. Payroll widgets only show for the owner. */
export default function AdminOverview({ data, showPayroll }) {
  const leaveStatus = {
    Pending: data.leaveByStatus.PENDING,
    Approved: data.leaveByStatus.APPROVED,
    Rejected: data.leaveByStatus.REJECTED,
    Cancelled: data.leaveByStatus.CANCELLED,
  };

  return (
    <>
      <div className="stats">
        <StatCard label="Active employees" value={data.activeEmployees} hint={`${data.totalEmployees} in total`} />
        <StatCard label="On leave today" value={data.onLeaveToday} hint="Approved leaves" />
        <StatCard label="Pending requests" value={data.pendingLeaves} hint={<Link to="/leaves">Review requests</Link>} />
        {showPayroll && (
          <StatCard label="Payroll this month" value={money(data.monthlyPayroll)} hint="Net pay for all employees" />
        )}
      </div>

      <div className="grid-2">
        <section className="card">
          <h2>Headcount by department</h2>
          <DistributionPieChart data={data.headcountByDepartment} />
        </section>
        <section className="card">
          <h2>Average performance, last 6 months</h2>
          <PerformanceLineChart data={data.performanceTrend} name="Average score" />
        </section>
        {showPayroll && (
          <section className="card">
            <h2>Net payroll by month</h2>
            <MoneyBarChart data={data.payrollTrend} name="Net payroll" />
          </section>
        )}
        <section className="card">
          <h2>Leave requests by status</h2>
          <DistributionPieChart data={leaveStatus} />
        </section>
      </div>
    </>
  );
}
