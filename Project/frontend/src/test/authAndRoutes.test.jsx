import React from 'react';
import { MemoryRouter } from 'react-router-dom';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import App from '../App';
import { clearStoredToken, setStoredToken } from '../services/api';
import { authService } from '../services/authService';
import { userService } from '../services/userService';
import { testService } from '../services/testService';
import { attemptService } from '../services/attemptService';
import { resultService } from '../services/resultService';

describe('Authentication and role-based route protection', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    clearStoredToken();
  });

  it('redirects unauthenticated protected access to portal selection page', async () => {
    render(
      <MemoryRouter initialEntries={['/student']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByRole('heading', { name: /login portal selection/i })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /admin portal/i })).toHaveAttribute('href', '/admin/login');
    expect(screen.getByRole('link', { name: /teacher portal/i })).toHaveAttribute('href', '/faculty/login');
    expect(screen.getByRole('link', { name: /student portal/i })).toHaveAttribute('href', '/student/login');
    expect(screen.getByRole('link', { name: /student registration/i })).toHaveAttribute('href', '/register');
  });

  it('logs in faculty user through /faculty/login with expectedRole FACULTY', async () => {
    const loginSpy = vi.spyOn(authService, 'login').mockResolvedValueOnce({ accessToken: 'fac-jwt' });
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
      <MemoryRouter initialEntries={['/faculty/login']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByRole('heading', { name: /teacher \/ faculty sign in/i })).toBeInTheDocument();
    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'priya@exam.local' } });
    fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'Pass1234!' } });
    fireEvent.click(screen.getByRole('button', { name: /sign in to teacher portal/i }));

    expect(await screen.findByRole('heading', { name: /faculty dashboard/i })).toBeInTheDocument();
    expect(loginSpy).toHaveBeenCalledWith({
      email: 'priya@exam.local',
      password: 'Pass1234!',
      expectedRole: 'FACULTY'
    });
  });

  it('renders dedicated /admin/login and /student/login portals and displays role error on mismatch', async () => {
    vi.spyOn(authService, 'login').mockRejectedValueOnce({
      response: {
        status: 403,
        data: { message: 'Access denied: This login portal is restricted to ADMIN accounts.' }
      }
    });

    const { unmount } = render(
      <MemoryRouter initialEntries={['/admin/login']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByRole('heading', { name: /admin sign in/i })).toBeInTheDocument();
    fireEvent.change(screen.getByLabelText(/email address/i), { target: { value: 'student@exam.local' } });
    fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'Pass1234!' } });
    fireEvent.click(screen.getByRole('button', { name: /sign in to administrator portal/i }));

    expect(
      await screen.findByText(/access denied: this login portal is restricted to admin accounts\./i)
    ).toBeInTheDocument();

    unmount();

    render(
      <MemoryRouter initialEntries={['/student/login']}>
        <App />
      </MemoryRouter>
    );
    expect(await screen.findByRole('heading', { name: /student sign in/i })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /register here/i })).toHaveAttribute('href', '/register');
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
