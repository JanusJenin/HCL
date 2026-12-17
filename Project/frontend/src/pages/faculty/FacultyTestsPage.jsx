import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { BarChart3, Lock, Plus, Send, Trash2 } from 'lucide-react';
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
import { testService } from '../../services/testService';
import { extractApiError } from '../../services/api';
import { formatDateTime, localInputToIso, toLocalInputValue } from '../../utils/formatters';

function defaultCreateTestForm() {
  const start = new Date(Date.now() + 5 * 60000);
  const end = new Date(Date.now() + 2 * 3600000);
  return {
    title: '',
    description: '',
    subject: 'Java',
    instructions: 'Read every question carefully before answering.',
    durationMinutes: '30',
    startTime: toLocalInputValue(start.toISOString()),
    endTime: toLocalInputValue(end.toISOString()),
    totalMarks: '10.00',
    passingMarks: '4.00',
    negativeMarkingEnabled: false,
    randomizeQuestions: false,
    randomizeOptions: false
  };
}

export function FacultyTestsPage() {
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [testsPage, setTestsPage] = useState(null);
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({ keyword: '', subject: '', status: '' });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState(defaultCreateTestForm);
  const [saving, setSaving] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadTests = useCallback(async (targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const data = await testService.listTests({ ...filters, page: targetPage, size: 15 });
      setTestsPage(data);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load examinations.'));
    } finally {
      setLoading(false);
    }
  }, [filters, page]);

  useEffect(() => {
    loadTests(page);
  }, [loadTests, page]);

  const handleCreateTest = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const created = await testService.createTest({
        title: form.title.trim(),
        description: form.description.trim() || null,
        subject: form.subject.trim(),
        instructions: form.instructions.trim() || null,
        durationMinutes: Number(form.durationMinutes),
        startTime: localInputToIso(form.startTime),
        endTime: localInputToIso(form.endTime),
        totalMarks: Number(form.totalMarks),
        passingMarks: Number(form.passingMarks),
        negativeMarkingEnabled: Boolean(form.negativeMarkingEnabled),
        randomizeQuestions: Boolean(form.randomizeQuestions),
        randomizeOptions: Boolean(form.randomizeOptions),
        sections: null
      });
      notify('Draft examination created. Now add sections and questions.', 'success');
      setShowCreate(false);
      navigate(`/faculty/tests/${created.id}`);
    } catch (err) {
      notify(extractApiError(err, 'Unable to create test.'), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handlePublish = async (test) => {
    if ((test.questionCount ?? 0) < 10) {
      notify(`Cannot publish yet: at least 10 questions are required (currently ${test.questionCount ?? 0} of 10).`, 'error');
      return;
    }
    try {
      await testService.publishTest(test.id);
      notify('Examination published!', 'success');
      loadTests(page);
    } catch (err) {
      notify(extractApiError(err, 'Cannot publish test.'), 'error');
    }
  };

  const handleClose = async (id) => {
    try {
      await testService.closeTest(id);
      notify('Examination closed.', 'info');
      loadTests(page);
    } catch (err) {
      notify(extractApiError(err, 'Cannot close test.'), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await testService.deleteDraftTest(deleteTarget.id);
      notify('Draft test deleted.', 'success');
      setDeleteTarget(null);
      loadTests(page);
    } catch (err) {
      notify(extractApiError(err, 'Cannot delete test.'), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const items = testsPage?.items || [];

  return (
    <div>
      <PageHeader
        title="Examinations"
        subtitle="Create drafts, schedule windows, configure sections & questions, publish, and assign tests"
        actions={(
          <button type="button" className="btn btn-primary" onClick={() => { setForm(defaultCreateTestForm()); setShowCreate(true); }}>
            <Plus size={16} /> Create Examination
          </button>
        )}
      />

      <div className="card" style={{ marginBottom: 16 }}>
        <div className="form-grid">
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Keyword</label>
            <input className="form-control" placeholder="Search title/subject..."
              value={filters.keyword}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, keyword: e.target.value })); }} />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Subject</label>
            <input className="form-control" placeholder="Filter subject..."
              value={filters.subject}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, subject: e.target.value })); }} />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Status</label>
            <select className="form-control" value={filters.status}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, status: e.target.value })); }}>
              <option value="">All Statuses</option>
              <option value="DRAFT">DRAFT</option>
              <option value="PUBLISHED">PUBLISHED</option>
              <option value="CLOSED">CLOSED</option>
            </select>
          </div>
        </div>
      </div>

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading examinations..." />
      ) : items.length === 0 ? (
        <EmptyState title="No examinations found" description="Create a draft examination to get started." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title & Subject</th>
                  <th>Window & Duration</th>
                  <th>Marks / Qs</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((t) => (
                  <tr key={t.id}>
                    <td>#{t.id}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{t.title}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>{t.subject}</div>
                    </td>
                    <td style={{ fontSize: '0.82rem' }}>
                      <div>{formatDateTime(t.startTime)} — {formatDateTime(t.endTime)}</div>
                      <div style={{ color: 'var(--text-light)' }}>{t.durationMinutes} min</div>
                    </td>
                    <td>
                      <div>{t.totalMarks} pts</div>
                      <div style={{ fontSize: '0.78rem', color: t.questionCount < 10 ? 'var(--warning)' : 'var(--text-light)' }}>
                        {t.questionCount} / 10 min Qs • {t.sectionCount} Sec
                      </div>
                    </td>
                    <td><StatusBadge status={t.status} /></td>
                    <td>
                      <div className="btn-row">
                        <Link to={`/faculty/tests/${t.id}`} className="btn btn-secondary btn-sm">Configure</Link>
                        {t.status === 'DRAFT' && (
                          <>
                            <button type="button" className="btn btn-success btn-sm" onClick={() => handlePublish(t)}>
                              <Send size={14} /> Publish
                            </button>
                            <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleteTarget(t)}>
                              <Trash2 size={14} />
                            </button>
                          </>
                        )}
                        {t.status === 'PUBLISHED' && (
                          <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleClose(t.id)}>
                            <Lock size={14} /> Close
                          </button>
                        )}
                        <Link to={`/faculty/analytics/${t.id}`} className="btn btn-secondary btn-sm">
                          <BarChart3 size={14} />
                        </Link>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <PaginationBar
            page={testsPage.page}
            totalPages={testsPage.totalPages}
            totalElements={testsPage.totalElements}
            onPageChange={setPage}
          />
        </div>
      )}

      {showCreate && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 14px' }}>Create Draft Examination</h2>
            <form onSubmit={handleCreateTest}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Title</label>
                  <input className="form-control" required value={form.title}
                    onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Subject</label>
                  <input className="form-control" required value={form.subject}
                    onChange={(e) => setForm((p) => ({ ...p, subject: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Duration (minutes)</label>
                  <input type="number" min="1" className="form-control" required value={form.durationMinutes}
                    onChange={(e) => setForm((p) => ({ ...p, durationMinutes: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Total Marks</label>
                  <input type="number" step="0.01" min="0.01" className="form-control" required value={form.totalMarks}
                    onChange={(e) => setForm((p) => ({ ...p, totalMarks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Passing Marks</label>
                  <input type="number" step="0.01" min="0" className="form-control" required value={form.passingMarks}
                    onChange={(e) => setForm((p) => ({ ...p, passingMarks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Start Time</label>
                  <input type="datetime-local" className="form-control" required value={form.startTime}
                    onChange={(e) => setForm((p) => ({ ...p, startTime: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>End Time</label>
                  <input type="datetime-local" className="form-control" required value={form.endTime}
                    onChange={(e) => setForm((p) => ({ ...p, endTime: e.target.value }))} />
                </div>
              </div>

              <div className="form-group">
                <label>Description</label>
                <textarea className="form-control" value={form.description}
                  onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
              </div>

              <div className="form-group">
                <label>Candidate Instructions</label>
                <textarea className="form-control" value={form.instructions}
                  onChange={(e) => setForm((p) => ({ ...p, instructions: e.target.value }))} />
              </div>

              <div className="btn-row" style={{ marginBottom: 16 }}>
                <label className="checkbox-row">
                  <input type="checkbox" checked={form.negativeMarkingEnabled}
                    onChange={(e) => setForm((p) => ({ ...p, negativeMarkingEnabled: e.target.checked }))} />
                  Enable Negative Marking
                </label>
                <label className="checkbox-row">
                  <input type="checkbox" checked={form.randomizeQuestions}
                    onChange={(e) => setForm((p) => ({ ...p, randomizeQuestions: e.target.checked }))} />
                  Randomize Questions
                </label>
                <label className="checkbox-row">
                  <input type="checkbox" checked={form.randomizeOptions}
                    onChange={(e) => setForm((p) => ({ ...p, randomizeOptions: e.target.checked }))} />
                  Randomize Options
                </label>
              </div>

              <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Creating...' : 'Create Draft'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(deleteTarget)}
        title="Delete Draft Examination?"
        message={`Delete "${deleteTarget?.title}" permanently? Only DRAFT tests without attempts can be deleted.`}
        confirmLabel="Delete Draft"
        confirmVariant="btn-danger"
        loading={deleting}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
      />
    </div>
  );
}
