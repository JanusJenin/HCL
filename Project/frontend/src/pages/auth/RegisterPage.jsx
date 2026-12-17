import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShieldCheck, UserPlus } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../../components/common/NotificationContext';
import { ErrorAlert } from '../../components/common/CommonUi';
import { authService } from '../../services/authService';
import { extractApiError } from '../../services/api';
import { getDashboardPathForRole } from '../../utils/formatters';

export function RegisterPage() {
  const { registerStudent } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [batches, setBatches] = useState([]);
  const [batchesLoading, setBatchesLoading] = useState(true);
  const [batchesError, setBatchesError] = useState('');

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

  useEffect(() => {
    let active = true;
    async function loadActiveBatches() {
      setBatchesLoading(true);
      setBatchesError('');
      try {
        const list = await authService.listActiveBatches();
        if (!active) return;
        setBatches(list);
        if (list.length === 1) {
          setForm((prev) => ({ ...prev, batchCode: prev.batchCode || list[0].code }));
        }
      } catch (err) {
        if (active) {
          setBatchesError(extractApiError(err, 'Unable to load available batches right now.'));
        }
      } finally {
        if (active) setBatchesLoading(false);
      }
    }
    loadActiveBatches();
    return () => { active = false; };
  }, []);

  const selectedBatch = useMemo(
    () => batches.find((b) => b.code === form.batchCode) || null,
    [batches, form.batchCode]
  );

  const updateField = (key, value) => setForm((prev) => ({ ...prev, [key]: value }));

  const registrationUnavailable = !batchesLoading && !batchesError && batches.length === 0;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!selectedBatch) {
      setError('Please select a valid active batch from the dropdown.');
      return;
    }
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
        batchCode: selectedBatch.code,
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
      <div className="auth-card auth-card-wide">
        <div className="auth-header-row">
          <div className="brand-icon">
            <UserPlus size={20} />
          </div>
          <div>
            <h1 className="auth-title">Create Student Account</h1>
            <p className="auth-subtitle">
              Register for online assessments by selecting your active academic cohort
            </p>
          </div>
        </div>

        <ErrorAlert message={error || batchesError} />

        {registrationUnavailable && (
          <div className="alert alert-error" role="status">
            <span>
              Student registration is currently unavailable because no active academic batches are open. Please contact your institution administrator.
            </span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="reg-name">Full Name</label>
              <input
                id="reg-name"
                className="form-control"
                placeholder="Enter your full name"
                value={form.fullName}
                onChange={(e) => updateField('fullName', e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-email">Email Address</label>
              <input
                id="reg-email"
                type="email"
                className="form-control"
                placeholder="you@institution.edu"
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
                placeholder="e.g. 26CSE045"
                value={form.rollNumber}
                onChange={(e) => updateField('rollNumber', e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-batch">Academic Batch</label>
              <select
                id="reg-batch"
                className="form-control"
                value={form.batchCode}
                onChange={(e) => updateField('batchCode', e.target.value)}
                disabled={batchesLoading || batches.length === 0}
                required
              >
                <option value="">
                  {batchesLoading
                    ? 'Loading active batches...'
                    : batches.length === 0
                      ? 'No active batches available'
                      : 'Select an active batch...'}
                </option>
                {batches.map((b) => (
                  <option key={b.id} value={b.code}>
                    {b.name} ({b.code})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="reg-department">Department</label>
              <input
                id="reg-department"
                className="form-control"
                value={selectedBatch ? `${selectedBatch.department} • ${selectedBatch.academicYear}` : 'Selected automatically from batch'}
                readOnly
                disabled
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
                placeholder="Optional contact number"
                value={form.phone}
                onChange={(e) => updateField('phone', e.target.value)}
              />
            </div>

            <div className="form-group">
              <label htmlFor="reg-password">Password (min 8 chars)</label>
              <input
                id="reg-password"
                type="password"
                minLength={8}
                className="form-control"
                placeholder="At least 8 characters"
                value={form.password}
                onChange={(e) => updateField('password', e.target.value)}
                required
              />
            </div>
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%' }}
            disabled={submitting || batchesLoading || batches.length === 0}
          >
            {submitting ? 'Creating account...' : 'Create Student Account'}
          </button>
        </form>

        <div className="auth-trust-note">
          <ShieldCheck size={14} />
          <span>New accounts are assigned the Student role securely by the server.</span>
        </div>

        <p style={{ marginTop: 14, marginBottom: 0, textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
          Already registered? <Link to="/login">Sign in to your account</Link>
        </p>
      </div>
    </div>
  );
}
