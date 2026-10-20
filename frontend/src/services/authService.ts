import { api, setAuthToken } from './api';
import { UserProfile, AuthResponse } from '../types';

export const authService = {
  async register(data: { username: string; email: string; password: string; displayName?: string }): Promise<AuthResponse> {
    const res = await api.post<AuthResponse>('/auth/register', data);
    if (res.token) {
      setAuthToken(res.token);
    }
    return res;
  },

  async login(data: { identifier: string; password: string }): Promise<AuthResponse> {
    const res = await api.post<AuthResponse>('/auth/login', data);
    if (res.token) {
      setAuthToken(res.token);
    }
    return res;
  },

  async getCurrentUser(): Promise<UserProfile> {
    return api.get<UserProfile>('/auth/me');
  },

  async logout(): Promise<void> {
    try {
      await api.post('/auth/logout');
    } finally {
      setAuthToken(null);
    }
  },

  async verifyEmail(token: string): Promise<string> {
    return api.post<string>('/auth/verify-email', { token });
  },

  async forgotPassword(email: string): Promise<string> {
    return api.post<string>('/auth/forgot-password', { email });
  },

  async resetPassword(token: string, newPassword: string): Promise<string> {
    return api.post<string>('/auth/reset-password', { token, newPassword });
  },
};
