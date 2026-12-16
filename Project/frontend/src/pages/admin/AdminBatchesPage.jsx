import React, { useCallback, useEffect, useState } from 'react';
import { Edit2, Plus } from 'lucide-react';
import {
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { userService } from '../../services/userService';
import { extractApiError } from '../../services/api';

const EMPTY_BATCH = { code: '', name: '', department: 'CSE', academicYear: '2025-2026', active: true };

export function AdminBatchesPage() {
  const { notify } = useNotifications();
  const [batchesPage, setBatchesPage] = useState(null);
  const [page, setPage] = useState(0);
  const [activeOnly, setActiveOnly] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [modalBatch, setModalBatch] = useState(null);
  const [form, setForm] = useState(EMPTY_BATCH);
  const [saving, setSaving] = useState(false);

  const loadBatches = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await userService.listBatches({ activeOnly: activeOnly ? true : undefined, page, size: 15 });
      setBatchesPage(data);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load batches.'));
    } finally {
      setLoading(false);
    }
  }, [activeOnly, page]);

  useEffect(() => {
    loadBatches();
  }, [loadBatches]);

  const openCreate = () => {
    setModalBatch('create');
    setForm(EMPTY_BATCH);
  };

  const openEdit = (batch) => {
    setModalBatch(batch);
    setForm({
      code: batch.code,
      name: batch.name,
      department: batch.department,
      academicYear: batch.academicYear,
      active: batch.active
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (modalBatch === 'create') {
        await userService.createBatch(form);
        notify('Batch created successfully.', 'success');
      } else {
        await userService.updateBatch(modalBatch.id, form);
        notify('Batch updated successfully.', 'success');
      }
      setModalBatch(null);
      loadBatches();
    } catch (err) {
      notify(extractApiError(err, 'Failed to save batch.'), 'error');
    } finally {
      setSaving(false);
    }
  };

  const items = batchesPage?.items || [];

  return (
    <div>
      <PageHeader
        title="Batch Management"
        subtitle="Manage student academic cohorts used for registration and test assignment"
        actions={(
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            <Plus size={16} /> Create Batch
          </button>
        )}
      />

      <div className="card" style={{ marginBottom: 16 }}>
        <label className="checkbox-row">
          <input
            type="checkbox"
            checked={activeOnly}
            onChange={(e) => {
              setPage(0);
              setActiveOnly(e.target.checked);
            }}
          />
          Show active batches only
        </label>
      </div>

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading batches..." />
      ) : items.length === 0 ? (
        <EmptyState title="No batches found" description="Create a new student batch to get started." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Code</th>
                  <th>Name</th>
                  <th>Department</th>
                  <th>Academic Year</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map((b) => (
                  <tr key={b.id}>
                    <td>#{b.id}</td>
                    <td><strong>{b.code}</strong></td>
                    <td>{b.name}</td>
                    <td>{b.department}</td>
                    <td>{b.academicYear}</td>
                    <td><StatusBadge status={b.active ? 'ACTIVE' : 'DISABLED'} /></td>
                    <td>
                      <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(b)}>
                        <Edit2 size={14} /> Edit
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <PaginationBar
            page={batchesPage.page}
            totalPages={batchesPage.totalPages}
            totalElements={batchesPage.totalElements}
            onPageChange={setPage}
          />
        </div>
      )}

      {modalBatch && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h2 style={{ margin: '0 0 14px' }}>{modalBatch === 'create' ? 'Create Batch' : 'Edit Batch'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Batch Code</label>
                <input className="form-control" required value={form.code}
                  onChange={(e) => setForm((p) => ({ ...p, code: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Batch Name</label>
                <input className="form-control" required value={form.name}
                  onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Department</label>
                <input className="form-control" required value={form.department}
                  onChange={(e) => setForm((p) => ({ ...p, department: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Academic Year</label>
                <input className="form-control" required value={form.academicYear}
                  onChange={(e) => setForm((p) => ({ ...p, academicYear: e.target.value }))} />
              </div>
              <div className="form-group">
                <label className="checkbox-row">
                  <input type="checkbox" checked={form.active}
                    onChange={(e) => setForm((p) => ({ ...p, active: e.target.checked }))} />
                  Active cohort
                </label>
              </div>
              <div className="btn-row" style={{ justifyContent: 'flex-end', marginTop: 12 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setModalBatch(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Save Batch'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
