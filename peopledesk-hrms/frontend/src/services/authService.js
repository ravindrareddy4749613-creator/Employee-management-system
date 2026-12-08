import api from './api.js';

export const authService = {
  login: async (email, password) => (await api.post('/auth/login', { email, password })).data,
};
