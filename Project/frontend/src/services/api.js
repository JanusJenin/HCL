import axios from 'axios';

const TOKEN_STORAGE_KEY = 'exam_platform_access_token';
const PUBLIC_AUTH_PATHS = [
  '/api/v1/auth/login',
  '/api/v1/auth/register',
  '/api/v1/auth/verify-email',
  '/api/v1/auth/resend-otp',
  '/api/v1/auth/batches'
];
export const RESOLVED_API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || (import.meta.env.PROD ? '' : 'http://localhost:8080')
).trim().replace(/\/+$/, '');

export function getStoredToken() {
  try {
    return sessionStorage.getItem(TOKEN_STORAGE_KEY);
  } catch {
    return null;
  }
}

export function setStoredToken(token) {
  try {
    if (token) {
      sessionStorage.setItem(TOKEN_STORAGE_KEY, token);
    } else {
      sessionStorage.removeItem(TOKEN_STORAGE_KEY);
    }
  } catch {
    // Ignore storage quota / privacy-mode errors safely
  }
}

export function clearStoredToken() {
  try {
    sessionStorage.removeItem(TOKEN_STORAGE_KEY);
  } catch {
    // Ignore
  }
}

export function extractApiError(error, fallbackMessage = 'Request failed. Please try again.') {
  const data = error?.response?.data;
  if (data && typeof data === 'object') {
    if (data.data && typeof data.data === 'object' && !Array.isArray(data.data)) {
      const fieldEntries = Object.entries(data.data)
        .filter(([k, v]) => k !== 'retryAfterSeconds' && typeof v === 'string')
        .map(([field, msg]) => `${field}: ${msg}`);
      if (fieldEntries.length > 0) {
        return `${data.message || 'Validation failed'} (${fieldEntries.join('; ')})`;
      }
    }
    if (typeof data.message === 'string' && data.message.trim()) {
      return data.message;
    }
  }
  if (error?.response?.status === 429) {
    return 'Too many requests. Please wait a moment and try again.';
  }
  if (!error?.response) {
    return `Cannot reach backend server (${RESOLVED_API_BASE_URL || 'configured API URL'}). Ensure the Spring Boot backend is running and CORS permits this origin.`;
  }
  if (error?.message && !error.message.includes('status code')) {
    return error.message;
  }
  return fallbackMessage;
}

const api = axios.create({
  baseURL: RESOLVED_API_BASE_URL,
  timeout: 25000,
  headers: {
    'Content-Type': 'application/json'
  }
});

api.interceptors.request.use((config) => {
  const url = config.url || '';
  const isPublicAuth = PUBLIC_AUTH_PATHS.some((path) => url.startsWith(path));
  if (!isPublicAuth) {
    const token = getStoredToken();
    if (token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    const url = error?.config?.url || '';
    const isLoginAttempt = url.startsWith('/api/v1/auth/login');
    if (status === 401 && !isLoginAttempt) {
      clearStoredToken();
      window.dispatchEvent(new CustomEvent('auth:unauthorized'));
    }
    return Promise.reject(error);
  }
);

export default api;
