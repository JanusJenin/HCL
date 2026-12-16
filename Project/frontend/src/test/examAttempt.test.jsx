import React from 'react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NotificationProvider } from '../components/common/NotificationContext';
import { ExamAttemptPage } from '../pages/student/ExamAttemptPage';
import { attemptService } from '../services/attemptService';

describe('ExamAttemptPage', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('loads resumed exam, saves selected answer, toggles review, and submits cleanly', async () => {
    vi.spyOn(attemptService, 'resumeAttempt').mockResolvedValueOnce({
      attemptId: 42,
      testId: 9,
      testTitle: 'Core Java Exam',
      subject: 'Java',
      status: 'IN_PROGRESS',
      remainingSeconds: 625,
      negativeMarkingEnabled: true,
      sections: [
        {
          sectionId: 1,
          sectionTitle: 'Part A',
          questions: [
            {
              testQuestionId: 101,
              questionNumber: 1,
              totalQuestions: 1,
              title: 'Java LTS Version',
              description: 'Which release is LTS?',
              questionType: 'MCQ',
              marks: 5,
              negativeMarks: 1,
              options: [
                { id: 1001, optionText: 'Java 19', displayOrder: 1 },
                { id: 1002, optionText: 'Java 21', displayOrder: 2 }
              ],
              selectedOptionIds: [],
              markedForReview: false
            }
          ]
        }
      ]
    });

    const saveSpy = vi.spyOn(attemptService, 'saveAnswers').mockResolvedValueOnce({
      attemptId: 42,
      status: 'IN_PROGRESS',
      lastSavedAt: new Date().toISOString(),
      remainingSeconds: 620
    });
    const reviewSpy = vi.spyOn(attemptService, 'markForReview').mockResolvedValueOnce({});
    const submitSpy = vi.spyOn(attemptService, 'submitAttempt').mockResolvedValueOnce({
      attemptId: 42,
      testTitle: 'Core Java Exam',
      status: 'SUBMITTED',
      submittedAt: new Date().toISOString(),
      answeredCount: 1,
      totalQuestions: 1,
      unansweredCount: 0
    });

    render(
      <NotificationProvider>
        <MemoryRouter initialEntries={['/student/exam/42']}>
          <Routes>
            <Route path="/student/exam/:attemptId" element={<ExamAttemptPage />} />
          </Routes>
        </MemoryRouter>
      </NotificationProvider>
    );

    expect(await screen.findByText('Core Java Exam')).toBeInTheDocument();
    expect(screen.getByText('10:25')).toBeInTheDocument();

    fireEvent.click(screen.getByLabelText('Java 21'));
    fireEvent.click(screen.getByRole('button', { name: /save answer/i }));

    await waitFor(() => {
      expect(saveSpy).toHaveBeenCalledWith('42', [
        { testQuestionId: 101, selectedOptionIds: [1002], markedForReview: false }
      ]);
    });

    fireEvent.click(screen.getByRole('button', { name: /mark for review/i }));
    await waitFor(() => {
      expect(reviewSpy).toHaveBeenCalledWith('42', 101);
    });

    fireEvent.click(screen.getByRole('button', { name: /submit exam/i }));
    expect(await screen.findByText(/confirm final submission/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /submit examination/i }));
    await waitFor(() => {
      expect(submitSpy).toHaveBeenCalledWith('42');
      expect(screen.getByRole('heading', { name: /examination submitted/i })).toBeInTheDocument();
    });
  });

  it('displays auto-submitted status cleanly if attempt already expired', async () => {
    vi.spyOn(attemptService, 'resumeAttempt').mockRejectedValueOnce(new Error('Expired'));
    vi.spyOn(attemptService, 'getAttempt').mockResolvedValueOnce({
      attemptId: 43,
      testTitle: 'Expired Quiz',
      status: 'AUTO_SUBMITTED',
      remainingSeconds: 0,
      sections: []
    });

    render(
      <NotificationProvider>
        <MemoryRouter initialEntries={['/student/exam/43']}>
          <Routes>
            <Route path="/student/exam/:attemptId" element={<ExamAttemptPage />} />
          </Routes>
        </MemoryRouter>
      </NotificationProvider>
    );

    expect(await screen.findByText(/time expired — attempt auto-submitted/i)).toBeInTheDocument();
  });

  it('triggers 30-second periodic autosave for dirty answers even while countdown ticks', async () => {
    vi.useFakeTimers();
    vi.spyOn(attemptService, 'resumeAttempt').mockResolvedValueOnce({
      attemptId: 44,
      testId: 10,
      testTitle: 'Autosave Exam',
      subject: 'Java',
      status: 'IN_PROGRESS',
      remainingSeconds: 300,
      negativeMarkingEnabled: false,
      sections: [
        {
          sectionId: 1,
          sectionTitle: 'Part A',
          questions: [
            {
              testQuestionId: 201,
              questionNumber: 1,
              totalQuestions: 1,
              title: 'Autosave Q',
              description: 'Pick one option',
              questionType: 'MCQ',
              marks: 2,
              negativeMarks: 0,
              options: [{ id: 501, optionText: 'Opt A', displayOrder: 1 }],
              selectedOptionIds: [],
              markedForReview: false
            }
          ]
        }
      ]
    });
    vi.spyOn(attemptService, 'getTimer').mockResolvedValue({ remainingSeconds: 270, expired: false, status: 'IN_PROGRESS' });
    const saveSpy = vi.spyOn(attemptService, 'saveAnswers').mockResolvedValue({
      savedCount: 1,
      remainingSeconds: 270,
      lastSavedAt: '2026-12-16T20:00:00Z'
    });

    render(
      <NotificationProvider>
        <MemoryRouter initialEntries={['/student/exam/44']}>
          <Routes>
            <Route path="/student/exam/:attemptId" element={<ExamAttemptPage />} />
          </Routes>
        </MemoryRouter>
      </NotificationProvider>
    );

    await act(async () => {
      await Promise.resolve();
      await Promise.resolve();
    });
    expect(screen.getByText('Autosave Q')).toBeInTheDocument();

    fireEvent.click(screen.getByLabelText('Opt A'));
    await act(async () => {
      await vi.advanceTimersByTimeAsync(30500);
    });

    expect(saveSpy).toHaveBeenCalledTimes(1);
    expect(saveSpy).toHaveBeenCalledWith('44', [
      { testQuestionId: 201, selectedOptionIds: [501], markedForReview: false }
    ]);
  });
});
