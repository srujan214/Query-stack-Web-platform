import { api } from './api';
import { PagedResult, ReputationTransactionItem } from '../types';

export interface GamificationProgress {
  level: number;
  levelTitle: string;
  currentXp: number;
  nextLevelXp: number;
  xpInCurrentLevel: number;
  xpNeededForNextLevel: number;
  progressPercent: number;
  reputation: number;
  streakDays: number;
  badges: {
    id: number;
    name: string;
    description: string;
    icon: string;
    category: string;
    earnedAt: string;
  }[];
}

export const reputationService = {
  async getMyProgress(): Promise<GamificationProgress> {
    return api.get<GamificationProgress>('/reputation/progress');
  },

  async getUserProgress(userId: number): Promise<GamificationProgress> {
    return api.get<GamificationProgress>(`/reputation/progress/${userId}`);
  },

  async getLedger(page: number = 0, size: number = 20): Promise<PagedResult<ReputationTransactionItem>> {
    return api.get<PagedResult<ReputationTransactionItem>>('/reputation/ledger', { page, size });
  },
};
