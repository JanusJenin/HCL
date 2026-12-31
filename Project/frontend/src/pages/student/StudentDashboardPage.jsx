import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Award, ClipboardCheck, Clock, Play, RotateCcw } from 'lucide-react';
import {
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  StatCard,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { useAuth } from '../../context/AuthContext';
import { testService } from '../../services/testService';
import { attemptService } from '../../services/attemptService';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { formatDateTime } from '../../utils/formatters';

export function StudentDashboardPage() {
  const { user } = useAuth();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [assignedTests, setAssignedTests] = useState([]);
  const [history, setHistory] = useState([]);
  const [publishedCount, setPublishedCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [selectedTest, setSelectedTest] = useState(null);
  const [starting, setStarting] = useState(false);

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const [assigned, attHistory, results] = await Promise.all([
          testService.getMyAssignedTests(),
          attemptService.getAttemptHistory(),
          resultService.getMyPublishedResults({ page: 0, size: 1 })
        ]);
        if (!active) return;
        setAssignedTests(assigned || []);
        setHistory(attHistory || []);
        setPublishedCount(results?.totalElements ?? 0);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Failed to load student dashboard.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, []);

  const inProgressAttemptByTestId = new Map(
    history.filter((a) => a.status === 'IN_PROGRESS').map((a) => [a.testId, a])
  );

  const handleStartExam = async () => {
    if (!selectedTest) return;
    setStarting(true);
    try {
      const attempt = await attemptService.startAttempt(selectedTest.testId);
      notify('Examination started. Good luck!', 'success');
      navigate(`/student/exam/${attempt.attemptId}`);
    } catch (err) {
      notify(extractApiError(err, 'Unable to start examination.'), 'error');
    } finally {
      setStarting(false);
    }
  };

  return (
    <div>
      <PageHeader
        title={`Welcome, ${user?.fullName || 'Student'}`}
        subtitle={user?.studentProfile
          ? `Roll: ${user.studentProfile.rollNumber} • Batch: ${user.studentProfile.batchName} (${user.studentProfile.batchCode})`
          : 'View assigned examinations, resume active attempts, and check published results'}
        actions={(
          <>
            <Link to="/student/history" className="btn btn-secondary">Attempt History</Link>
            <Link to="/student/results" className="btn btn-primary">Published Results</Link>
          </>
        )}
      />

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading your assigned examinations..." />
      ) : (
        <>
          <div className="stats-grid">
            <StatCard label="Active Assigned Exams" value={assignedTests.length} icon={ClipboardCheck} />
            <StatCard label="In-Progress Attempts" value={inProgressAttemptByTestId.size} icon={Clock} />
            <StatCard label="Published Results" value={publishedCount} icon={Award} />
          </div>

          <h2 style={{ fontSize: '1.1rem', marginBottom: 12 }}>Available Examinations</h2>
          {assignedTests.length === 0 ? (
            <EmptyState
              title="No active assigned examinations right now"
              description="Examinations assigned to your batch appear here during their scheduled time window."
            />
          ) : (
            <div className="grid-2">
              {assignedTests.map((exam) => {
                const activeAttempt = inProgressAttemptByTestId.get(exam.testId);
                return (
                  <div key={exam.testId} className="card">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 10 }}>
                      <div>
                        <h3 style={{ margin: '0 0 4px', fontSize: '1.08rem' }}>{exam.title}</h3>
                        <div style={{ fontSize: '0.85rem', color: 'var(--text-light)' }}>{exam.subject}</div>
                      </div>
                      <StatusBadge status={activeAttempt ? 'IN_PROGRESS' : exam.alreadyAttempted ? 'SUBMITTED' : 'ACTIVE'} />
                    </div>

                    {exam.description && (
                      <p style={{ margin: '10px 0', fontSize: '0.9rem', color: 'var(--text-muted)' }}>{exam.description}</p>
                    )}

                    <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: 14 }}>
                      <div><strong>Duration:</strong> {exam.durationMinutes} minutes</div>
                      <div><strong>Marks:</strong> {exam.totalMarks} (Passing: {exam.passingMarks})</div>
                      <div><strong>Negative Marking:</strong> {exam.negativeMarkingEnabled ? 'Enabled' : 'Disabled'}</div>
                      <div><strong>Closes:</strong> {formatDateTime(exam.endTime)}</div>
                    </div>

                    {activeAttempt ? (
                      <button
                        type="button"
                        className="btn btn-primary"
                        onClick={() => navigate(`/student/exam/${activeAttempt.attemptId}`)}
                      >
                        <RotateCcw size={16} /> Resume Examination
                      </button>
                    ) : exam.alreadyAttempted ? (
                      <Link to="/student/history" className="btn btn-secondary">
                        View Attempt History
                      </Link>
                    ) : (
                      <button
                        type="button"
                        className="btn btn-primary"
                        onClick={() => setSelectedTest(exam)}
                      >
                        <Play size={16} /> View Instructions & Start
                      </button>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}

      {selectedTest && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h2 style={{ margin: '0 0 8px' }}>{selectedTest.title}</h2>
            <p style={{ marginTop: 0, color: 'var(--text-light)', fontSize: '0.88rem' }}>
              {selectedTest.subject} • {selectedTest.durationMinutes} minutes • {selectedTest.totalMarks} marks
            </p>
            <div className="alert alert-info" style={{ flexDirection: 'column', gap: 6 }}>
              <strong>Examination Instructions</strong>
              <span>{selectedTest.instructions || 'Answer carefully. Your timer runs on the server and answers autosave every 30 seconds.'}</span>
            </div>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
              Once started, the server timer cannot be paused. Negative marking is{' '}
              <strong>{selectedTest.negativeMarkingEnabled ? 'ENABLED' : 'DISABLED'}</strong>.
            </p>
            <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setSelectedTest(null)} disabled={starting}>
                Cancel
              </button>
              <button type="button" className="btn btn-primary" onClick={handleStartExam} disabled={starting}>
                {starting ? 'Starting...' : 'Begin Examination Now'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
