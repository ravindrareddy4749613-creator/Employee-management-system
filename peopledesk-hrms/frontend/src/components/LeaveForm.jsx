import { useState } from 'react';
import { LEAVE_TYPES } from '../utils/constants.js';
import { titleCase } from '../utils/format.js';
import { ErrorBanner } from './Feedback.jsx';

const today = () => new Date().toISOString().slice(0, 10);

export default function LeaveForm({ error, onSubmit, onCancel }) {
  const [form, setForm] = useState({ type: 'CASUAL', fromDate: today(), toDate: today(), reason: '' });
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  return (
    <form onSubmit={(e) => { e.preventDefault(); onSubmit(form); }}>
      <div className="form-grid">
        <div>
          <label htmlFor="type">Leave type</label>
          <select id="type" value={form.type} onChange={set('type')}>
            {LEAVE_TYPES.map((t) => <option key={t} value={t}>{titleCase(t)}</option>)}
          </select>
        </div>
        <div><label htmlFor="fromDate">From</label><input id="fromDate" type="date" value={form.fromDate} onChange={set('fromDate')} required /></div>
        <div><label htmlFor="toDate">To</label><input id="toDate" type="date" value={form.toDate} onChange={set('toDate')} required /></div>
      </div>
      <label htmlFor="reason">Reason</label>
      <textarea id="reason" rows="3" value={form.reason} onChange={set('reason')} required />
      <ErrorBanner message={error} />
      <div className="row">
        <button className="btn primary" type="submit">Submit request</button>
        <button className="btn" type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
