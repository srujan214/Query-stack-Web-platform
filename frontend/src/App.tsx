import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AppLayout } from './components/layout/AppLayout';
import { HomePage } from './pages/HomePage';
import { QuestionDetailPage } from './pages/QuestionDetailPage';
import { AskQuestionPage } from './pages/AskQuestionPage';
import { AIAssistantPage } from './pages/AIAssistantPage';
import { CommunitiesPage } from './pages/CommunitiesPage';
import { LeaderboardPage } from './pages/LeaderboardPage';
import { TagsPage } from './pages/TagsPage';
import { BookmarksPage } from './pages/BookmarksPage';
import { UserProfilePage } from './pages/UserProfilePage';
import { AdminDashboardPage } from './pages/AdminDashboardPage';
import { SettingsPage } from './pages/SettingsPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      staleTime: 1000 * 60 * 2, // 2 minutes
    },
  },
});

export const App: React.FC = () => {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route element={<AppLayout />}>
            <Route index element={<HomePage />} />
            <Route path="questions" element={<HomePage />} />
            <Route path="questions/ask" element={<AskQuestionPage />} />
            <Route path="questions/:slug" element={<QuestionDetailPage />} />
            <Route path="ai" element={<AIAssistantPage />} />
            <Route path="communities" element={<CommunitiesPage />} />
            <Route path="communities/:slug" element={<HomePage />} />
            <Route path="leaderboard" element={<LeaderboardPage />} />
            <Route path="trending" element={<HomePage />} />
            <Route path="explore" element={<HomePage />} />
            <Route path="tags" element={<TagsPage />} />
            <Route path="bookmarks" element={<BookmarksPage />} />
            <Route path="drafts" element={<AskQuestionPage />} />
            <Route path="notifications" element={<BookmarksPage />} />
            <Route path="users/:username" element={<UserProfilePage />} />
            <Route path="admin" element={<AdminDashboardPage />} />
            <Route path="settings" element={<SettingsPage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  );
};

export default App;
