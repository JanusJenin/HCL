import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authService } from '../services/authService';
import { userService } from '../services/userService';
import { clearStoredToken, getStoredToken, setStoredToken } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(() => Boolean(getStoredToken()));

  const refreshProfile = useCallback(async () => {
    const token = getStoredToken();
    if (!token) {
      setUser(null);
      setLoading(false);
      return null;
    }
    try {
      const profile = await userService.getMyProfile();
      setUser(profile);
      return profile;
    } catch {
      clearStoredToken();
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (getStoredToken()) {
      refreshProfile();
    } else {
      setLoading(false);
    }

    const handleUnauthorized = () => {
      clearStoredToken();
      setUser(null);
    };
    window.addEventListener('auth:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('auth:unauthorized', handleUnauthorized);
  }, [refreshProfile]);

  const login = async (credentials) => {
    const authData = await authService.login(credentials);
    setStoredToken(authData.accessToken);
    const profile = await userService.getMyProfile();
    setUser(profile);
    return profile;
  };

  const registerStudent = async (payload) => {
    const authData = await authService.registerStudent(payload);
    setStoredToken(authData.accessToken);
    const profile = await userService.getMyProfile();
    setUser(profile);
    return profile;
  };

  const logout = async () => {
    try {
      if (getStoredToken()) {
        await authService.logout();
      }
    } catch {
      // Clear local session even if token already expired/revoked
    } finally {
      clearStoredToken();
      setUser(null);
    }
  };

  const value = {
    user,
    role: user?.role || null,
    isAuthenticated: Boolean(user && getStoredToken()),
    loading,
    login,
    registerStudent,
    logout,
    refreshProfile
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
