import { useState } from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import { useFetch } from '../hooks/useFetch.js';
import { holidayService } from '../services/holidayService.js';
import { errorMessage } from '../services/api.js';
import Modal from '../components/Modal.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import HolidayForm from '../components/HolidayForm.jsx';
import { ErrorBanner, Loading, SuccessBanner } from '../components/Feedback.jsx';
import { titleCase } from '../utils/format.js';

const todayIso = () => new Date().toISOString().slice(0, 10);

/** Holiday calendar. Everyone can read it, OWNER and HR can add and edit, only OWNER can delete. */
export default function Holidays() {
  const { user } = useAuth();
  const canEdit = user.role === 'OWNER' || user.role === 'HR';
  const canDelete = user.role === 'OWNER';

  const { data, error, loading, reload } = useFetch(holidayService.list);
  const [modal, setModal] = useState(null); // { type: 'form' | 'delete', holiday }
  const [formError, setFormError] = useState('');
  const [actionError, setActionError] = useState('');
  const [note, setNote] = useState('');

  const closeModal = () => {
    setModal(null);
    setFormError('');
  };

  const save = async (form) => {
    setFormError('');
    try {
      if (modal.holiday) {
        await holidayService.update(modal.holiday.id, form);
      } else {
        await holidayService.create(form);
      }
      setNote(modal.holiday ? 'Holiday updated' : 'Holiday added');
      closeModal();
      reload();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  const remove = async () => {
    try {
      await holidayService.remove(modal.holiday.id);
      setNote('Holiday deleted');
      reload();
    } catch (err) {
      setActionError(errorMessage(err));
    }
    closeModal();
  };

  const today = todayIso();

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h1>Holidays</h1>
          <p className="muted">The company holiday calendar.</p>
        </div>
        {canEdit && <button className="btn primary" onClick={() => setModal({ type: 'form', holiday: null })}>Add holiday</button>}
      </div>

      <ErrorBanner message={error || actionError} />
      <SuccessBanner message={note} />
      <Loading loading={loading} />

      <div className="grid-3">
        {(data ?? []).map((h) => {
          const d = new Date(h.date + 'T00:00:00');
          const past = h.date < today;
          return (
            <section className="card holiday" key={h.id}>
              <div className="date-box">
                <strong>{d.getDate()}</strong>
                <span>{d.toLocaleDateString('en-IN', { month: 'short' })}</span>
              </div>
              <div className="holiday-body">
                <strong>{h.name}</strong>
                <div className="muted small-text">
                  {d.toLocaleDateString('en-IN', { weekday: 'long', year: 'numeric' })} · {titleCase(h.type)}
                </div>
                <div className="row">
                  <span className={`pill ${past ? 'mute' : 'ok'}`}>{past ? 'Past' : 'Upcoming'}</span>
                  {canEdit && <button className="btn small" onClick={() => setModal({ type: 'form', holiday: h })}>Edit</button>}
                  {canDelete && <button className="btn small danger" onClick={() => setModal({ type: 'delete', holiday: h })}>Delete</button>}
                </div>
              </div>
            </section>
          );
        })}
      </div>

      {modal?.type === 'form' && (
        <Modal title={modal.holiday ? 'Edit holiday' : 'Add holiday'} onClose={closeModal}>
          <HolidayForm initial={modal.holiday} error={formError} onSubmit={save} onCancel={closeModal} />
        </Modal>
      )}

      {modal?.type === 'delete' && (
        <ConfirmDialog
          title={`Delete ${modal.holiday.name}?`}
          message="This removes the holiday from the calendar for everyone."
          onConfirm={remove}
          onCancel={closeModal}
        />
      )}
    </>
  );
}
