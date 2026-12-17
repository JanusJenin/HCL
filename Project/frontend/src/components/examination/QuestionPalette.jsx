import React from 'react';

export function QuestionPalette({
  sections,
  flatQuestions,
  currentIndex,
  answersMap,
  reviewMap,
  onSelectIndex
}) {
  let globalIndex = 0;
  const answeredCount = flatQuestions.filter(
    (q) => (answersMap[q.testQuestionId] || []).length > 0
  ).length;
  const completionPct = flatQuestions.length > 0
    ? Math.round((answeredCount / flatQuestions.length) * 100)
    : 0;

  return (
    <aside className="card" aria-label="Question palette">
      <h2 className="card-title" style={{ marginBottom: 10 }}>Question Palette</h2>
      <div style={{ marginBottom: 12 }}>
        <div className="progress-meta">
          <span>Completion</span>
          <span>{answeredCount} / {flatQuestions.length} ({completionPct}%)</span>
        </div>
        <div className="progress-track progress-track-sm">
          <div
            className="progress-fill progress-green"
            style={{ width: `${completionPct}%` }}
          />
        </div>
      </div>
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6, fontSize: '0.76rem', marginBottom: 12 }}>
        <span className="badge badge-green">Answered</span>
        <span className="badge badge-purple">Review</span>
        <span className="badge">Unanswered</span>
      </div>

      {sections.map((section) => (
        <div key={section.sectionId} style={{ marginBottom: 14 }}>
          <div style={{ fontSize: '0.82rem', fontWeight: 600, color: 'var(--text-muted)', marginBottom: 4 }}>
            {section.sectionTitle}
          </div>
          <div className="palette-grid">
            {(section.questions || []).map((q) => {
              const idx = globalIndex++;
              const selected = answersMap[q.testQuestionId] || [];
              const isAnswered = selected.length > 0;
              const isReview = Boolean(reviewMap[q.testQuestionId]);
              const isCurrent = idx === currentIndex;

              let statusClass = '';
              if (isReview) statusClass = 'review';
              else if (isAnswered) statusClass = 'answered';

              return (
                <button
                  key={q.testQuestionId}
                  type="button"
                  onClick={() => onSelectIndex(idx)}
                  className={`palette-btn ${statusClass} ${isCurrent ? 'current' : ''}`}
                  aria-label={`Question ${q.questionNumber}`}
                >
                  {q.questionNumber}
                </button>
              );
            })}
          </div>
        </div>
      ))}

      <div style={{ fontSize: '0.82rem', color: 'var(--text-light)' }}>
        Total Questions: {flatQuestions.length}
      </div>
    </aside>
  );
}
