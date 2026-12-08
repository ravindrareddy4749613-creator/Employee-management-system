import api from './api.js';

export const employeeService = {
  list: async () => (await api.get('/employees')).data,
  me: async () => (await api.get('/employees/me')).data,
  myHistory: async () => (await api.get('/employees/me/history')).data,
  history: async (id) => (await api.get(`/employees/${id}/history`)).data,
  updateMyProfile: async (fullName, phone) => (await api.put('/employees/me', { fullName, phone })).data,
  changeMyPassword: async (currentPassword, newPassword) =>
    api.put('/employees/me/password', { currentPassword, newPassword }),
  create: async (payload) => (await api.post('/employees', payload)).data,
  update: async (id, payload) => (await api.put(`/employees/${id}`, payload)).data,
  remove: async (id) => api.delete(`/employees/${id}`),
  recordPerformance: async (id, score) => api.put(`/employees/${id}/performance`, { score }),
};
