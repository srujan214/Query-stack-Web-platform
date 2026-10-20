import React from 'react';
import { Target, Zap, Gift } from 'lucide-react';

export const DailyChallengesWidget: React.FC = () => {
  return (
    <div className="p-4 rounded-xl glass-card border border-white/5">
      <div className="flex items-center justify-between mb-2">
        <div className="flex items-center space-x-2">
          <Target className="w-4 h-4 text-[#00D4A4]" />
          <h3 className="text-xs font-bold text-white uppercase tracking-wider">
            Daily Quest
          </h3>
        </div>
        <span className="flex items-center text-[10px] text-[#00D4A4] font-bold bg-[#00D4A4]/10 px-2 py-0.5 rounded-full">
          <Gift className="w-3 h-3 mr-1" />
          +50 XP
        </span>
      </div>

      <p className="text-xs text-white font-medium mb-1">
        Solve or answer 1 community question
      </p>
      <p className="text-[11px] text-muted mb-2.5">
        Help a fellow engineer and maintain your 5-day active streak.
      </p>

      {/* Progress */}
      <div className="w-full bg-[#060B16] rounded-full h-1.5 overflow-hidden border border-white/5 mb-1.5">
        <div className="bg-[#00D4A4] h-full rounded-full w-1/2" />
      </div>
      <div className="flex justify-between items-center text-[10px] text-muted-dark font-medium">
        <span>Progress: 1/2 tasks</span>
        <span className="text-[#00D4A4] flex items-center gap-0.5">
          <Zap className="w-3 h-3 inline" /> 5 Day Streak
        </span>
      </div>
    </div>
  );
};
