import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { KeyRound, Save } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../../components/common/NotificationContext';
import { ErrorAlert, PageHeader, StatusBadge } from '../../components/common/CommonUi';
import { userService } from '../../services/userService';
import { authService } from '../../services/authService';
import { clearStoredToken, extractApiError } from '../../services/api';
import { formatDateTime } from '../../utils/formatters';

export function ProfilePage() {
  const { user, refreshProfile } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState(user?.fullName || '');
  const [phone, setPhone] = useState(user?.phone || '');
  const [profileErr, setProfileErr] = useState('');
  const [savingProfile, setSavingProfile] = useState(false);

  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '', confirmNewPassword: '' });
  const [pwErr, setPwErr] = useState('');
  const [changingPw, setChangingPw] = useState(false);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setProfileErr('');
    setSavingProfile(true);
    try {
      await userService.updateMyProfile({ fullName: fullName.trim(), phone: phone.trim() || null });
      await refreshProfile();
      notify('Profile updated successfully.', 'success');
    } catch (err) {
      setProfileErr(extractApiError(err, 'Failed to update profile.'));
    } finally {
      setSavingProfile(false);
    }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault();
    setPwErr('');
    if (pwForm.newPassword.length < 8) {
      setPwErr('New password must be at least 8 characters long.');
      return;
    }
    if (pwForm.newPassword !== pwForm.confirmNewPassword) {
      setPwErr('New password and confirmation do not match.');
      return;
    }
    setChangingPw(true);
    try {
      await authService.changePassword(pwForm);
      clearStoredToken();
      notify('Password updated. Please sign in with your new password.', 'success');
      window.dispatchEvent(new CustomEvent('auth:unauthorized'));
      navigate('/login', { replace: true });
    } catch (err) {
      setPwErr(extractApiError(err, 'Unable to change password.'));
    } finally {
      setChangingPw(false);
    }
  };

  return (
    <div>
      <PageHeader title="Profile & Security" subtitle="Manage your account details and password" />

      <div className="grid-2">
        <div className="card">
          <h2 className="card-title">Account Information</h2>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginBottom: 14 }}>
            <StatusBadge status={user?.role} />
            <StatusBadge status={user?.enabled ? 'ACTIVE' : 'DISABLED'} />
          </div>

          <p style={{ margin: '0 0 6px', fontSize: '0.9rem' }}>
            <strong>Email:</strong> {user?.email}
          </p>
          <p style={{ margin: '0 0 14px', fontSize: '0.9rem' }}>
            <strong>Joined:</strong> {formatDateTime(user?.createdAt)}
          </p>

          {user?.studentProfile && (
            <div className="alert alert-info" style={{ flexDirection: 'column', gap: 4 }}>
              <div><strong>Roll Number:</strong> {user.studentProfile.rollNumber}</div>
              <div><strong>Batch:</strong> {user.studentProfile.batchName} ({user.studentProfile.batchCode})</div>
              <div><strong>Semester:</strong> {user.studentProfile.semester ?? '—'}</div>
            </div>
          )}

          {user?.facultyProfile && (
            <div className="alert alert-info" style={{ flexDirection: 'column', gap: 4 }}>
              <div><strong>Employee Code:</strong> {user.facultyProfile.employeeCode}</div>
              <div><strong>Department:</strong> {user.facultyProfile.department}</div>
              <div><strong>Designation:</strong> {user.facultyProfile.designation || '—'}</div>
            </div>
          )}

          <ErrorAlert message={profileErr} />

          <form onSubmit={handleSaveProfile}>
            <div className="form-group">
              <label htmlFor="prof-name">Full Name</label>
              <input
                id="prof-name"
                className="form-control"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="prof-phone">Phone</label>
              <input
                id="prof-phone"
                className="form-control"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={savingProfile}>
              <Save size={16} />
              {savingProfile ? 'Saving...' : 'Save Profile'}
            </button>
          </form>
        </div>

        <div className="card">
          <h2 className="card-title">Change Password</h2>
          <p style={{ marginTop: 0, color: 'var(--text-muted)', fontSize: '0.88rem' }}>
            Changing your password invalidates active JWT sessions and signs you out.
          </p>

          <ErrorAlert message={pwErr} />

          <form onSubmit={handleChangePassword}>
            <div className="form-group">
              <label htmlFor="pw-current">Current Password</label>
              <input
                id="pw-current"
                type="password"
                className="form-control"
                value={pwForm.currentPassword}
                onChange={(e) => setPwForm((p) => ({ ...p, currentPassword: e.target.value }))}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="pw-new">New Password (min 8 chars)</label>
              <input
                id="pw-new"
                type="password"
                minLength={8}
                className="form-control"
                value={pwForm.newPassword}
                onChange={(e) => setPwForm((p) => ({ ...p, newPassword: e.target.value }))}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="pw-confirm">Confirm New Password</label>
              <input
                id="pw-confirm"
                type="password"
                minLength={8}
                className="form-control"
                value={pwForm.confirmNewPassword}
                onChange={(e) => setPwForm((p) => ({ ...p, confirmNewPassword: e.target.value }))}
                required
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={changingPw}>
              <KeyRound size={16} />
              {changingPw ? 'Updating...' : 'Update Password'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
