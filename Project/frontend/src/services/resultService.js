import api from './api';

export const resultService = {
  async evaluateAttempt(attemptId) {
    const { data } = await api.post(`/api/v1/attempts/${attemptId}/evaluate`);
    return data.data;
  },

  async bulkEvaluateTest(testId) {
    const { data } = await api.post(`/api/v1/tests/${testId}/evaluate`);
    return data.data;
  },

  async searchResults({ testId, studentId, batchId, passed, published, page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (testId) params.testId = testId;
    if (studentId) params.studentId = studentId;
    if (batchId) params.batchId = batchId;
    if (passed !== '' && passed !== undefined && passed !== null) params.passed = passed;
    if (published !== '' && published !== undefined && published !== null) params.published = published;
    const { data } = await api.get('/api/v1/results', { params });
    return data.data;
  },

  async getTestResults(testId, { batchId, passed, published, page = 0, size = 20 } = {}) {
    const params = { page, size };
    if (batchId) params.batchId = batchId;
    if (passed !== '' && passed !== undefined && passed !== null) params.passed = passed;
    if (published !== '' && published !== undefined && published !== null) params.published = published;
    const { data } = await api.get(`/api/v1/tests/${testId}/results`, { params });
    return data.data;
  },

  async getResultDetailForStaff(resultId) {
    const { data } = await api.get(`/api/v1/results/${resultId}`);
    return data.data;
  },

  async publishTestResults(testId) {
    const { data } = await api.post(`/api/v1/tests/${testId}/results/publish`);
    return data.data;
  },

  async getMyPublishedResults({ page = 0, size = 20 } = {}) {
    const { data } = await api.get('/api/v1/results/my', { params: { page, size } });
    return data.data;
  },

  async getMyResultDetail(resultId) {
    const { data } = await api.get(`/api/v1/results/my/${resultId}`);
    return data.data;
  },

  async getMyResultByAttempt(attemptId) {
    const { data } = await api.get(`/api/v1/results/my/attempt/${attemptId}`);
    return data.data;
  },

  async getTestAnalytics(testId) {
    const { data } = await api.get(`/api/v1/tests/${testId}/analytics`);
    return data.data;
  },

  async getToppers(testId, { page = 0, size = 10 } = {}) {
    const { data } = await api.get(`/api/v1/tests/${testId}/analytics/toppers`, { params: { page, size } });
    return data.data;
  },

  async getSectionAnalytics(testId) {
    const { data } = await api.get(`/api/v1/tests/${testId}/analytics/sections`);
    return data.data;
  },

  async getQuestionDifficulty(testId) {
    const { data } = await api.get(`/api/v1/tests/${testId}/analytics/questions`);
    return data.data;
  },

  async downloadCsvReport(testId, type) {
    const response = await api.get(`/api/v1/tests/${testId}/analytics/export/${type}`, {
      responseType: 'blob'
    });
    const disposition = response.headers?.['content-disposition'] || '';
    const match = disposition.match(/filename="?([^"]+)"?/i);
    const filename = match ? match[1] : `test-${testId}-${type}.csv`;
    return { blob: response.data, filename };
  }
};
