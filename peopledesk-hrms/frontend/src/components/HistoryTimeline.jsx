import { dateText } from '../utils/format.js';

/** Vertical timeline for an employee's history. `items` is a list of { date, description }. */
export default function HistoryTimeline({ items }) {
  if (!items || items.length === 0) {
    return <p className="muted">No history yet.</p>;
  }
  return (
    <ul className="timeline">
      {items.map((h, i) => (
        <li key={i}>
          <div className="muted small-text">{dateText(h.date)}</div>
          {h.description}
        </li>
      ))}
    </ul>
  );
}
