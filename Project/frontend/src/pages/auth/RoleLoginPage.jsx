import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowLeft,
  BookOpenCheck,
  GraduationCap,
  Lock,
  LogIn,
  ShieldCheck
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { getDashboardPathForRole } from '../../utils/formatters';
import { extractApiError } from '../../services/api';

const PORTAL_META = {
  ADMIN: {
    Icon: ShieldCheck,
    badge: 'Administrator Portal',
    title: 'Admin Sign In',
    subtitle: 'Access platform administration, teacher & user provisioning, and batch configuration.',
    accentClass: 'portal-badge-admin'
  },
  FACULTY: {
    Icon: BookOpenCheck,
    badge: 'Teacher Portal',
    title: 'Teacher / Faculty Sign In',
    subtitle: 'Manage question banks, schedule examinations, review attempts, and publish results.',
    accentClass: 'portal-badge-faculty'
  },
  STUDENT: {
    Icon: GraduationCap,
    badge: 'Student Portal',
    title: 'Student Sign In',
    subtitle: 'Access your assigned examinations, live assessment timer, and published results.',
    accentClass: 'portal-badge-student'
  }
};

export function RoleLoginPage({ portalRole = 'STUDENT' }) {
  const { login, logout } = useAuth();
  const navigate = useNavigate();

  const meta = PORTAL_META[portalRole] || PORTAL_META.STUDENT;
  const Icon = meta.Icon;

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!email.trim() || !password) {
      setError('Please enter both email address and password.');
      return;
    }

    setSubmitting(true);
    try {
      const profile = await login({
        email: email.trim(),
        password,
        expectedRole: portalRole
      });
      if (profile?.role !== portalRole) {
        await logout();
        setError(`Access denied: This login portal is restricted to ${portalRole} accounts.`);
        return;
      }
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
        <div className="portal-top-nav">
          <span className="auth-brand-pill" style={{ marginBottom: 0 }}>
            Online Examination &amp; Assessment Platform
          </span>
          <Link to="/login" className="portal-back-link">
            <ArrowLeft size={14} /> All Portals
          </Link>
        </div>

        <div className="auth-header-row" style={{ marginTop: 18 }}>
          <div className={`portal-icon-box ${meta.accentClass}`}>
            <Icon size={24} />
          </div>
          <div>
            <span className={`portal-role-tag ${meta.accentClass}`}>{meta.badge}</span>
            <h1 className="auth-title">{meta.title}</h1>
            <p className="auth-subtitle">{meta.subtitle}</p>
          </div>
        </div>

        {error && (
          <div className="alert alert-error">
            <div>{error}</div>
            {error.toLowerCase().includes('verification pending') && (
              <div style={{ marginTop: 6 }}>
                <Link to={email.trim() ? `/verify-email?email=${encodeURIComponent(email.trim())}` : '/verify-email'}>
                  Verify your email with OTP →
                </Link>
              </div>
            )}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="portal-login-email">Email Address</label>
            <input
              id="portal-login-email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder={`Enter your ${portalRole.toLowerCase()} email`}
              autoComplete="email"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="portal-login-password">Password</label>
            <input
              id="portal-login-password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
              autoComplete="current-password"
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%' }}
            disabled={submitting}
          >
            <LogIn size={17} />
            {submitting ? 'Signing in...' : `Sign in to ${meta.badge}`}
          </button>
        </form>

        {portalRole === 'STUDENT' && (
          <p className="text-muted text-sm" style={{ marginTop: 16, textAlign: 'center' }}>
            New student? <Link to="/register">Register here</Link>
          </p>
        )}

        <div className="portal-switcher-links">
          {portalRole !== 'ADMIN' && <Link to="/admin/login">Admin Portal</Link>}
          {portalRole !== 'FACULTY' && <Link to="/faculty/login">Teacher Portal</Link>}
          {portalRole !== 'STUDENT' && <Link to="/student/login">Student Portal</Link>}
        </div>

        <div className="auth-trust-note">
          <Lock size={14} /> Role-verified JWT authentication &amp; encrypted sessions
        </div>
      </div>
    </div>
  );
}

export default RoleLoginPage;
