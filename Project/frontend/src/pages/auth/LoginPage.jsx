import React from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  BookOpenCheck,
  GraduationCap,
  Lock,
  ShieldCheck,
  UserPlus
} from 'lucide-react';

const PORTALS = [
  {
    key: 'ADMIN',
    to: '/admin/login',
    title: 'Admin Portal',
    badge: 'ADMIN',
    accentClass: 'portal-badge-admin',
    Icon: ShieldCheck,
    description: 'Manage users, provision teacher accounts, configure batches, and oversee all tests.',
    cta: 'Open Admin Login'
  },
  {
    key: 'FACULTY',
    to: '/faculty/login',
    title: 'Teacher Portal',
    badge: 'FACULTY',
    accentClass: 'portal-badge-faculty',
    Icon: BookOpenCheck,
    description: 'Build question banks, create scheduled exams, assign batches, and publish results.',
    cta: 'Open Teacher Login'
  },
  {
    key: 'STUDENT',
    to: '/student/login',
    title: 'Student Portal',
    badge: 'STUDENT',
    accentClass: 'portal-badge-student',
    Icon: GraduationCap,
    description: 'Attempt assigned exams with live countdown & autosave, and view published results.',
    cta: 'Open Student Login'
  }
];

export function LoginPage() {
  return (
    <div className="auth-page">
      <div className="auth-card auth-card-portals">
        <div className="portal-selection-header">
          <div className="auth-brand-pill">Online Examination &amp; Assessment Platform</div>
          <h1 className="auth-title">Login Portal Selection</h1>
          <p className="auth-subtitle">
            Choose your designated role portal to sign in securely with role-verified access.
          </p>
        </div>

        <div className="portal-grid">
          {PORTALS.map((portal) => {
            const Icon = portal.Icon;
            return (
              <Link key={portal.key} to={portal.to} className="portal-card">
                <div className="portal-card-top">
                  <div className={`portal-icon-box ${portal.accentClass}`}>
                    <Icon size={24} />
                  </div>
                  <span className={`portal-role-tag ${portal.accentClass}`}>{portal.badge}</span>
                </div>
                <h2 className="portal-card-title">{portal.title}</h2>
                <p className="portal-card-desc">{portal.description}</p>
                <span className="portal-card-cta">
                  {portal.cta} <ArrowRight size={15} />
                </span>
              </Link>
            );
          })}
        </div>

        <div className="portal-register-banner">
          <div>
            <strong>New Student?</strong>
            <span className="text-muted text-sm" style={{ marginLeft: 8 }}>
              Create your public student account using an active academic batch.
            </span>
          </div>
          <Link to="/register" className="btn btn-secondary">
            <UserPlus size={16} /> Student Registration
          </Link>
        </div>

        <div className="auth-trust-note">
          <Lock size={14} /> Dedicated role portals enforced by server-side JWT role verification
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
