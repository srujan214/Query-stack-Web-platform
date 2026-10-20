import { api } from './api';
import { TagItem, PagedResult } from '../types';

export const tagService = {
  async getTrendingTags(limit: number = 10): Promise<TagItem[]> {
    return api.get<TagItem[]>('/tags/trending', { limit });
  },

  async getAllTags(page: number = 0, size: number = 30): Promise<PagedResult<TagItem>> {
    return api.get<PagedResult<TagItem>>('/tags', { page, size });
  },

  async getTagByName(name: string): Promise<TagItem> {
    return api.get<TagItem>(`/tags/${name}`);
  },

  async createTag(data: { name: string; description?: string }): Promise<TagItem> {
    return api.post<TagItem>('/tags', data);
  },
};
