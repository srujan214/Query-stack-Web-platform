import { api } from './api';
import { QuestionSummary, QuestionDetail, PagedResult } from '../types';

export interface QuestionFilterParams {
  feed?: 'hot' | 'new' | 'top' | 'unanswered' | 'following' | 'for-you';
  tag?: string;
  community?: string;
  search?: string;
  page?: number;
  size?: number;
}

export interface CreateQuestionPayload {
  title: string;
  content: string;
  tags: string[];
  communityId?: number;
}

export interface UpdateQuestionPayload {
  title: string;
  content: string;
  tags?: string[];
}

export interface QuestionDraftPayload {
  title?: string;
  content?: string;
  tags?: string[];
  communityId?: number;
}

export const questionService = {
  async getQuestions(params: QuestionFilterParams = {}): Promise<PagedResult<QuestionSummary>> {
    return api.get<PagedResult<QuestionSummary>>('/questions', params);
  },

  async getQuestionBySlug(slug: string): Promise<QuestionDetail> {
    return api.get<QuestionDetail>(`/questions/${slug}`);
  },

  async createQuestion(payload: CreateQuestionPayload): Promise<QuestionDetail> {
    return api.post<QuestionDetail>('/questions', payload);
  },

  async updateQuestion(id: number, payload: UpdateQuestionPayload): Promise<QuestionDetail> {
    return api.put<QuestionDetail>(`/questions/${id}`, payload);
  },

  async deleteQuestion(id: number): Promise<void> {
    return api.delete(`/questions/${id}`);
  },

  async saveDraft(draft: QuestionDraftPayload): Promise<void> {
    return api.post('/questions/drafts', draft);
  },

  async getDraft(): Promise<QuestionDraftPayload | null> {
    try {
      return await api.get<QuestionDraftPayload>('/questions/drafts');
    } catch {
      return null;
    }
  },
};
