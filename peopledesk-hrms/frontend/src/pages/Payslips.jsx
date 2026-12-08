import { useFetch } from '../hooks/useFetch.js';
import { payrollService } from '../services/payrollService.js';
import StatusPill from '../components/StatusPill.jsx';
import { ErrorBanner, Loading } from '../components/Feedback.jsx';
import { money, monthLong } from '../utils/format.js';

/** Each person's own payslips (HR and Employee). */
export default function Payslips() {
  const { data, error, loading } = useFetch(payrollService.mine);
  const rows = data ?? [];

  return (
    <>
      <div className="page-head">
        <h1>My payslips</h1>
        <p className="muted">Your monthly salary slips.</p>
      </div>
      <ErrorBanner message={error} />
      <Loading loading={loading} />
      <section className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Month</th><th className="num">Basic</th><th className="num">HRA</th><th className="num">Allowances</th>
              <th className="num">Deductions</th><th className="num">Net pay</th><th>Status</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((p) => (
              <tr key={p.id}>
                <td>{monthLong(p.month)}</td>
                <td className="num">{money(p.basic)}</td>
                <td className="num">{money(p.hra)}</td>
                <td className="num">{money(p.allowance)}</td>
                <td className="num">{money(p.deductions)}</td>
                <td className="num"><strong>{money(p.net)}</strong></td>
                <td><StatusPill value={p.status} /></td>
              </tr>
            ))}
            {!loading && rows.length === 0 && <tr><td colSpan="7" className="muted">No payslips yet.</td></tr>}
          </tbody>
        </table>
      </section>
    </>
  );
}
