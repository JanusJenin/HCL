import React from 'react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { VerifyEmailPage } from '../pages/auth/VerifyEmailPage';
import { RoleLoginPage } from '../pages/auth/RoleLoginPage';
import { AuthProvider } from '../context/AuthContext';
import { NotificationProvider } from '../components/common/NotificationContext';
import { authService } from '../services/authService';
import { userService } from '../services/userService';
import { clearStoredToken } from '../services/api';

function renderFlow(ui, initialEntries) {
  return render(
    <AuthProvider>
      <NotificationProvider>
        <MemoryRouter initialEntries={initialEntries}>{ui}</MemoryRouter>
      </NotificationProvider>
    </AuthProvider>
  );
}

describe('Email OTP Verification & Secure Registration Flow', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    clearStoredToken();
  });

  it('validates matching password confirmation before submitting registration', async () => {
    vi.spyOn(authService, 'listActiveBatches').mockResolvedValueOnce([
      { id: 1, code: 'CSE-2026', name: 'CSE 2026', department: 'CSE', academicYear: '2026' }
    ]);
    const regSpy = vi.spyOn(authService, 'registerStudent');

    renderFlow(
      <Routes>
        <Route path="/register" element={<RegisterPage />} />
      </Routes>,
      ['/register']
    );

    await screen.findByRole('option', { name: /CSE 2026/i });
    fireEvent.change(screen.getByLabelText(/Full Name/i), { target: { value: 'Test Student' } });
    fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: 'test.stu@exam.edu' } });
    fireEvent.change(screen.getByLabelText(/Roll Number/i), { target: { value: '26CSE099' } });
    fireEvent.change(screen.getByLabelText(/^Password/i), { target: { value: 'StrongPass1!' } });
    fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: 'MismatchPass!' } });
    fireEvent.click(screen.getByRole('button', { name: /Register & Send Verification OTP/i }));

    expect(await screen.findByText(/Password and confirm password do not match/i)).toBeInTheDocument();
    expect(regSpy).not.toHaveBeenCalled();
  });

  it('displays invalid OTP error, supports resending OTP, verifies OTP cleanly, and allows student login', async () => {
    const verifySpy = vi.spyOn(authService, 'verifyEmail')
      .mockRejectedValueOnce({
        response: { status: 400, data: { message: 'Invalid verification OTP. 4 attempt(s) remaining.' } }
      })
      .mockResolvedValueOnce({
        email: 'verified.stu@exam.edu',
        role: 'STUDENT',
        emailVerified: true,
        enabled: true,
        message: 'Email verified successfully.'
      });
    const resendSpy = vi.spyOn(authService, 'resendOtp').mockResolvedValueOnce({
      email: 'verified.stu@exam.edu',
      otpExpiresInSeconds: 300,
      resendCooldownSeconds: 60,
      message: 'A new verification OTP has been sent.'
    });

    vi.spyOn(authService, 'login').mockResolvedValueOnce({ accessToken: 'verified-stu-jwt' });
    vi.spyOn(userService, 'getMyProfile').mockResolvedValueOnce({
      id: 21,
      fullName: 'Verified Student',
      email: 'verified.stu@exam.edu',
      role: 'STUDENT',
      enabled: true,
      emailVerified: true
    });

    renderFlow(
      <Routes>
        <Route path="/verify-email" element={<VerifyEmailPage />} />
        <Route path="/student/login" element={<RoleLoginPage portalRole="STUDENT" />} />
        <Route path="/student" element={<div>Student Portal Dashboard</div>} />
      </Routes>,
      ['/verify-email?email=verified.stu%40exam.edu']
    );

    const otpInput = screen.getByLabelText(/6-Digit Verification OTP/i);
    fireEvent.change(otpInput, { target: { value: '12ab3456' } });
    expect(otpInput).toHaveValue('123456');

    fireEvent.click(screen.getByRole('button', { name: /Verify Email/i }));
    expect(await screen.findByText(/Invalid verification OTP\. 4 attempt\(s\) remaining\./i)).toBeInTheDocument();

    // Resend OTP works when cooldown is 0
    fireEvent.click(screen.getByRole('button', { name: /Resend OTP/i }));
    await waitFor(() => {
      expect(resendSpy).toHaveBeenCalledWith({ email: 'verified.stu@exam.edu' });
    });

    // Enter valid 6-digit OTP -> shows verification success card -> navigate to /student/login -> log in
    fireEvent.change(otpInput, { target: { value: '654321' } });
    fireEvent.click(screen.getByRole('button', { name: /Verify Email/i }));

    expect(await screen.findByRole('heading', { name: /Email Verified Successfully/i })).toBeInTheDocument();
    expect(verifySpy).toHaveBeenLastCalledWith({ email: 'verified.stu@exam.edu', otp: '654321' });

    fireEvent.click(screen.getByRole('link', { name: /Continue to Student Login/i }));
    expect(await screen.findByRole('heading', { name: /Student Sign In/i })).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: 'verified.stu@exam.edu' } });
    fireEvent.change(screen.getByLabelText(/Password/i), { target: { value: 'StrongPass1!' } });
    fireEvent.click(screen.getByRole('button', { name: /Sign in to Student Portal/i }));

    expect(await screen.findByText('Student Portal Dashboard')).toBeInTheDocument();
  });
});
