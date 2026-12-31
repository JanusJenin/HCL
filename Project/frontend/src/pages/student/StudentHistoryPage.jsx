import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { RotateCcw } from 'lucide-react';
import {
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  StatusBadge
} from '../../components/common/CommonUi';
import { attemptService } from '../../services/attemptService';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { useNotifications } from '../../components/common/NotificationContext';
import { formatDateTime } from '../../utils/formatters';

export function StudentHistoryPage() {
  const navigate = useNavigate();
  const { notify } = useNotifications();
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const list = await attemptService.getAttemptHistory();
        if (active) setAttempts(list || []);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Failed to load attempt history.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, []);

  const handleCheckResult = async (attemptId) => {
    try {
      const res = await resultService.getMyResultByAttempt(attemptId);
      navigate(`/student/results/${res.resultId}`);
    } catch (err) {
      notify(extractApiError(err, 'Result is not published yet.'), 'info');
    }
  };

  return (
    <div>
      <PageHeader
        title="Attempt History"
        subtitle="Track active, submitted, auto-submitted, and evaluated examinations"
        actions={<Link to="/student" className="btn btn-secondary">Back to Exams</Link>}
      />

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading attempt history..." />
      ) : attempts.length === 0 ? (
        <EmptyState title="No attempts recorded yet" description="Start an assigned exam from your dashboard." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Attempt</th>
                  <th>Examination</th>
                  <th>Started</th>
                  <th>Submitted</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {attempts.map((a) => (
                  <tr key={a.attemptId}>
                    <td>#{a.attemptId}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{a.testTitle}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>{a.subject} • {a.totalMarks} marks</div>
                    </td>
                    <td>{formatDateTime(a.startedAt)}</td>
                    <td>{formatDateTime(a.submittedAt)}</td>
                    <td><StatusBadge status={a.status} /></td>
                    <td>
                      {a.status === 'IN_PROGRESS' ? (
                        <button type="button" className="btn btn-primary btn-sm"
                          onClick={() => navigate(`/student/exam/${a.attemptId}`)}>
                          <RotateCcw size={14} /> Resume
                        </button>
                      ) : a.status === 'EVALUATED' ? (
                        <button type="button" className="btn btn-secondary btn-sm"
                          onClick={() => handleCheckResult(a.attemptId)}>
                          View Result
                        </button>
                      ) : (
                        <span style={{ fontSize: '0.84rem', color: 'var(--text-light)' }}>Awaiting evaluation</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
