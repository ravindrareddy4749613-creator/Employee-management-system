import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts';

const COLORS = ['#0f766e', '#d97706', '#4f46e5', '#be185d', '#64748b', '#0891b2', '#65a30d'];

/** Doughnut chart. `data` is an object such as { Engineering: 3, Sales: 1 }. */
export default function DistributionPieChart({ data }) {
  const slices = Object.entries(data)
    .map(([name, value]) => ({ name, value }))
    .filter((s) => s.value > 0);

  if (slices.length === 0) {
    return <p className="muted">No data yet.</p>;
  }

  return (
    <ResponsiveContainer width="100%" height={260}>
      <PieChart>
        <Pie data={slices} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={2}>
          {slices.map((s, i) => (
            <Cell key={s.name} fill={COLORS[i % COLORS.length]} />
          ))}
        </Pie>
        <Tooltip />
        <Legend />
      </PieChart>
    </ResponsiveContainer>
  );
}
