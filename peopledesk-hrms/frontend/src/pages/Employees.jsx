import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import { useFetch } from '../hooks/useFetch.js';
import { employeeService } from '../services/employeeService.js';
import { errorMessage } from '../services/api.js';
import Modal from '../components/Modal.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import EmployeeForm from '../components/EmployeeForm.jsx';
import HistoryTimeline from '../components/HistoryTimeline.jsx';
import StatusPill from '../components/StatusPill.jsx';
import { ErrorBanner, Loading, SuccessBanner } from '../components/Feedback.jsx';
import { DEPARTMENTS } from '../utils/constants.js';
import { dateText, initials, money, titleCase } from '../utils/format.js';

/**
 * Employee directory.
 * OWNER: add, edit, delete, see salary. HR: add and edit only.
 */
export default function Employees() {
  const { user } = useAuth();
  const isOwner = user.role === 'OWNER';

  const { data, error, loading, reload } = useFetch(employeeService.list);
  const [search, setSearch] = useState('');
  const [department, setDepartment] = useState('All');
  const [modal, setModal] = useState(null); // { type: 'form' | 'history' | 'score' | 'delete', employee }
  const [formError, setFormError] = useState('');
  const [actionError, setActionError] = useState('');
  const [note, setNote] = useState('');
  const [history, setHistory] = useState([]);
  const [score, setScore] = useState(80);

  const rows = (data ?? []).filter((e) => {
    const text = `${e.fullName} ${e.email} ${e.jobTitle} ${e.id}`.toLowerCase();
    return (department === 'All' || e.department === department) && text.includes(search.toLowerCase());
  });

  useEffect(() => {
    if (modal?.type === 'history') {
      employeeService.history(modal.employee.id).then(setHistory).catch((err) => setActionError(errorMessage(err)));
    }
  }, [modal]);

  const closeModal = () => {
    setModal(null);
    setFormError('');
  };

  const run = async (action, message) => {
    setActionError('');
    try {
      await action();
      setNote(message);
      closeModal();
      reload();
    } catch (err) {
      setActionError(errorMessage(err));
      closeModal();
    }
  };

  const saveEmployee = async (payload) => {
    setFormError('');
    const editing = modal.employee;
    try {
      if (editing) {
        await employeeService.update(editing.id, payload);
      } else {
        await employeeService.create(payload);
      }
      setNote(
        editing
          ? payload.password ? 'Employee updated and password changed' : 'Employee updated'
          : `Employee added. Login ID: ${payload.email}, share the password you set with them.`
      );
      closeModal();
      reload();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h1>Employees</h1>
          <p className="muted">{isOwner ? 'Add, edit and delete employees.' : 'Add and edit employees.'}</p>
        </div>
        <button className="btn primary" onClick={() => setModal({ type: 'form', employee: null })}>Add employee</button>
      </div>

      <ErrorBanner message={error || actionError} />
      <SuccessBanner message={note} />

      <div className="filters">
        <div>
          <label htmlFor="search">Search</label>
          <input id="search" placeholder="Name, email, title or ID" value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <div>
          <label htmlFor="deptFilter">Department</label>
          <select id="deptFilter" value={department} onChange={(e) => setDepartment(e.target.value)}>
            <option>All</option>
            {DEPARTMENTS.map((d) => <option key={d}>{d}</option>)}
          </select>
        </div>
      </div>

      <Loading loading={loading} />
      <section className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Employee</th><th>Department</th><th>Title</th><th>Joined</th>
              {isOwner && <th className="num">Monthly basic</th>}
              <th>Access</th><th>Status</th><th />
            </tr>
          </thead>
          <tbody>
            {rows.map((e) => (
              <tr key={e.id}>
                <td>
                  <div className="person">
                    <span className="avatar">{initials(e.fullName)}</span>
                    <div><strong>{e.fullName}</strong><div className="muted small-text">{e.email}</div></div>
                  </div>
                </td>
                <td>{e.department}</td>
                <td>{e.jobTitle}</td>
                <td>{dateText(e.joinDate)}</td>
                {isOwner && <td className="num">{money(e.salary)}</td>}
                <td>{titleCase(e.role)}</td>
                <td><StatusPill value={e.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                <td>
                  <div className="row">
                    <button className="btn small" onClick={() => setModal({ type: 'history', employee: e })}>History</button>
                    <button className="btn small" onClick={() => { setScore(80); setModal({ type: 'score', employee: e }); }}>Score</button>
                    <button className="btn small" onClick={() => setModal({ type: 'form', employee: e })}>Edit</button>
                    {isOwner && e.id !== user.id && (
                      <button className="btn small danger" onClick={() => setModal({ type: 'delete', employee: e })}>Delete</button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
            {!loading && rows.length === 0 && <tr><td colSpan="8" className="muted">No employees match.</td></tr>}
          </tbody>
        </table>
      </section>

      {modal?.type === 'form' && (
        <Modal title={modal.employee ? 'Edit employee' : 'Add employee'} onClose={closeModal}>
          <EmployeeForm initial={modal.employee} isOwner={isOwner} error={formError} onSubmit={saveEmployee} onCancel={closeModal} />
        </Modal>
      )}

      {modal?.type === 'history' && (
        <Modal title={`${modal.employee.fullName}: history`} onClose={closeModal}>
          <HistoryTimeline items={history} />
          <div className="row"><button className="btn" onClick={closeModal}>Close</button></div>
        </Modal>
      )}

      {modal?.type === 'score' && (
        <Modal title={`Performance score: ${modal.employee.fullName}`} onClose={closeModal}>
          <p className="muted">Sets this month's score (0 to 100). It appears on the performance charts.</p>
          <label htmlFor="score">Score</label>
          <input id="score" type="number" min="0" max="100" value={score} onChange={(e) => setScore(Number(e.target.value))} />
          <div className="row">
            <button className="btn primary" onClick={() => run(() => employeeService.recordPerformance(modal.employee.id, score), 'Performance score saved')}>Save score</button>
            <button className="btn" onClick={closeModal}>Cancel</button>
          </div>
        </Modal>
      )}

      {modal?.type === 'delete' && (
        <ConfirmDialog
          title={`Delete ${modal.employee.fullName}?`}
          message="Their leave requests, payroll, performance records and history are deleted too. This cannot be undone."
          onConfirm={() => run(() => employeeService.remove(modal.employee.id), 'Employee deleted')}
          onCancel={closeModal}
        />
      )}
    </>
  );
}
