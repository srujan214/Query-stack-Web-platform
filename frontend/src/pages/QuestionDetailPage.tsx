import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import {
  ChevronUp,
  ChevronDown,
  CheckCircle2,
  Bookmark,
  Share2,
  Eye,
  MessageSquare,
  Sparkles,
  Bot,
  Send,
  Award,
  ChevronRight,
  ArrowLeft,
  Users2,
  FileCode,
} from 'lucide-react';
import { questionService } from '../services/questionService';
import { answerService } from '../services/answerService';
import { voteService } from '../services/voteService';
import { bookmarkService } from '../services/bookmarkService';
import { commentService } from '../services/commentService';
import { aiService, AnswerExplanationResult } from '../services/aiService';
import { QuestionDetail, AnswerItem, CommentItem } from '../types';
import { formatRelativeTime, formatCompactNumber, cn } from '../lib/utils';
import { useAuthStore } from '../stores/authStore';
import { useUIStore } from '../stores/uiStore';

export const QuestionDetailPage: React.FC = () => {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();

  const [question, setQuestion] = useState<QuestionDetail | null>(null);
  const [answers, setAnswers] = useState<AnswerItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [sortBy, setSortBy] = useState('accepted');

  // Voting & bookmark state for question
  const [voteCount, setVoteCount] = useState(0);
  const [userVote, setUserVote] = useState(0);
  const [isBookmarked, setIsBookmarked] = useState(false);
  const [copySuccess, setCopySuccess] = useState(false);

  // New answer state
  const [newAnswerContent, setNewAnswerContent] = useState('');
  const [isPreviewMode, setIsPreviewMode] = useState(false);
  const [isSubmittingAnswer, setIsSubmittingAnswer] = useState(false);

  // AI explanation state per answer
  const [aiExplanations, setAiExplanations] = useState<Record<number, AnswerExplanationResult>>({});
  const [loadingAiAnswerId, setLoadingAiAnswerId] = useState<number | null>(null);

  // Comment state per answer
  const [commentInputs, setCommentInputs] = useState<Record<number, string>>({});
  const [isAddingCommentId, setIsAddingCommentId] = useState<number | null>(null);

  useEffect(() => {
    if (!slug) return;
    setLoading(true);

    questionService
      .getQuestionBySlug(slug)
      .then((q) => {
        setQuestion(q);
        setVoteCount(q.voteCount);
        setUserVote(q.userVote || 0);
        setIsBookmarked(q.isBookmarked);

        // Fetch answers
        return answerService.getAnswersForQuestion(q.id, sortBy);
      })
      .then((ans) => {
        setAnswers(ans);
        setLoading(false);
      })
      .catch(() => {
        setLoading(false);
      });
  }, [slug, sortBy]);

  const handleQuestionVote = async (type: 1 | -1) => {
    if (!user) {
      openAuthModal('login');
      return;
    }
    if (!question) return;

    const previousVote = userVote;
    const previousCount = voteCount;
    const newVote = userVote === type ? 0 : type;
    const diff = newVote - previousVote;

    setUserVote(newVote);
    setVoteCount(previousCount + diff);

    try {
      const res = await voteService.castVote('QUESTION', question.id, type);
      setVoteCount(res.totalVotes);
      setUserVote(res.userVote);
    } catch {
      setUserVote(previousVote);
      setVoteCount(previousCount);
    }
  };

  const handleAnswerVote = async (answerId: number, type: 1 | -1) => {
    if (!user) {
      openAuthModal('login');
      return;
    }

    setAnswers((prev) =>
      prev.map((ans) => {
        if (ans.id === answerId) {
          const prevVote = ans.userVote || 0;
          const newVote = prevVote === type ? 0 : type;
          const diff = newVote - prevVote;
          return {
            ...ans,
            userVote: newVote,
            voteCount: ans.voteCount + diff,
          };
        }
        return ans;
      })
    );

    try {
      const res = await voteService.castVote('ANSWER', answerId, type);
      setAnswers((prev) =>
        prev.map((ans) =>
          ans.id === answerId
            ? { ...ans, voteCount: res.totalVotes, userVote: res.userVote }
            : ans
        )
      );
    } catch {
      // rollback handled gracefully
    }
  };

  const handleQuestionBookmark = async () => {
    if (!user) {
      openAuthModal('login');
      return;
    }
    if (!question) return;

    const prevState = isBookmarked;
    setIsBookmarked(!prevState);

    try {
      const res = await bookmarkService.toggleBookmark(question.id);
      setIsBookmarked(res.bookmarked);
    } catch {
      setIsBookmarked(prevState);
    }
  };

  const handleShare = () => {
    navigator.clipboard.writeText(window.location.href).then(() => {
      setCopySuccess(true);
      setTimeout(() => setCopySuccess(false), 2000);
    });
  };

  const handleAcceptAnswer = async (answerId: number) => {
    if (!user || !question) return;
    try {
      await answerService.acceptAnswer(answerId);
      setQuestion({ ...question, acceptedAnswerId: answerId, hasAcceptedAnswer: true });
      setAnswers((prev) =>
        prev.map((ans) => ({
          ...ans,
          isAccepted: ans.id === answerId,
        }))
      );
    } catch (err: any) {
      alert(err.message || 'Failed to accept answer');
    }
  };

  const handleRequestAiExplanation = async (
    answerId: number,
    content: string,
    mode: 'beginner' | 'technical' | 'code' | 'summary'
  ) => {
    if (!question) return;
    setLoadingAiAnswerId(answerId);
    try {
      const res = await aiService.explainAnswer({
        questionTitle: question.title,
        answerContent: content,
        mode,
      });
      setAiExplanations((prev) => ({ ...prev, [answerId]: res }));
    } catch (err: any) {
      alert(err.message || 'AI Explanation failed');
    } finally {
      setLoadingAiAnswerId(null);
    }
  };

  const handlePostAnswer = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      openAuthModal('login');
      return;
    }
    if (!question || !newAnswerContent.trim()) return;

    setIsSubmittingAnswer(true);
    try {
      const created = await answerService.createAnswer(question.id, newAnswerContent.trim());
      setAnswers((prev) => [...prev, created]);
      setNewAnswerContent('');
      setQuestion({ ...question, answerCount: question.answerCount + 1 });
    } catch (err: any) {
      alert(err.message || 'Failed to post answer');
    } finally {
      setIsSubmittingAnswer(false);
    }
  };

  const handleAddComment = async (answerId: number) => {
    const text = commentInputs[answerId];
    if (!user) {
      openAuthModal('login');
      return;
    }
    if (!text || !text.trim()) return;

    try {
      const newComment = await commentService.addComment({
        targetType: 'ANSWER',
        targetId: answerId,
        content: text.trim(),
      });

      setAnswers((prev) =>
        prev.map((a) => {
          if (a.id === answerId) {
            const comments = a.comments || [];
            return {
              ...a,
              comments: [...comments, newComment],
              commentCount: a.commentCount + 1,
            };
          }
          return a;
        })
      );

      setCommentInputs((prev) => ({ ...prev, [answerId]: '' }));
      setIsAddingCommentId(null);
    } catch (err: any) {
      alert(err.message || 'Failed to post comment');
    }
  };

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto space-y-4 py-8 animate-pulse">
        <div className="h-6 w-32 bg-white/10 rounded" />
        <div className="h-8 w-3/4 bg-white/10 rounded" />
        <div className="h-40 bg-white/10 rounded-xl" />
      </div>
    );
  }

  if (!question) {
    return (
      <div className="text-center py-16">
        <h2 className="text-xl font-bold text-white mb-2">Question not found</h2>
        <p className="text-xs text-muted mb-4">
          The question you are looking for may have been removed or renamed.
        </p>
        <Link
          to="/"
          className="inline-flex items-center space-x-1 text-xs text-primary-light hover:underline"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>Back to Home Feed</span>
        </Link>
      </div>
    );
  }

  const isAuthor = user?.id === question.author.id;

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Back button */}
      <div>
        <button
          onClick={() => navigate(-1)}
          className="inline-flex items-center space-x-1.5 text-xs text-muted hover:text-white transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>Back to questions</span>
        </button>
      </div>

      {/* Main Question Card */}
      <div className="glass-card rounded-2xl p-5 sm:p-7 border border-white/10 shadow-xl">
        {/* Title */}
        <h1 className="text-xl sm:text-2xl font-extrabold text-white mb-3 leading-snug">
          {question.title}
        </h1>

        {/* Metadata row */}
        <div className="flex flex-wrap items-center gap-3 text-xs text-muted pb-4 border-b border-white/10">
          <Link
            to={`/users/${question.author.username}`}
            className="flex items-center space-x-2 group"
          >
            <div className="w-6 h-6 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-[10px] font-bold text-white">
              {question.author.displayName?.charAt(0).toUpperCase() ||
                question.author.username.charAt(0).toUpperCase()}
            </div>
            <span className="font-semibold text-white group-hover:text-primary-light transition-colors">
              {question.author.displayName || question.author.username}
            </span>
          </Link>

          {question.authorBadge && (
            <span className="inline-flex items-center text-[10px] font-semibold text-[#00D4A4] bg-[#00D4A4]/10 border border-[#00D4A4]/20 px-2 py-0.5 rounded-full">
              <Award className="w-3 h-3 mr-1" />
              {question.authorBadge}
            </span>
          )}

          <span>•</span>
          <span>Asked {formatRelativeTime(question.createdAt)}</span>

          <span>•</span>
          <span className="flex items-center space-x-1">
            <Eye className="w-3.5 h-3.5" />
            <span>{formatCompactNumber(question.viewCount)} views</span>
          </span>

          {question.communityName && (
            <>
              <span>•</span>
              <Link
                to={`/communities/${question.communitySlug}`}
                className="inline-flex items-center space-x-1 text-[#318BFF] hover:underline font-medium"
              >
                <Users2 className="w-3 h-3" />
                <span>c/{question.communityName}</span>
              </Link>
            </>
          )}
        </div>

        {/* Content & Vote Split Layout */}
        <div className="flex items-start gap-4 sm:gap-6 pt-5">
          {/* Question Vote Column */}
          <div className="flex flex-col items-center p-1.5 rounded-xl bg-[#060B16] border border-white/10 shrink-0">
            <button
              onClick={() => handleQuestionVote(1)}
              className={cn(
                'p-1.5 rounded-lg transition-colors',
                userVote === 1
                  ? 'text-[#00D4A4] bg-[#00D4A4]/15'
                  : 'text-muted hover:text-white hover:bg-white/5'
              )}
            >
              <ChevronUp className="w-6 h-6" />
            </button>

            <span
              className={cn(
                'text-sm font-extrabold my-1',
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
              onClick={() => handleQuestionVote(-1)}
              className={cn(
                'p-1.5 rounded-lg transition-colors',
                userVote === -1
                  ? 'text-danger bg-danger/15'
                  : 'text-muted hover:text-white hover:bg-white/5'
              )}
            >
              <ChevronDown className="w-6 h-6" />
            </button>

            <button
              onClick={handleQuestionBookmark}
              title={isBookmarked ? 'Remove bookmark' : 'Bookmark question'}
              className={cn(
                'p-1.5 mt-2 rounded-lg transition-colors',
                isBookmarked
                  ? 'text-[#F59E0B] bg-[#F59E0B]/15'
                  : 'text-muted hover:text-white hover:bg-white/5'
              )}
            >
              <Bookmark className="w-4 h-4" />
            </button>

            <button
              onClick={handleShare}
              title="Share question"
              className="p-1.5 mt-1 rounded-lg text-muted hover:text-white hover:bg-white/5 transition-colors relative"
            >
              <Share2 className="w-4 h-4" />
              {copySuccess && (
                <span className="absolute -top-7 left-1/2 -translate-x-1/2 px-2 py-0.5 rounded bg-black/80 text-[10px] text-white whitespace-nowrap shadow">
                  Copied!
                </span>
              )}
            </button>
          </div>

          {/* Question Body (Markdown) */}
          <div className="flex-1 min-w-0">
            <div className="markdown-body text-sm leading-relaxed">
              <ReactMarkdown remarkPlugins={[remarkGfm]}>
                {question.content}
              </ReactMarkdown>
            </div>

            {/* Tags Row */}
            <div className="flex flex-wrap gap-2 mt-6 pt-4 border-t border-white/5">
              {question.tags.map((tag) => (
                <button
                  key={tag}
                  onClick={() => navigate(`/questions?tag=${encodeURIComponent(tag)}`)}
                  className="tag-pill text-xs font-semibold px-2.5 py-1 rounded-lg hover:border-primary/50 transition-colors"
                >
                  #{tag}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Answers Section */}
      <div className="space-y-4 pt-4">
        {/* Section Header */}
        <div className="flex items-center justify-between border-b border-white/10 pb-3">
          <div className="flex items-center space-x-2">
            <h2 className="text-lg font-bold text-white">
              {answers.length} {answers.length === 1 ? 'Answer' : 'Answers'}
            </h2>
            {question.hasAcceptedAnswer && (
              <span className="flex items-center space-x-1 text-xs text-[#00D4A4] font-semibold bg-[#00D4A4]/10 border border-[#00D4A4]/20 px-2 py-0.5 rounded-full">
                <CheckCircle2 className="w-3.5 h-3.5" />
                <span>Solved</span>
              </span>
            )}
          </div>

          {/* Sorting control */}
          <div className="flex items-center space-x-1 bg-[#101C30] p-1 rounded-lg border border-white/10 text-xs">
            {['accepted', 'votes', 'newest'].map((mode) => (
              <button
                key={mode}
                onClick={() => setSortBy(mode)}
                className={cn(
                  'px-2.5 py-1 rounded capitalize font-medium transition-colors',
                  sortBy === mode
                    ? 'bg-primary/30 text-white'
                    : 'text-muted hover:text-white'
                )}
              >
                {mode === 'accepted' ? 'Accepted' : mode === 'votes' ? 'Highest Voted' : 'Newest'}
              </button>
            ))}
          </div>
        </div>

        {/* Answers List */}
        {answers.length === 0 ? (
          <div className="glass-card rounded-xl p-8 text-center text-muted">
            <MessageSquare className="w-8 h-8 mx-auto mb-2 opacity-50" />
            <p className="text-sm font-semibold text-white">No answers yet</p>
            <p className="text-xs text-muted-dark mt-1">
              Know how to solve this? Share your knowledge below!
            </p>
          </div>
        ) : (
          answers.map((answer) => {
            const isAccepted = answer.isAccepted;
            const explanation = aiExplanations[answer.id];
            const isExplainingThis = loadingAiAnswerId === answer.id;

            return (
              <div
                key={answer.id}
                className={cn(
                  'glass-card rounded-xl p-5 border transition-all',
                  isAccepted
                    ? 'border-[#00D4A4]/40 bg-[#00D4A4]/5 shadow-lg shadow-[#00D4A4]/5'
                    : 'border-white/10'
                )}
              >
                {/* Accepted Solution Banner */}
                {isAccepted && (
                  <div className="flex items-center space-x-2 mb-3 text-xs font-bold text-[#00D4A4] bg-[#00D4A4]/15 px-3 py-1.5 rounded-lg border border-[#00D4A4]/30">
                    <CheckCircle2 className="w-4 h-4" />
                    <span>Accepted Solution</span>
                  </div>
                )}

                <div className="flex items-start gap-4">
                  {/* Answer Vote Column */}
                  <div className="flex flex-col items-center p-1 rounded-xl bg-[#060B16] border border-white/10 shrink-0">
                    <button
                      onClick={() => handleAnswerVote(answer.id, 1)}
                      className={cn(
                        'p-1 rounded-lg transition-colors',
                        answer.userVote === 1
                          ? 'text-[#00D4A4] bg-[#00D4A4]/15'
                          : 'text-muted hover:text-white hover:bg-white/5'
                      )}
                    >
                      <ChevronUp className="w-5 h-5" />
                    </button>

                    <span
                      className={cn(
                        'text-xs font-extrabold my-0.5',
                        answer.userVote === 1
                          ? 'text-[#00D4A4]'
                          : answer.userVote === -1
                          ? 'text-danger'
                          : 'text-white'
                      )}
                    >
                      {answer.voteCount}
                    </span>

                    <button
                      onClick={() => handleAnswerVote(answer.id, -1)}
                      className={cn(
                        'p-1 rounded-lg transition-colors',
                        answer.userVote === -1
                          ? 'text-danger bg-danger/15'
                          : 'text-muted hover:text-white hover:bg-white/5'
                      )}
                    >
                      <ChevronDown className="w-5 h-5" />
                    </button>

                    {/* Accept solution button for question author */}
                    {isAuthor && !isAccepted && (
                      <button
                        onClick={() => handleAcceptAnswer(answer.id)}
                        title="Accept this answer as solution"
                        className="p-1.5 mt-2 rounded-lg text-muted hover:text-[#00D4A4] hover:bg-[#00D4A4]/10 transition-colors"
                      >
                        <CheckCircle2 className="w-4 h-4" />
                      </button>
                    )}
                  </div>

                  {/* Answer Body */}
                  <div className="flex-1 min-w-0">
                    <div className="markdown-body text-sm leading-relaxed">
                      <ReactMarkdown remarkPlugins={[remarkGfm]}>
                        {answer.content}
                      </ReactMarkdown>
                    </div>

                    {/* Author & Actions Bar */}
                    <div className="flex flex-wrap items-center justify-between gap-3 mt-4 pt-3 border-t border-white/5 text-xs">
                      {/* AI Copilot explanation triggers */}
                      <div className="flex flex-wrap items-center gap-1.5">
                        <span className="text-[10px] text-muted-dark font-medium flex items-center gap-1">
                          <Bot className="w-3 h-3 text-[#318BFF]" />
                          AI Explain:
                        </span>
                        <button
                          disabled={isExplainingThis}
                          onClick={() =>
                            handleRequestAiExplanation(answer.id, answer.content, 'beginner')
                          }
                          className="px-2 py-0.5 rounded text-[10px] font-semibold bg-white/5 hover:bg-primary/20 hover:border-primary/40 border border-white/5 text-muted hover:text-white transition-all"
                        >
                          Beginner
                        </button>
                        <button
                          disabled={isExplainingThis}
                          onClick={() =>
                            handleRequestAiExplanation(answer.id, answer.content, 'technical')
                          }
                          className="px-2 py-0.5 rounded text-[10px] font-semibold bg-white/5 hover:bg-primary/20 hover:border-primary/40 border border-white/5 text-muted hover:text-white transition-all"
                        >
                          Technical
                        </button>
                        <button
                          disabled={isExplainingThis}
                          onClick={() =>
                            handleRequestAiExplanation(answer.id, answer.content, 'code')
                          }
                          className="px-2 py-0.5 rounded text-[10px] font-semibold bg-white/5 hover:bg-primary/20 hover:border-primary/40 border border-white/5 text-muted hover:text-white transition-all"
                        >
                          Code Breakdown
                        </button>
                      </div>

                      {/* Author chip */}
                      <div className="flex items-center space-x-2 text-muted">
                        <span>answered {formatRelativeTime(answer.createdAt)}</span>
                        <Link
                          to={`/users/${answer.author.username}`}
                          className="flex items-center space-x-1.5 text-white font-medium hover:text-primary-light"
                        >
                          <div className="w-5 h-5 rounded-full bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-[10px] font-bold text-white">
                            {answer.author.displayName?.charAt(0).toUpperCase() ||
                              answer.author.username.charAt(0).toUpperCase()}
                          </div>
                          <span>{answer.author.displayName || answer.author.username}</span>
                        </Link>
                      </div>
                    </div>

                    {/* AI Explanation Accordion if triggered */}
                    {isExplainingThis && (
                      <div className="mt-3 p-3 rounded-lg bg-primary/10 border border-primary/30 flex items-center space-x-2 text-xs text-primary-light animate-pulse">
                        <Sparkles className="w-4 h-4" />
                        <span>QueryStack AI is generating an explanation...</span>
                      </div>
                    )}

                    {explanation && (
                      <div className="mt-3 p-4 rounded-xl bg-[#0B1424] border border-[#6554FF]/40 text-xs space-y-2 animate-in fade-in duration-200">
                        <div className="flex items-center justify-between text-primary-light font-bold">
                          <span className="flex items-center gap-1.5">
                            <Sparkles className="w-3.5 h-3.5 text-[#318BFF]" />
                            AI Explanation ({explanation.mode})
                          </span>
                          <button
                            onClick={() =>
                              setAiExplanations((prev) => {
                                const next = { ...prev };
                                delete next[answer.id];
                                return next;
                              })
                            }
                            className="text-muted hover:text-white text-[10px]"
                          >
                            Dismiss
                          </button>
                        </div>
                        <p className="text-white leading-relaxed">{explanation.explanation}</p>
                        {explanation.followUpQuestions && explanation.followUpQuestions.length > 0 && (
                          <div className="pt-2 border-t border-white/10">
                            <p className="text-[11px] text-muted-dark font-semibold">
                              Follow-up questions to explore:
                            </p>
                            <ul className="list-disc list-inside text-muted text-[11px] space-y-0.5 mt-1">
                              {explanation.followUpQuestions.map((q, i) => (
                                <li key={i}>{q}</li>
                              ))}
                            </ul>
                          </div>
                        )}
                      </div>
                    )}

                    {/* Comments Thread */}
                    <div className="mt-4 pt-3 border-t border-white/5 space-y-2">
                      {answer.comments && answer.comments.length > 0 && (
                        <div className="space-y-1.5 pl-3 border-l-2 border-white/10">
                          {answer.comments.map((comment) => (
                            <div key={comment.id} className="text-xs text-muted leading-snug">
                              <span className="text-white font-medium">
                                @{comment.author.username}:{' '}
                              </span>
                              <span>{comment.content}</span>{' '}
                              <span className="text-[10px] text-muted-dark">
                                • {formatRelativeTime(comment.createdAt)}
                              </span>
                            </div>
                          ))}
                        </div>
                      )}

                      {/* Add Comment Trigger & Input */}
                      {isAddingCommentId === answer.id ? (
                        <div className="flex items-center space-x-2 pt-2">
                          <input
                            type="text"
                            value={commentInputs[answer.id] || ''}
                            onChange={(e) =>
                              setCommentInputs({ ...commentInputs, [answer.id]: e.target.value })
                            }
                            placeholder="Add a constructive comment..."
                            className="flex-1 px-3 py-1.5 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white placeholder-muted-dark focus:outline-none focus:border-primary"
                          />
                          <button
                            onClick={() => handleAddComment(answer.id)}
                            className="px-3 py-1.5 rounded-lg btn-primary-gradient text-xs font-semibold text-white"
                          >
                            Comment
                          </button>
                          <button
                            onClick={() => setIsAddingCommentId(null)}
                            className="px-2 text-xs text-muted hover:text-white"
                          >
                            Cancel
                          </button>
                        </div>
                      ) : (
                        <button
                          onClick={() => setIsAddingCommentId(answer.id)}
                          className="text-[11px] text-muted-dark hover:text-primary-light transition-colors"
                        >
                          + Add a comment
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            );
          })
        )}
      </div>

      {/* Answer Submission Editor */}
      <div className="glass-card rounded-2xl p-5 sm:p-7 border border-white/10 shadow-xl mt-8">
        <div className="flex items-center justify-between mb-3">
          <h3 className="text-base font-bold text-white flex items-center space-x-2">
            <span>Your Answer</span>
          </h3>

          <div className="flex items-center space-x-2 text-xs">
            <button
              type="button"
              onClick={() => setIsPreviewMode(false)}
              className={cn(
                'px-2.5 py-1 rounded-md font-medium transition-colors',
                !isPreviewMode ? 'bg-[#101C30] text-white border border-white/10' : 'text-muted'
              )}
            >
              Write
            </button>
            <button
              type="button"
              onClick={() => setIsPreviewMode(true)}
              className={cn(
                'px-2.5 py-1 rounded-md font-medium transition-colors',
                isPreviewMode ? 'bg-[#101C30] text-white border border-white/10' : 'text-muted'
              )}
            >
              Preview
            </button>
          </div>
        </div>

        <form onSubmit={handlePostAnswer} className="space-y-4">
          {!isPreviewMode ? (
            <textarea
              rows={8}
              value={newAnswerContent}
              onChange={(e) => setNewAnswerContent(e.target.value)}
              placeholder="Provide a detailed, helpful solution with code snippets, diagrams, or explanations..."
              required
              className="w-full p-4 rounded-xl bg-[#060B16] border border-white/10 focus:border-primary text-sm text-white placeholder-muted-dark focus:outline-none font-mono resize-y"
            />
          ) : (
            <div className="min-h-[160px] p-4 rounded-xl bg-[#060B16] border border-white/10 markdown-body text-sm">
              {newAnswerContent.trim() ? (
                <ReactMarkdown remarkPlugins={[remarkGfm]}>
                  {newAnswerContent}
                </ReactMarkdown>
              ) : (
                <span className="text-muted-dark italic">Nothing to preview.</span>
              )}
            </div>
          )}

          <div className="flex items-center justify-between pt-2">
            <span className="text-[11px] text-muted">
              Supports Markdown formatting and GitHub flavored code blocks.
            </span>

            <button
              type="submit"
              disabled={isSubmittingAnswer || !newAnswerContent.trim()}
              className="px-5 py-2.5 rounded-xl btn-primary-gradient font-bold text-xs text-white shadow-md disabled:opacity-40 transition-all flex items-center space-x-2"
            >
              <Send className="w-3.5 h-3.5" />
              <span>{isSubmittingAnswer ? 'Posting...' : 'Post Your Answer'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
