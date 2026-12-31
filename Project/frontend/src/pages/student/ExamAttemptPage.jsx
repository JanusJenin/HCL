import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Clock,
  Flag,
  RotateCcw,
  Save,
  Send
} from 'lucide-react';
import { ConfirmModal, ErrorAlert, LoadingSpinner, StatusBadge } from '../../components/common/CommonUi';
import { QuestionPalette } from '../../components/examination/QuestionPalette';
import { useNotifications } from '../../components/common/NotificationContext';
import { attemptService } from '../../services/attemptService';
import { extractApiError } from '../../services/api';
import { formatCountdown, formatDateTime } from '../../utils/formatters';

export function ExamAttemptPage() {
  const { attemptId } = useParams();
  const { notify } = useNotifications();
  const navigate = useNavigate();

  const [attempt, setAttempt] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [currentIndex, setCurrentIndex] = useState(0);
  const [answersMap, setAnswersMap] = useState({});
  const [reviewMap, setReviewMap] = useState({});
  const [remainingSeconds, setRemainingSeconds] = useState(0);

  const [saveState, setSaveState] = useState('idle'); // idle | saving | saved | failed
  const [lastSavedText, setLastSavedText] = useState('');

  const [showSubmitConfirm, setShowSubmitConfirm] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submissionResult, setSubmissionResult] = useState(null);

  const dirtyIdsRef = useRef(new Set());
  const answersMapRef = useRef({});
  const reviewMapRef = useRef({});
  const savingLockRef = useRef(false);

  const hydrateAttempt = useCallback((data) => {
    setAttempt(data);
    setRemainingSeconds(data.remainingSeconds ?? 0);

    const nextAnswers = {};
    const nextReview = {};
    (data.sections || []).forEach((sec) => {
      (sec.questions || []).forEach((q) => {
        nextAnswers[q.testQuestionId] = q.selectedOptionIds || [];
        nextReview[q.testQuestionId] = Boolean(q.markedForReview);
      });
    });
    answersMapRef.current = nextAnswers;
    reviewMapRef.current = nextReview;
    dirtyIdsRef.current.clear();
    setAnswersMap(nextAnswers);
    setReviewMap(nextReview);
    if (data.lastSavedAt) {
      setSaveState('saved');
      setLastSavedText(formatDateTime(data.lastSavedAt));
    }
  }, []);

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const data = await attemptService.resumeAttempt(attemptId);
        if (!active) return;
        hydrateAttempt(data);
      } catch (err) {
        try {
          const overview = await attemptService.getAttempt(attemptId);
          if (active) {
            hydrateAttempt(overview);
          }
        } catch {
          if (active) setError(extractApiError(err, 'Unable to load examination attempt.'));
        }
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, [attemptId, hydrateAttempt]);

  const flatQuestions = useMemo(() => {
    if (!attempt?.sections) return [];
    const list = [];
    attempt.sections.forEach((sec) => {
      (sec.questions || []).forEach((q) => list.push(q));
    });
    return list;
  }, [attempt]);

  const syncTimerFromServer = useCallback(async () => {
    if (!attempt || attempt.status !== 'IN_PROGRESS' || submissionResult) return;
    try {
      const timer = await attemptService.getTimer(attemptId);
      setRemainingSeconds(timer.remainingSeconds ?? 0);
      if (timer.expired || timer.status !== 'IN_PROGRESS') {
        setAttempt((prev) => (prev ? { ...prev, status: timer.status, expired: true } : prev));
        notify('Examination time expired. Your attempt has been auto-submitted by the server.', 'info');
      }
    } catch {
      // Transient poll hiccup should not destroy exam UI state
    }
  }, [attempt, attemptId, notify, submissionResult]);

  // 1-second display countdown driven by server remainingSeconds
  useEffect(() => {
    if (!attempt || attempt.status !== 'IN_PROGRESS' || submissionResult) return undefined;
    const tick = setInterval(() => {
      setRemainingSeconds((prev) => (prev <= 1 ? 0 : prev - 1));
    }, 1000);
    return () => clearInterval(tick);
  }, [attempt, submissionResult]);

  // Verify with server as soon as local display countdown reaches zero
  useEffect(() => {
    if (attempt?.status === 'IN_PROGRESS' && !submissionResult && remainingSeconds === 0) {
      syncTimerFromServer();
    }
  }, [attempt?.status, remainingSeconds, submissionResult, syncTimerFromServer]);

  // Periodic server timer sync every 15s + on tab visibility restore
  useEffect(() => {
    if (!attempt || attempt.status !== 'IN_PROGRESS' || submissionResult) return undefined;
    const poll = setInterval(syncTimerFromServer, 15000);
    const onFocus = () => syncTimerFromServer();
    window.addEventListener('focus', onFocus);
    return () => {
      clearInterval(poll);
      window.removeEventListener('focus', onFocus);
    };
  }, [attempt, submissionResult, syncTimerFromServer]);

  const flushDirtyAnswers = useCallback(async (explicitIds = null) => {
    if (!attempt || attempt.status !== 'IN_PROGRESS' || savingLockRef.current) return true;
    const targetIds = explicitIds ? [...explicitIds] : [...dirtyIdsRef.current];
    if (targetIds.length === 0) return true;

    savingLockRef.current = true;
    setSaveState('saving');
    try {
      const payload = targetIds.map((tqId) => ({
        testQuestionId: tqId,
        selectedOptionIds: answersMapRef.current[tqId] || [],
        markedForReview: Boolean(reviewMapRef.current[tqId])
      }));
      const res = await attemptService.saveAnswers(attemptId, payload);
      targetIds.forEach((id) => dirtyIdsRef.current.delete(id));
      setRemainingSeconds((prev) => res.remainingSeconds ?? prev);
      setSaveState('saved');
      setLastSavedText(formatDateTime(res.lastSavedAt));
      return true;
    } catch (err) {
      setSaveState('failed');
      const msg = extractApiError(err, 'Failed to save answer.');
      notify(msg, 'error');
      await syncTimerFromServer();
      return false;
    } finally {
      savingLockRef.current = false;
    }
  }, [attempt, attemptId, notify, syncTimerFromServer]);

  // Periodic 30-second autosave interval (only sends dirty changes)
  useEffect(() => {
    if (!attempt || attempt.status !== 'IN_PROGRESS' || submissionResult) return undefined;
    const autoInterval = setInterval(() => {
      if (dirtyIdsRef.current.size > 0) {
        flushDirtyAnswers();
      }
    }, 30000);
    return () => clearInterval(autoInterval);
  }, [attempt, flushDirtyAnswers, submissionResult]);

  const currentQuestion = flatQuestions[currentIndex] || null;

  const handleOptionToggle = (optionId) => {
    if (!currentQuestion || attempt?.status !== 'IN_PROGRESS') return;
    const tqId = currentQuestion.testQuestionId;
    const prev = answersMapRef.current[tqId] || [];
    let next;
    if (currentQuestion.questionType === 'MULTI_SELECT') {
      next = prev.includes(optionId) ? prev.filter((id) => id !== optionId) : [...prev, optionId];
    } else {
      next = [optionId];
    }
    answersMapRef.current = { ...answersMapRef.current, [tqId]: next };
    dirtyIdsRef.current.add(tqId);
    setAnswersMap(answersMapRef.current);
  };

  const handleClearSelection = async () => {
    if (!currentQuestion || attempt?.status !== 'IN_PROGRESS') return;
    const tqId = currentQuestion.testQuestionId;
    answersMapRef.current = { ...answersMapRef.current, [tqId]: [] };
    dirtyIdsRef.current.add(tqId);
    setAnswersMap(answersMapRef.current);
    await flushDirtyAnswers([tqId]);
  };

  const handleToggleReview = async () => {
    if (!currentQuestion || attempt?.status !== 'IN_PROGRESS') return;
    const tqId = currentQuestion.testQuestionId;
    const nextFlag = !reviewMapRef.current[tqId];
    reviewMapRef.current = { ...reviewMapRef.current, [tqId]: nextFlag };
    setReviewMap(reviewMapRef.current);
    try {
      if (nextFlag) {
        await attemptService.markForReview(attemptId, tqId);
      } else {
        await attemptService.unmarkForReview(attemptId, tqId);
      }
      notify(nextFlag ? 'Marked for review.' : 'Removed review mark.', 'info');
    } catch (err) {
      notify(extractApiError(err, 'Unable to update review state.'), 'error');
    }
  };

  const goToQuestion = async (nextIdx) => {
    if (nextIdx < 0 || nextIdx >= flatQuestions.length) return;
    if (currentQuestion && dirtyIdsRef.current.has(currentQuestion.testQuestionId)) {
      await flushDirtyAnswers([currentQuestion.testQuestionId]);
    }
    setCurrentIndex(nextIdx);
  };

  const handleConfirmSubmit = async () => {
    if (submitting) return;
    setSubmitting(true);
    try {
      await flushDirtyAnswers();
      const submitted = await attemptService.submitAttempt(attemptId);
      setSubmissionResult(submitted);
      setShowSubmitConfirm(false);
      setAttempt((prev) => (prev ? { ...prev, status: submitted.status } : prev));
      notify('Examination submitted successfully!', 'success');
    } catch (err) {
      notify(extractApiError(err, 'Unable to submit attempt.'), 'error');
      await syncTimerFromServer();
    } finally {
      setSubmitting(false);
    }
  };

  const summaryCounts = useMemo(() => {
    const total = flatQuestions.length;
    let answered = 0;
    let review = 0;
    flatQuestions.forEach((q) => {
      if ((answersMap[q.testQuestionId] || []).length > 0) answered++;
      if (reviewMap[q.testQuestionId]) review++;
    });
    return { total, answered, unanswered: Math.max(0, total - answered), review };
  }, [answersMap, flatQuestions, reviewMap]);

  if (loading) {
    return (
      <div className="page-content">
        <LoadingSpinner label="Preparing examination environment..." />
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-content">
        <ErrorAlert message={error} />
        <Link to="/student" className="btn btn-primary">Back to Dashboard</Link>
      </div>
    );
  }

  if (!attempt) return null;

  if (submissionResult || attempt.status !== 'IN_PROGRESS') {
    const statusToShow = submissionResult?.status || attempt.status;
    return (
      <div className="auth-page">
        <div className="auth-card" style={{ maxWidth: 520, textAlign: 'center' }}>
          <CheckCircle2 size={46} style={{ color: 'var(--success)', marginBottom: 10 }} />
          <h1 style={{ margin: '0 0 8px' }}>
            {statusToShow === 'AUTO_SUBMITTED' ? 'Time Expired — Attempt Auto-Submitted' : 'Examination Submitted'}
          </h1>
          <p style={{ color: 'var(--text-muted)', marginBottom: 16 }}>
            <strong>{submissionResult?.testTitle || attempt.testTitle}</strong>
          </p>
          <div style={{ marginBottom: 16 }}>
            <StatusBadge status={statusToShow} />
          </div>
          {submissionResult && (
            <div className="alert alert-info" style={{ flexDirection: 'column', textAlign: 'left', gap: 4 }}>
              <div><strong>Submitted At:</strong> {formatDateTime(submissionResult.submittedAt)}</div>
              <div><strong>Answered:</strong> {submissionResult.answeredCount} / {submissionResult.totalQuestions}</div>
              <div><strong>Unanswered:</strong> {submissionResult.unansweredCount}</div>
            </div>
          )}
          <p style={{ fontSize: '0.88rem', color: 'var(--text-light)' }}>
            Results and answer reviews become available once your faculty evaluates and publishes this examination.
          </p>
          <div className="btn-row" style={{ justifyContent: 'center' }}>
            <button type="button" className="btn btn-secondary" onClick={() => navigate('/student/history')}>
              Attempt History
            </button>
            <button type="button" className="btn btn-primary" onClick={() => navigate('/student')}>
              Back to Dashboard
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="exam-shell">
      <header className="exam-header">
        <div>
          <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>{attempt.testTitle}</div>
          <div style={{ fontSize: '0.82rem', color: 'var(--text-light)' }}>
            {currentQuestion?.sectionTitle || attempt.subject} • Attempt #{attempt.attemptId}
          </div>
        </div>

        <div className="btn-row">
          <span className={`badge ${saveState === 'failed' ? 'badge-red' : saveState === 'saving' ? 'badge-amber' : 'badge-green'}`}>
            {saveState === 'saving' && 'Saving...'}
            {saveState === 'saved' && `Saved ${lastSavedText ? `(${lastSavedText})` : ''}`}
            {saveState === 'failed' && 'Save Failed — Retry'}
            {saveState === 'idle' && 'Autosave Ready (30s)'}
          </span>

          <div className={`exam-timer ${remainingSeconds <= 120 ? 'exam-timer-urgent' : ''}`} role="timer" aria-live="off">
            <Clock size={18} />
            <span>{formatCountdown(remainingSeconds)}</span>
          </div>

          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setShowSubmitConfirm(true)}
            disabled={submitting}
          >
            <Send size={16} /> Submit Exam
          </button>
        </div>
      </header>

      <div className="exam-body">
        <main className="card">
          {currentQuestion ? (
            <>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8, marginBottom: 14 }}>
                <div className="btn-row">
                  <span className="badge badge-blue">
                    Question {currentQuestion.questionNumber} of {currentQuestion.totalQuestions}
                  </span>
                  <StatusBadge status={currentQuestion.questionType} />
                  <span className="badge">+{currentQuestion.marks} marks</span>
                  {attempt.negativeMarkingEnabled && Number(currentQuestion.negativeMarks) > 0 && (
                    <span className="badge badge-red">-{currentQuestion.negativeMarks} penalty</span>
                  )}
                </div>

                <button
                  type="button"
                  className={`btn btn-sm ${reviewMap[currentQuestion.testQuestionId] ? 'btn-primary' : 'btn-secondary'}`}
                  onClick={handleToggleReview}
                >
                  <Flag size={14} />
                  {reviewMap[currentQuestion.testQuestionId] ? 'Marked for Review' : 'Mark for Review'}
                </button>
              </div>

              <h2 style={{ margin: '0 0 8px', fontSize: '1.15rem' }}>{currentQuestion.title}</h2>
              <p style={{ margin: '0 0 18px', fontSize: '0.98rem', whiteSpace: 'pre-wrap' }}>
                {currentQuestion.description}
              </p>

              <div role="group" aria-label="Answer options">
                {(currentQuestion.options || []).map((opt) => {
                  const selectedList = answersMap[currentQuestion.testQuestionId] || [];
                  const checked = selectedList.includes(opt.id);
                  const inputType = currentQuestion.questionType === 'MULTI_SELECT' ? 'checkbox' : 'radio';

                  return (
                    <label key={opt.id} className={`option-item ${checked ? 'selected' : ''}`}>
                      <input
                        type={inputType}
                        name={`q-${currentQuestion.testQuestionId}`}
                        checked={checked}
                        onChange={() => handleOptionToggle(opt.id)}
                        style={{ marginTop: 4 }}
                      />
                      <span>{opt.optionText}</span>
                    </label>
                  );
                })}
              </div>

              <div className="btn-row" style={{ justifyContent: 'space-between', marginTop: 22, paddingTop: 14, borderTop: '1px solid var(--border)' }}>
                <div className="btn-row">
                  <button
                    type="button"
                    className="btn btn-secondary"
                    disabled={currentIndex === 0}
                    onClick={() => goToQuestion(currentIndex - 1)}
                  >
                    <ChevronLeft size={16} /> Previous
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={handleClearSelection}
                  >
                    <RotateCcw size={15} /> Clear Answer
                  </button>
                </div>

                <div className="btn-row">
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => flushDirtyAnswers([currentQuestion.testQuestionId])}
                    disabled={saveState === 'saving'}
                  >
                    <Save size={15} /> Save Answer
                  </button>
                  <button
                    type="button"
                    className="btn btn-primary"
                    disabled={currentIndex + 1 >= flatQuestions.length}
                    onClick={() => goToQuestion(currentIndex + 1)}
                  >
                    Next <ChevronRight size={16} />
                  </button>
                </div>
              </div>
            </>
          ) : (
            <p>No questions available in this attempt.</p>
          )}
        </main>

        <QuestionPalette
          sections={attempt.sections || []}
          flatQuestions={flatQuestions}
          currentIndex={currentIndex}
          answersMap={answersMap}
          reviewMap={reviewMap}
          onSelectIndex={goToQuestion}
        />
      </div>

      <ConfirmModal
        open={showSubmitConfirm}
        title="Confirm Final Submission"
        message={(
          <div>
            <p style={{ marginTop: 0 }}>
              Once submitted, you cannot modify your answers. Review your summary before submitting:
            </p>
            <ul style={{ paddingLeft: 18, margin: 0 }}>
              <li>Total Questions: <strong>{summaryCounts.total}</strong></li>
              <li>Answered: <strong>{summaryCounts.answered}</strong></li>
              <li>Unanswered: <strong>{summaryCounts.unanswered}</strong></li>
              <li>Marked for Review: <strong>{summaryCounts.review}</strong></li>
            </ul>
          </div>
        )}
        confirmLabel="Submit Examination"
        confirmVariant="btn-primary"
        loading={submitting}
        onCancel={() => setShowSubmitConfirm(false)}
        onConfirm={handleConfirmSubmit}
      />
    </div>
  );
}
