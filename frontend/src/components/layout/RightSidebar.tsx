import React from 'react';
import { AIAssistantQuickWidget } from '../widgets/AIAssistantQuickWidget';
import { TrendingTagsWidget } from '../widgets/TrendingTagsWidget';
import { TopContributorsWidget } from '../widgets/TopContributorsWidget';
import { LatestActivityWidget } from '../widgets/LatestActivityWidget';
import { DailyChallengesWidget } from '../widgets/DailyChallengesWidget';

export const RightSidebar: React.FC = () => {
  return (
    <aside className="w-80 space-y-4 shrink-0 hidden xl:block select-none">
      <AIAssistantQuickWidget />
      <TrendingTagsWidget />
      <TopContributorsWidget />
      <DailyChallengesWidget />
      <LatestActivityWidget />
    </aside>
  );
};
