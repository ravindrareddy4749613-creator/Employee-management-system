import { useState } from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import { useFetch } from '../hooks/useFetch.js';
import { leaveService } from '../services/leaveService.js';
import { employeeService } from '../services/employeeService.js';
import { errorMessage } from '../services/api.js';
import Modal from '../components/Modal.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import LeaveForm from '../components/LeaveForm.jsx';
import StatCard from '../components/StatCard.jsx';
import StatusPill from '../components/StatusPill.jsx';
import { ErrorBanner, Loading, SuccessBanner } from '../components/Feedback.jsx';
import { dateText, titleCase } from '../utils/format.js';

const FILTERS = ['ALL', 'PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'];

/**
 * Leave page for every role.
 * OWNER / HR see all requests and decide them (OWNER can also delete).
 * EMPLOYEE sees only their own requests and can apply or cancel.
 */
export default function Leaves() {
  const { user } = useAuth();
  const isAdmin = user.role !== 'EMPLOYEE';
  const isOwner = user.role === 'OWNER';

  const { data, error, loading, reload } = useFetch(isAdmin ? leaveService.all : leaveService.mine);
  const { data: me, reload: reloadMe } = useFetch(employeeService.me);

  const [filter, setFilter] = useState('ALL');
  const [modal, setModal] = useState(null); // { type: 'apply' | 'delete', leave }
  const [formError, setFormError] = useState('');
  const [actionError, setActionError] = useState('');
  const [note, setNote] = useState('');

  const rows = (data ?? []).filter((l) => filter === 'ALL' || l.status === filter);

  const refresh = () => {
    reload();
    reloadMe();
  };

  const act = async (action, message) => {
    setActionError('');
    setNote('');
    try {
      await action();
      setNote(message);
      refresh();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  const apply = async (form) => {
    setFormError('');
    try {
      await leaveService.apply(form);
      setModal(null);
      setNote('Leave request sent for approval');
      refresh();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h1>{isAdmin ? 'Leave requests' : 'My leaves'}</h1>
          <p className="muted">{isAdmin ? 'Approve or reject requests from employees.' : 'Apply for leave and follow its status.'}</p>
        </div>
        <button className="btn primary" onClick={() => setModal({ type: 'apply' })}>Apply for leave</button>
      </div>

      <ErrorBanner message={error || actionError} />
      <SuccessBanner message={note} />

      {me && (
        <div className="stats">
          <StatCard label="Casual leave" value={me.casualBalance} hint="days left" />
          <StatCard label="Sick leave" value={me.sickBalance} hint="days left" />
          <StatCard label="Earned leave" value={me.earnedBalance} hint="days left" />
        </div>
      )}

      <div className="chips">
        {FILTERS.map((f) => (
          <button key={f} className={`chip ${filter === f ? 'on' : ''}`} onClick={() => setFilter(f)}>{titleCase(f)}</button>
        ))}
      </div>

      <Loading loading={loading} />
      <section className="card table-wrap">
        <table>
          <thead>
            <tr>
              {isAdmin && <th>Employee</th>}
              <th>Type</th><th>Dates</th><th className="num">Days</th><th>Reason</th><th>Status</th><th />
            </tr>
          </thead>
          <tbody>
            {rows.map((l) => {
              const mine = l.employeeId === user.id;
              return (
                <tr key={l.id}>
                  {isAdmin && <td>{l.employeeName}</td>}
                  <td>{titleCase(l.type)}</td>
                  <td>{dateText(l.fromDate)} to {dateText(l.toDate)}</td>
                  <td className="num">{l.days}</td>
                  <td>{l.reason}</td>
                  <td>
                    <StatusPill value={l.status} />
                    {l.decidedBy && <div className="muted small-text">by {l.decidedBy}</div>}
                  </td>
                  <td>
                    <div className="row">
                      {isAdmin && l.status !== 'APPROVED' && l.status !== 'CANCELLED' && (
                        <button className="btn small primary" onClick={() => act(() => leaveService.decide(l.id, 'APPROVED'), 'Leave approved')}>Approve</button>
                      )}
                      {isAdmin && l.status !== 'REJECTED' && l.status !== 'CANCELLED' && (
                        <button className="btn small danger" onClick={() => act(() => leaveService.decide(l.id, 'REJECTED'), 'Leave rejected')}>Reject</button>
                      )}
                      {mine && l.status === 'PENDING' && (
                        <button className="btn small" onClick={() => act(() => leaveService.cancel(l.id), 'Request cancelled')}>Cancel</button>
                      )}
                      {isOwner && (
                        <button className="btn small danger" onClick={() => setModal({ type: 'delete', leave: l })}>Delete</button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
            {!loading && rows.length === 0 && <tr><td colSpan="7" className="muted">No leave requests here.</td></tr>}
          </tbody>
        </table>
      </section>

      {modal?.type === 'apply' && (
        <Modal title="Apply for leave" onClose={() => { setModal(null); setFormError(''); }}>
          <LeaveForm error={formError} onSubmit={apply} onCancel={() => { setModal(null); setFormError(''); }} />
        </Modal>
      )}

      {modal?.type === 'delete' && (
        <ConfirmDialog
          title="Delete this leave request?"
          message="If it was approved, the days go back to the employee's balance."
          onConfirm={() => { act(() => leaveService.remove(modal.leave.id), 'Leave request deleted'); setModal(null); }}
          onCancel={() => setModal(null)}
        />
      )}
    </>
  );
}
