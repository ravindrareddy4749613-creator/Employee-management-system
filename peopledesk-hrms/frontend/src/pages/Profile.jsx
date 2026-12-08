import { useState } from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import { useFetch } from '../hooks/useFetch.js';
import { employeeService } from '../services/employeeService.js';
import { errorMessage } from '../services/api.js';
import Modal from '../components/Modal.jsx';
import HistoryTimeline from '../components/HistoryTimeline.jsx';
import StatusPill from '../components/StatusPill.jsx';
import { ErrorBanner, Loading, SuccessBanner } from '../components/Feedback.jsx';
import { dateText, initials, titleCase } from '../utils/format.js';

/** The signed-in person's own profile. They can edit their name and phone, and change their password. */
export default function Profile() {
  const { updateUser } = useAuth();
  const { data: me, error, loading, reload } = useFetch(employeeService.me);
  const { data: history, reload: reloadHistory } = useFetch(employeeService.myHistory);

  const [modal, setModal] = useState(null); // 'profile' | 'password'
  const [profile, setProfile] = useState({ fullName: '', phone: '' });
  const [passwords, setPasswords] = useState({ current: '', next: '', confirm: '' });
  const [formError, setFormError] = useState('');
  const [note, setNote] = useState('');

  const closeModal = () => {
    setModal(null);
    setFormError('');
  };

  const openProfile = () => {
    setProfile({ fullName: me.fullName, phone: me.phone || '' });
    setModal('profile');
  };

  const openPassword = () => {
    setPasswords({ current: '', next: '', confirm: '' });
    setModal('password');
  };

  const saveProfile = async (e) => {
    e.preventDefault();
    setFormError('');
    try {
      const updated = await employeeService.updateMyProfile(profile.fullName, profile.phone);
      updateUser({ name: updated.fullName });
      closeModal();
      setNote('Profile updated');
      reload();
      reloadHistory();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  const savePassword = async (e) => {
    e.preventDefault();
    setFormError('');
    if (passwords.next !== passwords.confirm) {
      setFormError('The new password and the confirmation do not match');
      return;
    }
    try {
      await employeeService.changeMyPassword(passwords.current, passwords.next);
      closeModal();
      setNote('Password changed. Use the new password next time you sign in.');
      reloadHistory();
    } catch (err) {
      setFormError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-head">
        <h1>Profile & history</h1>
        <p className="muted">Your details, leave balance and timeline.</p>
      </div>
      <ErrorBanner message={error} />
      <SuccessBanner message={note} />
      <Loading loading={loading} />

      {me && (
        <>
          <section className="card profile-head">
            <span className="avatar large">{initials(me.fullName)}</span>
            <div>
              <h2>{me.fullName}</h2>
              <div className="muted">{me.jobTitle} · {me.department}</div>
            </div>
          </section>

          <div className="grid-2">
            <section className="card">
              <h2>Details</h2>
              <dl className="kv">
                <dt>Name</dt><dd>{me.fullName}</dd>
                <dt>Login ID</dt><dd>{me.email}</dd>
                <dt>Phone</dt><dd>{me.phone || '-'}</dd>
                <dt>Joined</dt><dd>{dateText(me.joinDate)}</dd>
                <dt>Access</dt><dd>{titleCase(me.role)}</dd>
                <dt>Status</dt><dd><StatusPill value={me.active ? 'ACTIVE' : 'INACTIVE'} /></dd>
              </dl>
              <div className="row">
                <button className="btn small primary" onClick={openProfile}>Edit profile</button>
                <button className="btn small" onClick={openPassword}>Change password</button>
              </div>
              <p className="muted small-text">Login ID, job title, department and salary can only be changed by HR or the owner.</p>
            </section>

            <section className="card">
              <h2>Leave balance</h2>
              <dl className="kv">
                <dt>Casual</dt><dd>{me.casualBalance} days left</dd>
                <dt>Sick</dt><dd>{me.sickBalance} days left</dd>
                <dt>Earned</dt><dd>{me.earnedBalance} days left</dd>
                <dt>Attendance</dt><dd>{me.attendancePercent}%</dd>
              </dl>
            </section>
          </div>

          <section className="card">
            <h2>History</h2>
            <HistoryTimeline items={history} />
          </section>
        </>
      )}

      {modal === 'profile' && (
        <Modal title="Edit profile" onClose={closeModal}>
          <form onSubmit={saveProfile}>
            <label htmlFor="fullName">Full name</label>
            <input id="fullName" value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} required />
            <label htmlFor="phone">Phone</label>
            <input id="phone" value={profile.phone} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
            <ErrorBanner message={formError} />
            <div className="row">
              <button className="btn primary" type="submit">Save</button>
              <button className="btn" type="button" onClick={closeModal}>Cancel</button>
            </div>
          </form>
        </Modal>
      )}

      {modal === 'password' && (
        <Modal title="Change password" onClose={closeModal}>
          <form onSubmit={savePassword}>
            <label htmlFor="currentPassword">Current password</label>
            <input id="currentPassword" type="password" autoComplete="current-password" value={passwords.current}
              onChange={(e) => setPasswords({ ...passwords, current: e.target.value })} required />
            <label htmlFor="newPassword">New password (at least 6 characters)</label>
            <input id="newPassword" type="password" autoComplete="new-password" minLength={6} value={passwords.next}
              onChange={(e) => setPasswords({ ...passwords, next: e.target.value })} required />
            <label htmlFor="confirmPassword">Confirm new password</label>
            <input id="confirmPassword" type="password" autoComplete="new-password" minLength={6} value={passwords.confirm}
              onChange={(e) => setPasswords({ ...passwords, confirm: e.target.value })} required />
            <ErrorBanner message={formError} />
            <div className="row">
              <button className="btn primary" type="submit">Change password</button>
              <button className="btn" type="button" onClick={closeModal}>Cancel</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
