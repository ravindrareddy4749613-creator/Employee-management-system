import api from './api.js';

export const leaveService = {
  all: async () => (await api.get('/leaves')).data,
  mine: async () => (await api.get('/leaves/my')).data,
  apply: async (payload) => (await api.post('/leaves', payload)).data,
  decide: async (id, status) => (await api.put(`/leaves/${id}/status`, { status })).data,
  cancel: async (id) => (await api.put(`/leaves/${id}/cancel`)).data,
  remove: async (id) => api.delete(`/leaves/${id}`),
};
