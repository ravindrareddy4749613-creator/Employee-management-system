import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { monthShort } from '../../utils/format.js';

/** Line chart of monthly performance scores. `data` is a list of { month: "2026-11", value: 87 }. */
export default function PerformanceLineChart({ data, name = 'Score' }) {
  const points = data.map((d) => ({ label: monthShort(d.month), value: d.value }));
  return (
    <ResponsiveContainer width="100%" height={260}>
      <LineChart data={points} margin={{ top: 8, right: 16, left: -12, bottom: 0 }}>
        <CartesianGrid strokeDasharray="3 3" stroke="#d8dfdb" />
        <XAxis dataKey="label" tick={{ fontSize: 12 }} />
        <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} />
        <Tooltip />
        <Line type="monotone" dataKey="value" name={name} stroke="#0f766e" strokeWidth={2.5} dot={{ r: 4 }} />
      </LineChart>
    </ResponsiveContainer>
  );
}
