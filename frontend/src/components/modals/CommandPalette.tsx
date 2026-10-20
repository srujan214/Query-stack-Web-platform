import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Search,
  X,
  HelpCircle,
  Hash,
  User,
  Users2,
  Sparkles,
  PlusCircle,
  Compass,
  Trophy,
  ArrowRight,
} from 'lucide-react';
import { useUIStore } from '../../stores/uiStore';
import { searchService, SearchResults } from '../../services/searchService';

export const CommandPalette: React.FC = () => {
  const { isCommandPaletteOpen, closeCommandPalette, setActiveTagFilter } = useUIStore();
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<SearchResults | null>(null);
  const [loading, setLoading] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const navigate = useNavigate();

  useEffect(() => {
    if (isCommandPaletteOpen) {
      setTimeout(() => inputRef.current?.focus(), 50);
    } else {
      setQuery('');
      setResults(null);
    }
  }, [isCommandPaletteOpen]);

  useEffect(() => {
    if (!query.trim()) {
      setResults(null);
      return;
    }

    const timer = setTimeout(async () => {
      setLoading(true);
      try {
        const res = await searchService.search(query.trim(), 5);
        setResults(res);
      } catch {
        setResults(null);
      } finally {
        setLoading(false);
      }
    }, 250);

    return () => clearTimeout(timer);
  }, [query]);

  // Handle escape key
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && isCommandPaletteOpen) {
        closeCommandPalette();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isCommandPaletteOpen, closeCommandPalette]);

  if (!isCommandPaletteOpen) return null;

  const quickActions = [
    {
      label: 'Ask a Question',
      icon: PlusCircle,
      action: () => {
        closeCommandPalette();
        navigate('/questions/ask');
      },
    },
    {
      label: 'Ask AI Copilot',
      icon: Sparkles,
      action: () => {
        closeCommandPalette();
        navigate('/ai');
      },
    },
    {
      label: 'Explore Communities',
      icon: Users2,
      action: () => {
        closeCommandPalette();
        navigate('/communities');
      },
    },
    {
      label: 'Contributor Leaderboard',
      icon: Trophy,
      action: () => {
        closeCommandPalette();
        navigate('/leaderboard');
      },
    },
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-start justify-center pt-16 sm:pt-24 px-4 bg-black/75 backdrop-blur-sm animate-in fade-in duration-150">
      <div
        className="fixed inset-0"
        onClick={closeCommandPalette}
      />

      <div className="relative w-full max-w-2xl bg-[#0B1424] border border-white/15 rounded-2xl shadow-2xl shadow-black overflow-hidden z-10 animate-in zoom-in-95 duration-150">
        {/* Search Input Bar */}
        <div className="flex items-center px-4 py-3.5 border-b border-white/10 bg-[#101C30]/50">
          <Search className="w-5 h-5 text-muted mr-3 flex-shrink-0" />
          <input
            ref={inputRef}
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Type to search questions, tags, users, or commands..."
            className="flex-1 bg-transparent border-none text-white placeholder-muted focus:outline-none text-sm"
          />
          {loading && (
            <div className="w-4 h-4 border-2 border-primary border-t-transparent rounded-full animate-spin mr-2" />
          )}
          <button
            onClick={closeCommandPalette}
            className="p-1 rounded-md text-muted hover:text-white hover:bg-white/10"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Content Section */}
        <div className="max-h-[60vh] overflow-y-auto p-4 space-y-4">
          {/* Quick Actions (when query is empty) */}
          {!query.trim() && (
            <div>
              <p className="text-[11px] font-bold text-muted uppercase tracking-wider mb-2">
                Quick Shortcuts
              </p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {quickActions.map((qa, i) => {
                  const Icon = qa.icon;
                  return (
                    <button
                      key={i}
                      onClick={qa.action}
                      className="flex items-center justify-between p-2.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/5 transition-colors text-left group"
                    >
                      <div className="flex items-center space-x-2.5">
                        <Icon className="w-4 h-4 text-[#8B7EFF] group-hover:text-[#318BFF] transition-colors" />
                        <span className="text-xs font-semibold text-white">
                          {qa.label}
                        </span>
                      </div>
                      <ArrowRight className="w-3.5 h-3.5 text-muted group-hover:text-white group-hover:translate-x-0.5 transition-all" />
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {/* Results: Questions */}
          {results && results.questions && results.questions.length > 0 && (
            <div>
              <p className="text-[11px] font-bold text-muted uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <HelpCircle className="w-3.5 h-3.5 text-[#318BFF]" />
                Questions ({results.questions.length})
              </p>
              <div className="space-y-1">
                {results.questions.map((q) => (
                  <div
                    key={q.id}
                    onClick={() => {
                      closeCommandPalette();
                      navigate(`/questions/${q.slug}`);
                    }}
                    className="p-2.5 rounded-lg hover:bg-white/5 cursor-pointer transition-colors"
                  >
                    <p className="text-xs font-semibold text-white hover:text-primary-light">
                      {q.title}
                    </p>
                    <div className="flex items-center space-x-3 mt-1 text-[11px] text-muted">
                      <span>by @{q.author.username}</span>
                      <span>•</span>
                      <span>{q.voteCount} votes</span>
                      <span>•</span>
                      <span>{q.answerCount} answers</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Results: Tags */}
          {results && results.tags && results.tags.length > 0 && (
            <div>
              <p className="text-[11px] font-bold text-muted uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <Hash className="w-3.5 h-3.5 text-[#8B7EFF]" />
                Tags ({results.tags.length})
              </p>
              <div className="flex flex-wrap gap-2">
                {results.tags.map((t) => (
                  <button
                    key={t.id}
                    onClick={() => {
                      setActiveTagFilter(t.name);
                      closeCommandPalette();
                      navigate(`/questions?tag=${encodeURIComponent(t.name)}`);
                    }}
                    className="tag-pill px-3 py-1 rounded-lg text-xs font-medium flex items-center space-x-1"
                  >
                    <Hash className="w-3 h-3 text-[#8B7EFF]" />
                    <span>{t.name}</span>
                    <span className="text-[10px] text-muted-dark">({t.questionCount})</span>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Results: Users */}
          {results && results.users && results.users.length > 0 && (
            <div>
              <p className="text-[11px] font-bold text-muted uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <User className="w-3.5 h-3.5 text-[#00D4A4]" />
                Users ({results.users.length})
              </p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {results.users.map((u) => (
                  <div
                    key={u.id}
                    onClick={() => {
                      closeCommandPalette();
                      navigate(`/users/${u.username}`);
                    }}
                    className="flex items-center space-x-2.5 p-2 rounded-lg hover:bg-white/5 cursor-pointer transition-colors"
                  >
                    <div className="w-6 h-6 rounded-full bg-primary flex items-center justify-center text-xs font-bold text-white">
                      {u.username.charAt(0).toUpperCase()}
                    </div>
                    <div className="min-w-0">
                      <p className="text-xs font-semibold text-white truncate">{u.displayName || u.username}</p>
                      <p className="text-[10px] text-muted">@{u.username} • Level {u.level}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Empty state when searching and no results found */}
          {results &&
            results.questions.length === 0 &&
            results.tags.length === 0 &&
            results.users.length === 0 &&
            results.communities.length === 0 && (
              <div className="py-8 text-center text-muted">
                <p className="text-sm font-medium">No results found for "{query}"</p>
                <p className="text-xs text-muted-dark mt-1">
                  Try searching for another keyword or ask QueryStack AI.
                </p>
              </div>
            )}
        </div>

        {/* Footer info */}
        <div className="px-4 py-2.5 bg-[#060B16] border-t border-white/10 flex items-center justify-between text-[11px] text-muted">
          <span>Navigate with mouse or shortcuts</span>
          <div className="flex items-center space-x-1">
            <kbd className="px-1.5 py-0.5 bg-white/5 border border-white/10 rounded">ESC</kbd>
            <span>to close</span>
          </div>
        </div>
      </div>
    </div>
  );
};
