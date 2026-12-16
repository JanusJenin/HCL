import api from './api';

export const questionService = {
  async searchQuestions({ keyword, questionType, difficulty, subject, tag, activeOnly = true, page = 0, size = 20 } = {}) {
    const params = { activeOnly, page, size };
    if (keyword) params.keyword = keyword;
    if (questionType) params.questionType = questionType;
    if (difficulty) params.difficulty = difficulty;
    if (subject) params.subject = subject;
    if (tag) params.tag = tag;
    const { data } = await api.get('/api/v1/questions', { params });
    return data.data;
  },

  async getQuestionById(id) {
    const { data } = await api.get(`/api/v1/questions/${id}`);
    return data.data;
  },

  async createQuestion(payload) {
    const { data } = await api.post('/api/v1/questions', payload);
    return data.data;
  },

  async updateQuestion(id, payload) {
    const { data } = await api.put(`/api/v1/questions/${id}`, payload);
    return data.data;
  },

  async deleteQuestion(id) {
    await api.delete(`/api/v1/questions/${id}`);
  },

  async importCsv(file) {
    const formData = new FormData();
    formData.append('file', file);
    const { data } = await api.post('/api/v1/questions/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    return data.data;
  }
};
