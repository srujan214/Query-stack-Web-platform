import { api } from './api';
import { PagedResult, ReportItem } from '../types';

export interface OverviewStats {
  totalUsers: number;
  totalQuestions: number;
  totalAnswers: number;
  totalCommunities: number;
  openReports: number;
  answeredRatio: number;
  dailyActiveUsers: number;
  questionsTimeline: { date: string; count: number }[];
  categoryDistribution: { name: string; count: number }[];
}

export const adminService = {
  async getOverviewStats(): Promise<OverviewStats> {
    return api.get<OverviewStats>('/admin/overview');
  },
};

export const moderationService = {
  async submitReport(data: {
    targetType: 'QUESTION' | 'ANSWER' | 'COMMENT';
    targetId: number;
    reason: string;
    details?: string;
  }): Promise<ReportItem> {
    return api.post<ReportItem>('/moderation/reports', data);
  },

  async getReports(status?: string, page: number = 0, size: number = 20): Promise<PagedResult<ReportItem>> {
    return api.get<PagedResult<ReportItem>>('/moderation/reports', { status, page, size });
  },

  async resolveReport(data: {
    reportId: number;
    action: 'DISMISS' | 'WARN_USER' | 'DELETE_CONTENT' | 'BAN_USER';
    reason: string;
  }): Promise<ReportItem> {
    return api.post<ReportItem>('/moderation/reports/resolve', data);
  },
};
