import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { money, monthShort } from '../../utils/format.js';

const compact = (v) => (v >= 100000 ? `₹${(v / 100000).toFixed(1)}L` : `₹${Math.round(v / 1000)}k`);

/** Bar chart of rupee amounts per month. `data` is a list of { month: "2026-11", value: 123456 }. */
export default function MoneyBarChart({ data, name = 'Amount' }) {
  const points = data.map((d) => ({ label: monthShort(d.month), value: d.value }));
  return (
    <ResponsiveContainer width="100%" height={260}>
      <BarChart data={points} margin={{ top: 8, right: 16, left: 0, bottom: 0 }}>
        <CartesianGrid strokeDasharray="3 3" stroke="#d8dfdb" vertical={false} />
        <XAxis dataKey="label" tick={{ fontSize: 12 }} />
        <YAxis tickFormatter={compact} tick={{ fontSize: 12 }} />
        <Tooltip formatter={(v) => money(v)} />
        <Bar dataKey="value" name={name} fill="#0f766e" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
}
