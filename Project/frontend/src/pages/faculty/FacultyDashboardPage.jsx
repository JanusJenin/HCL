import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BarChart3, BookOpen, CheckCircle2, ClipboardList, FileEdit } from 'lucide-react';
import { ErrorAlert, LoadingSpinner, PageHeader, StatCard, StatusBadge } from '../../components/common/CommonUi';
import { testService } from '../../services/testService';
import { questionService } from '../../services/questionService';
import { extractApiError } from '../../services/api';
import { formatDateTime } from '../../utils/formatters';

export function FacultyDashboardPage() {
  const [summary, setSummary] = useState(null);
  const [recentTests, setRecentTests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const [allTests, publishedTests, draftTests, questions] = await Promise.all([
          testService.listTests({ page: 0, size: 6 }),
          testService.listTests({ status: 'PUBLISHED', page: 0, size: 1 }),
          testService.listTests({ status: 'DRAFT', page: 0, size: 1 }),
          questionService.searchQuestions({ page: 0, size: 1 })
        ]);
        if (!active) return;
        setSummary({
          totalTests: allTests.totalElements,
          publishedTests: publishedTests.totalElements,
          draftTests: draftTests.totalElements,
          questions: questions.totalElements
        });
        setRecentTests(allTests.items || []);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Failed to load faculty dashboard.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, []);

  return (
    <div>
      <PageHeader
        title="Faculty Dashboard"
        subtitle="Manage question banks, build scheduled examinations, evaluate attempts, and analyze outcomes"
        actions={(
          <>
            <Link to="/faculty/questions" className="btn btn-secondary">Question Bank</Link>
            <Link to="/faculty/tests" className="btn btn-primary">Manage Examinations</Link>
          </>
        )}
      />

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading faculty workspace..." />
      ) : (
        <>
          <div className="stats-grid">
            <StatCard label="My Examinations" value={summary?.totalTests ?? 0} icon={ClipboardList} />
            <StatCard label="Published Tests" value={summary?.publishedTests ?? 0} icon={CheckCircle2} />
            <StatCard label="Draft Tests" value={summary?.draftTests ?? 0} icon={FileEdit} />
            <StatCard label="Active Bank Questions" value={summary?.questions ?? 0} icon={BookOpen} />
          </div>

          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
              <h2 className="card-title" style={{ margin: 0 }}>Recent Examinations</h2>
              <Link to="/faculty/tests" className="btn btn-secondary btn-sm">View All</Link>
            </div>
            {recentTests.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', margin: 0 }}>
                No examinations created yet. Visit Examinations to create your first test.
              </p>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Subject</th>
                      <th>Schedule Window</th>
                      <th>Marks</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentTests.map((t) => (
                      <tr key={t.id}>
                        <td><strong>{t.title}</strong></td>
                        <td>{t.subject}</td>
                        <td style={{ fontSize: '0.84rem' }}>
                          {formatDateTime(t.startTime)} — {formatDateTime(t.endTime)}
                        </td>
                        <td>{t.totalMarks} ({t.questionCount} Qs)</td>
                        <td><StatusBadge status={t.status} /></td>
                        <td>
                          <div className="btn-row">
                            <Link to={`/faculty/tests/${t.id}`} className="btn btn-secondary btn-sm">Open</Link>
                            <Link to={`/faculty/analytics/${t.id}`} className="btn btn-secondary btn-sm">
                              <BarChart3 size={14} /> Analytics
                            </Link>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
