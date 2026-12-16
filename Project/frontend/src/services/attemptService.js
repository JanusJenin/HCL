import api from './api';

export const attemptService = {
  async startAttempt(testId) {
    const { data } = await api.get(`/api/v1/tests/${testId}/start`);
    return data.data;
  },

  async getAttempt(attemptId) {
    const { data } = await api.get(`/api/v1/attempts/${attemptId}`);
    return data.data;
  },

  async resumeAttempt(attemptId) {
    const { data } = await api.get(`/api/v1/attempts/${attemptId}/resume`);
    return data.data;
  },

  async getTimer(attemptId) {
    const { data } = await api.get(`/api/v1/attempts/${attemptId}/timer`);
    return data.data;
  },

  async saveAnswers(attemptId, answers) {
    const { data } = await api.put(`/api/v1/attempts/${attemptId}/answers`, { answers });
    return data.data;
  },

  async markForReview(attemptId, testQuestionId) {
    const { data } = await api.put(`/api/v1/attempts/${attemptId}/questions/${testQuestionId}/review`);
    return data.data;
  },

  async unmarkForReview(attemptId, testQuestionId) {
    const { data } = await api.delete(`/api/v1/attempts/${attemptId}/questions/${testQuestionId}/review`);
    return data.data;
  },

  async submitAttempt(attemptId) {
    const { data } = await api.post(`/api/v1/attempts/${attemptId}/submit`);
    return data.data;
  },

  async getAttemptHistory() {
    const { data } = await api.get('/api/v1/attempts/history');
    return data.data;
  }
};
