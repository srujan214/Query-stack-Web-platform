import { api } from './api';
import { NotificationItem, PagedResult } from '../types';

export const notificationService = {
  async getNotifications(page: number = 0, size: number = 15): Promise<PagedResult<NotificationItem>> {
    return api.get<PagedResult<NotificationItem>>('/notifications', { page, size });
  },

  async getUnreadCount(): Promise<{ unreadCount: number }> {
    return api.get<{ unreadCount: number }>('/notifications/unread-count');
  },

  async markAsRead(id: number): Promise<void> {
    return api.patch(`/notifications/${id}/read`);
  },

  async markAllAsRead(): Promise<void> {
    return api.patch('/notifications/read-all');
  },
};
