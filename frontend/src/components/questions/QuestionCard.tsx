import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ChevronUp,
  ChevronDown,
  MessageSquare,
  Eye,
  Bookmark,
  Share2,
  CheckCircle2,
  Users2,
  Award,
} from 'lucide-react';
import { QuestionSummary } from '../../types';
import { formatRelativeTime, formatCompactNumber, cn } from '../../lib/utils';
import { voteService } from '../../services/voteService';
import { bookmarkService } from '../../services/bookmarkService';
import { useAuthStore } from '../../stores/authStore';
import { useUIStore } from '../../stores/uiStore';

interface QuestionCardProps {
  question: QuestionSummary;
  onTagClick?: (tag: string) => void;
}

export const QuestionCard: React.FC<QuestionCardProps> = ({ question, onTagClick }) => {
  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();
  const navigate = useNavigate();

  const [voteCount, setVoteCount] = useState(question.voteCount);
  const [userVote, setUserVote] = useState(question.userVote || 0);
  const [isBookmarked, setIsBookmarked] = useState(question.isBookmarked);
  const [copySuccess, setCopySuccess] = useState(false);

  const handleVote = async (e: React.MouseEvent, type: 1 | -1) => {
    e.preventDefault();
    e.stopPropagation();

    if (!user) {
      openAuthModal('login');
      return;
    }

    const previousVote = userVote;
    const previousCount = voteCount;

    // Toggle if clicked again
    const newVote = userVote === type ? 0 : type;
    const diff = newVote - previousVote;

    // Optimistic UI update
    setUserVote(newVote);
    setVoteCount(previousCount + diff);

    try {
      const res = await voteService.castVote('QUESTION', question.id, type);
      setVoteCount(res.totalVotes);
      setUserVote(res.userVote);
    } catch {
      // Rollback on failure
      setUserVote(previousVote);
      setVoteCount(previousCount);
    }
  };

  const handleBookmark = async (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();

    if (!user) {
      openAuthModal('login');
      return;
    }

    const previousState = isBookmarked;
    setIsBookmarked(!previousState);

    try {
      const res = await bookmarkService.toggleBookmark(question.id);
      setIsBookmarked(res.bookmarked);
    } catch {
      setIsBookmarked(previousState);
    }
  };

  const handleShare = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    const url = `${window.location.origin}/questions/${question.slug}`;
    navigator.clipboard.writeText(url).then(() => {
      setCopySuccess(true);
      setTimeout(() => setCopySuccess(false), 2000);
    });
  };

  return (
    <div className="glass-card glass-card-hover rounded-xl p-4 sm:p-5 transition-all mb-4 relative">
      <div className="flex items-start space-x-3 sm:space-x-4">
        {/* Left Voting Column */}
        <div className="flex flex-col items-center justify-center p-1 rounded-xl bg-[#060B16]/60 border border-white/5 min-w-[40px] shrink-0">
          <button
            onClick={(e) => handleVote(e, 1)}
            aria-label="Upvote"
            className={cn(
              'p-1 rounded-lg transition-colors',
              userVote === 1
                ? 'text-[#00D4A4] bg-[#00D4A4]/15'
                : 'text-muted hover:text-white hover:bg-white/5'
            )}
          >
            <ChevronUp className="w-5 h-5" />
          </button>

          <span
            className={cn(
              'text-xs font-extrabold my-0.5',
              userVote === 1
                ? 'text-[#00D4A4]'
                : userVote === -1
                ? 'text-danger'
                : 'text-white'
            )}
          >
            {voteCount}
          </span>

          <button
            onClick={(e) => handleVote(e, -1)}
            aria-label="Downvote"
            className={cn(
              'p-1 rounded-lg transition-colors',
              userVote === -1
                ? 'text-danger bg-danger/15'
                : 'text-muted hover:text-white hover:bg-white/5'
            )}
          >
            <ChevronDown className="w-5 h-5" />
          </button>
        </div>

        {/* Question Details Column */}
        <div className="flex-1 min-w-0">
          {/* Header Metadata */}
          <div className="flex flex-wrap items-center gap-2 mb-1.5 text-xs">
            <Link
              to={`/users/${question.author.username}`}
              className="flex items-center space-x-1.5 group"
            >
              <div className="w-5 h-5 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-[10px] font-bold text-white shadow-xs">
                {question.author.displayName?.charAt(0).toUpperCase() ||
                  question.author.username.charAt(0).toUpperCase()}
              </div>
              <span className="font-semibold text-white group-hover:text-primary-light transition-colors">
                {question.author.displayName || question.author.username}
              </span>
            </Link>

            {question.authorBadge && (
              <span className="inline-flex items-center text-[10px] font-medium text-[#00D4A4] bg-[#00D4A4]/10 border border-[#00D4A4]/20 px-1.5 py-0.2 rounded-full">
                <Award className="w-2.5 h-2.5 mr-0.5" />
                {question.authorBadge}
              </span>
            )}

            <span className="text-muted-dark">•</span>
            <span className="text-muted text-[11px]">
              {formatRelativeTime(question.createdAt)}
            </span>

            {question.communityName && (
              <>
                <span className="text-muted-dark">•</span>
                <Link
                  to={`/communities/${question.communitySlug}`}
                  className="inline-flex items-center space-x-1 text-[11px] font-medium text-[#318BFF] hover:underline"
                >
                  <Users2 className="w-3 h-3" />
                  <span>c/{question.communityName}</span>
                </Link>
              </>
            )}
          </div>

          {/* Title */}
          <Link
            to={`/questions/${question.slug}`}
            className="block group"
          >
            <h2 className="text-base sm:text-lg font-bold text-white group-hover:text-[#318BFF] transition-colors leading-snug">
              {question.title}
            </h2>
          </Link>

          {/* Excerpt */}
          <p className="text-xs sm:text-sm text-muted line-clamp-2 mt-1 leading-relaxed">
            {question.preview}
          </p>

          {/* Tags */}
          <div className="flex flex-wrap items-center gap-1.5 mt-3">
            {question.tags.map((tag) => (
              <button
                key={tag}
                onClick={(e) => {
                  e.preventDefault();
                  if (onTagClick) onTagClick(tag);
                  else navigate(`/questions?tag=${encodeURIComponent(tag)}`);
                }}
                className="tag-pill text-[11px] font-medium px-2 py-0.5 rounded-md hover:border-primary/50 transition-colors"
              >
                #{tag}
              </button>
            ))}
          </div>

          {/* Footer Metrics & Actions */}
          <div className="flex items-center justify-between mt-4 pt-3 border-t border-white/5 text-xs text-muted">
            <div className="flex items-center space-x-4">
              {/* Answer Count Pill */}
              <div
                className={cn(
                  'flex items-center space-x-1.5 px-2 py-1 rounded-md font-medium',
                  question.hasAcceptedAnswer
                    ? 'bg-[#00D4A4]/15 text-[#00D4A4] border border-[#00D4A4]/30'
                    : question.answerCount > 0
                    ? 'bg-white/5 text-white'
                    : 'text-muted'
                )}
              >
                {question.hasAcceptedAnswer ? (
                  <CheckCircle2 className="w-3.5 h-3.5" />
                ) : (
                  <MessageSquare className="w-3.5 h-3.5" />
                )}
                <span>
                  {question.answerCount}{' '}
                  {question.answerCount === 1 ? 'answer' : 'answers'}
                </span>
                {question.hasAcceptedAnswer && (
                  <span className="font-bold text-[10px] ml-0.5">• Solved</span>
                )}
              </div>

              {/* View Count */}
              <div className="flex items-center space-x-1 text-muted-dark">
                <Eye className="w-3.5 h-3.5" />
                <span>{formatCompactNumber(question.viewCount)} views</span>
              </div>
            </div>

            {/* Quick Action Buttons */}
            <div className="flex items-center space-x-1 sm:space-x-2">
              <button
                onClick={handleBookmark}
                title={isBookmarked ? 'Remove Bookmark' : 'Save Question'}
                className={cn(
                  'p-1.5 rounded-lg transition-colors',
                  isBookmarked
                    ? 'text-[#F59E0B] bg-[#F59E0B]/15'
                    : 'text-muted hover:text-white hover:bg-white/5'
                )}
              >
                <Bookmark className="w-4 h-4" />
              </button>

              <button
                onClick={handleShare}
                title="Share question link"
                className="p-1.5 rounded-lg text-muted hover:text-white hover:bg-white/5 transition-colors relative"
              >
                <Share2 className="w-4 h-4" />
                {copySuccess && (
                  <span className="absolute -top-7 left-1/2 -translate-x-1/2 px-2 py-0.5 rounded bg-black/80 text-[10px] text-white whitespace-nowrap shadow">
                    Copied!
                  </span>
                )}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
