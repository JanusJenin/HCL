import api from './api';

export const authService = {
  async login(credentials) {
    const { data } = await api.post('/api/v1/auth/login', credentials);
    return data.data;
  },

  async registerStudent(payload) {
    const { data } = await api.post('/api/v1/auth/register', payload);
    return data.data;
  },

  async logout() {
    const { data } = await api.post('/api/v1/auth/logout');
    return data;
  },

  async changePassword(payload) {
    const { data } = await api.post('/api/v1/auth/change-password', payload);
    return data;
  }
};
