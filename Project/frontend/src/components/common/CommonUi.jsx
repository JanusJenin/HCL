import React from 'react';
import { AlertCircle, ChevronLeft, ChevronRight, Inbox } from 'lucide-react';

export function PageHeader({ title, subtitle, actions }) {
  return (
    <div className="page-header">
      <div>
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      {actions && <div className="btn-row">{actions}</div>}
    </div>
  );
}

export function StatCard({ label, value, icon: Icon }) {
  return (
    <div className="stat-card">
      <div>
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
      </div>
      {Icon && (
        <div className="stat-icon">
          <Icon size={20} />
        </div>
      )}
    </div>
  );
}

export function StatusBadge({ status }) {
  const normalized = String(status || '').toUpperCase();
  let variant = '';
  if (['PUBLISHED', 'COMPLETED', 'EVALUATED', 'ACTIVE', 'VERIFIED', 'PASS', 'PASSED', 'TRUE', 'EASY'].includes(normalized)) {
    variant = 'badge-green';
  } else if (['DRAFT', 'IN_PROGRESS', 'PENDING', 'MEDIUM'].includes(normalized)) {
    variant = 'badge-amber';
  } else if (['CLOSED', 'FAILED', 'FAIL', 'HARD', 'DISABLED', 'FALSE'].includes(normalized)) {
    variant = 'badge-red';
  } else if (['SUBMITTED', 'AUTO_SUBMITTED', 'ADMIN', 'FACULTY', 'STUDENT'].includes(normalized)) {
    variant = 'badge-blue';
  }
  return <span className={`badge ${variant}`}>{status}</span>;
}

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="card" style={{ display: 'flex', alignItems: 'center', gap: 12, padding: 24 }}>
      <div className="spinner" aria-hidden="true" />
      <span style={{ color: 'var(--text-muted)' }}>{label}</span>
    </div>
  );
}

export function EmptyState({ title, description, action }) {
  return (
    <div className="card" style={{ textAlign: 'center', padding: 36 }}>
      <Inbox size={36} style={{ color: 'var(--text-light)', marginBottom: 10 }} />
      <h3 style={{ margin: '0 0 6px' }}>{title}</h3>
      {description && <p style={{ margin: '0 0 16px', color: 'var(--text-muted)' }}>{description}</p>}
      {action}
    </div>
  );
}

export function ErrorAlert({ message }) {
  if (!message) return null;
  return (
    <div className="alert alert-error" role="alert">
      <AlertCircle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
      <span>{message}</span>
    </div>
  );
}

export function PaginationBar({ page, totalPages, totalElements, onPageChange }) {
  if (!totalPages || totalPages <= 1) return null;
  return (
    <div className="pagination">
      <span>
        Page {page + 1} of {totalPages} ({totalElements} total records)
      </span>
      <div className="btn-row">
        <button
          type="button"
          className="btn btn-secondary btn-sm"
          disabled={page <= 0}
          onClick={() => onPageChange(page - 1)}
        >
          <ChevronLeft size={15} /> Previous
        </button>
        <button
          type="button"
          className="btn btn-secondary btn-sm"
          disabled={page + 1 >= totalPages}
          onClick={() => onPageChange(page + 1)}
        >
          Next <ChevronRight size={15} />
        </button>
      </div>
    </div>
  );
}

export function ConfirmModal({ open, title, message, confirmLabel = 'Confirm', confirmVariant = 'btn-primary', onConfirm, onCancel, loading = false }) {
  if (!open) return null;
  return (
    <div className="modal-overlay" role="dialog" aria-modal="true">
      <div className="modal-card">
        <h2 style={{ margin: '0 0 10px', fontSize: '1.15rem' }}>{title}</h2>
        <div style={{ color: 'var(--text-muted)', marginBottom: 20 }}>{message}</div>
        <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
          <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
            Cancel
          </button>
          <button type="button" className={`btn ${confirmVariant}`} onClick={onConfirm} disabled={loading}>
            {loading ? 'Processing...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
