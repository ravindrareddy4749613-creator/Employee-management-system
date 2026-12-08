import Modal from './Modal.jsx';

export default function ConfirmDialog({ title, message, confirmLabel = 'Yes, delete', onConfirm, onCancel }) {
  return (
    <Modal title={title} onClose={onCancel}>
      <p className="muted">{message}</p>
      <div className="row">
        <button className="btn danger" onClick={onConfirm}>{confirmLabel}</button>
        <button className="btn" onClick={onCancel}>Keep it</button>
      </div>
    </Modal>
  );
}
