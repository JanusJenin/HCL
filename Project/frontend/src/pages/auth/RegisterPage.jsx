import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { UserPlus } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../../components/common/NotificationContext';
import { ErrorAlert } from '../../components/common/CommonUi';
import { extractApiError } from '../../services/api';
import { getDashboardPathForRole } from '../../utils/formatters';

export function RegisterPage() {
  const { registerStudent } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    rollNumber: '',
    batchCode: '',
    semester: '6'
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const updateField = (key, value) => setForm((prev) => ({ ...prev, [key]: value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.password.length < 8) {
      setError('Password must be at least 8 characters long.');
      return;
    }
    setSubmitting(true);
    try {
      const payload = {
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
        phone: form.phone.trim() || null,
        rollNumber: form.rollNumber.trim(),
        batchCode: form.batchCode.trim(),
        semester: form.semester ? Number(form.semester) : null
      };
      const profile = await registerStudent(payload);
      notify('Student account registered successfully!', 'success');
      navigate(getDashboardPathForRole(profile.role), { replace: true });
    } catch (err) {
      setError(extractApiError(err, 'Registration failed.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card" style={{ maxWidth: 520 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 18 }}>
          <div className="brand-icon">
            <UserPlus size={20} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: '1.35rem' }}>Student Registration</h1>
            <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--text-light)' }}>
              Enter an active Batch Code provided by your institution
            </p>
          </div>
        </div>

        <ErrorAlert message={error} />

        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="reg-name">Full Name</label>
              <input
                id="reg-name"
                className="form-control"
                value={form.fullName}
                onChange={(e) => updateField('fullName', e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-email">Email</label>
              <input
                id="reg-email"
                type="email"
                className="form-control"
                value={form.email}
                onChange={(e) => updateField('email', e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-roll">Roll Number</label>
              <input
                id="reg-roll"
                className="form-control"
                value={form.rollNumber}
                onChange={(e) => updateField('rollNumber', e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-batch">Batch Code</label>
              <input
                id="reg-batch"
                className="form-control"
                value={form.batchCode}
                onChange={(e) => updateField('batchCode', e.target.value)}
                placeholder="e.g. CSE-2026-A"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-semester">Semester (1–12)</label>
              <input
                id="reg-semester"
                type="number"
                min="1"
                max="12"
                className="form-control"
                value={form.semester}
                onChange={(e) => updateField('semester', e.target.value)}
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-phone">Phone (Optional)</label>
              <input
                id="reg-phone"
                className="form-control"
                value={form.phone}
                onChange={(e) => updateField('phone', e.target.value)}
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="reg-password">Password (minimum 8 characters)</label>
            <input
              id="reg-password"
              type="password"
              minLength={8}
              className="form-control"
              value={form.password}
              onChange={(e) => updateField('password', e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? 'Creating account...' : 'Create Student Account'}
          </button>
        </form>

        <p style={{ marginTop: 18, marginBottom: 0, textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
