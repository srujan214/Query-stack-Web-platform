import { api } from './api';
import { UserProfile, UserSummary, PagedResult } from '../types';

export interface LeaderboardUser {
  id: number;
  username: string;
  displayName: string;
  avatarUrl?: string;
  reputation: number;
  level: number;
  rank: number;
  badgeName?: string;
  answersCount: number;
}

export const userService = {
  async getUserProfile(username: string): Promise<UserProfile> {
    return api.get<UserProfile>(`/users/${username}`);
  },

  async updateProfile(data: { displayName?: string; bio?: string; avatarUrl?: string }): Promise<UserSummary> {
    return api.put<UserSummary>('/users/profile', data);
  },

  async getTopContributors(limit: number = 5): Promise<LeaderboardUser[]> {
    return api.get<LeaderboardUser[]>('/users/contributors/top', { limit });
  },

  async getAllUsers(page: number = 0, size: number = 20): Promise<PagedResult<UserSummary>> {
    return api.get<PagedResult<UserSummary>>('/users', { page, size });
  },
};
