import { api } from './api';
import { QuestionSummary, TagItem, UserSummary, CommunitySummary } from '../types';

export interface SearchResults {
  query: string;
  questions: QuestionSummary[];
  tags: TagItem[];
  users: UserSummary[];
  communities: CommunitySummary[];
  totalMatches: number;
}

export const searchService = {
  async search(query: string, limit: number = 10): Promise<SearchResults> {
    if (!query || !query.trim()) {
      return {
        query: '',
        questions: [],
        tags: [],
        users: [],
        communities: [],
        totalMatches: 0,
      };
    }
    return api.get<SearchResults>('/search', { q: query, limit });
  },
};
