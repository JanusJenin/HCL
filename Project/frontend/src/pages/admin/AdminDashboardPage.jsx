import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ClipboardList, GraduationCap, Layers, Shield, Users } from 'lucide-react';
import { ErrorAlert, LoadingSpinner, PageHeader, StatCard, StatusBadge } from '../../components/common/CommonUi';
import { userService } from '../../services/userService';
import { testService } from '../../services/testService';
import { extractApiError } from '../../services/api';

export function AdminDashboardPage() {
  const [stats, setStats] = useState(null);
  const [recentUsers, setRecentUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadOverview() {
      setLoading(true);
      setError('');
      try {
        const [allUsers, facultyUsers, studentUsers, adminUsers, batches, tests] = await Promise.all([
          userService.searchAdminUsers({ page: 0, size: 6 }),
          userService.searchAdminUsers({ role: 'FACULTY', page: 0, size: 1 }),
          userService.searchAdminUsers({ role: 'STUDENT', page: 0, size: 1 }),
          userService.searchAdminUsers({ role: 'ADMIN', page: 0, size: 1 }),
          userService.listBatches({ page: 0, size: 1 }),
          testService.listTests({ page: 0, size: 1 })
        ]);
        if (!active) return;
        setStats({
          totalUsers: allUsers.totalElements,
          admins: adminUsers.totalElements,
          faculty: facultyUsers.totalElements,
          students: studentUsers.totalElements,
          batches: batches.totalElements,
          tests: tests.totalElements
        });
        setRecentUsers(allUsers.items || []);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Failed to load dashboard overview.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadOverview();
    return () => { active = false; };
  }, []);

  return (
    <div>
      <PageHeader
        title="Administrator Overview"
        subtitle="Platform user metrics, academic cohorts, and examination oversight"
        actions={(
          <>
            <Link to="/admin/users?create=FACULTY" className="btn btn-primary">Create Teacher</Link>
            <Link to="/admin/users" className="btn btn-secondary">Manage Users</Link>
            <Link to="/admin/batches" className="btn btn-secondary">Manage Batches</Link>
          </>
        )}
      />

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading administrator metrics..." />
      ) : (
        <>
          <div className="stats-grid">
            <StatCard label="Total Users" value={stats?.totalUsers ?? 0} icon={Users} />
            <StatCard label="Faculty Members" value={stats?.faculty ?? 0} icon={Shield} />
            <StatCard label="Students" value={stats?.students ?? 0} icon={GraduationCap} />
            <StatCard label="Academic Batches" value={stats?.batches ?? 0} icon={Layers} />
            <StatCard label="Examinations" value={stats?.tests ?? 0} icon={ClipboardList} />
          </div>

          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
              <h2 className="card-title" style={{ margin: 0 }}>Recent Accounts</h2>
              <Link to="/admin/users" className="btn btn-secondary btn-sm">View All Users</Link>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {recentUsers.map((u) => (
                    <tr key={u.id}>
                      <td>#{u.id}</td>
                      <td>{u.fullName}</td>
                      <td>{u.email}</td>
                      <td><StatusBadge status={u.role} /></td>
                      <td><StatusBadge status={u.enabled ? 'ACTIVE' : 'DISABLED'} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
