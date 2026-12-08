import api from './api.js';

export const holidayService = {
  list: async () => (await api.get('/holidays')).data,
  create: async (payload) => (await api.post('/holidays', payload)).data,
  update: async (id, payload) => (await api.put(`/holidays/${id}`, payload)).data,
  remove: async (id) => api.delete(`/holidays/${id}`),
};
