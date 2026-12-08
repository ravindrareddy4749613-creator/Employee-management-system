import api from './api.js';

export const dashboardService = {
  admin: async () => (await api.get('/dashboard/admin')).data,
  employee: async () => (await api.get('/dashboard/employee')).data,
};
