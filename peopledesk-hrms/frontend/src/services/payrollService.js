import api from './api.js';

export const payrollService = {
  forMonth: async (month) => (await api.get('/payroll', { params: { month } })).data,
  mine: async () => (await api.get('/payroll/my')).data,
  update: async (id, payload) => (await api.put(`/payroll/${id}`, payload)).data,
  markPaid: async (id) => (await api.patch(`/payroll/${id}/pay`)).data,
  remove: async (id) => api.delete(`/payroll/${id}`),
  generate: async (month) => (await api.post('/payroll/generate', null, { params: { month } })).data,
};
