import { useState } from 'react';
import { HOLIDAY_TYPES } from '../utils/constants.js';
import { titleCase } from '../utils/format.js';
import { ErrorBanner } from './Feedback.jsx';

const today = () => new Date().toISOString().slice(0, 10);

export default function HolidayForm({ initial, error, onSubmit, onCancel }) {
  const [form, setForm] = useState({
    name: initial?.name ?? '',
    date: initial?.date ?? today(),
    type: initial?.type ?? 'PUBLIC',
  });
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  return (
    <form onSubmit={(e) => { e.preventDefault(); onSubmit(form); }}>
      <div className="form-grid">
        <div><label htmlFor="name">Holiday name</label><input id="name" value={form.name} onChange={set('name')} required /></div>
        <div><label htmlFor="date">Date</label><input id="date" type="date" value={form.date} onChange={set('date')} required /></div>
        <div>
          <label htmlFor="type">Type</label>
          <select id="type" value={form.type} onChange={set('type')}>
            {HOLIDAY_TYPES.map((t) => <option key={t} value={t}>{titleCase(t)}</option>)}
          </select>
        </div>
      </div>
      <ErrorBanner message={error} />
      <div className="row">
        <button className="btn primary" type="submit">Save holiday</button>
        <button className="btn" type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
