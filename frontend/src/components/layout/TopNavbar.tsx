import React, { useState, useEffect, useRef } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import {
  Search,
  Bell,
  Menu,
  Moon,
  Plus,
  LogOut,
  User as UserIcon,
  Bookmark,
  ShieldCheck,
  CheckCheck,
  ChevronDown,
  Sparkles,
} from 'lucide-react';
import { useAuthStore } from '../../stores/authStore';
import { useUIStore } from '../../stores/uiStore';
import { notificationService } from '../../services/notificationService';
import { NotificationItem } from '../../types';
import { formatRelativeTime } from '../../lib/utils';

export const TopNavbar: React.FC = () => {
  const { user, logout } = useAuthStore();
  const { toggleSidebar, openCommandPalette, openAuthModal } = useUIStore();
  const navigate = useNavigate();

  const [unreadCount, setUnreadCount] = useState<number>(0);
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [isNotifOpen, setIsNotifOpen] = useState(false);
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false);

  const notifRef = useRef<HTMLDivElement>(null);
  const userMenuRef = useRef<HTMLDivElement>(null);

  // Keyboard shortcut listener for Ctrl+K / Cmd+K
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key === 'k') {
        e.preventDefault();
        openCommandPalette();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [openCommandPalette]);

  // Fetch notifications count
  useEffect(() => {
    if (user) {
      notificationService
        .getUnreadCount()
        .then((res) => setUnreadCount(res.unreadCount))
        .catch(() => {});
    }
  }, [user]);

  // Click outside listeners
  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (notifRef.current && !notifRef.current.contains(e.target as Node)) {
        setIsNotifOpen(false);
      }
      if (userMenuRef.current && !userMenuRef.current.contains(e.target as Node)) {
        setIsUserMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleOpenNotifications = () => {
    if (!isNotifOpen && user) {
      notificationService
        .getNotifications(0, 5)
        .then((res) => {
          setNotifications(res.content);
        })
        .catch(() => {});
    }
    setIsNotifOpen(!isNotifOpen);
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationService.markAllAsRead();
      setUnreadCount(0);
      setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })));
    } catch {
      // ignore
    }
  };

  return (
    <header className="sticky top-0 z-20 h-16 bg-[#060B16]/90 backdrop-blur-md border-b border-[rgba(255,255,255,0.08)] px-4 sm:px-6 flex items-center justify-between">
      {/* Left section: Hamburger (mobile) & Search */}
      <div className="flex items-center space-x-3 sm:space-x-4 flex-1 max-w-2xl">
        <button
          onClick={toggleSidebar}
          className="lg:hidden p-2 rounded-lg text-muted hover:text-white hover:bg-[#101C30]"
          aria-label="Toggle navigation menu"
        >
          <Menu className="w-5 h-5" />
        </button>

        {/* Global Search Button that triggers Command Palette */}
        <div
          onClick={openCommandPalette}
          className="flex-1 flex items-center justify-between px-3.5 py-2 rounded-xl bg-[#101C30]/70 border border-white/10 hover:border-primary/40 text-muted hover:text-white cursor-pointer transition-all shadow-inner group"
        >
          <div className="flex items-center space-x-2.5 overflow-hidden">
            <Search className="w-4 h-4 text-muted group-hover:text-primary transition-colors flex-shrink-0" />
            <span className="text-xs sm:text-sm text-muted-dark group-hover:text-muted truncate">
              Search questions, tags, users, or ask AI...
            </span>
          </div>
          <div className="hidden sm:flex items-center space-x-1 pl-2">
            <kbd className="px-1.5 py-0.5 text-[10px] font-semibold text-muted bg-[#060B16] border border-white/10 rounded shadow">
              Ctrl
            </kbd>
            <kbd className="px-1.5 py-0.5 text-[10px] font-semibold text-muted bg-[#060B16] border border-white/10 rounded shadow">
              K
            </kbd>
          </div>
        </div>
      </div>

      {/* Right section: Actions & User menu */}
      <div className="flex items-center space-x-2 sm:space-x-3 ml-3">
        {/* Quick Ask Question button */}
        <button
          onClick={() => {
            if (!user) openAuthModal('login');
            else navigate('/questions/ask');
          }}
          className="hidden md:flex items-center space-x-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold btn-primary-gradient shadow-md"
        >
          <Plus className="w-3.5 h-3.5" />
          <span>Ask</span>
        </button>

        {/* Dark Mode / Theme Indicator */}
        <div
          title="QueryStack Developer Dark Mode"
          className="hidden sm:flex items-center space-x-1.5 px-2.5 py-1 rounded-lg bg-[#101C30] border border-white/10 text-[11px] font-medium text-muted cursor-default"
        >
          <Moon className="w-3.5 h-3.5 text-[#8B7EFF]" />
          <span>Dark</span>
        </div>

        {/* Notification Bell */}
        {user && (
          <div className="relative" ref={notifRef}>
            <button
              onClick={handleOpenNotifications}
              className="relative p-2 rounded-lg text-muted hover:text-white hover:bg-[#101C30] transition-colors"
              aria-label="Notifications"
            >
              <Bell className="w-5 h-5" />
              {unreadCount > 0 && (
                <span className="absolute top-1.5 right-1.5 flex h-4 w-4 items-center justify-center rounded-full bg-[#EF4444] text-[10px] font-bold text-white shadow-sm ring-2 ring-[#060B16]">
                  {unreadCount > 9 ? '9+' : unreadCount}
                </span>
              )}
            </button>

            {/* Notifications Dropdown */}
            {isNotifOpen && (
              <div className="absolute right-0 mt-2 w-80 sm:w-96 rounded-xl bg-[#101C30] border border-white/10 shadow-2xl py-2 z-50 animate-in fade-in zoom-in-95 duration-150">
                <div className="flex items-center justify-between px-4 py-2 border-b border-white/10">
                  <div className="flex items-center space-x-2">
                    <span className="font-semibold text-sm text-white">Notifications</span>
                    {unreadCount > 0 && (
                      <span className="px-1.5 py-0.5 rounded-full text-[10px] bg-primary/20 text-primary-light font-bold">
                        {unreadCount} new
                      </span>
                    )}
                  </div>
                  {unreadCount > 0 && (
                    <button
                      onClick={handleMarkAllRead}
                      className="text-xs text-muted hover:text-primary-light flex items-center space-x-1"
                    >
                      <CheckCheck className="w-3.5 h-3.5" />
                      <span>Mark all read</span>
                    </button>
                  )}
                </div>

                <div className="max-h-80 overflow-y-auto divide-y divide-white/5">
                  {notifications.length === 0 ? (
                    <div className="p-6 text-center text-xs text-muted">
                      No notifications yet.
                    </div>
                  ) : (
                    notifications.map((n) => (
                      <div
                        key={n.id}
                        onClick={() => {
                          setIsNotifOpen(false);
                          if (n.link) navigate(n.link);
                        }}
                        className={`p-3.5 hover:bg-white/5 cursor-pointer transition-colors ${
                          !n.isRead ? 'bg-[#16223B]/60' : ''
                        }`}
                      >
                        <p className="text-xs font-semibold text-white">{n.title}</p>
                        <p className="text-xs text-muted mt-0.5 line-clamp-2">{n.message}</p>
                        <span className="text-[10px] text-muted-dark mt-1 block">
                          {formatRelativeTime(n.createdAt)}
                        </span>
                      </div>
                    ))
                  )}
                </div>

                <div className="p-2 border-t border-white/10 text-center">
                  <Link
                    to="/notifications"
                    onClick={() => setIsNotifOpen(false)}
                    className="text-xs text-[#318BFF] hover:underline"
                  >
                    View all notifications
                  </Link>
                </div>
              </div>
            )}
          </div>
        )}

        {/* User Profile Chip or Login Buttons */}
        {user ? (
          <div className="relative" ref={userMenuRef}>
            <button
              onClick={() => setIsUserMenuOpen(!isUserMenuOpen)}
              className="flex items-center space-x-2.5 p-1.5 pl-2.5 rounded-xl bg-[#101C30] hover:bg-[#16223B] border border-white/10 transition-all text-left"
            >
              <div className="relative">
                <div className="w-7 h-7 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-xs font-bold text-white shadow-sm">
                  {user.displayName?.charAt(0).toUpperCase() || user.username.charAt(0).toUpperCase()}
                </div>
                {/* Online indicator */}
                <span className="absolute bottom-0 right-0 w-2 h-2 rounded-full bg-[#00D4A4] ring-2 ring-[#101C30]" />
              </div>
              <div className="hidden sm:block text-left">
                <span className="block text-xs font-semibold text-white leading-tight">
                  {user.displayName || user.username}
                </span>
                <span className="block text-[10px] text-[#00D4A4]">Online</span>
              </div>
              <ChevronDown className="w-3.5 h-3.5 text-muted" />
            </button>

            {/* Dropdown Menu */}
            {isUserMenuOpen && (
              <div className="absolute right-0 mt-2 w-56 rounded-xl bg-[#101C30] border border-white/10 shadow-2xl py-2 z-50 animate-in fade-in zoom-in-95 duration-150">
                <div className="px-4 py-2 border-b border-white/10">
                  <p className="text-xs font-semibold text-white truncate">{user.displayName || user.username}</p>
                  <p className="text-[11px] text-muted truncate">@{user.username}</p>
                  <span className="inline-block mt-1 text-[10px] font-bold px-2 py-0.5 rounded-full bg-primary/20 text-primary-light">
                    Level {user.level} • {user.reputation} Rep
                  </span>
                </div>

                <div className="py-1">
                  <Link
                    to={`/users/${user.username}`}
                    onClick={() => setIsUserMenuOpen(false)}
                    className="flex items-center space-x-2.5 px-4 py-2 text-xs text-muted hover:text-white hover:bg-white/5 transition-colors"
                  >
                    <UserIcon className="w-4 h-4 text-muted-dark" />
                    <span>My Profile</span>
                  </Link>

                  <Link
                    to="/bookmarks"
                    onClick={() => setIsUserMenuOpen(false)}
                    className="flex items-center space-x-2.5 px-4 py-2 text-xs text-muted hover:text-white hover:bg-white/5 transition-colors"
                  >
                    <Bookmark className="w-4 h-4 text-muted-dark" />
                    <span>Saved Bookmarks</span>
                  </Link>

                  {(user.role === 'ADMIN' || user.role === 'MODERATOR') && (
                    <Link
                      to="/admin"
                      onClick={() => setIsUserMenuOpen(false)}
                      className="flex items-center space-x-2.5 px-4 py-2 text-xs text-emerald-400 hover:text-emerald-300 hover:bg-white/5 transition-colors font-medium"
                    >
                      <ShieldCheck className="w-4 h-4" />
                      <span>Admin Dashboard</span>
                    </Link>
                  )}
                </div>

                <div className="border-t border-white/10 pt-1">
                  <button
                    onClick={async () => {
                      setIsUserMenuOpen(false);
                      await logout();
                      navigate('/');
                    }}
                    className="w-full flex items-center space-x-2.5 px-4 py-2 text-xs text-danger hover:bg-danger/10 transition-colors text-left"
                  >
                    <LogOut className="w-4 h-4" />
                    <span>Sign Out</span>
                  </button>
                </div>
              </div>
            )}
          </div>
        ) : (
          <div className="flex items-center space-x-2">
            <button
              onClick={() => openAuthModal('login')}
              className="px-3 py-1.5 rounded-lg text-xs font-semibold text-muted hover:text-white hover:bg-[#101C30] transition-colors"
            >
              Sign In
            </button>
            <button
              onClick={() => openAuthModal('register')}
              className="px-3.5 py-1.5 rounded-lg text-xs font-semibold btn-primary-gradient shadow-md"
            >
              Register
            </button>
          </div>
        )}
      </div>
    </header>
  );
};
