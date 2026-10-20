import { create } from 'zustand';
import { UserProfile } from '../types';
import { authService } from '../services/authService';
import { userService } from '../services/userService';

interface AuthState {
  user: UserProfile | null;
  token: string | null;
  isLoading: boolean;
  error: string | null;
  login: (identifier: string, password: string) => Promise<void>;
  loginDemo: (type: 'srujan' | 'admin') => Promise<void>;
  register: (data: { username: string; email: string; password: string; displayName?: string }) => Promise<void>;
  logout: () => Promise<void>;
  fetchCurrentUser: () => Promise<void>;
  updateProfile: (data: { displayName?: string; bio?: string; avatarUrl?: string }) => Promise<void>;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  token: localStorage.getItem('querystack_token'),
  isLoading: false,
  error: null,

  login: async (identifier, password) => {
    set({ isLoading: true, error: null });
    try {
      const res = await authService.login({ identifier, password });
      set({ user: res.user, token: res.token, isLoading: false });
    } catch (err: any) {
      set({ error: err.message || 'Login failed', isLoading: false });
      throw err;
    }
  },

  loginDemo: async (type) => {
    const creds = type === 'admin'
      ? { identifier: 'admin', password: 'Password123!' }
      : { identifier: 'srujan', password: 'Password123!' };
    return get().login(creds.identifier, creds.password);
  },

  register: async (data) => {
    set({ isLoading: true, error: null });
    try {
      const res = await authService.register(data);
      set({ user: res.user, token: res.token, isLoading: false });
    } catch (err: any) {
      set({ error: err.message || 'Registration failed', isLoading: false });
      throw err;
    }
  },

  logout: async () => {
    try {
      await authService.logout();
    } catch {
      // ignore
    } finally {
      set({ user: null, token: null, error: null });
    }
  },

  fetchCurrentUser: async () => {
    const token = localStorage.getItem('querystack_token');
    if (!token) return;
    set({ isLoading: true });
    try {
      const user = await authService.getCurrentUser();
      set({ user, isLoading: false });
    } catch (err) {
      set({ user: null, token: null, isLoading: false });
    }
  },

  updateProfile: async (data) => {
    set({ isLoading: true });
    try {
      await userService.updateProfile(data);
      if (get().user) {
        set({
          user: {
            ...get().user!,
            displayName: data.displayName || get().user!.displayName,
            bio: data.bio !== undefined ? data.bio : get().user!.bio,
            avatarUrl: data.avatarUrl || get().user!.avatarUrl,
          },
          isLoading: false,
        });
      }
    } catch (err: any) {
      set({ error: err.message, isLoading: false });
      throw err;
    }
  },
}));
