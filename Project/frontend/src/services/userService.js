import api from './api';

export const userService = {
  async getMyProfile() {
    const { data } = await api.get('/api/v1/users/me');
    return data.data;
  },

  async updateMyProfile(payload) {
    const { data } = await api.put('/api/v1/users/me', payload);
    return data.data;
  },

  async listStudents({ batchId, page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (batchId) params.batchId = batchId;
    const { data } = await api.get('/api/v1/users/students', { params });
    return data.data;
  },

  async searchAdminUsers({ role, enabled, search, page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (role) params.role = role;
    if (enabled !== '' && enabled !== undefined && enabled !== null) params.enabled = enabled;
    if (search) params.search = search;
    const { data } = await api.get('/api/v1/admin/users', { params });
    return data.data;
  },

  async createAdmin(payload) {
    const { data } = await api.post('/api/v1/admin/users/admins', payload);
    return data.data;
  },

  async createFaculty(payload) {
    const { data } = await api.post('/api/v1/admin/users/faculty', payload);
    return data.data;
  },

  async createStudent(payload) {
    const { data } = await api.post('/api/v1/admin/users/students', payload);
    return data.data;
  },

  async updateUserByAdmin(id, payload) {
    const { data } = await api.put(`/api/v1/admin/users/${id}`, payload);
    return data.data;
  },

  async updateUserStatus(id, enabled) {
    const { data } = await api.patch(`/api/v1/admin/users/${id}/status`, { enabled });
    return data.data;
  },

  async resetUserPassword(id, payload) {
    const { data } = await api.patch(`/api/v1/admin/users/${id}/password`, payload);
    return data.data;
  },

  async getUserVerificationStatus(id) {
    const { data } = await api.get(`/api/v1/admin/users/${id}/verification`);
    return data.data;
  },

  async resendUserVerification(id) {
    const { data } = await api.post(`/api/v1/admin/users/${id}/verification/resend`);
    return data.data;
  },

  async updateUserVerificationStatus(id, verified) {
    const { data } = await api.patch(`/api/v1/admin/users/${id}/verification`, { verified });
    return data.data;
  },

  async listBatches({ activeOnly, page = 0, size = 50 } = {}) {
    const params = { page, size };
    if (activeOnly !== undefined && activeOnly !== null) params.activeOnly = activeOnly;
    const { data } = await api.get('/api/v1/batches', { params });
    return data.data;
  },

  async createBatch(payload) {
    const { data } = await api.post('/api/v1/batches', payload);
    return data.data;
  },

  async updateBatch(id, payload) {
    const { data } = await api.put(`/api/v1/batches/${id}`, payload);
    return data.data;
  }
};
