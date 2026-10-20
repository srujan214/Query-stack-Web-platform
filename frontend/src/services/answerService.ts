import { api } from './api';
import { AnswerItem } from '../types';

export const answerService = {
  async getAnswersForQuestion(questionId: number, sortBy: string = 'accepted'): Promise<AnswerItem[]> {
    return api.get<AnswerItem[]>(`/answers/question/${questionId}`, { sortBy });
  },

  async createAnswer(questionId: number, content: string): Promise<AnswerItem> {
    return api.post<AnswerItem>(`/answers/question/${questionId}`, { content });
  },

  async updateAnswer(id: number, content: string): Promise<AnswerItem> {
    return api.put<AnswerItem>(`/answers/${id}`, { content });
  },

  async deleteAnswer(id: number): Promise<void> {
    return api.delete(`/answers/${id}`);
  },

  async acceptAnswer(id: number): Promise<AnswerItem> {
    return api.post<AnswerItem>(`/answers/${id}/accept`);
  },
};
