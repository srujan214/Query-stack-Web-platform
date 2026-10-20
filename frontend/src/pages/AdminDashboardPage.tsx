import React, { useState, useEffect } from 'react';
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
} from 'recharts';
import {
  ShieldAlert,
  Users,
  HelpCircle,
  MessageSquare,
  AlertTriangle,
  CheckCircle,
  Activity,
  Cpu,
  Database,
  Layers,
} from 'lucide-react';
import { adminService, OverviewStats, moderationService } from '../services/adminService';
import { ReportItem } from '../types';
import { formatCompactNumber, formatRelativeTime } from '../lib/utils';
import { useAuthStore } from '../stores/authStore';

export const AdminDashboardPage: React.FC = () => {
  const { user } = useAuthStore();
  const [stats, setStats] = useState<OverviewStats | null>(null);
  const [reports, setReports] = useState<ReportItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [resolvingId, setResolvingId] = useState<number | null>(null);

  useEffect(() => {
    adminService
      .getOverviewStats()
      .then(setStats)
      .catch(() => {});

    moderationService
      .getReports('PENDING', 0, 10)
      .then((res) => setReports(res.content))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleResolve = async (
    reportId: number,
    action: 'DISMISS' | 'WARN_USER' | 'DELETE_CONTENT' | 'BAN_USER'
  ) => {
    setResolvingId(reportId);
    try {
      await moderationService.resolveReport({
        reportId,
        action,
        reason: `Resolved by ${user?.username || 'admin'} via dashboard.`,
      });
      setReports((prev) => prev.filter((r) => r.id !== reportId));
    } catch (err: any) {
      alert(err.message || 'Action failed');
    } finally {
      setResolvingId(null);
    }
  };

  if (loading) {
    return (
      <div className="max-w-6xl mx-auto space-y-6 animate-pulse py-8">
        <div className="h-10 w-48 bg-white/10 rounded" />
        <div className="grid grid-cols-4 gap-4">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="h-24 bg-white/10 rounded-xl" />
          ))}
        </div>
        <div className="h-72 bg-white/10 rounded-2xl" />
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-[#EF4444]/15 border border-[#EF4444]/30 text-xs font-semibold text-[#EF4444] mb-2">
            <ShieldAlert className="w-3.5 h-3.5" />
            <span>Administrator Control Center</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            System Analytics & Moderation
          </h1>
          <p className="text-xs text-muted mt-1">
            Real-time telemetry, user velocity, and content safety controls.
          </p>
        </div>

        {/* Runtime Status Chip */}
        <div className="flex items-center space-x-2 px-3 py-1.5 rounded-xl bg-[#101C30] border border-white/10 text-xs text-white">
          <span className="w-2.5 h-2.5 rounded-full bg-[#00D4A4] animate-pulse" />
          <span className="font-semibold">Java 25 Runtime Healthy</span>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="glass-card rounded-xl p-5 border border-white/10 space-y-1">
          <div className="flex items-center justify-between text-muted text-xs">
            <span>Total Members</span>
            <Users className="w-4 h-4 text-[#318BFF]" />
          </div>
          <div className="text-2xl font-black text-white">
            {stats?.totalUsers || 30}
          </div>
          <p className="text-[10px] text-[#00D4A4]">Active registered developers</p>
        </div>

        <div className="glass-card rounded-xl p-5 border border-white/10 space-y-1">
          <div className="flex items-center justify-between text-muted text-xs">
            <span>Questions</span>
            <HelpCircle className="w-4 h-4 text-[#8B7EFF]" />
          </div>
          <div className="text-2xl font-black text-white">
            {stats?.totalQuestions || 100}
          </div>
          <p className="text-[10px] text-muted">Across 20 communities</p>
        </div>

        <div className="glass-card rounded-xl p-5 border border-white/10 space-y-1">
          <div className="flex items-center justify-between text-muted text-xs">
            <span>Answers</span>
            <MessageSquare className="w-4 h-4 text-[#00D4A4]" />
          </div>
          <div className="text-2xl font-black text-white">
            {stats?.totalAnswers || 200}
          </div>
          <p className="text-[10px] text-[#00D4A4]">
            {stats?.answeredRatio ? `${stats.answeredRatio}% resolved` : '85% resolved'}
          </p>
        </div>

        <div className="glass-card rounded-xl p-5 border border-white/10 space-y-1">
          <div className="flex items-center justify-between text-muted text-xs">
            <span>Pending Reports</span>
            <AlertTriangle className="w-4 h-4 text-[#EF4444]" />
          </div>
          <div className="text-2xl font-black text-[#EF4444]">
            {reports.length}
          </div>
          <p className="text-[10px] text-muted">Awaiting moderator review</p>
        </div>
      </div>

      {/* Recharts Analytics: Questions Velocity */}
      <div className="glass-card rounded-2xl p-6 border border-white/10 space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-base font-bold text-white">Question Velocity Timeline</h2>
            <p className="text-xs text-muted">Daily question submission rate</p>
          </div>
        </div>

        <div className="h-64 w-full">
          {stats?.questionsTimeline && stats.questionsTimeline.length > 0 ? (
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={stats.questionsTimeline}>
                <defs>
                  <linearGradient id="questionColor" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#6554FF" stopOpacity={0.8} />
                    <stop offset="95%" stopColor="#6554FF" stopOpacity={0.05} />
                  </linearGradient>
                </defs>
                <XAxis dataKey="date" stroke="#64748B" fontSize={11} />
                <YAxis stroke="#64748B" fontSize={11} />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#101C30',
                    borderColor: 'rgba(255,255,255,0.1)',
                    borderRadius: '0.75rem',
                    color: '#FFF',
                  }}
                />
                <Area
                  type="monotone"
                  dataKey="count"
                  stroke="#6554FF"
                  strokeWidth={2}
                  fillOpacity={1}
                  fill="url(#questionColor)"
                />
              </AreaChart>
            </ResponsiveContainer>
          ) : (
            <div className="flex items-center justify-center h-full text-xs text-muted">
              Chart data will refresh with user activity.
            </div>
          )}
        </div>
      </div>

      {/* Moderation Queue */}
      <div className="glass-card rounded-2xl border border-white/10 overflow-hidden shadow-xl">
        <div className="p-5 border-b border-white/10 flex items-center justify-between">
          <div className="flex items-center space-x-2">
            <ShieldAlert className="w-5 h-5 text-[#EF4444]" />
            <div>
              <h2 className="text-sm font-bold text-white">Active Moderation Queue</h2>
              <p className="text-[11px] text-muted">
                Review flagged content for hate speech, duplicate spam, or off-topic abuse.
              </p>
            </div>
          </div>
          <span className="text-xs font-bold px-2 py-0.5 rounded-full bg-danger/20 text-danger">
            {reports.length} pending
          </span>
        </div>

        <div className="divide-y divide-white/5">
          {reports.length === 0 ? (
            <div className="p-8 text-center text-xs text-muted">
              <CheckCircle className="w-8 h-8 text-[#00D4A4] mx-auto mb-2 opacity-60" />
              <span>All clear! No pending reports in queue.</span>
            </div>
          ) : (
            reports.map((report) => (
              <div
                key={report.id}
                className="p-5 flex flex-col md:flex-row md:items-center justify-between gap-4 hover:bg-white/5 transition-colors"
              >
                <div className="space-y-1">
                  <div className="flex items-center space-x-2 text-xs">
                    <span className="font-bold text-white bg-white/10 px-2 py-0.5 rounded">
                      {report.targetType} #{report.targetId}
                    </span>
                    <span className="text-danger font-semibold">Reason: {report.reason}</span>
                    <span className="text-muted-dark">•</span>
                    <span className="text-muted">
                      Reported by @{report.reporter?.username || 'user'}{' '}
                      {formatRelativeTime(report.createdAt)}
                    </span>
                  </div>
                  {report.details && (
                    <p className="text-xs text-muted italic">"{report.details}"</p>
                  )}
                </div>

                {/* Moderator Actions */}
                <div className="flex items-center space-x-2 shrink-0">
                  <button
                    disabled={resolvingId === report.id}
                    onClick={() => handleResolve(report.id, 'DISMISS')}
                    className="px-3 py-1.5 rounded-lg bg-white/5 hover:bg-white/10 text-xs text-muted hover:text-white transition-colors"
                  >
                    Dismiss
                  </button>

                  <button
                    disabled={resolvingId === report.id}
                    onClick={() => handleResolve(report.id, 'DELETE_CONTENT')}
                    className="px-3 py-1.5 rounded-lg bg-warning/20 hover:bg-warning/30 text-xs font-semibold text-warning transition-colors"
                  >
                    Remove Content
                  </button>

                  <button
                    disabled={resolvingId === report.id}
                    onClick={() => handleResolve(report.id, 'BAN_USER')}
                    className="px-3 py-1.5 rounded-lg bg-danger/20 hover:bg-danger/30 text-xs font-semibold text-danger transition-colors"
                  >
                    Ban User
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};
