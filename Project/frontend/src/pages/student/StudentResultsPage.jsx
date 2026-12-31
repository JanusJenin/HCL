import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye } from 'lucide-react';
import {
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatusBadge
} from '../../components/common/CommonUi';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { formatDateTime, formatMarks } from '../../utils/formatters';

export function StudentResultsPage() {
  const [resultsPage, setResultsPage] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const data = await resultService.getMyPublishedResults({ page, size: 15 });
        if (active) setResultsPage(data);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Failed to load published results.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, [page]);

  const items = resultsPage?.items || [];

  return (
    <div>
      <PageHeader
        title="Published Results"
        subtitle="Only results officially published by faculty appear here"
      />

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading your published results..." />
      ) : items.length === 0 ? (
        <EmptyState
          title="No published results yet"
          description="Your scores and answer reviews will appear here once faculty publishes exam results."
        />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Examination</th>
                  <th>Marks</th>
                  <th>Percentage</th>
                  <th>Outcome</th>
                  <th>Published Date</th>
                  <th>Review</th>
                </tr>
              </thead>
              <tbody>
                {items.map((r) => (
                  <tr key={r.resultId}>
                    <td>
                      <div style={{ fontWeight: 600 }}>{r.testTitle}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>{r.subject}</div>
                    </td>
                    <td>{formatMarks(r.obtainedMarks)} / {formatMarks(r.totalMarks)}</td>
                    <td>{formatMarks(r.percentage)}%</td>
                    <td><StatusBadge status={r.passed ? 'PASS' : 'FAIL'} /></td>
                    <td>{formatDateTime(r.publishedAt)}</td>
                    <td>
                      <Link to={`/student/results/${r.resultId}`} className="btn btn-secondary btn-sm">
                        <Eye size={14} /> View Review
                      </Link>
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
    </div>
  );
}
