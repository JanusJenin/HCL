import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { NotificationProvider } from './components/common/NotificationContext';
import { AppLayout } from './components/layout/AppLayout';
import { ProtectedRoute, PublicOnlyRoute } from './routes/ProtectedRoute';
import { getDashboardPathForRole } from './utils/formatters';

import { LoginPage } from './pages/auth/LoginPage';
import { RoleLoginPage } from './pages/auth/RoleLoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { VerifyEmailPage } from './pages/auth/VerifyEmailPage';
import { ProfilePage } from './pages/auth/ProfilePage';
import { UnauthorizedPage } from './pages/auth/UnauthorizedPage';
import { NotFoundPage } from './pages/auth/NotFoundPage';

import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminUsersPage } from './pages/admin/AdminUsersPage';
import { AdminBatchesPage } from './pages/admin/AdminBatchesPage';

import { FacultyDashboardPage } from './pages/faculty/FacultyDashboardPage';
import { QuestionBankPage } from './pages/faculty/QuestionBankPage';
import { FacultyTestsPage } from './pages/faculty/FacultyTestsPage';
import { FacultyTestDetailPage } from './pages/faculty/FacultyTestDetailPage';
import { FacultyResultsPage } from './pages/faculty/FacultyResultsPage';
import { FacultyAnalyticsPage } from './pages/faculty/FacultyAnalyticsPage';

import { StudentDashboardPage } from './pages/student/StudentDashboardPage';
import { ExamAttemptPage } from './pages/student/ExamAttemptPage';
import { StudentHistoryPage } from './pages/student/StudentHistoryPage';
import { StudentResultsPage } from './pages/student/StudentResultsPage';
import { StudentResultDetailPage } from './pages/student/StudentResultDetailPage';

function HomeRedirect() {
  const { isAuthenticated, role } = useAuth();
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  return <Navigate to={getDashboardPathForRole(role)} replace />;
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />

      <Route element={<PublicOnlyRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/admin/login" element={<RoleLoginPage portalRole="ADMIN" />} />
        <Route path="/faculty/login" element={<RoleLoginPage portalRole="FACULTY" />} />
        <Route path="/student/login" element={<RoleLoginPage portalRole="STUDENT" />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/verify-email" element={<VerifyEmailPage />} />
      </Route>

      <Route path="/unauthorized" element={<UnauthorizedPage />} />

      {/* Shared authenticated profile route */}
      <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'FACULTY', 'STUDENT']} />}>
        <Route element={<AppLayout />}>
          <Route path="/profile" element={<ProfilePage />} />
        </Route>
      </Route>

      {/* Admin routes */}
      <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
        <Route element={<AppLayout />}>
          <Route path="/admin" element={<AdminDashboardPage />} />
          <Route path="/admin/users" element={<AdminUsersPage />} />
          <Route path="/admin/batches" element={<AdminBatchesPage />} />
        </Route>
      </Route>

      {/* Faculty & Admin academic management routes */}
      <Route element={<ProtectedRoute allowedRoles={['FACULTY', 'ADMIN']} />}>
        <Route element={<AppLayout />}>
          <Route path="/faculty" element={<FacultyDashboardPage />} />
          <Route path="/faculty/questions" element={<QuestionBankPage />} />
          <Route path="/faculty/tests" element={<FacultyTestsPage />} />
          <Route path="/faculty/tests/:testId" element={<FacultyTestDetailPage />} />
          <Route path="/faculty/results" element={<FacultyResultsPage />} />
          <Route path="/faculty/analytics/:testId" element={<FacultyAnalyticsPage />} />
        </Route>
      </Route>

      {/* Student dashboard & results inside sidebar layout */}
      <Route element={<ProtectedRoute allowedRoles={['STUDENT']} />}>
        <Route element={<AppLayout />}>
          <Route path="/student" element={<StudentDashboardPage />} />
          <Route path="/student/history" element={<StudentHistoryPage />} />
          <Route path="/student/results" element={<StudentResultsPage />} />
          <Route path="/student/results/:resultId" element={<StudentResultDetailPage />} />
        </Route>
        {/* Distraction-free exam screen without sidebar */}
        <Route path="/student/exam/:attemptId" element={<ExamAttemptPage />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}

export default function App() {
  return (
    <NotificationProvider>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </NotificationProvider>
  );
}
