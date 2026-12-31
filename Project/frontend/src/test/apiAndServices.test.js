import { describe, expect, it, vi } from 'vitest';
import api, { clearStoredToken, extractApiError, getStoredToken, setStoredToken } from '../services/api';
import { authService } from '../services/authService';
import { resultService } from '../services/resultService';
import { userService } from '../services/userService';

describe('API client & services', () => {
  it('stores and clears JWT tokens in sessionStorage', () => {
    expect(getStoredToken()).toBeNull();
    setStoredToken('sample-jwt-value');
    expect(getStoredToken()).toBe('sample-jwt-value');
    clearStoredToken();
    expect(getStoredToken()).toBeNull();
  });

  it('extracts field validation and API error messages safely', () => {
    const fieldErr = {
      response: {
        data: {
          message: 'Validation failed',
          data: { email: 'Email must be valid', password: 'Password too short' }
        }
      }
    };
    expect(extractApiError(fieldErr)).toContain('email: Email must be valid');
    expect(extractApiError({ response: { status: 429, data: {} } })).toContain('Too many requests');
    expect(extractApiError({ message: 'Network Error' })).toContain('Cannot reach backend server');
  });

  it('calls backend login and CSV download endpoints accurately', async () => {
    const postSpy = vi.spyOn(api, 'post').mockResolvedValueOnce({
      data: { data: { accessToken: 'tok-123', tokenType: 'Bearer' } }
    });
    const loginData = await authService.login({ email: 'u@test.local', password: 'Password123' });
    expect(postSpy).toHaveBeenCalledWith('/api/v1/auth/login', {
      email: 'u@test.local',
      password: 'Password123'
    });
    expect(loginData.accessToken).toBe('tok-123');

    const csvBlob = new Blob(['Rank,Score\r\n1,10.00\r\n'], { type: 'text/csv' });
    const getSpy = vi.spyOn(api, 'get').mockResolvedValueOnce({
      data: csvBlob,
      headers: { 'content-disposition': 'attachment; filename="test-6-results.csv"' }
    });
    const file = await resultService.downloadCsvReport(6, 'results');
    expect(getSpy).toHaveBeenCalledWith('/api/v1/tests/6/analytics/export/results', {
      responseType: 'blob'
    });
    expect(file.filename).toBe('test-6-results.csv');

    const patchSpy = vi.spyOn(api, 'patch').mockResolvedValueOnce({ data: { success: true } });
    await userService.resetUserPassword(4, { newPassword: 'NewPassword123', confirmNewPassword: 'NewPassword123' });
    expect(patchSpy).toHaveBeenCalledWith('/api/v1/admin/users/4/password', {
      newPassword: 'NewPassword123',
      confirmNewPassword: 'NewPassword123'
    });

    postSpy.mockRestore();
    getSpy.mockRestore();
    patchSpy.mockRestore();
  });
});
