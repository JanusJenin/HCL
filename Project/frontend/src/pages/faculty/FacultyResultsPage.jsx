import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BarChart3, CheckCircle2, Eye, Send } from 'lucide-react';
import {
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { resultService } from '../../services/resultService';
import { testService } from '../../services/testService';
import { userService } from '../../services/userService';
import { extractApiError } from '../../services/api';
import { formatMarks } from '../../utils/formatters';

export function FacultyResultsPage() {
  const { notify } = useNotifications();
  const [resultsPage, setResultsPage] = useState(null);
  const [tests, setTests] = useState([]);
  const [batches, setBatches] = useState([]);
  const [filters, setFilters] = useState({ testId: '', batchId: '', passed: '', published: '' });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [attemptIdToEval, setAttemptIdToEval] = useState('');
  const [detailModal, setDetailModal] = useState(null);

  const loadData = useCallback(async (targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const [resData, testsData, batchesData] = await Promise.all([
        resultService.searchResults({ ...filters, page: targetPage, size: 15 }),
        testService.listTests({ page: 0, size: 100 }),
        userService.listBatches({ page: 0, size: 100 })
      ]);
      setResultsPage(resData);
      setTests(testsData.items || []);
      setBatches(batchesData.items || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load results.'));
    } finally {
      setLoading(false);
    }
  }, [filters, page]);

  useEffect(() => {
    loadData(page);
  }, [loadData, page]);

  const handleEvaluateSingle = async (e) => {
    e.preventDefault();
    if (!attemptIdToEval) return;
    try {
      await resultService.evaluateAttempt(Number(attemptIdToEval));
      notify(`Attempt #${attemptIdToEval} evaluated!`, 'success');
      setAttemptIdToEval('');
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Evaluation failed.'), 'error');
    }
  };

  const handleBulkEvaluate = async () => {
    if (!filters.testId) return;
    try {
      const res = await resultService.bulkEvaluateTest(Number(filters.testId));
      notify(`Bulk evaluation finished: ${res.evaluatedCount} evaluated, ${res.failedCount} failed.`, 'success');
      loadData(0);
    } catch (err) {
      notify(extractApiError(err, 'Bulk evaluation failed.'), 'error');
    }
  };

  const handlePublishTestResults = async () => {
    if (!filters.testId) return;
    try {
      const res = await resultService.publishTestResults(Number(filters.testId));
      notify(`Published ${res.publishedCount} result(s)!`, 'success');
      loadData(page);
    } catch (err) {
      notify(extractApiError(err, 'Cannot publish results.'), 'error');
    }
  };

  const openDetail = async (resultId) => {
    try {
      const detail = await resultService.getResultDetailForStaff(resultId);
      setDetailModal(detail);
    } catch (err) {
      notify(extractApiError(err, 'Cannot load result detail.'), 'error');
    }
  };

  const items = resultsPage?.items || [];

  return (
    <div>
      <PageHeader
        title="Results & Evaluation"
        subtitle="Evaluate submitted attempts, inspect question-wise breakdowns, publish scores, and jump to analytics"
      />

      <div className="card" style={{ marginBottom: 16 }}>
        <div className="form-grid">
          <div className="form-group">
            <label>Filter by Examination</label>
            <select className="form-control" value={filters.testId}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, testId: e.target.value })); }}>
              <option value="">All My Tests</option>
              {tests.map((t) => <option key={t.id} value={t.id}>#{t.id} — {t.title}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label>Filter by Batch</label>
            <select className="form-control" value={filters.batchId}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, batchId: e.target.value })); }}>
              <option value="">All Batches</option>
              {batches.map((b) => <option key={b.id} value={b.id}>{b.code}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label>Pass / Fail</label>
            <select className="form-control" value={filters.passed}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, passed: e.target.value })); }}>
              <option value="">All</option>
              <option value="true">Passed</option>
              <option value="false">Failed</option>
            </select>
          </div>
          <div className="form-group">
            <label>Publication Status</label>
            <select className="form-control" value={filters.published}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, published: e.target.value })); }}>
              <option value="">All</option>
              <option value="true">Published</option>
              <option value="false">Unpublished</option>
            </select>
          </div>
        </div>

        <div className="btn-row" style={{ justifyContent: 'space-between', marginTop: 6 }}>
          <form onSubmit={handleEvaluateSingle} className="btn-row">
            <input type="number" min="1" className="form-control" style={{ width: 200 }}
              placeholder="Evaluate Attempt ID..." value={attemptIdToEval}
              onChange={(e) => setAttemptIdToEval(e.target.value)} />
            <button type="submit" className="btn btn-secondary btn-sm">Evaluate Attempt</button>
          </form>

          {filters.testId && (
            <div className="btn-row">
              <button type="button" className="btn btn-secondary btn-sm" onClick={handleBulkEvaluate}>
                <CheckCircle2 size={14} /> Bulk Evaluate Test
              </button>
              <button type="button" className="btn btn-primary btn-sm" onClick={handlePublishTestResults}>
                <Send size={14} /> Publish Test Results
              </button>
              <Link to={`/faculty/analytics/${filters.testId}`} className="btn btn-secondary btn-sm">
                <BarChart3 size={14} /> Test Analytics
              </Link>
            </div>
          )}
        </div>
      </div>

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading evaluated results..." />
      ) : items.length === 0 ? (
        <EmptyState title="No evaluated results found" description="Evaluate submitted attempts or adjust filters." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Exam</th>
                  <th>Score</th>
                  <th>Outcome</th>
                  <th>Published</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((r) => (
                  <tr key={r.resultId}>
                    <td>
                      <div style={{ fontWeight: 600 }}>{r.studentName}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>{r.studentRollNumber} • {r.batchCode}</div>
                    </td>
                    <td>{r.testTitle}</td>
                    <td>{formatMarks(r.obtainedMarks)} / {formatMarks(r.totalMarks)} ({formatMarks(r.percentage)}%)</td>
                    <td><StatusBadge status={r.passed ? 'PASS' : 'FAIL'} /></td>
                    <td><StatusBadge status={r.published ? 'PUBLISHED' : 'PENDING'} /></td>
                    <td>
                      <div className="btn-row">
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openDetail(r.resultId)}>
                          <Eye size={14} /> Review
                        </button>
                        <Link to={`/faculty/analytics/${r.testId}`} className="btn btn-secondary btn-sm">
                          <BarChart3 size={14} /> Analytics
                        </Link>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <PaginationBar
            page={resultsPage.page}
            totalPages={resultsPage.totalPages}
            totalElements={resultsPage.totalElements}
            onPageChange={setPage}
          />
        </div>
      )}

      {detailModal && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 8px' }}>
              {detailModal.studentName} — {detailModal.testTitle}
            </h2>
            <p style={{ marginTop: 0, color: 'var(--text-muted)' }}>
              Score: <strong>{formatMarks(detailModal.obtainedMarks)} / {formatMarks(detailModal.totalMarks)}</strong> ({formatMarks(detailModal.percentage)}%)
            </p>
            {(detailModal.questionReviews || []).map((q, idx) => (
              <div key={q.testQuestionId} style={{ border: '1px solid var(--border)', borderRadius: 8, padding: 12, marginBottom: 10 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
                  <strong>Q{idx + 1}. {q.title}</strong>
                  <span className="badge">Awarded: {formatMarks(q.marksAwarded)}</span>
                </div>
                <p style={{ margin: '4px 0 8px', fontSize: '0.88rem' }}>{q.description}</p>
                {q.options?.map((o) => (
                  <div key={o.id} style={{ fontSize: '0.86rem', color: o.correct ? 'var(--success)' : o.selected ? 'var(--danger)' : 'inherit' }}>
                    {o.selected ? '[Selected] ' : ''}{o.optionText} {o.correct ? '✓ Correct' : ''}
                  </div>
                ))}
                {q.explanation && (
                  <div style={{ marginTop: 6, fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    <strong>Explanation:</strong> {q.explanation}
                  </div>
                )}
              </div>
            ))}
            <div style={{ textAlign: 'right' }}>
              <button type="button" className="btn btn-primary" onClick={() => setDetailModal(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
