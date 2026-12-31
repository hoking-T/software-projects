import { defineStore } from 'pinia';
import request from '../api/request';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('fitness_token') || '',
    user: JSON.parse(localStorage.getItem('fitness_user') || 'null')
  }),
  getters: {
    isLoggedIn: s => !!s.token,
    role: s => s.user?.role || '',
    roleText: s => ({ ADMIN: '管理员', COACH: '教练', MEMBER: '会员' }[s.user?.role] || '访客')
  },
  actions: {
    async login(form) {
      const res = await request.post('/auth/login', form);
      // res = { code, msg, data: { token, username, realName, role } }
      this.token = res.data.token;
      this.user = res.data;
      localStorage.setItem('fitness_token', this.token);
      localStorage.setItem('fitness_user', JSON.stringify(this.user));
      return res.data;
    },
    logout() {
      this.token = '';
      this.user = null;
      localStorage.removeItem('fitness_token');
      localStorage.removeItem('fitness_user');
    }
  }
});
