import { titleCase } from '../utils/format.js';

const TONE = {
  APPROVED: 'ok',
  PAID: 'ok',
  ACTIVE: 'ok',
  PENDING: 'warn',
  REJECTED: 'bad',
  INACTIVE: 'bad',
  CANCELLED: 'mute',
};

export default function StatusPill({ value }) {
  return <span className={`pill ${TONE[value] || 'mute'}`}>{titleCase(value)}</span>;
}
