import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Trophy, Award } from 'lucide-react';
import { userService, LeaderboardUser } from '../../services/userService';
import { formatCompactNumber } from '../../lib/utils';

export const TopContributorsWidget: React.FC = () => {
  const [contributors, setContributors] = useState<LeaderboardUser[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    userService
      .getTopContributors(5)
      .then((res) => {
        setContributors(res);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  const getRankBadge = (index: number) => {
    if (index === 0) return '🥇';
    if (index === 1) return '🥈';
    if (index === 2) return '🥉';
    return `#${index + 1}`;
  };

  return (
    <div className="p-4 rounded-xl glass-card">
      <div className="flex items-center justify-between mb-3">
        <div className="flex items-center space-x-2">
          <Trophy className="w-4 h-4 text-[#F59E0B]" />
          <h3 className="text-xs font-bold text-white uppercase tracking-wider">
            Top Contributors
          </h3>
        </div>
        <button
          onClick={() => navigate('/leaderboard')}
          className="text-[11px] text-[#318BFF] hover:underline"
        >
          Leaderboard
        </button>
      </div>

      {loading ? (
        <div className="space-y-3">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="flex items-center space-x-3">
              <div className="w-8 h-8 rounded-full bg-white/5 animate-pulse" />
              <div className="flex-1 space-y-1">
                <div className="h-3 w-24 bg-white/5 rounded animate-pulse" />
                <div className="h-2 w-16 bg-white/5 rounded animate-pulse" />
              </div>
            </div>
          ))}
        </div>
      ) : contributors.length === 0 ? (
        <p className="text-xs text-muted">No contributors recorded yet.</p>
      ) : (
        <div className="space-y-2.5">
          {contributors.map((user, idx) => (
            <div
              key={user.id}
              onClick={() => navigate(`/users/${user.username}`)}
              className="flex items-center justify-between p-2 rounded-lg hover:bg-white/5 cursor-pointer transition-colors group"
            >
              <div className="flex items-center space-x-2.5 min-w-0">
                <span className="text-xs font-bold w-5 text-center text-muted-dark">
                  {getRankBadge(idx)}
                </span>
                <div className="w-8 h-8 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-xs font-bold text-white shadow-sm flex-shrink-0">
                  {user.displayName?.charAt(0).toUpperCase() || user.username.charAt(0).toUpperCase()}
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-semibold text-white group-hover:text-primary-light transition-colors truncate">
                    {user.displayName || user.username}
                  </p>
                  <p className="text-[10px] text-muted-dark truncate flex items-center gap-1">
                    <Award className="w-2.5 h-2.5 text-[#00D4A4]" />
                    {user.badgeName || `Level ${user.level}`}
                  </p>
                </div>
              </div>

              <div className="text-right flex-shrink-0 pl-2">
                <span className="text-xs font-bold text-[#00D4A4]">
                  {formatCompactNumber(user.reputation)}
                </span>
                <span className="block text-[9px] text-muted-dark">XP</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
