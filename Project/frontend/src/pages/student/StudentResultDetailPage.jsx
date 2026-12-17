import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Award, CheckCircle2, HelpCircle, Percent } from 'lucide-react';
import { ErrorAlert, LoadingSpinner, PageHeader, StatCard, StatusBadge } from '../../components/common/CommonUi';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { formatDateTime, formatMarks } from '../../utils/formatters';

export function StudentResultDetailPage() {
  const { resultId } = useParams();
  const [detail, setDetail] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const data = await resultService.getMyResultDetail(resultId);
        if (active) setDetail(data);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Unable to load result details.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, [resultId]);

  if (loading) return <LoadingSpinner label="Loading answer review..." />;
  if (error) {
    return (
      <div>
        <ErrorAlert message={error} />
        <Link to="/student/results" className="btn btn-secondary">Back to Published Results</Link>
      </div>
    );
  }
  if (!detail) return null;

  return (
    <div>
      <PageHeader
        title={detail.testTitle}
        subtitle={`${detail.subject} • Published ${formatDateTime(detail.publishedAt)}`}
        actions={<Link to="/student/results" className="btn btn-secondary">Back to Results</Link>}
      />

      <div className="stats-grid">
        <StatCard label="Obtained Marks" value={`${formatMarks(detail.obtainedMarks)} / ${formatMarks(detail.totalMarks)}`} icon={Award} />
        <StatCard label="Percentage" value={`${formatMarks(detail.percentage)}%`} icon={Percent} />
        <StatCard label="Correct Answers" value={`${detail.correctAnswers} / ${detail.totalQuestions}`} icon={CheckCircle2} />
        <StatCard label="Outcome" value={detail.passed ? 'PASSED' : 'FAILED'} icon={HelpCircle} />
      </div>

      <div className="card" style={{ marginBottom: 18 }}>
        <div className="progress-meta">
          <span>Overall Score Performance</span>
          <span>{formatMarks(detail.percentage)}% ({detail.passed ? 'PASSED' : 'FAILED'})</span>
        </div>
        <div className="progress-track">
          <div
            className={`progress-fill ${detail.passed ? 'progress-green' : 'progress-red'}`}
            style={{ width: `${Math.max(0, Math.min(100, Number(detail.percentage) || 0))}%` }}
          />
        </div>
      </div>

      <div className="card">
        <h2 className="card-title">Question-Wise Answer Review</h2>
        {(detail.questionReviews || []).map((q, idx) => (
          <div key={q.testQuestionId} style={{ border: '1px solid var(--border)', borderRadius: 10, padding: 14, marginBottom: 12 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8, marginBottom: 6 }}>
              <div>
                <strong>Q{idx + 1}. {q.title}</strong>{' '}
                <span className="badge">{q.sectionTitle}</span>
              </div>
              <div className="btn-row">
                <StatusBadge status={q.answered ? (q.correct ? 'PASS' : 'FAIL') : 'PENDING'} />
                <span className="badge">Awarded: {formatMarks(q.marksAwarded)} / {formatMarks(q.maxMarks)}</span>
              </div>
            </div>

            <p style={{ margin: '0 0 10px', fontSize: '0.92rem' }}>{q.description}</p>

            {(q.options || []).map((opt) => (
              <div
                key={opt.id}
                style={{
                  padding: '6px 10px',
                  borderRadius: 6,
                  marginBottom: 4,
                  fontSize: '0.88rem',
                  background: opt.correct
                    ? 'var(--success-soft)'
                    : opt.selected
                      ? 'var(--danger-soft)'
                      : 'var(--bg-subtle)'
                }}
              >
                {opt.optionText}{' '}
                {opt.selected && <strong style={{ marginLeft: 6 }}>(Your Choice)</strong>}
                {opt.correct && <strong style={{ marginLeft: 6, color: 'var(--success)' }}>✓ Correct Answer</strong>}
              </div>
            ))}

            {q.explanation && (
              <div className="alert alert-info" style={{ marginTop: 10, marginBottom: 0 }}>
                <span><strong>Explanation:</strong> {q.explanation}</span>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
