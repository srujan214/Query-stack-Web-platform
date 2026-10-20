import { api } from './api';

export const bookmarkService = {
  async toggleBookmark(questionId: number): Promise<{ bookmarked: boolean }> {
    return api.post<{ bookmarked: boolean }>(`/bookmarks/toggle/${questionId}`);
  },
};
