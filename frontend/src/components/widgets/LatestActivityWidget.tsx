import React from 'react';
import { Activity, CheckCircle2, MessageSquare, Flame } from 'lucide-react';

export const LatestActivityWidget: React.FC = () => {
  const activities = [
    {
      user: 'dev_king',
      action: 'accepted an answer in',
      target: 'Spring Boot 3.4',
      time: '3m ago',
      icon: CheckCircle2,
      color: 'text-[#00D4A4]',
    },
    {
      user: 'priya_m',
      action: 'posted a new answer to',
      target: 'Virtual Threads tuning',
      time: '12m ago',
      icon: MessageSquare,
      color: 'text-[#318BFF]',
    },
    {
      user: 'arjun_k',
      action: 'reached 1,000 XP and earned',
      target: 'Code Master badge',
      time: '25m ago',
      icon: Flame,
      color: 'text-[#F59E0B]',
    },
  ];

  return (
    <div className="p-4 rounded-xl glass-card">
      <div className="flex items-center space-x-2 mb-3">
        <Activity className="w-4 h-4 text-[#318BFF]" />
        <h3 className="text-xs font-bold text-white uppercase tracking-wider">
          Recent Activity
        </h3>
      </div>

      <div className="space-y-3">
        {activities.map((act, i) => {
          const Icon = act.icon;
          return (
            <div key={i} className="flex items-start space-x-2.5 text-xs">
              <Icon className={`w-3.5 h-3.5 mt-0.5 flex-shrink-0 ${act.color}`} />
              <div className="min-w-0 flex-1 leading-tight">
                <span className="font-semibold text-white">{act.user}</span>{' '}
                <span className="text-muted">{act.action}</span>{' '}
                <span className="text-[#8B7EFF] font-medium">{act.target}</span>
                <span className="block text-[10px] text-muted-dark mt-0.5">{act.time}</span>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};
