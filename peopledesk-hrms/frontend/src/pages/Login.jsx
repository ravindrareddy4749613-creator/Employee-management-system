import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { errorMessage } from '../services/api.js';
import { ErrorBanner } from '../components/Feedback.jsx';
import { DEMO_ACCOUNTS } from '../utils/constants.js';

export default function Login() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  if (user) {
    return <Navigate to="/" replace />;
  }

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      await login(email, password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-intro">
        <div className="brand"><span className="logo">P</span>PeopleDesk</div>
        <h1>HR management for the whole company</h1>
        <p className="muted">
          Separate dashboards for the Owner, HR and every Employee. Each role sees and changes only what it is allowed to.
        </p>
        <div className="demo-list">
          {DEMO_ACCOUNTS.map((a) => (
            <button key={a.email} type="button" className="btn demo" onClick={() => { setEmail(a.email); setPassword(a.password); }}>
              <strong>{a.label}</strong> {a.name}
              <small>{a.note}</small>
            </button>
          ))}
        </div>
      </div>

      <form className="card login-form" onSubmit={submit}>
        <h2>Sign in</h2>
        <label htmlFor="email">Email</label>
        <input id="email" type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <label htmlFor="password">Password</label>
        <input id="password" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <ErrorBanner message={error} />
        <button className="btn primary" type="submit" disabled={busy}>{busy ? 'Signing in...' : 'Sign in'}</button>
        <p className="muted small-text">Pick a demo account on the left to fill in its email and password.</p>
      </form>
    </div>
  );
}
