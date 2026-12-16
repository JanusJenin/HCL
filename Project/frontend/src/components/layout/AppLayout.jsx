import React, { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Award,
  BarChart3,
  BookOpen,
  ClipboardList,
  FileCheck2,
  GraduationCap,
  History,
  Layers,
  LayoutDashboard,
  LogOut,
  Menu,
  User,
  Users,
  X
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../common/NotificationContext';

const NAV_BY_ROLE = {
  ADMIN: [
    { to: '/admin', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/admin/users', label: 'User Management', icon: Users },
    { to: '/admin/batches', label: 'Batch Management', icon: Layers },
    { to: '/faculty/questions', label: 'Question Bank', icon: BookOpen },
    { to: '/faculty/tests', label: 'Examinations', icon: ClipboardList },
    { to: '/faculty/results', label: 'Results & Analytics', icon: BarChart3 }
  ],
  FACULTY: [
    { to: '/faculty', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/faculty/questions', label: 'Question Bank', icon: BookOpen },
    { to: '/faculty/tests', label: 'Examinations', icon: ClipboardList },
    { to: '/faculty/results', label: 'Results & Analytics', icon: BarChart3 }
  ],
  STUDENT: [
    { to: '/student', label: 'My Examinations', icon: GraduationCap, end: true },
    { to: '/student/history', label: 'Attempt History', icon: History },
    { to: '/student/results', label: 'Published Results', icon: Award }
  ]
};

export function AppLayout() {
  const { user, role, logout } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const navItems = NAV_BY_ROLE[role] || [];

  const handleLogout = async () => {
    await logout();
    notify('You have been logged out securely.', 'info');
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${sidebarOpen ? 'open' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />

      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-icon">
            <FileCheck2 size={20} />
          </div>
          <div>
            <div className="brand-title">JFS-03 Exam</div>
            <div className="brand-sub">Assessment Platform</div>
          </div>
        </div>

        <nav className="sidebar-nav" aria-label="Main navigation">
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={Boolean(item.end)}
                onClick={() => setSidebarOpen(false)}
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={18} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
          <NavLink
            to="/profile"
            onClick={() => setSidebarOpen(false)}
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
          >
            <User size={18} />
            <span>Profile & Security</span>
          </NavLink>
        </nav>

        <div className="sidebar-footer">
          <div style={{ fontWeight: 600, fontSize: '0.9rem', marginBottom: 2 }}>{user?.fullName}</div>
          <div style={{ fontSize: '0.78rem', color: 'var(--text-light)', marginBottom: 10 }}>
            {role} • {user?.email}
          </div>
          <button type="button" className="btn btn-secondary btn-sm" style={{ width: '100%' }} onClick={handleLogout}>
            <LogOut size={15} /> Sign Out
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="btn-row">
            <button
              type="button"
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen((v) => !v)}
              aria-label="Toggle navigation menu"
            >
              {sidebarOpen ? <X size={20} /> : <Menu size={20} />}
            </button>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Online Examination & Assessment Portal
            </span>
          </div>
          <span className="badge badge-blue">{role}</span>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
