import React, { useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Award, CheckCircle2, Download, Percent, TrendingUp, Users } from 'lucide-react';
import {
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatCard,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { formatDateTime, formatMarks, triggerBlobDownload } from '../../utils/formatters';

export function FacultyAnalyticsPage() {
  const { testId } = useParams();
  const { notify } = useNotifications();

  const [report, setReport] = useState(null);
  const [sections, setSections] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [toppersPage, setToppersPage] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadAnalytics = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [rep, secList, qDiff, toppers] = await Promise.all([
        resultService.getTestAnalytics(testId),
        resultService.getSectionAnalytics(testId),
        resultService.getQuestionDifficulty(testId),
        resultService.getToppers(testId, { page, size: 10 })
      ]);
      setReport(rep);
      setSections(secList);
      setQuestions(qDiff);
      setToppersPage(toppers);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load test analytics.'));
    } finally {
      setLoading(false);
    }
  }, [testId, page]);

  useEffect(() => {
    loadAnalytics();
  }, [loadAnalytics]);

  const handleExport = async (type) => {
    try {
      const { blob, filename } = await resultService.downloadCsvReport(testId, type);
      triggerBlobDownload(blob, filename);
      notify(`Downloaded ${filename}`, 'success');
    } catch (err) {
      notify(extractApiError(err, `Failed to download ${type} CSV.`), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Computing test analytics..." />;
  if (error) return <ErrorAlert message={error} />;
  if (!report) return null;

  return (
    <div>
      <PageHeader
        title={`Analytics — ${report.testTitle}`}
        subtitle={`${report.subject} • Generated ${formatDateTime(report.generatedAt)}`}
        actions={(
          <>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleExport('results')}>
              <Download size={14} /> Results CSV
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleExport('toppers')}>
              <Download size={14} /> Toppers CSV
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleExport('sections')}>
              <Download size={14} /> Sections CSV
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleExport('questions')}>
              <Download size={14} /> Questions CSV
            </button>
          </>
        )}
      />

      <div className="stats-grid">
        <StatCard label="Evaluated Students" value={report.totalEvaluatedStudents} icon={Users} />
        <StatCard label="Passed / Failed" value={`${report.passedCount} / ${report.failedCount}`} icon={CheckCircle2} />
        <StatCard label="Pass Rate" value={`${formatMarks(report.passPercentage)}%`} icon={Percent} />
        <StatCard label="Average Marks" value={`${formatMarks(report.averageMarks)} / ${formatMarks(report.totalMarks)}`} icon={TrendingUp} />
        <StatCard label="High / Low Marks" value={`${formatMarks(report.highestMarks)} / ${formatMarks(report.lowestMarks)}`} icon={Award} />
      </div>

      <div className="card" style={{ marginBottom: 18 }}>
        <h2 className="card-title">Topper Rankings</h2>
        {!toppersPage?.items?.length ? (
          <p style={{ color: 'var(--text-muted)', margin: 0 }}>No evaluated results recorded yet.</p>
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Rank</th>
                    <th>Student</th>
                    <th>Roll / Batch</th>
                    <th>Marks</th>
                    <th>Percentage</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {toppersPage.items.map((t) => (
                    <tr key={t.attemptId}>
                      <td><strong>#{t.rank}</strong></td>
                      <td>{t.studentName}</td>
                      <td>{t.rollNumber} • {t.batchCode}</td>
                      <td>{formatMarks(t.obtainedMarks)} / {formatMarks(t.totalMarks)}</td>
                      <td>{formatMarks(t.percentage)}%</td>
                      <td><StatusBadge status={t.passed ? 'PASS' : 'FAIL'} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <PaginationBar
              page={toppersPage.page}
              totalPages={toppersPage.totalPages}
              totalElements={toppersPage.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </div>

      <div className="grid-2">
        <div className="card">
          <h2 className="card-title">Section-Wise Performance</h2>
          {sections.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', margin: 0 }}>No section analytics available.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Section</th>
                    <th>Avg Marks</th>
                    <th>High / Low</th>
                    <th>Performance</th>
                  </tr>
                </thead>
                <tbody>
                  {sections.map((s) => {
                    const pct = Math.max(0, Math.min(100, Number(s.performancePercentage) || 0));
                    return (
                      <tr key={s.sectionId}>
                        <td><strong>{s.sectionTitle}</strong> ({s.questionCount} Qs)</td>
                        <td>{formatMarks(s.averageObtainedMarks)} / {formatMarks(s.maxMarks)}</td>
                        <td>{formatMarks(s.highestObtainedMarks)} / {formatMarks(s.lowestObtainedMarks)}</td>
                        <td style={{ minWidth: 130 }}>
                          <div style={{ fontWeight: 600, marginBottom: 4 }}>{formatMarks(s.performancePercentage)}%</div>
                          <div className="progress-track progress-track-sm">
                            <div
                              className={`progress-fill ${pct >= 60 ? 'progress-green' : pct >= 35 ? 'progress-indigo' : 'progress-amber'}`}
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="card">
          <h2 className="card-title">Question Difficulty Index</h2>
          {questions.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', margin: 0 }}>No question metrics available.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Question</th>
                    <th>Correct / Valid</th>
                    <th>Difficulty Index</th>
                    <th>Label</th>
                  </tr>
                </thead>
                <tbody>
                  {questions.map((q) => {
                    const diffPct = Math.max(0, Math.min(100, Number(q.difficultyIndex) || 0));
                    const barClass = diffPct >= 70 ? 'progress-green' : diffPct >= 40 ? 'progress-amber' : 'progress-red';
                    return (
                      <tr key={q.testQuestionId}>
                        <td>{q.questionTitle}</td>
                        <td>{q.correctCount} / {q.validResponses}</td>
                        <td style={{ minWidth: 130 }}>
                          <div style={{ fontWeight: 600, marginBottom: 4 }}>{formatMarks(q.difficultyIndex)}%</div>
                          <div className="progress-track progress-track-sm">
                            <div className={`progress-fill ${barClass}`} style={{ width: `${diffPct}%` }} />
                          </div>
                        </td>
                        <td><StatusBadge status={q.interpretation} /></td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
