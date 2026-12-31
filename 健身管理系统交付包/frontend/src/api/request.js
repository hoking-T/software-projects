import axios from 'axios';
import { ElMessage } from 'element-plus';

// 统一请求封装：自动携带 token，统一错误提示与 401 处理
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 10000
});

request.interceptors.request.use(config => {
  const token = localStorage.getItem('fitness_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

request.interceptors.response.use(
  res => res.data,
  err => {
    const status = err.response?.status;
    const msg = err.response?.data?.msg || err.message || '请求失败';
    if (status !== 401) {
      ElMessage.error(msg);
    }
    if (status === 401) {
      localStorage.removeItem('fitness_token');
      localStorage.removeItem('fitness_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(err);
  }
);

export default request;
