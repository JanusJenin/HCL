import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import {
  ArrowLeft,
  CheckCircle2,
  Clock,
  KeyRound,
  MailCheck,
  RefreshCw,
  ShieldCheck
} from 'lucide-react';
import { authService } from '../../services/authService';
import { extractApiError } from '../../services/api';
import { useNotifications } from '../../components/common/NotificationContext';
import { ErrorAlert } from '../../components/common/CommonUi';

function formatTimer(seconds) {
  const safe = Math.max(0, Math.floor(seconds || 0));
  const mins = Math.floor(safe / 60);
  const secs = safe % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export function VerifyEmailPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { notify } = useNotifications();

  const initialEmail = location.state?.email || searchParams.get('email') || '';
  const initialExpiry = Number(location.state?.otpExpiresInSeconds || 300);
  const initialCooldown = location.state?.resendCooldownSeconds !== undefined
    ? Number(location.state.resendCooldownSeconds)
    : 0;

  const [email, setEmail] = useState(initialEmail);
  const [otp, setOtp] = useState('');
  const [error, setError] = useState('');
  const [infoMessage, setInfoMessage] = useState(
    initialEmail
      ? `Enter the 6-digit verification OTP sent to ${initialEmail}.`
      : 'Enter your registered email address and the 6-digit OTP from your verification email.'
  );
  const [verifying, setVerifying] = useState(false);
  const [resending, setResending] = useState(false);
  const [expirySeconds, setExpirySeconds] = useState(initialEmail ? initialExpiry : 0);
  const [resendCooldown, setResendCooldown] = useState(initialEmail ? initialCooldown : 0);
  const [verifiedResult, setVerifiedResult] = useState(null);

  useEffect(() => {
    if (expirySeconds <= 0 && resendCooldown <= 0) {
      return undefined;
    }
    const timer = window.setInterval(() => {
      setExpirySeconds((prev) => (prev > 0 ? prev - 1 : 0));
      setResendCooldown((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [expirySeconds, resendCooldown]);

  useEffect(() => {
    if (!verifiedResult) {
      return undefined;
    }
    const targetLoginPath = verifiedResult.role === 'FACULTY' ? '/faculty/login' : '/student/login';
    const timeoutId = window.setTimeout(() => {
      navigate(targetLoginPath, { replace: true });
    }, 1800);
    return () => window.clearTimeout(timeoutId);
  }, [navigate, verifiedResult]);

  const handleOtpChange = (e) => {
    const digitsOnly = e.target.value.replace(/\D/g, '').slice(0, 6);
    setOtp(digitsOnly);
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    setError('');
    if (!email.trim()) {
      setError('Please enter your email address.');
      return;
    }
    if (!/^[0-9]{6}$/.test(otp)) {
      setError('Please enter the 6-digit numeric OTP from your email.');
      return;
    }
    setVerifying(true);
    try {
      const result = await authService.verifyEmail({
        email: email.trim().toLowerCase(),
        otp
      });
      setVerifiedResult(result);
      notify('Email verified successfully! You can now sign in.', 'success');
    } catch (err) {
      setError(extractApiError(err, 'Invalid or expired OTP. Please try again.'));
    } finally {
      setVerifying(false);
    }
  };

  const handleResend = async () => {
    setError('');
    if (!email.trim()) {
      setError('Please enter your email address to resend the OTP.');
      return;
    }
    setResending(true);
    try {
      const res = await authService.resendOtp({ email: email.trim().toLowerCase() });
      setOtp('');
      setExpirySeconds(Number(res?.otpExpiresInSeconds || 300));
      setResendCooldown(Number(res?.resendCooldownSeconds || 60));
      setInfoMessage(res?.message || 'A new verification OTP has been sent to your email.');
      notify('Verification OTP sent. Please check your email inbox.', 'success');
    } catch (err) {
      const retryAfter = Number(err?.response?.data?.data?.retryAfterSeconds || 0);
      if (retryAfter > 0) {
        setResendCooldown(retryAfter);
      }
      setError(extractApiError(err, 'Unable to resend OTP right now.'));
    } finally {
      setResending(false);
    }
  };

  const targetLoginPath = verifiedResult?.role === 'FACULTY' ? '/faculty/login' : '/student/login';
  const targetPortalLabel = verifiedResult?.role === 'FACULTY' ? 'Teacher Portal' : 'Student Login';

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="portal-top-nav">
          <span className="auth-brand-pill" style={{ marginBottom: 0 }}>
            Online Examination &amp; Assessment Platform
          </span>
          <Link to="/login" className="portal-back-link">
            <ArrowLeft size={14} /> All Portals
          </Link>
        </div>

        {verifiedResult ? (
          <div style={{ marginTop: 22, textAlign: 'center' }}>
            <div
              className="portal-icon-box portal-badge-student"
              style={{ margin: '0 auto 14px', width: 56, height: 56 }}
            >
              <CheckCircle2 size={30} />
            </div>
            <h1 className="auth-title">Email Verified Successfully</h1>
            <p className="auth-subtitle" style={{ marginTop: 8 }}>
              Your account (<strong>{verifiedResult.email}</strong>) is now verified and active.
              Redirecting to {targetPortalLabel}...
            </p>
            <Link
              to={targetLoginPath}
              className="btn btn-primary"
              style={{ width: '100%', marginTop: 20, display: 'inline-flex', justifyContent: 'center' }}
            >
              Continue to {targetPortalLabel}
            </Link>
          </div>
        ) : (
          <>
            <div className="auth-header-row" style={{ marginTop: 18 }}>
              <div className="portal-icon-box portal-badge-student">
                <MailCheck size={24} />
              </div>
              <div>
                <span className="portal-role-tag portal-badge-student">Email Verification</span>
                <h1 className="auth-title">Verify Your Email with OTP</h1>
                <p className="auth-subtitle">
                  Confirm your 6-digit verification code within 5 minutes to activate login access.
                </p>
              </div>
            </div>

            {infoMessage && <div className="alert alert-info">{infoMessage}</div>}
            <ErrorAlert message={error} />

            <form onSubmit={handleVerify}>
              <div className="form-group">
                <label htmlFor="verify-email">Email Address</label>
                <input
                  id="verify-email"
                  type="email"
                  className="form-control"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="Enter your registered email"
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="verify-otp">6-Digit Verification OTP</label>
                <input
                  id="verify-otp"
                  type="text"
                  inputMode="numeric"
                  autoComplete="one-time-code"
                  maxLength={6}
                  className="form-control otp-code-input"
                  value={otp}
                  onChange={handleOtpChange}
                  placeholder="000000"
                  required
                />
              </div>

              <div className="otp-status-row">
                <span>
                  <Clock size={14} style={{ verticalAlign: 'middle', marginRight: 4 }} />
                  {expirySeconds > 0
                    ? `OTP expires in ${formatTimer(expirySeconds)}`
                    : 'OTP expires 5 minutes after issuance'}
                </span>
              </div>

              <button
                type="submit"
                className="btn btn-primary"
                style={{ width: '100%' }}
                disabled={verifying}
              >
                <KeyRound size={16} />
                {verifying ? 'Verifying OTP...' : 'Verify Email'}
              </button>
            </form>

            <div style={{ marginTop: 14, textAlign: 'center' }}>
              <button
                type="button"
                className="btn btn-secondary"
                style={{ width: '100%' }}
                disabled={resending || resendCooldown > 0}
                onClick={handleResend}
              >
                <RefreshCw size={15} />
                {resending
                  ? 'Sending OTP...'
                  : resendCooldown > 0
                    ? `Resend OTP in ${resendCooldown}s`
                    : 'Resend OTP'}
              </button>
            </div>

            <div className="portal-switcher-links">
              <Link to="/student/login">Student Login</Link>
              <Link to="/faculty/login">Teacher Login</Link>
              <Link to="/register">Register</Link>
            </div>
          </>
        )}

        <div className="auth-trust-note">
          <ShieldCheck size={14} /> OTPs expire in 5 minutes and are stored securely using salted cryptographic hashes
        </div>
      </div>
    </div>
  );
}

export default VerifyEmailPage;
