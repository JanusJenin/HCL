import api from './api';

export const testService = {
  async listTests({ keyword, subject, status, page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (keyword) params.keyword = keyword;
    if (subject) params.subject = subject;
    if (status) params.status = status;
    const { data } = await api.get('/api/v1/tests', { params });
    return data.data;
  },

  async getTestById(id) {
    const { data } = await api.get(`/api/v1/tests/${id}`);
    return data.data;
  },

  async createTest(payload) {
    const { data } = await api.post('/api/v1/tests', payload);
    return data.data;
  },

  async updateTest(id, payload) {
    const { data } = await api.put(`/api/v1/tests/${id}`, payload);
    return data.data;
  },

  async deleteDraftTest(id) {
    await api.delete(`/api/v1/tests/${id}`);
  },

  async addSection(testId, payload) {
    const { data } = await api.post(`/api/v1/tests/${testId}/sections`, payload);
    return data.data;
  },

  async deleteSection(testId, sectionId) {
    const { data } = await api.delete(`/api/v1/tests/${testId}/sections/${sectionId}`);
    return data.data;
  },

  async addQuestionsToSection(testId, sectionId, items) {
    const { data } = await api.post(`/api/v1/tests/${testId}/sections/${sectionId}/questions`, items);
    return data.data;
  },

  async addQuestionsByFilter(testId, sectionId, filterPayload) {
    const { data } = await api.post(
      `/api/v1/tests/${testId}/sections/${sectionId}/questions/by-filter`,
      filterPayload
    );
    return data.data;
  },

  async removeQuestion(testId, testQuestionId) {
    const { data } = await api.delete(`/api/v1/tests/${testId}/questions/${testQuestionId}`);
    return data.data;
  },

  async publishTest(testId) {
    const { data } = await api.post(`/api/v1/tests/${testId}/publish`);
    return data.data;
  },

  async closeTest(testId) {
    const { data } = await api.post(`/api/v1/tests/${testId}/close`);
    return data.data;
  },

  async assignTest(testId, payload) {
    const { data } = await api.post(`/api/v1/tests/${testId}/assign`, payload);
    return data.data;
  },

  async getAssignmentsForTest(testId) {
    const { data } = await api.get(`/api/v1/tests/${testId}/assignments`);
    return data.data;
  },

  async removeAssignment(testId, assignmentId) {
    await api.delete(`/api/v1/tests/${testId}/assignments/${assignmentId}`);
  },

  async getMyAssignedTests() {
    const { data } = await api.get('/api/v1/tests/assigned');
    return data.data;
  }
};
