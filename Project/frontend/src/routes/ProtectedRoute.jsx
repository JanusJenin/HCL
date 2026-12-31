import React from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LoadingSpinner } from '../components/common/CommonUi';
import { getDashboardPathForRole } from '../utils/formatters';

export function ProtectedRoute({ allowedRoles }) {
  const { isAuthenticated, role, loading } = useAuth();

  if (loading) {
    return (
      <div className="page-content">
        <LoadingSpinner label="Verifying your session..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && allowedRoles.length > 0 && !allowedRoles.includes(role)) {
    return <Navigate to="/unauthorized" replace />;
  }

  return <Outlet />;
}

export function PublicOnlyRoute() {
  const { isAuthenticated, role, loading } = useAuth();
  if (loading) {
    return (
      <div className="auth-page">
        <LoadingSpinner label="Loading application..." />
      </div>
    );
  }
  if (isAuthenticated && role) {
    return <Navigate to={getDashboardPathForRole(role)} replace />;
  }
  return <Outlet />;
}
