import React, { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { BarChart3, CheckCircle2, Edit2, Filter, Plus, Send, Trash2, Users } from 'lucide-react';
import {
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { testService } from '../../services/testService';
import { questionService } from '../../services/questionService';
import { userService } from '../../services/userService';
import { resultService } from '../../services/resultService';
import { extractApiError } from '../../services/api';
import { formatDateTime, localInputToIso, toLocalInputValue } from '../../utils/formatters';

export function FacultyTestDetailPage() {
  const { testId } = useParams();
  const { notify } = useNotifications();

  const [test, setTest] = useState(null);
  const [assignments, setAssignments] = useState([]);
  const [bankQuestions, setBankQuestions] = useState([]);
  const [batches, setBatches] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [secForm, setSecForm] = useState({ title: '', description: '', displayOrder: '1', sectionMarks: '10.00' });
  const [mapForm, setMapForm] = useState({ sectionId: '', questionId: '', marks: '', negativeMarks: '0.00' });
  const [filterForm, setFilterForm] = useState({ sectionId: '', subject: '', difficulty: '', tag: '', limit: '5' });
  const [assignBatches, setAssignBatches] = useState([]);
  const [assignStudents, setAssignStudents] = useState([]);
  const [editDraftOpen, setEditDraftOpen] = useState(false);
  const [editDraftForm, setEditDraftForm] = useState(null);
  const [savingDraft, setSavingDraft] = useState(false);
  const [publishValidationError, setPublishValidationError] = useState('');

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [testDetail, assignList, qPage, batchPage, stuPage] = await Promise.all([
        testService.getTestById(testId),
        testService.getAssignmentsForTest(testId),
        questionService.searchQuestions({ page: 0, size: 100 }),
        userService.listBatches({ activeOnly: true, page: 0, size: 100 }),
        userService.listStudents({ page: 0, size: 100 })
      ]);
      setTest(testDetail);
      setAssignments(assignList);
      setBankQuestions(qPage.items || []);
      setBatches(batchPage.items || []);
      setStudents(stuPage.items || []);
      if (testDetail.sections?.length > 0) {
        const firstSecId = String(testDetail.sections[0].id);
        setMapForm((p) => ({ ...p, sectionId: p.sectionId || firstSecId }));
        setFilterForm((p) => ({ ...p, sectionId: p.sectionId || firstSecId }));
        setSecForm((p) => ({ ...p, displayOrder: String(testDetail.sections.length + 1) }));
      }
    } catch (err) {
      setError(extractApiError(err, 'Failed to load test details.'));
    } finally {
      setLoading(false);
    }
  }, [testId]);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleAddSection = async (e) => {
    e.preventDefault();
    try {
      await testService.addSection(testId, {
        title: secForm.title.trim(),
        description: secForm.description.trim() || null,
        displayOrder: Number(secForm.displayOrder),
        sectionMarks: Number(secForm.sectionMarks),
        questions: null
      });
      notify('Section added.', 'success');
      setSecForm((p) => ({ ...p, title: '', description: '' }));
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Failed to add section.'), 'error');
    }
  };

  const handleMapQuestion = async (e) => {
    e.preventDefault();
    try {
      await testService.addQuestionsToSection(testId, Number(mapForm.sectionId), [{
        questionId: Number(mapForm.questionId),
        marks: mapForm.marks ? Number(mapForm.marks) : null,
        negativeMarks: mapForm.negativeMarks !== '' ? Number(mapForm.negativeMarks) : null,
        displayOrder: null
      }]);
      notify('Question added to section.', 'success');
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Failed to map question.'), 'error');
    }
  };

  const handleAddByFilter = async (e) => {
    e.preventDefault();
    try {
      await testService.addQuestionsByFilter(testId, Number(filterForm.sectionId), {
        subject: filterForm.subject.trim() || null,
        difficulty: filterForm.difficulty || null,
        tag: filterForm.tag.trim() || null,
        limit: Number(filterForm.limit || 5)
      });
      notify('Filtered questions added.', 'success');
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Failed to select questions by filter.'), 'error');
    }
  };

  const handleRemoveQuestion = async (tqId) => {
    try {
      await testService.removeQuestion(testId, tqId);
      notify('Question removed from test.', 'info');
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Unable to remove question.'), 'error');
    }
  };

  const handleRemoveSection = async (sectionId) => {
    try {
      await testService.deleteSection(testId, sectionId);
      notify('Section removed.', 'info');
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Unable to delete section.'), 'error');
    }
  };

  const openEditDraft = () => {
    if (!test) return;
    setEditDraftForm({
      title: test.title || '',
      description: test.description || '',
      subject: test.subject || '',
      instructions: test.instructions || '',
      durationMinutes: String(test.durationMinutes || 30),
      startTime: toLocalInputValue(test.startTime),
      endTime: toLocalInputValue(test.endTime),
      totalMarks: String(test.totalMarks ?? '10.00'),
      passingMarks: String(test.passingMarks ?? '4.00'),
      negativeMarkingEnabled: Boolean(test.negativeMarkingEnabled),
      randomizeQuestions: Boolean(test.randomizeQuestions),
      randomizeOptions: Boolean(test.randomizeOptions)
    });
    setEditDraftOpen(true);
  };

  const handleSaveDraft = async (e) => {
    e.preventDefault();
    if (!editDraftForm) return;
    setSavingDraft(true);
    try {
      await testService.updateTest(testId, {
        title: editDraftForm.title.trim(),
        description: editDraftForm.description.trim() || null,
        subject: editDraftForm.subject.trim(),
        instructions: editDraftForm.instructions.trim() || null,
        durationMinutes: Number(editDraftForm.durationMinutes),
        startTime: localInputToIso(editDraftForm.startTime),
        endTime: localInputToIso(editDraftForm.endTime),
        totalMarks: Number(editDraftForm.totalMarks),
        passingMarks: Number(editDraftForm.passingMarks),
        negativeMarkingEnabled: Boolean(editDraftForm.negativeMarkingEnabled),
        randomizeQuestions: Boolean(editDraftForm.randomizeQuestions),
        randomizeOptions: Boolean(editDraftForm.randomizeOptions)
      });
      notify('Draft examination updated.', 'success');
      setEditDraftOpen(false);
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Failed to update draft examination.'), 'error');
    } finally {
      setSavingDraft(false);
    }
  };

  const handlePublish = async () => {
    setPublishValidationError('');
    if ((test?.totalQuestionCount ?? 0) < 10) {
      const msg = `Cannot publish examination: at least 10 questions are required (currently ${test?.totalQuestionCount ?? 0} of 10).`;
      setPublishValidationError(msg);
      notify(msg, 'error');
      return;
    }
    try {
      await testService.publishTest(testId);
      notify('Examination published!', 'success');
      loadAll();
    } catch (err) {
      const msg = extractApiError(err, 'Unable to publish examination.');
      setPublishValidationError(msg);
      notify(msg, 'error');
    }
  };

  const handleAssign = async (e) => {
    e.preventDefault();
    try {
      await testService.assignTest(testId, {
        batchIds: assignBatches.map(Number),
        studentIds: assignStudents.map(Number)
      });
      notify('Test assigned successfully.', 'success');
      setAssignBatches([]);
      setAssignStudents([]);
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Unable to assign test.'), 'error');
    }
  };

  const handleBulkEvaluate = async () => {
    try {
      const res = await resultService.bulkEvaluateTest(testId);
      notify(`Evaluated ${res.evaluatedCount} attempt(s), ${res.failedCount} failed.`, 'success');
    } catch (err) {
      notify(extractApiError(err, 'Bulk evaluation failed.'), 'error');
    }
  };

  const handlePublishResults = async () => {
    try {
      const res = await resultService.publishTestResults(testId);
      notify(`Published ${res.publishedCount} student result(s)!`, 'success');
      loadAll();
    } catch (err) {
      notify(extractApiError(err, 'Cannot publish results yet.'), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading examination workspace..." />;
  if (error) return <ErrorAlert message={error} />;
  if (!test) return null;

  const isDraft = test.status === 'DRAFT';

  return (
    <div>
      <PageHeader
        title={test.title}
        subtitle={`${test.subject} • ${test.durationMinutes} min • Total ${test.totalMarks} marks (Pass: ${test.passingMarks})`}
        actions={(
          <>
            {isDraft && (
              <>
                <button type="button" className="btn btn-secondary" onClick={openEditDraft}>
                  <Edit2 size={16} /> Edit Draft
                </button>
                <button type="button" className="btn btn-success" onClick={handlePublish}>
                  <Send size={16} /> Publish Test
                </button>
              </>
            )}
            {test.status !== 'DRAFT' && (
              <>
                <button type="button" className="btn btn-secondary" onClick={handleBulkEvaluate}>
                  <CheckCircle2 size={16} /> Bulk Evaluate
                </button>
                {!test.resultsPublished && (
                  <button type="button" className="btn btn-primary" onClick={handlePublishResults}>
                    Publish Results
                  </button>
                )}
              </>
            )}
            <Link to={`/faculty/analytics/${test.id}`} className="btn btn-secondary">
              <BarChart3 size={16} /> Analytics & CSV
            </Link>
          </>
        )}
      />

      <div className="card" style={{ marginBottom: 18 }}>
        <div className="btn-row" style={{ marginBottom: 8 }}>
          <StatusBadge status={test.status} />
          <span className={`badge ${test.totalQuestionCount >= 10 ? 'badge-green' : 'badge-amber'}`}>
            Questions: {test.totalQuestionCount} / 10 min
          </span>
          <span className="badge">Configured: {test.configuredMarks} / {test.totalMarks}</span>
          <span className="badge">Negative Marking: {test.negativeMarkingEnabled ? 'ON' : 'OFF'}</span>
          <span className="badge">Results Published: {test.resultsPublished ? 'YES' : 'NO'}</span>
        </div>
        <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)', marginBottom: 10 }}>
          Window: {formatDateTime(test.startTime)} — {formatDateTime(test.endTime)}
        </div>
        <div style={{ maxWidth: 420 }}>
          <div className="progress-meta">
            <span>Publish Readiness (Minimum 10 Questions)</span>
            <span>{Math.min(test.totalQuestionCount ?? 0, 10)} / 10</span>
          </div>
          <div className="progress-track progress-track-sm">
            <div
              className={`progress-fill ${(test.totalQuestionCount ?? 0) >= 10 ? 'progress-green' : 'progress-amber'}`}
              style={{ width: `${Math.min(100, Math.round(((test.totalQuestionCount ?? 0) / 10) * 100))}%` }}
            />
          </div>
        </div>
        {isDraft && test.totalQuestionCount < 10 && (
          <div className="alert alert-info" style={{ marginTop: 12, marginBottom: 0 }}>
            <span>
              Add at least <strong>{10 - test.totalQuestionCount}</strong> more question(s) to meet the 10-question minimum before publishing ({test.totalQuestionCount} of 10 added).
            </span>
          </div>
        )}
        <ErrorAlert message={publishValidationError} />
      </div>

      {isDraft && (
        <div className="grid-2" style={{ marginBottom: 18 }}>
          <div className="card">
            <h2 className="card-title">Add Section</h2>
            <form onSubmit={handleAddSection}>
              <div className="form-group">
                <label>Section Title</label>
                <input className="form-control" required value={secForm.title}
                  onChange={(e) => setSecForm((p) => ({ ...p, title: e.target.value }))} />
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Order</label>
                  <input type="number" min="1" className="form-control" required value={secForm.displayOrder}
                    onChange={(e) => setSecForm((p) => ({ ...p, displayOrder: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Section Marks</label>
                  <input type="number" step="0.01" min="0.01" className="form-control" required value={secForm.sectionMarks}
                    onChange={(e) => setSecForm((p) => ({ ...p, sectionMarks: e.target.value }))} />
                </div>
              </div>
              <button type="submit" className="btn btn-primary btn-sm"><Plus size={14} /> Add Section</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Add Question to Section</h2>
            <form onSubmit={handleMapQuestion}>
              <div className="form-group">
                <label>Section</label>
                <select className="form-control" required value={mapForm.sectionId}
                  onChange={(e) => setMapForm((p) => ({ ...p, sectionId: e.target.value }))}>
                  <option value="">Select section</option>
                  {test.sections?.map((s) => <option key={s.id} value={s.id}>{s.title}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Question</label>
                <select className="form-control" required value={mapForm.questionId}
                  onChange={(e) => setMapForm((p) => ({ ...p, questionId: e.target.value }))}>
                  <option value="">Select bank question</option>
                  {bankQuestions.map((q) => (
                    <option key={q.id} value={q.id}>#{q.id} — {q.title} ({q.questionType}, {q.marks} pts)</option>
                  ))}
                </select>
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Override Marks (optional)</label>
                  <input type="number" step="0.01" min="0.01" className="form-control" value={mapForm.marks}
                    onChange={(e) => setMapForm((p) => ({ ...p, marks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Negative Marks</label>
                  <input type="number" step="0.01" min="0" className="form-control" value={mapForm.negativeMarks}
                    onChange={(e) => setMapForm((p) => ({ ...p, negativeMarks: e.target.value }))} />
                </div>
              </div>
              <button type="submit" className="btn btn-primary btn-sm"><Plus size={14} /> Add Question</button>
            </form>
          </div>
        </div>
      )}

      {isDraft && test.sections?.length > 0 && (
        <div className="card" style={{ marginBottom: 18 }}>
          <h2 className="card-title"><Filter size={16} /> Auto-Select Questions By Filter</h2>
          <form onSubmit={handleAddByFilter} className="form-grid">
            <div className="form-group">
              <label>Target Section</label>
              <select className="form-control" required value={filterForm.sectionId}
                onChange={(e) => setFilterForm((p) => ({ ...p, sectionId: e.target.value }))}>
                {test.sections.map((s) => <option key={s.id} value={s.id}>{s.title}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Subject</label>
              <input className="form-control" value={filterForm.subject}
                onChange={(e) => setFilterForm((p) => ({ ...p, subject: e.target.value }))} />
            </div>
            <div className="form-group">
              <label>Difficulty</label>
              <select className="form-control" value={filterForm.difficulty}
                onChange={(e) => setFilterForm((p) => ({ ...p, difficulty: e.target.value }))}>
                <option value="">Any</option>
                <option value="EASY">EASY</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HARD">HARD</option>
              </select>
            </div>
            <div className="form-group">
              <label>Limit</label>
              <input type="number" min="1" max="100" className="form-control" value={filterForm.limit}
                onChange={(e) => setFilterForm((p) => ({ ...p, limit: e.target.value }))} />
            </div>
            <div className="form-group" style={{ justifyContent: 'flex-end' }}>
              <button type="submit" className="btn btn-secondary">Add Matching Questions</button>
            </div>
          </form>
        </div>
      )}

      <div className="card" style={{ marginBottom: 18 }}>
        <h2 className="card-title">Sections & Mapped Questions</h2>
        {!test.sections?.length ? (
          <p style={{ color: 'var(--text-muted)' }}>No sections configured yet.</p>
        ) : (
          test.sections.map((sec) => (
            <div key={sec.id} style={{ border: '1px solid var(--border)', borderRadius: 8, padding: 14, marginBottom: 12 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                <div>
                  <strong>{sec.displayOrder}. {sec.title}</strong>{' '}
                  <span className="badge">Configured {sec.configuredMarks} / {sec.sectionMarks} pts</span>
                </div>
                {isDraft && (
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => handleRemoveSection(sec.id)}>
                    <Trash2 size={14} /> Remove Section
                  </button>
                )}
              </div>
              {sec.questions?.length ? (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr><th>Order</th><th>Title</th><th>Type</th><th>Marks / Penalty</th><th></th></tr>
                    </thead>
                    <tbody>
                      {sec.questions.map((tq) => (
                        <tr key={tq.id}>
                          <td>{tq.displayOrder}</td>
                          <td>{tq.title}</td>
                          <td><StatusBadge status={tq.questionType} /></td>
                          <td>+{tq.marks} / -{tq.negativeMarks}</td>
                          <td>
                            {isDraft && (
                              <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleRemoveQuestion(tq.id)}>
                                Remove
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <p style={{ margin: 0, color: 'var(--text-light)', fontSize: '0.86rem' }}>No questions in this section.</p>
              )}
            </div>
          ))
        )}
      </div>

      {test.status === 'PUBLISHED' && (
        <div className="grid-2">
          <div className="card">
            <h2 className="card-title"><Users size={16} /> Assign Examination</h2>
            <form onSubmit={handleAssign}>
              <div className="form-group">
                <label>Assign to Batches (Ctrl/Cmd+Click for multiple)</label>
                <select multiple className="form-control" style={{ minHeight: 110 }} value={assignBatches}
                  onChange={(e) => setAssignBatches(Array.from(e.target.selectedOptions, (o) => o.value))}>
                  {batches.map((b) => <option key={b.id} value={b.id}>{b.name} ({b.code})</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Assign to Individual Students</label>
                <select multiple className="form-control" style={{ minHeight: 110 }} value={assignStudents}
                  onChange={(e) => setAssignStudents(Array.from(e.target.selectedOptions, (o) => o.value))}>
                  {students.filter((s) => s.studentProfile).map((s) => (
                    <option key={s.studentProfile.studentId} value={s.studentProfile.studentId}>
                      {s.fullName} ({s.studentProfile.rollNumber})
                    </option>
                  ))}
                </select>
              </div>
              <button type="submit" className="btn btn-primary" disabled={assignBatches.length === 0 && assignStudents.length === 0}>
                Assign Selected
              </button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Current Assignments ({assignments.length})</h2>
            {assignments.length === 0 ? (
              <p style={{ color: 'var(--text-muted)' }}>No batches or students assigned yet.</p>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr><th>Target</th><th>Type</th><th>Action</th></tr>
                  </thead>
                  <tbody>
                    {assignments.map((a) => (
                      <tr key={a.id}>
                        <td>{a.batchCode ? `${a.batchName} (${a.batchCode})` : `${a.studentName} (${a.studentRollNumber})`}</td>
                        <td><span className="badge">{a.targetType}</span></td>
                        <td>
                          <button type="button" className="btn btn-danger btn-sm"
                            onClick={async () => {
                              try {
                                await testService.removeAssignment(testId, a.id);
                                notify('Assignment removed.', 'info');
                                loadAll();
                              } catch (err) {
                                notify(extractApiError(err, 'Cannot remove assignment.'), 'error');
                              }
                            }}>
                            Remove
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {editDraftOpen && editDraftForm && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 14px' }}>Edit Draft Examination</h2>
            <form onSubmit={handleSaveDraft}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Title</label>
                  <input className="form-control" required value={editDraftForm.title}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, title: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Subject</label>
                  <input className="form-control" required value={editDraftForm.subject}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, subject: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Duration (minutes)</label>
                  <input type="number" min="1" className="form-control" required value={editDraftForm.durationMinutes}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, durationMinutes: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Total Marks</label>
                  <input type="number" step="0.01" min="0.01" className="form-control" required value={editDraftForm.totalMarks}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, totalMarks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Passing Marks</label>
                  <input type="number" step="0.01" min="0" className="form-control" required value={editDraftForm.passingMarks}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, passingMarks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Start Time</label>
                  <input type="datetime-local" className="form-control" required value={editDraftForm.startTime}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, startTime: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>End Time</label>
                  <input type="datetime-local" className="form-control" required value={editDraftForm.endTime}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, endTime: e.target.value }))} />
                </div>
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea className="form-control" value={editDraftForm.description}
                  onChange={(e) => setEditDraftForm((p) => ({ ...p, description: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Candidate Instructions</label>
                <textarea className="form-control" value={editDraftForm.instructions}
                  onChange={(e) => setEditDraftForm((p) => ({ ...p, instructions: e.target.value }))} />
              </div>
              <div className="btn-row" style={{ marginBottom: 16 }}>
                <label className="checkbox-row">
                  <input type="checkbox" checked={editDraftForm.negativeMarkingEnabled}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, negativeMarkingEnabled: e.target.checked }))} />
                  Enable Negative Marking
                </label>
                <label className="checkbox-row">
                  <input type="checkbox" checked={editDraftForm.randomizeQuestions}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, randomizeQuestions: e.target.checked }))} />
                  Randomize Questions
                </label>
                <label className="checkbox-row">
                  <input type="checkbox" checked={editDraftForm.randomizeOptions}
                    onChange={(e) => setEditDraftForm((p) => ({ ...p, randomizeOptions: e.target.checked }))} />
                  Randomize Options
                </label>
              </div>
              <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setEditDraftOpen(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={savingDraft}>
                  {savingDraft ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
