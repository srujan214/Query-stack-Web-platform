import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import {
  Sparkles,
  Bot,
  AlertTriangle,
  Check,
  Plus,
  X,
  Save,
  Send,
  HelpCircle,
  ExternalLink,
  Users2,
  FileText,
} from 'lucide-react';
import { questionService } from '../services/questionService';
import { communityService } from '../services/communityService';
import { aiService, QuestionAssistanceResult } from '../services/aiService';
import { CommunitySummary } from '../types';
import { useAuthStore } from '../stores/authStore';
import { useUIStore } from '../stores/uiStore';
import { cn } from '../lib/utils';

export const AskQuestionPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [tagInput, setTagInput] = useState('');
  const [tags, setTags] = useState<string[]>(['spring-boot']);
  const [communityId, setCommunityId] = useState<number | undefined>(undefined);
  const [communities, setCommunities] = useState<CommunitySummary[]>([]);

  const [isPreview, setIsPreview] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isAnalyzingAi, setIsAnalyzingAi] = useState(false);
  const [aiAnalysis, setAiAnalysis] = useState<QuestionAssistanceResult | null>(null);
  const [draftSavedMessage, setDraftSavedMessage] = useState<string | null>(null);

  // Check auth
  useEffect(() => {
    if (!user) {
      openAuthModal('login');
    }
  }, [user, openAuthModal]);

  // Load communities and draft
  useEffect(() => {
    communityService
      .getAllCommunities(0, 50)
      .then((res) => {
        setCommunities(res.content);
        if (res.content.length > 0) {
          setCommunityId(res.content[0].id);
        }
      })
      .catch(() => {});

    // Try restoring draft
    questionService
      .getDraft()
      .then((draft) => {
        if (draft && (draft.title || draft.content)) {
          if (draft.title) setTitle(draft.title);
          if (draft.content) setContent(draft.content);
          if (draft.tags && draft.tags.length > 0) setTags(draft.tags);
          if (draft.communityId) setCommunityId(draft.communityId);
        }
      })
      .catch(() => {});
  }, []);

  const handleAddTag = (tagToAdd?: string) => {
    const t = (tagToAdd || tagInput).trim().toLowerCase().replace(/^#/, '');
    if (t && !tags.includes(t) && tags.length < 5) {
      setTags([...tags, t]);
      setTagInput('');
    }
  };

  const handleRemoveTag = (tagToRemove: string) => {
    setTags(tags.filter((t) => t !== tagToRemove));
  };

  const handleKeyDownTag = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' || e.key === ',') {
      e.preventDefault();
      handleAddTag();
    }
  };

  const handleAnalyzeWithAi = async () => {
    if (!title.trim() && !content.trim()) return;
    setIsAnalyzingAi(true);
    try {
      const res = await aiService.improveQuestion({
        title: title.trim(),
        content: content.trim(),
        tags,
      });
      setAiAnalysis(res);
    } catch (err: any) {
      alert(err.message || 'AI Analysis failed');
    } finally {
      setIsAnalyzingAi(false);
    }
  };

  const handleApplyAiTitle = () => {
    if (aiAnalysis?.suggestedTitle) {
      setTitle(aiAnalysis.suggestedTitle);
    }
  };

  const handleSaveDraft = async () => {
    try {
      await questionService.saveDraft({
        title,
        content,
        tags,
        communityId,
      });
      setDraftSavedMessage('Draft saved successfully!');
      setTimeout(() => setDraftSavedMessage(null), 3000);
    } catch {
      setDraftSavedMessage('Failed to save draft.');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      openAuthModal('login');
      return;
    }

    if (title.length < 10) {
      alert('Title must be at least 10 characters long.');
      return;
    }
    if (content.length < 20) {
      alert('Content must be at least 20 characters long.');
      return;
    }
    if (tags.length === 0) {
      alert('Please add at least 1 tag.');
      return;
    }

    setIsSubmitting(true);
    try {
      const created = await questionService.createQuestion({
        title: title.trim(),
        content: content.trim(),
        tags,
        communityId,
      });
      navigate(`/questions/${created.slug}`);
    } catch (err: any) {
      alert(err.message || 'Failed to publish question.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      {/* Page Title & Guidelines banner */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-white">Ask a Public Question</h1>
          <p className="text-xs text-muted mt-1">
            Be specific, provide context, and include code snippets or reproduction steps.
          </p>
        </div>

        <div className="flex items-center space-x-2">
          <button
            type="button"
            onClick={handleSaveDraft}
            className="px-3 py-1.5 rounded-lg bg-white/5 hover:bg-white/10 border border-white/10 text-xs font-semibold text-muted hover:text-white transition-colors flex items-center space-x-1.5"
          >
            <Save className="w-3.5 h-3.5" />
            <span>Save Draft</span>
          </button>

          {draftSavedMessage && (
            <span className="text-xs text-[#00D4A4] font-medium animate-in fade-in">
              {draftSavedMessage}
            </span>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Form (2 cols) */}
        <div className="lg:col-span-2 space-y-5">
          <form onSubmit={handleSubmit} className="space-y-5">
            {/* Title Card */}
            <div className="glass-card rounded-xl p-5 border border-white/10 space-y-2">
              <label className="block text-sm font-bold text-white">
                Title <span className="text-danger">*</span>
              </label>
              <p className="text-xs text-muted leading-tight">
                Be specific and imagine you are asking a question to another developer.
              </p>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. How to properly configure Virtual Threads with Spring Boot 3.4 and HikariCP?"
                required
                minLength={10}
                maxLength={300}
                className="w-full px-4 py-2.5 rounded-xl bg-[#060B16] border border-white/10 focus:border-primary text-sm text-white placeholder-muted-dark focus:outline-none"
              />
              <div className="flex justify-between text-[11px] text-muted-dark">
                <span>Minimum 10 characters</span>
                <span>{title.length}/300</span>
              </div>
            </div>

            {/* Community Selector Card */}
            <div className="glass-card rounded-xl p-5 border border-white/10 space-y-2">
              <label className="block text-sm font-bold text-white flex items-center gap-1.5">
                <Users2 className="w-4 h-4 text-[#318BFF]" />
                <span>Post in Community (Optional)</span>
              </label>
              <select
                value={communityId || ''}
                onChange={(e) => setCommunityId(e.target.value ? Number(e.target.value) : undefined)}
                className="w-full px-4 py-2 rounded-xl bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white focus:outline-none"
              >
                <option value="">None (Global Feed)</option>
                {communities.map((c) => (
                  <option key={c.id} value={c.id}>
                    c/{c.name} ({c.memberCount} members)
                  </option>
                ))}
              </select>
            </div>

            {/* Content Editor Card */}
            <div className="glass-card rounded-xl p-5 border border-white/10 space-y-2">
              <div className="flex items-center justify-between">
                <div>
                  <label className="block text-sm font-bold text-white">
                    What are the details of your problem? <span className="text-danger">*</span>
                  </label>
                  <p className="text-xs text-muted leading-tight mt-0.5">
                    Introduce the problem and expand on what you put in the title.
                  </p>
                </div>

                <div className="flex items-center space-x-1 bg-[#060B16] p-1 rounded-lg border border-white/10 text-xs">
                  <button
                    type="button"
                    onClick={() => setIsPreview(false)}
                    className={cn(
                      'px-2.5 py-1 rounded font-medium transition-colors',
                      !isPreview ? 'bg-[#101C30] text-white shadow' : 'text-muted'
                    )}
                  >
                    Write
                  </button>
                  <button
                    type="button"
                    onClick={() => setIsPreview(true)}
                    className={cn(
                      'px-2.5 py-1 rounded font-medium transition-colors',
                      isPreview ? 'bg-[#101C30] text-white shadow' : 'text-muted'
                    )}
                  >
                    Preview
                  </button>
                </div>
              </div>

              {!isPreview ? (
                <textarea
                  rows={12}
                  value={content}
                  onChange={(e) => setContent(e.target.value)}
                  placeholder="Describe what you tried, what you expected, and paste the exact error stack trace or code snippet..."
                  required
                  minLength={20}
                  className="w-full p-4 rounded-xl bg-[#060B16] border border-white/10 focus:border-primary text-sm text-white placeholder-muted-dark focus:outline-none font-mono resize-y"
                />
              ) : (
                <div className="min-h-[260px] p-4 rounded-xl bg-[#060B16] border border-white/10 markdown-body text-sm">
                  {content.trim() ? (
                    <ReactMarkdown remarkPlugins={[remarkGfm]}>
                      {content}
                    </ReactMarkdown>
                  ) : (
                    <span className="text-muted-dark italic">Nothing to preview yet.</span>
                  )}
                </div>
              )}
            </div>

            {/* Tags Card */}
            <div className="glass-card rounded-xl p-5 border border-white/10 space-y-3">
              <label className="block text-sm font-bold text-white">
                Tags <span className="text-danger">*</span>
              </label>
              <p className="text-xs text-muted leading-tight">
                Add up to 5 tags to describe what your question is about (press Enter or comma).
              </p>

              <div className="flex flex-wrap items-center gap-2 p-2 rounded-xl bg-[#060B16] border border-white/10">
                {tags.map((tag) => (
                  <span
                    key={tag}
                    className="inline-flex items-center space-x-1.5 px-2.5 py-1 rounded-md bg-primary/20 text-[#8B7EFF] border border-primary/30 text-xs font-semibold"
                  >
                    <span>#{tag}</span>
                    <button
                      type="button"
                      onClick={() => handleRemoveTag(tag)}
                      className="hover:text-white"
                    >
                      <X className="w-3 h-3" />
                    </button>
                  </span>
                ))}

                {tags.length < 5 && (
                  <input
                    type="text"
                    value={tagInput}
                    onChange={(e) => setTagInput(e.target.value)}
                    onKeyDown={handleKeyDownTag}
                    placeholder={tags.length === 0 ? 'e.g. spring-boot, java-25' : 'Add tag...'}
                    className="flex-1 min-w-[120px] bg-transparent text-xs text-white placeholder-muted-dark focus:outline-none px-2 py-1"
                  />
                )}
              </div>
            </div>

            {/* Submit Bar */}
            <div className="flex items-center justify-between pt-2">
              <button
                type="button"
                onClick={handleAnalyzeWithAi}
                disabled={isAnalyzingAi || (!title && !content)}
                className="px-4 py-2.5 rounded-xl btn-ai-gradient text-xs font-semibold text-white flex items-center space-x-2 transition-all"
              >
                <Sparkles className="w-4 h-4 text-[#318BFF]" />
                <span>{isAnalyzingAi ? 'Analyzing...' : '✨ Enhance with AI Copilot'}</span>
              </button>

              <button
                type="submit"
                disabled={isSubmitting}
                className="px-6 py-2.5 rounded-xl btn-primary-gradient font-bold text-xs text-white shadow-md transition-all flex items-center space-x-2 disabled:opacity-40"
              >
                <Send className="w-4 h-4" />
                <span>{isSubmitting ? 'Publishing...' : 'Review & Publish Question'}</span>
              </button>
            </div>
          </form>
        </div>

        {/* AI Copilot Side Assistant Column (1 col) */}
        <div className="space-y-4">
          <div className="glass-card rounded-xl p-5 border border-[#6554FF]/30 shadow-lg relative overflow-hidden">
            <div className="flex items-center space-x-2 mb-3">
              <div className="w-7 h-7 rounded-lg bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-white">
                <Bot className="w-4 h-4" />
              </div>
              <div>
                <h3 className="text-xs font-bold text-white uppercase tracking-wider">
                  AI Question Copilot
                </h3>
                <p className="text-[10px] text-muted">Quality & Duplication Assistant</p>
              </div>
            </div>

            {isAnalyzingAi ? (
              <div className="py-8 text-center text-xs text-muted space-y-2">
                <div className="w-6 h-6 border-2 border-primary border-t-transparent rounded-full animate-spin mx-auto" />
                <p>Analyzing title clarity, checking for duplicate questions, and evaluating tags...</p>
              </div>
            ) : aiAnalysis ? (
              <div className="space-y-4 text-xs">
                {/* Clarity score */}
                <div className="p-3 rounded-lg bg-white/5 border border-white/5 flex items-center justify-between">
                  <span className="text-muted">Clarity Score:</span>
                  <span className="font-bold text-[#00D4A4]">{aiAnalysis.readabilityScore}</span>
                </div>

                {/* Suggested title */}
                {aiAnalysis.suggestedTitle && aiAnalysis.suggestedTitle !== title && (
                  <div className="p-3 rounded-lg bg-[#16223B] border border-primary/40 space-y-2">
                    <p className="text-[11px] font-semibold text-primary-light">
                      AI Suggested Title:
                    </p>
                    <p className="text-xs text-white font-medium">{aiAnalysis.suggestedTitle}</p>
                    <button
                      type="button"
                      onClick={handleApplyAiTitle}
                      className="px-2.5 py-1 rounded bg-primary/30 hover:bg-primary/50 text-[11px] font-semibold text-white flex items-center space-x-1"
                    >
                      <Check className="w-3 h-3" />
                      <span>Use this title</span>
                    </button>
                  </div>
                )}

                {/* Feedback */}
                {aiAnalysis.feedback && (
                  <div className="space-y-1">
                    <p className="text-[11px] font-semibold text-muted uppercase">Feedback:</p>
                    <p className="text-muted leading-relaxed">{aiAnalysis.feedback}</p>
                  </div>
                )}

                {/* Recommended tags */}
                {aiAnalysis.recommendedTags && aiAnalysis.recommendedTags.length > 0 && (
                  <div className="space-y-1.5">
                    <p className="text-[11px] font-semibold text-muted uppercase">
                      Recommended Tags:
                    </p>
                    <div className="flex flex-wrap gap-1.5">
                      {aiAnalysis.recommendedTags.map((rt) => (
                        <button
                          key={rt}
                          type="button"
                          onClick={() => handleAddTag(rt)}
                          className="tag-pill text-[10px] px-2 py-0.5 rounded flex items-center space-x-1"
                        >
                          <Plus className="w-2.5 h-2.5" />
                          <span>#{rt}</span>
                        </button>
                      ))}
                    </div>
                  </div>
                )}

                {/* Duplicates warning */}
                {aiAnalysis.potentialDuplicates && aiAnalysis.potentialDuplicates.length > 0 && (
                  <div className="p-3 rounded-lg bg-warning/10 border border-warning/30 space-y-2">
                    <div className="flex items-center space-x-1.5 text-warning font-semibold text-[11px]">
                      <AlertTriangle className="w-3.5 h-3.5" />
                      <span>Similar questions found:</span>
                    </div>
                    <div className="space-y-1.5">
                      {aiAnalysis.potentialDuplicates.map((dup) => (
                        <Link
                          key={dup.id}
                          to={`/questions/${dup.slug}`}
                          target="_blank"
                          className="block text-white hover:text-primary-light transition-colors text-[11px] leading-snug truncate"
                        >
                          • {dup.title}
                        </Link>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            ) : (
              <div className="space-y-3 text-xs text-muted leading-relaxed">
                <p>
                  Click <strong className="text-white">Enhance with AI Copilot</strong> below to:
                </p>
                <ul className="list-disc list-inside space-y-1 text-muted-dark">
                  <li>Detect ambiguous phrasing or missing stack traces</li>
                  <li>Automatically recommend trending topic tags</li>
                  <li>Check if this problem was already answered before</li>
                </ul>
              </div>
            )}
          </div>

          {/* Tips Card */}
          <div className="glass-card rounded-xl p-5 border border-white/5 text-xs text-muted space-y-2">
            <h4 className="font-bold text-white flex items-center gap-1.5">
              <HelpCircle className="w-4 h-4 text-[#00D4A4]" />
              Writing Great Questions
            </h4>
            <p>1. Summarize the specific technical goal in the title.</p>
            <p>2. Share the code snippet causing the issue, not a screenshot.</p>
            <p>3. Include configuration files or framework versions (e.g. Java 25, Spring Boot 3.4).</p>
          </div>
        </div>
      </div>
    </div>
  );
};
