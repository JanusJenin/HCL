import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { getDashboardPathForRole } from '../../utils/formatters';

export function UnauthorizedPage() {
  const { role } = useAuth();
  return (
    <div className="auth-page">
      <div className="auth-card" style={{ textAlign: 'center' }}>
        <ShieldAlert size={42} style={{ color: 'var(--danger)', marginBottom: 12 }} />
        <h1 style={{ margin: '0 0 8px' }}>Access Denied (403)</h1>
        <p style={{ color: 'var(--text-muted)', marginBottom: 20 }}>
          You do not have permission to open this page with your current role.
        </p>
        <Link to={role ? getDashboardPathForRole(role) : '/login'} className="btn btn-primary">
          Return to Dashboard
        </Link>
      </div>
    </div>
  );
}
