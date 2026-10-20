import React, { useState, useEffect } from 'react';
import { HeroBanner } from '../components/widgets/HeroBanner';
import { FeedTabs } from '../components/questions/FeedTabs';
import { QuestionCard } from '../components/questions/QuestionCard';
import { RightSidebar } from '../components/layout/RightSidebar';
import { BottomFeaturesBar } from '../components/widgets/BottomFeaturesBar';
import { questionService } from '../services/questionService';
import { QuestionSummary, PagedResult } from '../types';
import { useUIStore } from '../stores/uiStore';
import { HelpCircle, ChevronLeft, ChevronRight } from 'lucide-react';

export const HomePage: React.FC = () => {
  const { activeFeedTab, setActiveFeedTab, activeTagFilter } = useUIStore();
  const [pagedQuestions, setPagedQuestions] = useState<PagedResult<QuestionSummary> | null>(null);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(0);

  useEffect(() => {
    let isMounted = true;
    setLoading(true);

    questionService
      .getQuestions({
        feed: activeFeedTab as any,
        tag: activeTagFilter || undefined,
        page: currentPage,
        size: 10,
      })
      .then((res) => {
        if (isMounted) {
          setPagedQuestions(res);
          setLoading(false);
        }
      })
      .catch(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [activeFeedTab, activeTagFilter, currentPage]);

  const handleTabChange = (tab: string) => {
    setActiveFeedTab(tab);
    setCurrentPage(0);
  };

  return (
    <div className="flex gap-8">
      {/* Center Feed Column */}
      <div className="flex-1 min-w-0">
        <HeroBanner />

        <FeedTabs activeTab={activeFeedTab} onTabChange={handleTabChange} />

        {/* Question Cards Feed */}
        {loading ? (
          <div className="space-y-4">
            {[1, 2, 3, 4, 5].map((i) => (
              <div key={i} className="glass-card rounded-xl p-5 animate-pulse space-y-3">
                <div className="flex items-center space-x-3">
                  <div className="w-6 h-6 rounded-full bg-white/10" />
                  <div className="h-3 w-32 bg-white/10 rounded" />
                </div>
                <div className="h-5 w-3/4 bg-white/10 rounded" />
                <div className="h-3 w-full bg-white/10 rounded" />
                <div className="flex gap-2">
                  <div className="h-5 w-16 bg-white/10 rounded" />
                  <div className="h-5 w-16 bg-white/10 rounded" />
                </div>
              </div>
            ))}
          </div>
        ) : !pagedQuestions || pagedQuestions.content.length === 0 ? (
          <div className="p-12 text-center glass-card rounded-xl my-6">
            <HelpCircle className="w-12 h-12 text-muted mx-auto mb-3 opacity-60" />
            <h3 className="text-base font-bold text-white mb-1">No questions found</h3>
            <p className="text-xs text-muted max-w-sm mx-auto">
              There are no questions in this feed yet. Be the first to ask a question or try exploring another topic!
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {pagedQuestions.content.map((question) => (
              <QuestionCard key={question.id} question={question} />
            ))}

            {/* Pagination Controls */}
            {pagedQuestions.totalPages > 1 && (
              <div className="flex items-center justify-between pt-4 border-t border-white/10 text-xs text-muted">
                <span>
                  Page {pagedQuestions.page + 1} of {pagedQuestions.totalPages} (
                  {pagedQuestions.totalElements} questions)
                </span>
                <div className="flex items-center space-x-2">
                  <button
                    disabled={pagedQuestions.page === 0}
                    onClick={() => setCurrentPage((p) => Math.max(0, p - 1))}
                    className="p-1.5 rounded-lg bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:hover:bg-white/5 transition-colors"
                  >
                    <ChevronLeft className="w-4 h-4" />
                  </button>
                  <button
                    disabled={pagedQuestions.last}
                    onClick={() => setCurrentPage((p) => p + 1)}
                    className="p-1.5 rounded-lg bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:hover:bg-white/5 transition-colors"
                  >
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>
              </div>
            )}
          </div>
        )}

        <BottomFeaturesBar />
      </div>

      {/* Right Column Widgets */}
      <RightSidebar />
    </div>
  );
};
