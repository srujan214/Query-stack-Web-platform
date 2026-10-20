import React, { useState, useEffect } from 'react';
import { Bookmark, HelpCircle } from 'lucide-react';
import { questionService } from '../services/questionService';
import { QuestionSummary } from '../types';
import { QuestionCard } from '../components/questions/QuestionCard';
import { useAuthStore } from '../stores/authStore';
import { useUIStore } from '../stores/uiStore';

export const BookmarksPage: React.FC = () => {
  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();
  const [questions, setQuestions] = useState<QuestionSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) {
      setLoading(false);
      return;
    }

    // Get following/saved questions
    questionService
      .getQuestions({ feed: 'following', page: 0, size: 20 })
      .then((res) => {
        setQuestions(res.content);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, [user]);

  if (!user) {
    return (
      <div className="max-w-3xl mx-auto py-16 text-center glass-card rounded-2xl p-8">
        <Bookmark className="w-12 h-12 text-[#F59E0B] mx-auto mb-3" />
        <h2 className="text-xl font-bold text-white mb-2">Saved Questions</h2>
        <p className="text-xs text-muted mb-4 max-w-sm mx-auto">
          Please sign in to view and manage your saved questions and reading list.
        </p>
        <button
          onClick={() => openAuthModal('login')}
          className="px-5 py-2.5 rounded-xl btn-primary-gradient text-xs font-semibold text-white shadow"
        >
          Sign In
        </button>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-white flex items-center gap-2">
          <Bookmark className="w-6 h-6 text-[#F59E0B]" />
          <span>Saved Bookmarks</span>
        </h1>
        <p className="text-xs text-muted mt-1">
          Questions you have saved for offline study or reference.
        </p>
      </div>

      {loading ? (
        <div className="space-y-4 animate-pulse">
          {[1, 2, 3].map((i) => (
            <div key={i} className="glass-card rounded-xl p-5 h-32 bg-white/5" />
          ))}
        </div>
      ) : questions.length === 0 ? (
        <div className="p-12 text-center glass-card rounded-xl">
          <HelpCircle className="w-10 h-10 text-muted mx-auto mb-2 opacity-50" />
          <h3 className="text-sm font-bold text-white">No bookmarks yet</h3>
          <p className="text-xs text-muted mt-1">
            Click the bookmark icon on any question card to save it here for later.
          </p>
        </div>
      ) : (
        <div className="space-y-4">
          {questions.map((q) => (
            <QuestionCard key={q.id} question={q} />
          ))}
        </div>
      )}
    </div>
  );
};
