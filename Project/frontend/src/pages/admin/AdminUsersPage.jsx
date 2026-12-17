import React, { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CheckCircle2, Edit2, KeyRound, Mail, Plus, Power, Search, UserPlus } from 'lucide-react';
import {
  ConfirmModal,
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { useAuth } from '../../context/AuthContext';
import { userService } from '../../services/userService';
import { extractApiError } from '../../services/api';

const INITIAL_CREATE = {
  accountType: 'STUDENT',
  email: '',
  password: '',
  fullName: '',
  phone: '',
  employeeCode: '',
  department: 'CSE',
  designation: '',
  rollNumber: '',
  batchId: '',
  semester: '6'
};

export function AdminUsersPage() {
  const { user: currentUser } = useAuth();
  const { notify } = useNotifications();
  const [searchParams, setSearchParams] = useSearchParams();

  const [usersPage, setUsersPage] = useState(null);
  const [batches, setBatches] = useState([]);
  const [filters, setFilters] = useState({ role: '', enabled: '', search: '' });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [lastCreatedUser, setLastCreatedUser] = useState(null);

  const [showCreate, setShowCreate] = useState(false);
  const [createForm, setCreateForm] = useState(INITIAL_CREATE);
  const [savingCreate, setSavingCreate] = useState(false);

  const openCreateModal = useCallback((accountType = 'STUDENT') => {
    setCreateForm({ ...INITIAL_CREATE, accountType });
    setShowCreate(true);
  }, []);

  useEffect(() => {
    const requestedRole = searchParams.get('create');
    if (requestedRole === 'FACULTY' || requestedRole === 'ADMIN' || requestedRole === 'STUDENT') {
      openCreateModal(requestedRole);
      const next = new URLSearchParams(searchParams);
      next.delete('create');
      setSearchParams(next, { replace: true });
    }
  }, [openCreateModal, searchParams, setSearchParams]);

  const [editTarget, setEditTarget] = useState(null);
  const [editForm, setEditForm] = useState({});
  const [savingEdit, setSavingEdit] = useState(false);

  const [statusTarget, setStatusTarget] = useState(null);
  const [toggling, setToggling] = useState(false);

  const [resetTarget, setResetTarget] = useState(null);
  const [resetForm, setResetForm] = useState({ newPassword: '', confirmNewPassword: '' });
  const [resettingPwd, setResettingPwd] = useState(false);

  const [verifyingId, setVerifyingId] = useState(null);

  const loadData = useCallback(async (targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const [usersData, batchData] = await Promise.all([
        userService.searchAdminUsers({ ...filters, page: targetPage, size: 15 }),
        userService.listBatches({ activeOnly: true, page: 0, size: 100 })
      ]);
      setUsersPage(usersData);
      setBatches(batchData.items || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load users.'));
    } finally {
      setLoading(false);
    }
  }, [filters, page]);

  useEffect(() => {
    loadData(page);
  }, [loadData, page]);

  const handleCreateSubmit = async (e) => {
    e.preventDefault();
    setSavingCreate(true);
    try {
      if (createForm.accountType === 'ADMIN') {
        await userService.createAdmin({
          email: createForm.email.trim(),
          password: createForm.password,
          fullName: createForm.fullName.trim(),
          phone: createForm.phone.trim() || null
        });
      } else if (createForm.accountType === 'FACULTY') {
        await userService.createFaculty({
          email: createForm.email.trim(),
          password: createForm.password,
          fullName: createForm.fullName.trim(),
          phone: createForm.phone.trim() || null,
          employeeCode: createForm.employeeCode.trim(),
          department: createForm.department.trim(),
          designation: createForm.designation.trim() || null
        });
      } else {
        await userService.createStudent({
          email: createForm.email.trim(),
          password: createForm.password,
          fullName: createForm.fullName.trim(),
          phone: createForm.phone.trim() || null,
          rollNumber: createForm.rollNumber.trim(),
          batchId: Number(createForm.batchId),
          semester: createForm.semester ? Number(createForm.semester) : null
        });
      }
      const createdEmail = createForm.email.trim();
      const createdRole = createForm.accountType;
      notify(`${createdRole} account created for ${createdEmail}.`, 'success');
      setLastCreatedUser({ email: createdEmail, role: createdRole });
      setShowCreate(false);
      setCreateForm(INITIAL_CREATE);
      loadData(0);
    } catch (err) {
      notify(extractApiError(err, 'Failed to create user.'), 'error');
    } finally {
      setSavingCreate(false);
    }
  };

  const openEdit = (u) => {
    setEditTarget(u);
    setEditForm({
      fullName: u.fullName || '',
      phone: u.phone || '',
      batchId: u.studentProfile?.batchId ? String(u.studentProfile.batchId) : '',
      semester: u.studentProfile?.semester ? String(u.studentProfile.semester) : '',
      department: u.facultyProfile?.department || '',
      designation: u.facultyProfile?.designation || ''
    });
  };

  const handleEditSubmit = async (e) => {
    e.preventDefault();
    setSavingEdit(true);
    try {
      await userService.updateUserByAdmin(editTarget.id, {
        fullName: editForm.fullName.trim(),
        phone: editForm.phone.trim() || null,
        batchId: editForm.batchId ? Number(editForm.batchId) : null,
        semester: editForm.semester ? Number(editForm.semester) : null,
        department: editForm.department.trim() || null,
        designation: editForm.designation.trim() || null
      });
      notify('User updated successfully.', 'success');
      setEditTarget(null);
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Failed to update user.'), 'error');
    } finally {
      setSavingEdit(false);
    }
  };

  const handleConfirmStatus = async () => {
    if (!statusTarget) return;
    setToggling(true);
    try {
      const nextStatus = !statusTarget.enabled;
      await userService.updateUserStatus(statusTarget.id, nextStatus);
      notify(`Account ${nextStatus ? 'activated' : 'disabled'}.`, 'success');
      setStatusTarget(null);
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Unable to change account status.'), 'error');
    } finally {
      setToggling(false);
    }
  };

  const openResetPassword = (u) => {
    setResetTarget(u);
    setResetForm({ newPassword: '', confirmNewPassword: '' });
  };

  const handleResetPasswordSubmit = async (e) => {
    e.preventDefault();
    if (!resetTarget) return;
    if (resetForm.newPassword !== resetForm.confirmNewPassword) {
      notify('New password and confirmation do not match.', 'error');
      return;
    }
    setResettingPwd(true);
    try {
      await userService.resetUserPassword(resetTarget.id, {
        newPassword: resetForm.newPassword,
        confirmNewPassword: resetForm.confirmNewPassword
      });
      notify(`Password updated for ${resetTarget.email}. Existing sessions revoked.`, 'success');
      setResetTarget(null);
    } catch (err) {
      notify(extractApiError(err, 'Failed to reset password.'), 'error');
    } finally {
      setResettingPwd(false);
    }
  };

  const handleResendVerification = async (u) => {
    setVerifyingId(u.id);
    try {
      await userService.resendUserVerification(u.id);
      notify(`Verification OTP email sent to ${u.email}.`, 'success');
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Failed to send verification email.'), 'error');
    } finally {
      setVerifyingId(null);
    }
  };

  const handleAdminMarkVerified = async (u) => {
    setVerifyingId(u.id);
    try {
      await userService.updateUserVerificationStatus(u.id, true);
      notify(`${u.email} marked as email verified by Admin.`, 'success');
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Failed to update verification status.'), 'error');
    } finally {
      setVerifyingId(null);
    }
  };

  const items = usersPage?.items || [];

  return (
    <div>
      <PageHeader
        title="User Management"
        subtitle="Create, edit, search, and enable/disable Admin, Faculty, and Student accounts"
        actions={(
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
            <button type="button" className="btn btn-primary" onClick={() => openCreateModal('FACULTY')}>
              <UserPlus size={16} /> Create Teacher
            </button>
            <button type="button" className="btn btn-secondary" onClick={() => openCreateModal('STUDENT')}>
              <Plus size={16} /> Create User
            </button>
          </div>
        )}
      />

      {lastCreatedUser && (
        <div
          className="alert alert-success"
          style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}
        >
          <span>
            <strong>{lastCreatedUser.role}</strong> account created successfully for{' '}
            <strong>{lastCreatedUser.email}</strong>.
            {lastCreatedUser.role === 'FACULTY'
              ? ' A 6-digit verification OTP email has been sent; email verification is required on /verify-email before first login.'
              : ' They can now sign in through their dedicated portal.'}
          </span>
          <button
            type="button"
            className="btn btn-sm btn-secondary"
            onClick={() => setLastCreatedUser(null)}
          >
            Dismiss
          </button>
        </div>
      )}

      <div className="card" style={{ marginBottom: 16 }}>
        <div className="form-grid">
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label htmlFor="u-search">Search Name or Email</label>
            <input
              id="u-search"
              className="form-control"
              value={filters.search}
              onChange={(e) => {
                setPage(0);
                setFilters((f) => ({ ...f, search: e.target.value }));
              }}
              placeholder="Search users..."
            />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label htmlFor="u-role">Role</label>
            <select
              id="u-role"
              className="form-control"
              value={filters.role}
              onChange={(e) => {
                setPage(0);
                setFilters((f) => ({ ...f, role: e.target.value }));
              }}
            >
              <option value="">All Roles</option>
              <option value="ADMIN">ADMIN</option>
              <option value="FACULTY">FACULTY</option>
              <option value="STUDENT">STUDENT</option>
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label htmlFor="u-enabled">Account Status</label>
            <select
              id="u-enabled"
              className="form-control"
              value={filters.enabled}
              onChange={(e) => {
                setPage(0);
                setFilters((f) => ({ ...f, enabled: e.target.value }));
              }}
            >
              <option value="">All</option>
              <option value="true">Active Only</option>
              <option value="false">Disabled Only</option>
            </select>
          </div>
        </div>
      </div>

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading user directory..." />
      ) : items.length === 0 ? (
        <EmptyState title="No users matched" description="Try clearing search filters or create a new user." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name & Email</th>
                  <th>Role</th>
                  <th>Profile Info</th>
                  <th>Verification</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((u) => (
                  <tr key={u.id}>
                    <td>#{u.id}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{u.fullName}</div>
                      <div style={{ fontSize: '0.82rem', color: 'var(--text-light)' }}>{u.email}</div>
                    </td>
                    <td><StatusBadge status={u.role} /></td>
                    <td style={{ fontSize: '0.84rem' }}>
                      {u.studentProfile && `${u.studentProfile.rollNumber} • ${u.studentProfile.batchCode}`}
                      {u.facultyProfile && `${u.facultyProfile.employeeCode} • ${u.facultyProfile.department}`}
                      {!u.studentProfile && !u.facultyProfile && 'Platform Admin'}
                    </td>
                    <td>
                      <StatusBadge status={u.emailVerified ? 'VERIFIED' : 'PENDING'} />
                    </td>
                    <td><StatusBadge status={u.enabled ? 'ACTIVE' : 'DISABLED'} /></td>
                    <td>
                      <div className="btn-row">
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(u)}>
                          <Edit2 size={14} /> Edit
                        </button>
                        {!u.emailVerified && u.role !== 'ADMIN' && (
                          <>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              disabled={verifyingId === u.id}
                              onClick={() => handleResendVerification(u)}
                              title="Send a 6-digit verification OTP email"
                            >
                              <Mail size={14} /> {verifyingId === u.id ? 'Sending...' : 'Resend OTP'}
                            </button>
                            <button
                              type="button"
                              className="btn btn-success btn-sm"
                              disabled={verifyingId === u.id}
                              onClick={() => handleAdminMarkVerified(u)}
                              title="Verify institutional account under Admin control"
                            >
                              <CheckCircle2 size={14} /> Verify
                            </button>
                          </>
                        )}
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openResetPassword(u)}>
                          <KeyRound size={14} /> Reset Password
                        </button>
                        <button
                          type="button"
                          className={`btn btn-sm ${u.enabled ? 'btn-danger' : 'btn-success'}`}
                          disabled={u.id === currentUser?.id}
                          onClick={() => setStatusTarget(u)}
                        >
                          <Power size={14} /> {u.enabled ? 'Disable' : 'Enable'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <PaginationBar
            page={usersPage.page}
            totalPages={usersPage.totalPages}
            totalElements={usersPage.totalElements}
            onPageChange={setPage}
          />
        </div>
      )}

      {showCreate && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 14px' }}>Create User Account</h2>
            <form onSubmit={handleCreateSubmit}>
              <div className="form-group">
                <label htmlFor="c-type">Role</label>
                <select
                  id="c-type"
                  className="form-control"
                  value={createForm.accountType}
                  onChange={(e) => setCreateForm((p) => ({ ...p, accountType: e.target.value }))}
                >
                  <option value="STUDENT">STUDENT</option>
                  <option value="FACULTY">FACULTY</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Full Name</label>
                  <input className="form-control" required value={createForm.fullName}
                    onChange={(e) => setCreateForm((p) => ({ ...p, fullName: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Email Address</label>
                  <input type="email" className="form-control" required value={createForm.email}
                    onChange={(e) => setCreateForm((p) => ({ ...p, email: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Password (min 8 chars)</label>
                  <input type="password" minLength={8} className="form-control" required value={createForm.password}
                    onChange={(e) => setCreateForm((p) => ({ ...p, password: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Phone</label>
                  <input className="form-control" value={createForm.phone}
                    onChange={(e) => setCreateForm((p) => ({ ...p, phone: e.target.value }))} />
                </div>

                {createForm.accountType === 'FACULTY' && (
                  <>
                    <div className="form-group">
                      <label>Employee Code</label>
                      <input className="form-control" required value={createForm.employeeCode}
                        onChange={(e) => setCreateForm((p) => ({ ...p, employeeCode: e.target.value }))} />
                    </div>
                    <div className="form-group">
                      <label>Department</label>
                      <input className="form-control" required value={createForm.department}
                        onChange={(e) => setCreateForm((p) => ({ ...p, department: e.target.value }))} />
                    </div>
                    <div className="form-group">
                      <label>Designation (optional)</label>
                      <input className="form-control" value={createForm.designation}
                        onChange={(e) => setCreateForm((p) => ({ ...p, designation: e.target.value }))} />
                    </div>
                  </>
                )}

                {createForm.accountType === 'STUDENT' && (
                  <>
                    <div className="form-group">
                      <label>Roll Number</label>
                      <input className="form-control" required value={createForm.rollNumber}
                        onChange={(e) => setCreateForm((p) => ({ ...p, rollNumber: e.target.value }))} />
                    </div>
                    <div className="form-group">
                      <label>Batch</label>
                      <select className="form-control" required value={createForm.batchId}
                        onChange={(e) => setCreateForm((p) => ({ ...p, batchId: e.target.value }))}>
                        <option value="">Select active batch</option>
                        {batches.map((b) => (
                          <option key={b.id} value={b.id}>{b.name} ({b.code})</option>
                        ))}
                      </select>
                    </div>
                    <div className="form-group">
                      <label>Semester (1–12)</label>
                      <input type="number" min="1" max="12" className="form-control" value={createForm.semester}
                        onChange={(e) => setCreateForm((p) => ({ ...p, semester: e.target.value }))} />
                    </div>
                  </>
                )}
              </div>

              <div className="btn-row" style={{ justifyContent: 'flex-end', marginTop: 10 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={savingCreate}>
                  {savingCreate ? 'Creating...' : 'Create User'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {editTarget && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h2 style={{ margin: '0 0 14px' }}>Edit {editTarget.fullName}</h2>
            <form onSubmit={handleEditSubmit}>
              <div className="form-group">
                <label>Full Name</label>
                <input className="form-control" required value={editForm.fullName}
                  onChange={(e) => setEditForm((p) => ({ ...p, fullName: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input className="form-control" value={editForm.phone}
                  onChange={(e) => setEditForm((p) => ({ ...p, phone: e.target.value }))} />
              </div>
              {editTarget.role === 'STUDENT' && (
                <>
                  <div className="form-group">
                    <label>Batch</label>
                    <select className="form-control" value={editForm.batchId}
                      onChange={(e) => setEditForm((p) => ({ ...p, batchId: e.target.value }))}>
                      <option value="">Unchanged</option>
                      {batches.map((b) => (
                        <option key={b.id} value={b.id}>{b.name} ({b.code})</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Semester</label>
                    <input type="number" min="1" max="12" className="form-control" value={editForm.semester}
                      onChange={(e) => setEditForm((p) => ({ ...p, semester: e.target.value }))} />
                  </div>
                </>
              )}
              {editTarget.role === 'FACULTY' && (
                <>
                  <div className="form-group">
                    <label>Department</label>
                    <input className="form-control" value={editForm.department}
                      onChange={(e) => setEditForm((p) => ({ ...p, department: e.target.value }))} />
                  </div>
                  <div className="form-group">
                    <label>Designation</label>
                    <input className="form-control" value={editForm.designation}
                      onChange={(e) => setEditForm((p) => ({ ...p, designation: e.target.value }))} />
                  </div>
                </>
              )}
              <div className="btn-row" style={{ justifyContent: 'flex-end', marginTop: 12 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setEditTarget(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={savingEdit}>
                  {savingEdit ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(statusTarget)}
        title={statusTarget?.enabled ? 'Disable User Account?' : 'Enable User Account?'}
        message={`Are you sure you want to ${statusTarget?.enabled ? 'disable' : 'enable'} ${statusTarget?.email}? Disabling an account immediately revokes active JWT sessions.`}
        confirmLabel={statusTarget?.enabled ? 'Disable Account' : 'Enable Account'}
        confirmVariant={statusTarget?.enabled ? 'btn-danger' : 'btn-success'}
        loading={toggling}
        onCancel={() => setStatusTarget(null)}
        onConfirm={handleConfirmStatus}
      />

      {resetTarget && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h2 style={{ margin: '0 0 8px' }}>Reset Password — {resetTarget.fullName}</h2>
            <p style={{ margin: '0 0 14px', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
              Set a new password for {resetTarget.email}. Any previously active JWT tokens for this user will be revoked immediately.
            </p>
            <form onSubmit={handleResetPasswordSubmit}>
              <div className="form-group">
                <label htmlFor="reset-new-pwd">New Password (min 8 chars)</label>
                <input
                  id="reset-new-pwd"
                  type="password"
                  minLength={8}
                  className="form-control"
                  required
                  value={resetForm.newPassword}
                  onChange={(e) => setResetForm((p) => ({ ...p, newPassword: e.target.value }))}
                />
              </div>
              <div className="form-group">
                <label htmlFor="reset-confirm-pwd">Confirm New Password</label>
                <input
                  id="reset-confirm-pwd"
                  type="password"
                  minLength={8}
                  className="form-control"
                  required
                  value={resetForm.confirmNewPassword}
                  onChange={(e) => setResetForm((p) => ({ ...p, confirmNewPassword: e.target.value }))}
                />
              </div>
              <div className="btn-row" style={{ justifyContent: 'flex-end', marginTop: 12 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setResetTarget(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={resettingPwd}>
                  {resettingPwd ? 'Updating...' : 'Set Password'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
