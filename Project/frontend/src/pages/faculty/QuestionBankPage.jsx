import React, { useCallback, useEffect, useState } from 'react';
import { Edit2, Plus, Trash2, Upload } from 'lucide-react';
import {
  ConfirmModal,
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  PageHeader,
  PaginationBar,
  StatusBadge
} from '../../components/common/CommonUi';
import { useNotifications } from '../../components/common/NotificationContext';
import { questionService } from '../../services/questionService';
import { extractApiError } from '../../services/api';

function buildEmptyQuestion() {
  return {
    title: '',
    description: '',
    questionType: 'MCQ',
    subject: 'Java',
    topic: 'Core',
    difficulty: 'EASY',
    marks: '2.00',
    negativeMarks: '0.00',
    explanation: '',
    tagsText: 'java',
    options: [
      { optionText: '', correct: true, displayOrder: 1 },
      { optionText: '', correct: false, displayOrder: 2 }
    ]
  };
}

export function QuestionBankPage() {
  const { notify } = useNotifications();
  const [questionsPage, setQuestionsPage] = useState(null);
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({ keyword: '', questionType: '', difficulty: '', subject: '', tag: '' });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(buildEmptyQuestion);
  const [saving, setSaving] = useState(false);

  const [showCsvModal, setShowCsvModal] = useState(false);
  const [csvFile, setCsvFile] = useState(null);
  const [importing, setImporting] = useState(false);
  const [importSummary, setImportSummary] = useState(null);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadQuestions = useCallback(async (targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const data = await questionService.searchQuestions({ ...filters, page: targetPage, size: 15 });
      setQuestionsPage(data);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load questions.'));
    } finally {
      setLoading(false);
    }
  }, [filters, page]);

  useEffect(() => {
    loadQuestions(page);
  }, [loadQuestions, page]);

  const openCreate = () => {
    setEditingId(null);
    setForm(buildEmptyQuestion());
    setShowForm(true);
  };

  const openEdit = (q) => {
    setEditingId(q.id);
    setForm({
      title: q.title,
      description: q.description,
      questionType: q.questionType,
      subject: q.subject,
      topic: q.topic,
      difficulty: q.difficulty,
      marks: String(q.marks),
      negativeMarks: String(q.negativeMarks ?? '0.00'),
      explanation: q.explanation || '',
      tagsText: (q.tags || []).join(', '),
      options: (q.options || []).map((o, idx) => ({
        optionText: o.optionText,
        correct: Boolean(o.correct),
        displayOrder: o.displayOrder || idx + 1
      }))
    });
    setShowForm(true);
  };

  const handleTypeChange = (nextType) => {
    if (nextType === 'TRUE_FALSE') {
      setForm((prev) => ({
        ...prev,
        questionType: nextType,
        options: [
          { optionText: 'True', correct: true, displayOrder: 1 },
          { optionText: 'False', correct: false, displayOrder: 2 }
        ]
      }));
    } else {
      setForm((prev) => ({ ...prev, questionType: nextType }));
    }
  };

  const updateOption = (index, key, val) => {
    setForm((prev) => {
      const next = prev.options.map((opt, idx) => {
        if (key === 'correct' && (prev.questionType === 'MCQ' || prev.questionType === 'TRUE_FALSE')) {
          return { ...opt, correct: idx === index };
        }
        return idx === index ? { ...opt, [key]: val } : opt;
      });
      return { ...prev, options: next };
    });
  };

  const addOptionRow = () => {
    setForm((prev) => ({
      ...prev,
      options: [...prev.options, { optionText: '', correct: false, displayOrder: prev.options.length + 1 }]
    }));
  };

  const handleSaveQuestion = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const tags = form.tagsText
        .split(',')
        .map((t) => t.trim())
        .filter(Boolean);
      const payload = {
        title: form.title.trim(),
        description: form.description.trim(),
        questionType: form.questionType,
        subject: form.subject.trim(),
        topic: form.topic.trim(),
        difficulty: form.difficulty,
        marks: Number(form.marks),
        negativeMarks: Number(form.negativeMarks || 0),
        explanation: form.explanation.trim() || null,
        options: form.options.map((o, idx) => ({
          optionText: o.optionText.trim(),
          correct: Boolean(o.correct),
          displayOrder: idx + 1
        })),
        tags
      };
      if (editingId) {
        await questionService.updateQuestion(editingId, payload);
        notify('Question updated successfully.', 'success');
      } else {
        await questionService.createQuestion(payload);
        notify('Question created successfully.', 'success');
      }
      setShowForm(false);
      loadQuestions(editingId ? page : 0);
    } catch (err) {
      notify(extractApiError(err, 'Failed to save question.'), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleImportCsv = async (e) => {
    e.preventDefault();
    if (!csvFile) return;
    setImporting(true);
    try {
      const res = await questionService.importCsv(csvFile);
      setImportSummary(res);
      notify(`CSV processed: ${res.importedCount} imported, ${res.failedCount} failed.`, 'info');
      loadQuestions(0);
    } catch (err) {
      notify(extractApiError(err, 'CSV import failed.'), 'error');
    } finally {
      setImporting(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await questionService.deleteQuestion(deleteTarget.id);
      notify('Question deleted or archived safely.', 'success');
      setDeleteTarget(null);
      loadQuestions(page);
    } catch (err) {
      notify(extractApiError(err, 'Unable to delete question.'), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const items = questionsPage?.items || [];

  return (
    <div>
      <PageHeader
        title="Question Bank"
        subtitle="Create, filter, tag, edit, and CSV-import MCQ, Multi-Select, and True/False questions"
        actions={(
          <>
            <button type="button" className="btn btn-secondary" onClick={() => { setImportSummary(null); setShowCsvModal(true); }}>
              <Upload size={16} /> Import CSV
            </button>
            <button type="button" className="btn btn-primary" onClick={openCreate}>
              <Plus size={16} /> New Question
            </button>
          </>
        )}
      />

      <div className="card" style={{ marginBottom: 16 }}>
        <div className="form-grid">
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Keyword</label>
            <input className="form-control" placeholder="Search title/description..."
              value={filters.keyword}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, keyword: e.target.value })); }} />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Subject</label>
            <input className="form-control" placeholder="e.g. Java"
              value={filters.subject}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, subject: e.target.value })); }} />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Type</label>
            <select className="form-control" value={filters.questionType}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, questionType: e.target.value })); }}>
              <option value="">All Types</option>
              <option value="MCQ">MCQ</option>
              <option value="MULTI_SELECT">MULTI_SELECT</option>
              <option value="TRUE_FALSE">TRUE_FALSE</option>
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Difficulty</label>
            <select className="form-control" value={filters.difficulty}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, difficulty: e.target.value })); }}>
              <option value="">All Levels</option>
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label>Tag</label>
            <input className="form-control" placeholder="e.g. oop"
              value={filters.tag}
              onChange={(e) => { setPage(0); setFilters((f) => ({ ...f, tag: e.target.value })); }} />
          </div>
        </div>
      </div>

      <ErrorAlert message={error} />

      {loading ? (
        <LoadingSpinner label="Loading questions..." />
      ) : items.length === 0 ? (
        <EmptyState title="No questions found" description="Create a question or adjust your filters." />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title & Subject</th>
                  <th>Type</th>
                  <th>Difficulty</th>
                  <th>Marks / Penalty</th>
                  <th>Tags</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((q) => (
                  <tr key={q.id}>
                    <td>#{q.id}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{q.title}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>{q.subject} • {q.topic}</div>
                    </td>
                    <td><StatusBadge status={q.questionType} /></td>
                    <td><StatusBadge status={q.difficulty} /></td>
                    <td>+{q.marks} / -{q.negativeMarks}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 4, flexWrap: 'wrap' }}>
                        {(q.tags || []).map((t) => <span key={t} className="badge">{t}</span>)}
                      </div>
                    </td>
                    <td>
                      <div className="btn-row">
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(q)}>
                          <Edit2 size={14} /> Edit
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleteTarget(q)}>
                          <Trash2 size={14} /> Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <PaginationBar
            page={questionsPage.page}
            totalPages={questionsPage.totalPages}
            totalElements={questionsPage.totalElements}
            onPageChange={setPage}
          />
        </div>
      )}

      {showForm && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 14px' }}>{editingId ? 'Edit Question' : 'Create Question'}</h2>
            <form onSubmit={handleSaveQuestion}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Title</label>
                  <input className="form-control" required value={form.title}
                    onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Question Type</label>
                  <select className="form-control" value={form.questionType}
                    onChange={(e) => handleTypeChange(e.target.value)}>
                    <option value="MCQ">MCQ</option>
                    <option value="MULTI_SELECT">MULTI_SELECT</option>
                    <option value="TRUE_FALSE">TRUE_FALSE</option>
                  </select>
                </div>
                <div className="form-group">
                  <label>Subject</label>
                  <input className="form-control" required value={form.subject}
                    onChange={(e) => setForm((p) => ({ ...p, subject: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Topic</label>
                  <input className="form-control" required value={form.topic}
                    onChange={(e) => setForm((p) => ({ ...p, topic: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Difficulty</label>
                  <select className="form-control" value={form.difficulty}
                    onChange={(e) => setForm((p) => ({ ...p, difficulty: e.target.value }))}>
                    <option value="EASY">EASY</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="HARD">HARD</option>
                  </select>
                </div>
                <div className="form-group">
                  <label>Marks</label>
                  <input type="number" step="0.01" min="0.01" className="form-control" required value={form.marks}
                    onChange={(e) => setForm((p) => ({ ...p, marks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Negative Marks</label>
                  <input type="number" step="0.01" min="0" className="form-control" value={form.negativeMarks}
                    onChange={(e) => setForm((p) => ({ ...p, negativeMarks: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label>Tags (comma-separated)</label>
                  <input className="form-control" value={form.tagsText}
                    onChange={(e) => setForm((p) => ({ ...p, tagsText: e.target.value }))} />
                </div>
              </div>

              <div className="form-group">
                <label>Question Prompt / Description</label>
                <textarea className="form-control" required value={form.description}
                  onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
              </div>

              <div className="form-group">
                <label>Explanation (shown post-publication)</label>
                <textarea className="form-control" value={form.explanation}
                  onChange={(e) => setForm((p) => ({ ...p, explanation: e.target.value }))} />
              </div>

              <div style={{ marginBottom: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                  <label style={{ fontWeight: 600, fontSize: '0.88rem' }}>Answer Options (check correct option(s))</label>
                  {form.questionType !== 'TRUE_FALSE' && (
                    <button type="button" className="btn btn-secondary btn-sm" onClick={addOptionRow}>
                      + Add Option
                    </button>
                  )}
                </div>
                {form.options.map((opt, idx) => (
                  <div key={idx} style={{ display: 'flex', gap: 10, alignItems: 'center', marginBottom: 8 }}>
                    <input
                      type={form.questionType === 'MULTI_SELECT' ? 'checkbox' : 'radio'}
                      name="correctOpt"
                      checked={opt.correct}
                      onChange={() => updateOption(idx, 'correct', !opt.correct)}
                      aria-label={`Mark option ${idx + 1} correct`}
                    />
                    <input
                      className="form-control"
                      required
                      placeholder={`Option ${idx + 1}`}
                      value={opt.optionText}
                      onChange={(e) => updateOption(idx, 'optionText', e.target.value)}
                    />
                  </div>
                ))}
              </div>

              <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : editingId ? 'Update Question' : 'Create Question'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showCsvModal && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-card-lg">
            <h2 style={{ margin: '0 0 10px' }}>Bulk CSV Question Import</h2>
            <p style={{ marginTop: 0, color: 'var(--text-muted)', fontSize: '0.86rem' }}>
              Expected header: <code>title,description,questionType,subject,topic,difficulty,marks,negativeMarks,explanation,options,correctOptions,tags</code>
            </p>
            <form onSubmit={handleImportCsv}>
              <div className="form-group">
                <label htmlFor="csv-upload">Select CSV File</label>
                <input id="csv-upload" type="file" accept=".csv,text/csv" className="form-control"
                  onChange={(e) => setCsvFile(e.target.files?.[0] || null)} required />
              </div>
              <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowCsvModal(false)}>Close</button>
                <button type="submit" className="btn btn-primary" disabled={!csvFile || importing}>
                  {importing ? 'Importing...' : 'Upload & Import'}
                </button>
              </div>
            </form>

            {importSummary && (
              <div style={{ marginTop: 16 }}>
                <div className="alert alert-info">
                  Total Rows: <strong>{importSummary.totalRows}</strong> • Imported:{' '}
                  <strong>{importSummary.importedCount}</strong> • Failed:{' '}
                  <strong>{importSummary.failedCount}</strong>
                </div>
                {importSummary.errors?.length > 0 && (
                  <div className="table-wrap">
                    <table>
                      <thead>
                        <tr><th>Row</th><th>Error</th></tr>
                      </thead>
                      <tbody>
                        {importSummary.errors.map((errItem, idx) => (
                          <tr key={idx}>
                            <td>Row {errItem.rowNumber}</td>
                            <td>{errItem.message}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(deleteTarget)}
        title="Delete Question?"
        message={`Delete "${deleteTarget?.title}"? Questions already mapped to tests will be safely archived (active=false).`}
        confirmLabel="Delete"
        confirmVariant="btn-danger"
        loading={deleting}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
      />
    </div>
  );
}
