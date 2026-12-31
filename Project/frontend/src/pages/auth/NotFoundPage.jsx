import React from 'react';
import { Link } from 'react-router-dom';
import { Compass } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { getDashboardPathForRole } from '../../utils/formatters';

export function NotFoundPage() {
  const { isAuthenticated, role } = useAuth();
  return (
    <div className="auth-page">
      <div className="auth-card" style={{ textAlign: 'center' }}>
        <Compass size={42} style={{ color: 'var(--primary)', marginBottom: 12 }} />
        <h1 style={{ margin: '0 0 8px' }}>Page Not Found</h1>
        <p style={{ color: 'var(--text-muted)', marginBottom: 20 }}>
          The requested route does not exist on this platform.
        </p>
        <Link to={isAuthenticated ? getDashboardPathForRole(role) : '/login'} className="btn btn-primary">
          {isAuthenticated ? 'Go to Dashboard' : 'Go to Sign In'}
        </Link>
      </div>
    </div>
  );
}
