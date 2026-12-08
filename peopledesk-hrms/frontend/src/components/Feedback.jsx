/** Small helpers for loading, error and success messages so every page shows them the same way. */
export function ErrorBanner({ message }) {
  return message ? <div className="banner error" role="alert">{message}</div> : null;
}

export function SuccessBanner({ message }) {
  return message ? <div className="banner success" role="status">{message}</div> : null;
}

export function Loading({ loading }) {
  return loading ? <p className="muted">Loading...</p> : null;
}
