import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import {
  User,
  Award,
  Zap,
  CheckCircle2,
  HelpCircle,
  MessageSquare,
  Calendar,
  Shield,
  History,
} from 'lucide-react';
import { userService } from '../services/userService';
import { reputationService, GamificationProgress } from '../services/reputationService';
import { UserProfile, ReputationTransactionItem } from '../types';
import { formatRelativeTime } from '../lib/utils';
import { useAuthStore } from '../stores/authStore';

export const UserProfilePage: React.FC = () => {
  const { username } = useParams<{ username: string }>();
  const { user: currentUser } = useAuthStore();

  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [gamification, setGamification] = useState<GamificationProgress | null>(null);
  const [ledger, setLedger] = useState<ReputationTransactionItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState<'overview' | 'badges' | 'ledger'>('overview');

  useEffect(() => {
    if (!username) return;
    setLoading(true);

    userService
      .getUserProfile(username)
      .then((p) => {
        setProfile(p);
        return reputationService.getUserProgress(p.id);
      })
      .then((g) => {
        setGamification(g);
        setLoading(false);
      })
      .catch(() => setLoading(false));

    if (currentUser && currentUser.username === username) {
      reputationService
        .getLedger(0, 15)
        .then((res) => setLedger(res.content))
        .catch(() => {});
    }
  }, [username, currentUser]);

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto space-y-6 animate-pulse py-8">
        <div className="h-40 bg-white/10 rounded-2xl" />
        <div className="h-64 bg-white/10 rounded-2xl" />
      </div>
    );
  }

  if (!profile) {
    return (
      <div className="text-center py-16">
        <h2 className="text-xl font-bold text-white">User not found</h2>
        <p className="text-xs text-muted mt-1">This user profile does not exist.</p>
      </div>
    );
  }

  const isSelf = currentUser?.username === profile.username;

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Profile Header Banner */}
      <div className="glass-card rounded-2xl p-6 sm:p-8 border border-white/10 relative overflow-hidden">
        <div className="absolute top-0 right-0 w-64 h-64 bg-[#6554FF]/10 rounded-full blur-3xl pointer-events-none" />

        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6">
          <div className="flex items-center space-x-4">
            <div className="w-16 h-16 sm:w-20 sm:h-20 rounded-2xl bg-gradient-to-tr from-[#6554FF] via-[#318BFF] to-[#00D4A4] flex items-center justify-center text-2xl sm:text-3xl font-black text-white shadow-xl shadow-[#6554FF]/20">
              {profile.displayName?.charAt(0).toUpperCase() || profile.username.charAt(0).toUpperCase()}
            </div>

            <div>
              <div className="flex items-center space-x-2">
                <h1 className="text-xl sm:text-2xl font-black text-white">
                  {profile.displayName || profile.username}
                </h1>
                {profile.role === 'ADMIN' && (
                  <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#EF4444]/20 text-[#EF4444] border border-[#EF4444]/40">
                    Admin
                  </span>
                )}
              </div>
              <p className="text-xs text-muted mt-0.5">@{profile.username}</p>

              <div className="flex items-center space-x-3 mt-2 text-xs">
                <span className="inline-flex items-center text-[#00D4A4] font-semibold bg-[#00D4A4]/10 px-2.5 py-0.5 rounded-full">
                  <Award className="w-3.5 h-3.5 mr-1" />
                  Level {gamification ? gamification.level : profile.level}
                </span>

                <span className="text-muted">
                  Joined {formatRelativeTime(profile.createdAt)}
                </span>
              </div>
            </div>
          </div>

          {isSelf && (
            <Link
              to="/settings"
              className="px-4 py-2 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-xs font-semibold text-white transition-colors"
            >
              Edit Profile
            </Link>
          )}
        </div>

        {/* Bio */}
        {profile.bio && (
          <p className="text-xs sm:text-sm text-white/90 mt-4 pt-4 border-t border-white/5 leading-relaxed">
            {profile.bio}
          </p>
        )}

        {/* XP Level Bar */}
        <div className="mt-6 pt-4 border-t border-white/5 space-y-2">
          <div className="flex justify-between items-center text-xs">
            <span className="text-muted font-medium">Reputation XP Progress</span>
            <span className="text-white font-bold">
              {gamification ? `${gamification.currentXp} / ${gamification.nextLevelXp} XP` : `${profile.reputation} XP`}
            </span>
          </div>
          <div className="w-full bg-[#060B16] rounded-full h-2 overflow-hidden border border-white/10">
            <div
              className="bg-gradient-to-r from-[#6554FF] via-[#318BFF] to-[#00D4A4] h-full rounded-full transition-all duration-500"
              style={{
                width: `${gamification ? Math.min(100, Math.max(10, gamification.progressPercent)) : 65}%`,
              }}
            />
          </div>
        </div>
      </div>

      {/* Stats Counter Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        <div className="glass-card rounded-xl p-4 border border-white/10 text-center">
          <span className="block text-xl font-black text-white">{profile.reputation}</span>
          <span className="text-xs text-muted">Reputation</span>
        </div>
        <div className="glass-card rounded-xl p-4 border border-white/10 text-center">
          <span className="block text-xl font-black text-[#318BFF]">
            {profile.questionsCount}
          </span>
          <span className="text-xs text-muted">Questions</span>
        </div>
        <div className="glass-card rounded-xl p-4 border border-white/10 text-center">
          <span className="block text-xl font-black text-[#8B7EFF]">
            {profile.answersCount}
          </span>
          <span className="text-xs text-muted">Answers</span>
        </div>
        <div className="glass-card rounded-xl p-4 border border-white/10 text-center">
          <span className="block text-xl font-black text-[#00D4A4]">
            {profile.acceptedAnswersCount}
          </span>
          <span className="text-xs text-muted">Solutions Verified</span>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex space-x-2 border-b border-white/10 pb-2">
        <button
          onClick={() => setActiveTab('overview')}
          className={`px-4 py-2 rounded-lg text-xs font-semibold transition-colors ${
            activeTab === 'overview'
              ? 'bg-[#101C30] text-white border border-primary/40'
              : 'text-muted hover:text-white'
          }`}
        >
          Badges & Honors
        </button>

        {isSelf && (
          <button
            onClick={() => setActiveTab('ledger')}
            className={`px-4 py-2 rounded-lg text-xs font-semibold transition-colors ${
              activeTab === 'ledger'
                ? 'bg-[#101C30] text-white border border-primary/40'
                : 'text-muted hover:text-white'
            }`}
          >
            XP History Ledger
          </button>
        )}
      </div>

      {/* Tab Content */}
      {activeTab === 'overview' && (
        <div className="space-y-4">
          <h3 className="text-sm font-bold text-white uppercase tracking-wider">
            Earned Badges
          </h3>

          {profile.badges && profile.badges.length > 0 ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
              {profile.badges.map((b) => (
                <div
                  key={b.id}
                  className="glass-card rounded-xl p-4 border border-white/10 flex items-center space-x-3"
                >
                  <span className="text-2xl">{b.icon || '🏅'}</span>
                  <div>
                    <h4 className="text-xs font-bold text-white">{b.name}</h4>
                    <p className="text-[11px] text-muted">{b.description}</p>
                    <span className="text-[10px] text-muted-dark block mt-0.5">
                      Earned {formatRelativeTime(b.earnedAt)}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="p-8 text-center glass-card rounded-xl text-xs text-muted">
              No badges earned yet. Answer questions and contribute solutions to unlock badges!
            </div>
          )}
        </div>
      )}

      {activeTab === 'ledger' && (
        <div className="glass-card rounded-2xl border border-white/10 overflow-hidden shadow-xl">
          <div className="p-4 border-b border-white/10">
            <h3 className="text-xs font-bold text-white uppercase tracking-wider">
              Reputation Audit Ledger
            </h3>
          </div>
          <div className="divide-y divide-white/5">
            {ledger.length === 0 ? (
              <div className="p-6 text-center text-xs text-muted">
                No transactions recorded yet.
              </div>
            ) : (
              ledger.map((tx) => (
                <div
                  key={tx.id}
                  className="p-3.5 flex items-center justify-between text-xs hover:bg-white/5"
                >
                  <div className="space-y-0.5">
                    <p className="font-semibold text-white">{tx.reason}</p>
                    <span className="text-[10px] text-muted">
                      {formatRelativeTime(tx.createdAt)}
                    </span>
                  </div>
                  <span
                    className={`font-black text-xs ${
                      tx.amount >= 0 ? 'text-[#00D4A4]' : 'text-danger'
                    }`}
                  >
                    {tx.amount >= 0 ? `+${tx.amount}` : tx.amount} XP
                  </span>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
};
