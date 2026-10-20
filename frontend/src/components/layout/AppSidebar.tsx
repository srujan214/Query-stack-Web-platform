import React, { useEffect, useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  Home,
  HelpCircle,
  Compass,
  Users2,
  Sparkles,
  TrendingUp,
  Hash,
  Trophy,
  Bookmark,
  FileEdit,
  Bell,
  User,
  Settings,
  ShieldAlert,
  PlusCircle,
  Zap,
  Award,
  ChevronRight,
  X,
} from 'lucide-react';
import { useAuthStore } from '../../stores/authStore';
import { useUIStore } from '../../stores/uiStore';
import { reputationService, GamificationProgress } from '../../services/reputationService';
import { cn } from '../../lib/utils';

export const AppSidebar: React.FC = () => {
  const { user } = useAuthStore();
  const { isSidebarOpen, setSidebarOpen, openAuthModal } = useUIStore();
  const navigate = useNavigate();

  const [gamification, setGamification] = useState<GamificationProgress | null>(null);

  useEffect(() => {
    if (user) {
      reputationService
        .getMyProgress()
        .then(setGamification)
        .catch(() => {});
    }
  }, [user]);

  const mainNav = [
    { name: 'Home', path: '/', icon: Home },
    { name: 'Questions', path: '/questions', icon: HelpCircle },
    { name: 'Explore', path: '/explore', icon: Compass },
    { name: 'Communities', path: '/communities', icon: Users2 },
    { name: 'AI Assistant', path: '/ai', icon: Sparkles, badge: 'New' },
    { name: 'Trending', path: '/trending', icon: TrendingUp },
    { name: 'Tags', path: '/tags', icon: Hash },
    { name: 'Leaderboard', path: '/leaderboard', icon: Trophy },
  ];

  const personalNav = [
    { name: 'Bookmarks', path: '/bookmarks', icon: Bookmark },
    { name: 'Drafts', path: '/drafts', icon: FileEdit },
    { name: 'Notifications', path: '/notifications', icon: Bell },
    { name: 'My Profile', path: user ? `/users/${user.username}` : '#', icon: User },
    { name: 'Settings', path: '/settings', icon: Settings },
  ];

  if (user?.role === 'ADMIN' || user?.role === 'MODERATOR') {
    personalNav.push({ name: 'Admin Dashboard', path: '/admin', icon: ShieldAlert });
  }

  const handleAskClick = () => {
    if (!user) {
      openAuthModal('login');
    } else {
      navigate('/questions/ask');
    }
  };

  const handleAiClick = () => {
    navigate('/ai');
  };

  const sidebarContent = (
    <div className="flex flex-col h-full bg-[#0B1424] border-r border-[rgba(255,255,255,0.08)] w-64 select-none">
      {/* Brand Header */}
      <div className="flex items-center justify-between px-5 py-4 border-b border-[rgba(255,255,255,0.06)]">
        <NavLink to="/" className="flex items-center space-x-2.5 group">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center shadow-lg shadow-[#6554FF]/25 group-hover:scale-105 transition-transform">
            <Sparkles className="w-5 h-5 text-white" />
          </div>
          <div>
            <span className="font-extrabold text-lg tracking-tight bg-gradient-to-r from-white via-[#F5F8FF] to-[#94A3B8] bg-clip-text text-transparent">
              Query<span className="text-[#318BFF]">Stack</span>
            </span>
            <span className="block text-[10px] text-muted-dark tracking-wider uppercase font-semibold">
              v1.0 Community
            </span>
          </div>
        </NavLink>

        {/* Mobile close button */}
        <button
          onClick={() => setSidebarOpen(false)}
          className="lg:hidden p-1.5 rounded-lg text-muted hover:text-white hover:bg-[#101C30]"
        >
          <X className="w-5 h-5" />
        </button>
      </div>

      {/* Scrollable Nav Area */}
      <div className="flex-1 overflow-y-auto px-3 py-4 space-y-6">
        {/* Action Buttons */}
        <div className="space-y-2 px-1">
          <button
            onClick={handleAskClick}
            className="w-full flex items-center justify-center space-x-2 py-2.5 px-4 rounded-xl btn-primary-gradient font-medium text-sm text-white shadow-md hover:shadow-primary/30 transition-all active:scale-[0.98]"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Ask Question</span>
          </button>

          <button
            onClick={handleAiClick}
            className="w-full flex items-center justify-center space-x-2 py-2 px-4 rounded-xl btn-ai-gradient font-medium text-xs text-[#F5F8FF] transition-all hover:border-primary/60"
          >
            <Zap className="w-3.5 h-3.5 text-[#318BFF]" />
            <span>Ask AI Copilot</span>
          </button>
        </div>

        {/* Main Navigation */}
        <div>
          <p className="px-3 text-[11px] font-semibold text-muted tracking-wider uppercase mb-1.5">
            Feeds & Explore
          </p>
          <nav className="space-y-0.5">
            {mainNav.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.path}
                  to={item.path}
                  end={item.path === '/'}
                  onClick={() => setSidebarOpen(false)}
                  className={({ isActive }) =>
                    cn(
                      'flex items-center justify-between px-3 py-2 rounded-lg text-sm font-medium transition-all',
                      isActive
                        ? 'bg-[#101C30] text-white border-l-2 border-[#6554FF] shadow-sm font-semibold'
                        : 'text-muted hover:text-[#F5F8FF] hover:bg-[#101C30]/50'
                    )
                  }
                >
                  <div className="flex items-center space-x-3">
                    <Icon className="w-4 h-4 text-[#8B7EFF]" />
                    <span>{item.name}</span>
                  </div>
                  {item.badge && (
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded-full bg-primary/20 text-[#8B7EFF] border border-primary/30">
                      {item.badge}
                    </span>
                  )}
                </NavLink>
              );
            })}
          </nav>
        </div>

        {/* Personal Navigation */}
        <div>
          <p className="px-3 text-[11px] font-semibold text-muted tracking-wider uppercase mb-1.5">
            Personal Workspace
          </p>
          <nav className="space-y-0.5">
            {personalNav.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.name}
                  to={item.path}
                  onClick={(e) => {
                    if (!user) {
                      e.preventDefault();
                      openAuthModal('login');
                    } else {
                      setSidebarOpen(false);
                    }
                  }}
                  className={({ isActive }) =>
                    cn(
                      'flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-all',
                      isActive
                        ? 'bg-[#101C30] text-white border-l-2 border-[#6554FF]'
                        : 'text-muted hover:text-[#F5F8FF] hover:bg-[#101C30]/50'
                    )
                  }
                >
                  <Icon className="w-4 h-4 text-muted-dark" />
                  <span>{item.name}</span>
                </NavLink>
              );
            })}
          </nav>
        </div>

        {/* Gamification Widget */}
        <div className="mx-1 p-3.5 rounded-xl bg-gradient-to-br from-[#101C30] to-[#0A1220] border border-[rgba(255,255,255,0.08)] shadow-inner">
          <div className="flex items-center justify-between mb-2">
            <div className="flex items-center space-x-2">
              <div className="w-7 h-7 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#00D4A4] flex items-center justify-center text-xs font-bold text-white shadow-sm">
                {user ? user.displayName?.charAt(0).toUpperCase() || user.username?.charAt(0).toUpperCase() : 'S'}
              </div>
              <div>
                <p className="text-xs font-semibold text-white leading-tight">
                  {user ? user.displayName || user.username : 'Srujan'}
                </p>
                <p className="text-[10px] text-[#00D4A4] font-medium flex items-center gap-1">
                  <Award className="w-3 h-3 inline" />
                  Level {gamification ? gamification.level : user?.level || 12} • Staff Eng
                </p>
              </div>
            </div>
            <span className="text-[11px] font-bold text-[#8B7EFF]">
              {gamification ? `${gamification.currentXp} XP` : '560 XP'}
            </span>
          </div>

          {/* XP Progress Bar */}
          <div className="w-full bg-[#060B16] rounded-full h-1.5 overflow-hidden my-2 border border-white/5">
            <div
              className="bg-gradient-to-r from-[#6554FF] via-[#318BFF] to-[#00D4A4] h-full rounded-full transition-all duration-500"
              style={{
                width: `${gamification ? Math.min(100, Math.max(10, gamification.progressPercent)) : 75}%`,
              }}
            />
          </div>
          <div className="flex justify-between items-center text-[10px] text-muted-dark">
            <span>Progress to Next Tier</span>
            <span>{gamification ? `${gamification.xpNeededForNextLevel} XP needed` : '40 XP to Level 13'}</span>
          </div>

          {/* Badges icons */}
          <div className="flex items-center gap-1.5 mt-2.5 pt-2 border-t border-white/5">
            <span className="text-[10px] text-muted">Badges:</span>
            <div className="flex gap-1 text-xs">
              <span title="Early Adopter">🚀</span>
              <span title="Code Master">💻</span>
              <span title="Solution Provider">⭐</span>
              <span title="Top 1% Contributor">🏆</span>
            </div>
          </div>
        </div>

        {/* Pro Teaser */}
        <div className="mx-1 p-3 rounded-xl bg-gradient-to-br from-[#161B33]/60 to-[#0B1424] border border-[#6554FF]/30">
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <div className="flex items-center space-x-1.5 text-xs font-semibold text-white">
                <Sparkles className="w-3.5 h-3.5 text-[#318BFF]" />
                <span>QueryStack Pro</span>
              </div>
              <p className="text-[11px] text-muted leading-tight">
                Deep architectural AI & private teams.
              </p>
            </div>
          </div>
          <button
            onClick={() => navigate('/pricing')}
            className="mt-2.5 w-full py-1 text-center text-[11px] font-medium rounded-lg bg-white/5 hover:bg-white/10 text-white transition-colors flex items-center justify-center space-x-1 border border-white/10"
          >
            <span>Explore Pro</span>
            <ChevronRight className="w-3 h-3 text-muted" />
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop Persistent Sidebar */}
      <aside className="hidden lg:flex fixed top-0 left-0 bottom-0 z-30">
        {sidebarContent}
      </aside>

      {/* Mobile Drawer */}
      {isSidebarOpen && (
        <div className="lg:hidden fixed inset-0 z-50 flex">
          <div
            className="fixed inset-0 bg-black/70 backdrop-blur-sm"
            onClick={() => setSidebarOpen(false)}
          />
          <div className="relative z-10 animate-in slide-in-from-left duration-200">
            {sidebarContent}
          </div>
        </div>
      )}
    </>
  );
};
