import { api } from './api';
import { CommunitySummary, PagedResult } from '../types';

export const communityService = {
  async getRecommended(limit: number = 5): Promise<CommunitySummary[]> {
    return api.get<CommunitySummary[]>('/communities/recommended', { limit });
  },

  async getAllCommunities(page: number = 0, size: number = 20): Promise<PagedResult<CommunitySummary>> {
    return api.get<PagedResult<CommunitySummary>>('/communities', { page, size });
  },

  async getCommunityBySlug(slug: string): Promise<CommunitySummary> {
    return api.get<CommunitySummary>(`/communities/${slug}`);
  },

  async createCommunity(data: { name: string; description: string; iconUrl?: string }): Promise<CommunitySummary> {
    return api.post<CommunitySummary>('/communities', data);
  },

  async joinCommunity(id: number): Promise<void> {
    return api.post(`/communities/${id}/join`);
  },

  async leaveCommunity(id: number): Promise<void> {
    return api.post(`/communities/${id}/leave`);
  },
};
