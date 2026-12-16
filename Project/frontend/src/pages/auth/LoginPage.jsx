import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FileCheck2, LogIn } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../../components/common/NotificationContext';
import { ErrorAlert } from '../../components/common/CommonUi';
import { extractApiError } from '../../services/api';
import { getDashboardPathForRole } from '../../utils/formatters';

export function LoginPage() {
  const { login } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!email.trim() || !password) {
      setError('Email and password are required.');
      return;
    }
    setSubmitting(true);
    try {
      const profile = await login({ email: email.trim(), password });
      notify(`Welcome back, ${profile.fullName}!`, 'success');
      navigate(getDashboardPathForRole(profile.role), { replace: true });
    } catch (err) {
      setError(extractApiError(err, 'Invalid email or password.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 18 }}>
          <div className="brand-icon">
            <FileCheck2 size={20} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: '1.35rem' }}>Sign In</h1>
            <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--text-light)' }}>
              JFS-03 Online Examination Platform
            </p>
          </div>
        </div>

        <ErrorAlert message={error} />

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="login-email">Email Address</label>
            <input
              id="login-email"
              type="email"
              className="form-control"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@institution.edu"
              autoComplete="email"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="login-password">Password</label>
            <input
              id="login-password"
              type="password"
              className="form-control"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              autoComplete="current-password"
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            <LogIn size={16} />
            {submitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <p style={{ marginTop: 18, marginBottom: 0, textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
          New student? <Link to="/register">Register your student account</Link>
        </p>
      </div>
    </div>
  );
}
