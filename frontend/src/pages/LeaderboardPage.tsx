import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Trophy, Award, Flame, CheckCircle2, User } from 'lucide-react';
import { userService, LeaderboardUser } from '../services/userService';
import { formatCompactNumber } from '../lib/utils';

export const LeaderboardPage: React.FC = () => {
  const [contributors, setContributors] = useState<LeaderboardUser[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    userService
      .getTopContributors(20)
      .then((res) => {
        setContributors(res);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  const top3 = contributors.slice(0, 3);
  const rest = contributors.slice(3);

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      {/* Page Header */}
      <div className="text-center space-y-2">
        <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-[#F59E0B]/15 border border-[#F59E0B]/30 text-xs font-semibold text-[#F59E0B]">
          <Trophy className="w-3.5 h-3.5" />
          <span>QueryStack Hall of Fame</span>
        </div>
        <h1 className="text-3xl font-extrabold text-white">Community Leaderboard</h1>
        <p className="text-xs text-muted max-w-md mx-auto">
          Recognizing the top engineers and students who consistently help resolve technical queries and build community knowledge.
        </p>
      </div>

      {loading ? (
        <div className="space-y-4 animate-pulse">
          <div className="h-44 bg-white/10 rounded-2xl" />
          <div className="h-64 bg-white/10 rounded-2xl" />
        </div>
      ) : contributors.length === 0 ? (
        <div className="p-12 text-center glass-card rounded-xl">
          <p className="text-sm text-muted">No contributors found.</p>
        </div>
      ) : (
        <>
          {/* Top 3 Podium */}
          {top3.length >= 3 && (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 items-end pt-4">
              {/* 2nd Place */}
              <div
                onClick={() => navigate(`/users/${top3[1].username}`)}
                className="glass-card rounded-2xl p-5 border border-white/10 text-center cursor-pointer hover:border-white/30 transition-all flex flex-col items-center order-2 md:order-1"
              >
                <div className="text-2xl mb-1">🥈</div>
                <div className="w-14 h-14 rounded-full bg-gradient-to-tr from-slate-400 to-slate-200 flex items-center justify-center text-lg font-bold text-black shadow-lg mb-2">
                  {top3[1].displayName?.charAt(0).toUpperCase() || top3[1].username.charAt(0).toUpperCase()}
                </div>
                <h3 className="text-sm font-bold text-white truncate max-w-full">
                  {top3[1].displayName || top3[1].username}
                </h3>
                <p className="text-xs text-muted">@{top3[1].username}</p>
                <div className="mt-3 px-3 py-1 rounded-full bg-white/5 border border-white/10 text-xs font-extrabold text-[#318BFF]">
                  {formatCompactNumber(top3[1].reputation)} XP
                </div>
              </div>

              {/* 1st Place (Champion) */}
              <div
                onClick={() => navigate(`/users/${top3[0].username}`)}
                className="glass-card rounded-2xl p-6 border-2 border-[#F59E0B]/50 bg-[#F59E0B]/5 text-center cursor-pointer hover:border-[#F59E0B] transition-all flex flex-col items-center order-1 md:order-2 shadow-xl shadow-[#F59E0B]/10 -translate-y-2"
              >
                <div className="text-3xl mb-1">👑 🥇</div>
                <div className="w-16 h-16 rounded-full bg-gradient-to-tr from-[#F59E0B] to-[#FBBF24] flex items-center justify-center text-xl font-black text-black shadow-lg mb-2 ring-4 ring-[#F59E0B]/30">
                  {top3[0].displayName?.charAt(0).toUpperCase() || top3[0].username.charAt(0).toUpperCase()}
                </div>
                <h3 className="text-base font-extrabold text-white truncate max-w-full">
                  {top3[0].displayName || top3[0].username}
                </h3>
                <p className="text-xs text-muted">@{top3[0].username}</p>
                <span className="inline-flex items-center text-[10px] font-semibold text-[#00D4A4] bg-[#00D4A4]/15 px-2 py-0.5 rounded-full mt-1">
                  Level {top3[0].level}
                </span>
                <div className="mt-3 px-4 py-1.5 rounded-full bg-[#F59E0B]/20 border border-[#F59E0B]/40 text-sm font-black text-[#F59E0B]">
                  {formatCompactNumber(top3[0].reputation)} XP
                </div>
              </div>

              {/* 3rd Place */}
              <div
                onClick={() => navigate(`/users/${top3[2].username}`)}
                className="glass-card rounded-2xl p-5 border border-white/10 text-center cursor-pointer hover:border-white/30 transition-all flex flex-col items-center order-3"
              >
                <div className="text-2xl mb-1">🥉</div>
                <div className="w-14 h-14 rounded-full bg-gradient-to-tr from-amber-700 to-amber-500 flex items-center justify-center text-lg font-bold text-white shadow-lg mb-2">
                  {top3[2].displayName?.charAt(0).toUpperCase() || top3[2].username.charAt(0).toUpperCase()}
                </div>
                <h3 className="text-sm font-bold text-white truncate max-w-full">
                  {top3[2].displayName || top3[2].username}
                </h3>
                <p className="text-xs text-muted">@{top3[2].username}</p>
                <div className="mt-3 px-3 py-1 rounded-full bg-white/5 border border-white/10 text-xs font-extrabold text-[#318BFF]">
                  {formatCompactNumber(top3[2].reputation)} XP
                </div>
              </div>
            </div>
          )}

          {/* Full Ranking Table */}
          <div className="glass-card rounded-2xl border border-white/10 overflow-hidden shadow-xl">
            <div className="p-4 border-b border-white/10 flex items-center justify-between">
              <span className="text-xs font-bold text-white uppercase tracking-wider">
                Full Rankings
              </span>
              <span className="text-xs text-muted">Updated in real-time</span>
            </div>

            <div className="divide-y divide-white/5">
              {contributors.map((u, idx) => (
                <div
                  key={u.id}
                  onClick={() => navigate(`/users/${u.username}`)}
                  className="flex items-center justify-between p-4 hover:bg-white/5 cursor-pointer transition-colors"
                >
                  <div className="flex items-center space-x-4 min-w-0">
                    <span className="w-6 text-center text-xs font-bold text-muted">
                      #{idx + 1}
                    </span>

                    <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-sm font-bold text-white shadow-sm shrink-0">
                      {u.displayName?.charAt(0).toUpperCase() || u.username.charAt(0).toUpperCase()}
                    </div>

                    <div className="min-w-0">
                      <p className="text-sm font-bold text-white truncate">
                        {u.displayName || u.username}
                      </p>
                      <p className="text-xs text-muted truncate">
                        @{u.username} • Level {u.level}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-center space-x-6 text-right shrink-0">
                    <div>
                      <span className="block text-sm font-black text-[#00D4A4]">
                        {u.reputation.toLocaleString()}
                      </span>
                      <span className="block text-[10px] text-muted">Reputation XP</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </div>
  );
};
