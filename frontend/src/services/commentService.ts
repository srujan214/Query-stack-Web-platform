import { api } from './api';
import { CommentItem } from '../types';

export const commentService = {
  async getQuestionComments(questionId: number): Promise<CommentItem[]> {
    return api.get<CommentItem[]>(`/comments/question/${questionId}`);
  },

  async getAnswerComments(answerId: number): Promise<CommentItem[]> {
    return api.get<CommentItem[]>(`/comments/answer/${answerId}`);
  },

  async addComment(data: {
    targetType: 'QUESTION' | 'ANSWER';
    targetId: number;
    content: string;
    parentCommentId?: number;
  }): Promise<CommentItem> {
    return api.post<CommentItem>('/comments', data);
  },

  async deleteComment(id: number): Promise<void> {
    return api.delete(`/comments/${id}`);
  },
};
