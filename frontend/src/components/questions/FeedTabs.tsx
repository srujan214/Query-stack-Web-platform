import React from 'react';
import { Flame, Sparkles, TrendingUp, HelpCircle, Users, Compass, X } from 'lucide-react';
import { useUIStore } from '../../stores/uiStore';
import { cn } from '../../lib/utils';

interface FeedTabsProps {
  activeTab: string;
  onTabChange: (tab: string) => void;
}

export const FeedTabs: React.FC<FeedTabsProps> = ({ activeTab, onTabChange }) => {
  const { activeTagFilter, setActiveTagFilter } = useUIStore();

  const tabs = [
    { id: 'hot', label: 'Hot', icon: Flame },
    { id: 'new', label: 'New', icon: Sparkles },
    { id: 'top', label: 'Top', icon: TrendingUp },
    { id: 'unanswered', label: 'Unanswered', icon: HelpCircle },
    { id: 'following', label: 'Following', icon: Users },
    { id: 'for-you', label: 'For You', icon: Compass },
  ];

  return (
    <div className="space-y-3 mb-5">
      <div className="flex items-center justify-between border-b border-white/10 pb-2 overflow-x-auto no-scrollbar">
        <div className="flex items-center space-x-1 sm:space-x-2">
          {tabs.map((tab) => {
            const Icon = tab.icon;
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => onTabChange(tab.id)}
                className={cn(
                  'flex items-center space-x-2 px-3 py-1.5 rounded-lg text-xs sm:text-sm font-semibold transition-all whitespace-nowrap',
                  isActive
                    ? 'bg-[#101C30] text-white border border-primary/40 shadow-sm'
                    : 'text-muted hover:text-white hover:bg-white/5'
                )}
              >
                <Icon
                  className={cn(
                    'w-3.5 h-3.5 sm:w-4 sm:h-4',
                    isActive ? 'text-[#318BFF]' : 'text-muted'
                  )}
                />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Active tag filter indicator */}
      {activeTagFilter && (
        <div className="flex items-center space-x-2 bg-primary/10 border border-primary/30 px-3 py-1.5 rounded-lg text-xs">
          <span className="text-muted">Filtering by tag:</span>
          <span className="font-bold text-white bg-primary/30 px-2 py-0.5 rounded">
            #{activeTagFilter}
          </span>
          <button
            onClick={() => setActiveTagFilter(null)}
            className="p-1 rounded-full text-muted hover:text-white hover:bg-white/10 ml-auto transition-colors"
            title="Clear filter"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
      )}
    </div>
  );
};
