import { useState } from 'react';
import { DEPARTMENTS, ROLES } from '../utils/constants.js';
import { titleCase } from '../utils/format.js';
import { ErrorBanner } from './Feedback.jsx';

const today = () => new Date().toISOString().slice(0, 10);

/**
 * Add / edit employee form.
 * Salary and role only appear for the owner; HR never sees or sends them.
 */
export default function EmployeeForm({ initial, isOwner, error, onSubmit, onCancel }) {
  const [form, setForm] = useState({
    fullName: initial?.fullName ?? '',
    email: initial?.email ?? '',
    password: '',
    phone: initial?.phone ?? '',
    department: initial?.department ?? 'Engineering',
    jobTitle: initial?.jobTitle ?? '',
    joinDate: initial?.joinDate ?? today(),
    salary: initial?.salary ?? 40000,
    role: initial?.role ?? 'EMPLOYEE',
    active: initial?.active ?? true,
  });

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = (e) => {
    e.preventDefault();
    const payload = {
      fullName: form.fullName,
      email: form.email,
      phone: form.phone,
      department: form.department,
      jobTitle: form.jobTitle,
      joinDate: form.joinDate,
      active: form.active === true || form.active === 'true',
    };
    // New employee: password is required. Editing: leave blank to keep the current password, or type one to reset it.
    if (form.password) {
      payload.password = form.password;
    }
    if (isOwner) {
      payload.salary = Number(form.salary);
      payload.role = form.role;
    }
    onSubmit(payload);
  };

  return (
    <form onSubmit={submit}>
      <div className="form-grid">
        <div><label htmlFor="fullName">Full name</label><input id="fullName" value={form.fullName} onChange={set('fullName')} required /></div>
        <div><label htmlFor="email">Login ID (email)</label><input id="email" type="email" autoComplete="off" value={form.email} onChange={set('email')} required /></div>
        <div>
          <label htmlFor="password">{initial ? 'New password (leave blank to keep)' : 'Password'}</label>
          <input
            id="password"
            type="text"
            autoComplete="new-password"
            minLength={6}
            placeholder="At least 6 characters"
            value={form.password}
            onChange={set('password')}
            required={!initial}
          />
        </div>
        <div><label htmlFor="phone">Phone</label><input id="phone" value={form.phone} onChange={set('phone')} /></div>
        <div>
          <label htmlFor="department">Department</label>
          <select id="department" value={form.department} onChange={set('department')}>
            {DEPARTMENTS.map((d) => <option key={d}>{d}</option>)}
          </select>
        </div>
        <div><label htmlFor="jobTitle">Job title</label><input id="jobTitle" value={form.jobTitle} onChange={set('jobTitle')} required /></div>
        <div><label htmlFor="joinDate">Joining date</label><input id="joinDate" type="date" value={form.joinDate} onChange={set('joinDate')} required /></div>
        <div>
          <label htmlFor="active">Status</label>
          <select id="active" value={String(form.active)} onChange={set('active')}>
            <option value="true">Active</option>
            <option value="false">Inactive</option>
          </select>
        </div>
        {isOwner && (
          <>
            <div><label htmlFor="salary">Monthly basic salary (INR)</label><input id="salary" type="number" min="0" value={form.salary} onChange={set('salary')} required /></div>
            <div>
              <label htmlFor="role">Access role</label>
              <select id="role" value={form.role} onChange={set('role')}>
                {ROLES.map((r) => <option key={r} value={r}>{titleCase(r)}</option>)}
              </select>
            </div>
          </>
        )}
      </div>
      <ErrorBanner message={error} />
      <div className="row">
        <button className="btn primary" type="submit">{initial ? 'Save changes' : 'Add employee'}</button>
        <button className="btn" type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
