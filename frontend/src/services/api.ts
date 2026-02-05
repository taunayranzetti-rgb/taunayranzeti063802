import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios';

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

let accessToken: string | null = localStorage.getItem('accessToken');
let refreshToken: string | null = localStorage.getItem('refreshToken');

export const setTokens = (access: string, refresh: string) => {
  accessToken = access;
  refreshToken = refresh;
  localStorage.setItem('accessToken', access);
  localStorage.setItem('refreshToken', refresh);
};

export const clearTokens = () => {
  accessToken = null;
  refreshToken = null;
  localStorage.removeItem('accessToken');
  localStorage.removeItem('refreshToken');
};

export const getAccessToken = () => accessToken;

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

const redirectToLogin = () => {
  clearTokens();
  localStorage.removeItem('username');
  window.location.href = '/login';
};

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };
    const status = error.response?.status;

    // Handle 403 Forbidden - redirect to login
    if (status === 403) {
      redirectToLogin();
      return Promise.reject(error);
    }

    // Handle 401 Unauthorized
    if (status === 401) {
      // Try to refresh token if available and not already retried
      if (!originalRequest._retry && refreshToken) {
        originalRequest._retry = true;

        try {
          const response = await axios.post('/api/v1/auth/refresh', {
            refreshToken: refreshToken,
          });

          const { accessToken: newAccess } = response.data;
          accessToken = newAccess;
          localStorage.setItem('accessToken', newAccess);

          originalRequest.headers.Authorization = `Bearer ${newAccess}`;
          return api(originalRequest);
        } catch {
          redirectToLogin();
          return Promise.reject(error);
        }
      }

      // No refresh token or already retried - redirect to login
      redirectToLogin();
      return Promise.reject(error);
    }

    return Promise.reject(error);
  }
);

export default api;
