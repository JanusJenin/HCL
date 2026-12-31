import React from 'react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { FacultyTestDetailPage } from '../pages/faculty/FacultyTestDetailPage';
import { AuthProvider } from '../context/AuthContext';
import { NotificationProvider } from '../components/common/NotificationContext';
import { authService } from '../services/authService';
import { testService } from '../services/testService';
import { questionService } from '../services/questionService';
import { userService } from '../services/userService';

vi.mock('../services/authService', () => ({
  authService: {
    listActiveBatches: vi.fn(),
    registerStudent: vi.fn(),
    login: vi.fn(),
    logout: vi.fn(),
    getCurrentUser: vi.fn()
  }
}));

vi.mock('../services/testService', () => ({
  testService: {
    getTestById: vi.fn(),
    getAssignmentsForTest: vi.fn(),
    publishTest: vi.fn(),
    closeTest: vi.fn(),
    addSection: vi.fn(),
    deleteSection: vi.fn(),
    addQuestionsToSection: vi.fn(),
    addQuestionsByFilter: vi.fn(),
    removeQuestion: vi.fn(),
    assignTest: vi.fn(),
    removeAssignment: vi.fn(),
    updateTest: vi.fn()
  }
}));

vi.mock('../services/questionService', () => ({
  questionService: {
    searchQuestions: vi.fn()
  }
}));

vi.mock('../services/userService', () => ({
  userService: {
    listBatches: vi.fn(),
    listStudents: vi.fn(),
    getMyProfile: vi.fn()
  }
}));

function renderWithAuth(ui, route = '/') {
  return render(
    <AuthProvider>
      <NotificationProvider>
        <MemoryRouter initialEntries={[route]}>{ui}</MemoryRouter>
      </NotificationProvider>
    </AuthProvider>
  );
}

describe('Student Registration Batch Dropdown & 10-Question Publish Rule', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('populates active batches in dropdown, auto-displays department, and submits selected batchCode', async () => {
    authService.listActiveBatches.mockResolvedValue([
      {
        id: 1,
        code: 'CSE-2026-LIVE',
        name: 'CSE Live Batch',
        department: 'Computer Science & Engineering',
        academicYear: '2025-2026'
      },
      {
        id: 2,
        code: 'ECE-2026-A',
        name: 'ECE Alpha Batch',
        department: 'Electronics & Communication',
        academicYear: '2025-2026'
      }
    ]);
    authService.registerStudent.mockResolvedValue({
      email: 'priya.nair@student.edu',
      fullName: 'Priya Nair',
      role: 'STUDENT',
      emailVerified: false,
      verificationRequired: true,
      otpExpiresInSeconds: 300,
      resendCooldownSeconds: 60
    });

    renderWithAuth(
      <Routes>
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/verify-email" element={<div>OTP Verification Screen</div>} />
      </Routes>,
      '/register'
    );

    const select = await screen.findByLabelText(/Academic Batch/i);
    await waitFor(() => {
      expect(screen.getByRole('option', { name: /CSE Live Batch \(CSE-2026-LIVE\)/i })).toBeInTheDocument();
    });

    fireEvent.change(select, { target: { value: 'CSE-2026-LIVE' } });
    expect(select).toHaveValue('CSE-2026-LIVE');
    expect(screen.getByDisplayValue(/Computer Science & Engineering/i)).toBeInTheDocument();

    fireEvent.change(select, { target: { value: 'ECE-2026-A' } });
    expect(screen.getByDisplayValue(/Electronics & Communication/i)).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/Full Name/i), { target: { value: 'Priya Nair' } });
    fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: 'priya.nair@student.edu' } });
    fireEvent.change(screen.getByLabelText(/Roll Number/i), { target: { value: 'ECE-26-045' } });
    fireEvent.change(screen.getByLabelText(/^Password/i), { target: { value: 'SecretPass123' } });
    fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: 'SecretPass123' } });

    fireEvent.click(screen.getByRole('button', { name: /Register & Send Verification OTP/i }));

    await waitFor(() => {
      expect(authService.registerStudent).toHaveBeenCalledWith(
        expect.objectContaining({
          fullName: 'Priya Nair',
          confirmPassword: 'SecretPass123',
          email: 'priya.nair@student.edu',
          rollNumber: 'ECE-26-045',
          batchCode: 'ECE-2026-A',
          semester: 6
        })
      );
      expect(screen.getByText('OTP Verification Screen')).toBeInTheDocument();
    });
  });

  it('shows unavailable alert and disables registration when zero active batches exist', async () => {
    authService.listActiveBatches.mockResolvedValue([]);

    renderWithAuth(
      <Routes>
        <Route path="/register" element={<RegisterPage />} />
      </Routes>,
      '/register'
    );

    expect(await screen.findByText(/Student registration is currently unavailable/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Register & Send Verification OTP/i })).toBeDisabled();
  });

  it('blocks publishing draft test with fewer than 10 questions and allows publishing with 10 questions', async () => {
    const baseTest = {
      id: 42,
      title: 'Java Core Exam',
      subject: 'Java',
      status: 'DRAFT',
      durationMinutes: 60,
      startTime: '2026-12-20T09:00:00Z',
      endTime: '2026-12-20T12:00:00Z',
      totalMarks: 20,
      configuredMarks: 20,
      passingMarks: 8,
      totalQuestionCount: 9,
      sections: []
    };

    testService.getTestById.mockResolvedValueOnce(baseTest);
    testService.getAssignmentsForTest.mockResolvedValue([]);
    questionService.searchQuestions.mockResolvedValue({ items: [] });
    userService.listBatches.mockResolvedValue({ items: [] });
    userService.listStudents.mockResolvedValue({ items: [] });

    const firstRender = renderWithAuth(
      <Routes>
        <Route path="/faculty/tests/:testId" element={<FacultyTestDetailPage />} />
      </Routes>,
      '/faculty/tests/42'
    );

    expect(await screen.findByText(/9 \/ 10 min/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Publish Test/i }));

    expect(await screen.findByRole('alert')).toHaveTextContent(/at least 10 questions are required/i);
    expect(testService.publishTest).not.toHaveBeenCalled();

    firstRender.unmount();

    testService.getTestById.mockResolvedValue({ ...baseTest, totalQuestionCount: 10 });
    testService.publishTest.mockResolvedValue({ ...baseTest, status: 'PUBLISHED', totalQuestionCount: 10 });

    renderWithAuth(
      <Routes>
        <Route path="/faculty/tests/:testId" element={<FacultyTestDetailPage />} />
      </Routes>,
      '/faculty/tests/42'
    );

    expect(await screen.findByText(/10 \/ 10 min/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Publish Test/i }));

    await waitFor(() => {
      expect(testService.publishTest).toHaveBeenCalledWith('42');
    });
  });
});
