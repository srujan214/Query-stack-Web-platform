import { api } from './api';

export interface VoteResult {
  targetType: 'QUESTION' | 'ANSWER';
  targetId: number;
  totalVotes: number;
  userVote: number;
}

export const voteService = {
  async castVote(targetType: 'QUESTION' | 'ANSWER', targetId: number, voteType: 1 | -1 | 0): Promise<VoteResult> {
    return api.post<VoteResult>('/votes', { targetType, targetId, voteType });
  },
};
