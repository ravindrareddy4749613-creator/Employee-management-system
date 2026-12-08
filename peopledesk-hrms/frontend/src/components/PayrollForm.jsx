import { useState } from 'react';
import { money } from '../utils/format.js';
import { ErrorBanner } from './Feedback.jsx';

export default function PayrollForm({ initial, error, onSubmit, onCancel }) {
  const [form, setForm] = useState({
    basic: initial.basic,
    hra: initial.hra,
    allowance: initial.allowance,
    deductions: initial.deductions,
    status: initial.status,
  });
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });
  const net = Number(form.basic) + Number(form.hra) + Number(form.allowance) - Number(form.deductions);

  const submit = (e) => {
    e.preventDefault();
    onSubmit({
      basic: Number(form.basic),
      hra: Number(form.hra),
      allowance: Number(form.allowance),
      deductions: Number(form.deductions),
      status: form.status,
    });
  };

  return (
    <form onSubmit={submit}>
      <div className="form-grid">
        <div><label htmlFor="basic">Basic</label><input id="basic" type="number" min="0" value={form.basic} onChange={set('basic')} required /></div>
        <div><label htmlFor="hra">HRA</label><input id="hra" type="number" min="0" value={form.hra} onChange={set('hra')} required /></div>
        <div><label htmlFor="allowance">Allowances</label><input id="allowance" type="number" min="0" value={form.allowance} onChange={set('allowance')} required /></div>
        <div><label htmlFor="deductions">Deductions</label><input id="deductions" type="number" min="0" value={form.deductions} onChange={set('deductions')} required /></div>
        <div>
          <label htmlFor="status">Status</label>
          <select id="status" value={form.status} onChange={set('status')}>
            <option value="PENDING">Pending</option>
            <option value="PAID">Paid</option>
          </select>
        </div>
      </div>
      <p className="muted">Net pay = basic + HRA + allowances - deductions = <strong>{money(net)}</strong></p>
      <ErrorBanner message={error} />
      <div className="row">
        <button className="btn primary" type="submit">Save payroll</button>
        <button className="btn" type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
