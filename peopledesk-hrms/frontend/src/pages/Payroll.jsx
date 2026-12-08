import { useCallback, useState } from 'react';
import { useFetch } from '../hooks/useFetch.js';
import { payrollService } from '../services/payrollService.js';
import { errorMessage } from '../services/api.js';
import Modal from '../components/Modal.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import PayrollForm from '../components/PayrollForm.jsx';
import StatusPill from '../components/StatusPill.jsx';
import { ErrorBanner, Loading, SuccessBanner } from '../components/Feedback.jsx';
import { currentMonth, money, monthLong } from '../utils/format.js';

/** Payroll management: OWNER only. */
export default function Payroll() {
  const [month, setMonth] = useState(currentMonth());
  const load = useCallback(() => payrollService.forMonth(month), [month]);
  const { data, error, loading, reload } = useFetch(load);

  const [modal, setModal] = useState(null); // { type: 'edit' | 'delete', record }
  const [formError, setFormError] = useState('');
  const [actionError, setActionError] = useState('');
  const [note, setNote] = useState('');

  const rows = data ?? [];
  const total = rows.reduce((sum, p) => sum + Number(p.net), 0);

  const closeModal = () => {
    setModal(null);
    setFormError('');
  };

  const act = async (action, message) => {
    setActionError('');
    setNote('');
    try {
      const result = await action();
      setNote(typeof message === 'function' ? message(result) : message);
      reload();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  const save = async (payload) => {
    setFormError('');
    try {
      await payrollService.update(modal.record.id, payload);
      setNote('Payroll updated');
      closeModal();
      reload();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-head">
        <h1>Payroll</h1>
        <p className="muted">Generate, edit, pay and delete salary records. Only the owner can see this page.</p>
      </div>

      <ErrorBanner message={error || actionError} />
      <SuccessBanner message={note} />

      <div className="filters">
        <div>
          <label htmlFor="month">Month</label>
          <input id="month" type="month" value={month} onChange={(e) => e.target.value && setMonth(e.target.value)} />
        </div>
        <button
          className="btn primary"
          onClick={() => act(() => payrollService.generate(month), (r) => (r.created ? `${r.created} payroll records created` : 'Nothing missing for this month'))}
        >
          Generate missing payroll
        </button>
      </div>

      <Loading loading={loading} />
      <section className="card table-wrap">
        <h2>{monthLong(month)}</h2>
        <table>
          <thead>
            <tr>
              <th>Employee</th><th className="num">Basic</th><th className="num">HRA</th><th className="num">Allowances</th>
              <th className="num">Deductions</th><th className="num">Net pay</th><th>Status</th><th />
            </tr>
          </thead>
          <tbody>
            {rows.map((p) => (
              <tr key={p.id}>
                <td><strong>{p.employeeName}</strong></td>
                <td className="num">{money(p.basic)}</td>
                <td className="num">{money(p.hra)}</td>
                <td className="num">{money(p.allowance)}</td>
                <td className="num">{money(p.deductions)}</td>
                <td className="num"><strong>{money(p.net)}</strong></td>
                <td><StatusPill value={p.status} /></td>
                <td>
                  <div className="row">
                    {p.status === 'PENDING' && (
                      <button className="btn small primary" onClick={() => act(() => payrollService.markPaid(p.id), 'Marked as paid')}>Mark paid</button>
                    )}
                    <button className="btn small" onClick={() => setModal({ type: 'edit', record: p })}>Edit</button>
                    <button className="btn small danger" onClick={() => setModal({ type: 'delete', record: p })}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
            {!loading && rows.length === 0 && (
              <tr><td colSpan="8" className="muted">No payroll for this month yet. Use "Generate missing payroll".</td></tr>
            )}
          </tbody>
          {rows.length > 0 && (
            <tfoot>
              <tr><td>Total net payroll</td><td colSpan="4" /><td className="num">{money(total)}</td><td colSpan="2" /></tr>
            </tfoot>
          )}
        </table>
      </section>

      {modal?.type === 'edit' && (
        <Modal title={`Edit payroll: ${modal.record.employeeName}`} onClose={closeModal}>
          <PayrollForm initial={modal.record} error={formError} onSubmit={save} onCancel={closeModal} />
        </Modal>
      )}

      {modal?.type === 'delete' && (
        <ConfirmDialog
          title="Delete this payroll record?"
          message={`${modal.record.employeeName}, ${monthLong(modal.record.month)}. This cannot be undone.`}
          onConfirm={() => { act(() => payrollService.remove(modal.record.id), 'Payroll record deleted'); closeModal(); }}
          onCancel={closeModal}
        />
      )}
    </>
  );
}
