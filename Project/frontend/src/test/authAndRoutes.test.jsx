import React from 'react';
import { MemoryRouter } from 'react-router-dom';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import App from '../App';
import { setStoredToken } from '../services/api';
import { authService } from '../services/authService';
import { userService } from '../services/userService';
import { testService } from '../services/testService';
import { attemptService } from '../services/attemptService';
import { resultService } from '../services/resultService';

describe('Authentication and role-based route protection', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('redirects unauthenticated protected access to login page', async () => {
    render(
      <MemoryRouter initialEntries={['/student']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByRole('heading', { name: /sign in/i })).toBeInTheDocument();
  });

  it('logs in faculty user and navigates to faculty dashboard', async () => {
    vi.spyOn(authService, 'login').mockResolvedValueOnce({ accessToken: 'fac-jwt' });
    vi.spyOn(userService, 'getMyProfile').mockResolvedValueOnce({
      id: 2,
      fullName: 'Dr. Priya',
      email: 'priya@exam.local',
      role: 'FACULTY',
      enabled: true
    });
    vi.spyOn(testService, 'listTests').mockResolvedValue({ items: [], totalElements: 0 });
    vi.spyOn(testService, 'getTestById').mockResolvedValue({});

    const searchSpy = await import('../services/questionService');
    vi.spyOn(searchSpy.questionService, 'searchQuestions').mockResolvedValue({ items: [], totalElements: 0 });

    render(
      <MemoryRouter initialEntries={['/login']}>
        <App />
      </MemoryRouter>
    );

    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'priya@exam.local' } });
    fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'Pass1234!' } });
    fireEvent.click(screen.getByRole('button', { name: /sign in/i }));

    expect(await screen.findByRole('heading', { name: /faculty dashboard/i })).toBeInTheDocument();
  });

  it('blocks student from admin route and renders 403 Unauthorized page', async () => {
    setStoredToken('stu-jwt');
    vi.spyOn(userService, 'getMyProfile').mockResolvedValueOnce({
      id: 3,
      fullName: 'Ada Student',
      email: 'ada@exam.local',
      role: 'STUDENT',
      enabled: true
    });

    render(
      <MemoryRouter initialEntries={['/admin/users']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText(/access denied \(403\)/i)).toBeInTheDocument();
  });

  it('renders student dashboard when authenticated as STUDENT', async () => {
    setStoredToken('stu-jwt');
    vi.spyOn(userService, 'getMyProfile').mockResolvedValueOnce({
      id: 3,
      fullName: 'Ada Student',
      email: 'ada@exam.local',
      role: 'STUDENT',
      enabled: true,
      studentProfile: { rollNumber: 'CSE-01', batchName: 'Batch A', batchCode: 'CSE-A' }
    });
    vi.spyOn(testService, 'getMyAssignedTests').mockResolvedValueOnce([]);
    vi.spyOn(attemptService, 'getAttemptHistory').mockResolvedValueOnce([]);
    vi.spyOn(resultService, 'getMyPublishedResults').mockResolvedValueOnce({ items: [], totalElements: 0 });

    render(
      <MemoryRouter initialEntries={['/student']}>
        <App />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /welcome, ada student/i })).toBeInTheDocument();
    });
  });
});
