import api, { setTokens, clearTokens } from '../api';
import type { AuthResponse, LoginRequest } from '../../types';

export const AuthFacade = {
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/login', credentials);
    setTokens(response.data.accessToken, response.data.refreshToken);
    return response.data;
  },

  logout(): void {
    clearTokens();
  },
};
