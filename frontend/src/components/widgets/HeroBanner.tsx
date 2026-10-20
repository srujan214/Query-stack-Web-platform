import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, ShieldCheck, Zap, MessageSquareQuote, ArrowRight, Bot } from 'lucide-react';

export const HeroBanner: React.FC = () => {
  const navigate = useNavigate();

  return (
    <div className="relative overflow-hidden rounded-2xl hero-gradient p-5 sm:p-7 border border-[#6554FF]/25 shadow-xl shadow-black/40 mb-6">
      {/* Decorative gradient glowing spheres */}
      <div className="absolute -top-16 -right-16 w-64 h-64 bg-[#6554FF]/20 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute -bottom-16 -left-16 w-64 h-64 bg-[#318BFF]/15 rounded-full blur-3xl pointer-events-none" />

      <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="max-w-xl space-y-3">
          <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-white/5 border border-white/10 text-xs text-primary-light font-medium backdrop-blur-sm">
            <Sparkles className="w-3.5 h-3.5 text-[#318BFF]" />
            <span>Next-Generation Knowledge & Problem Solving Platform</span>
          </div>

          <h1 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold tracking-tight text-white leading-tight">
            Better Questions.{' '}
            <span className="bg-gradient-to-r from-[#6554FF] via-[#318BFF] to-[#00D4A4] bg-clip-text text-transparent">
              Deeper Answers.
            </span>
          </h1>

          <p className="text-sm sm:text-base text-muted leading-relaxed">
            A smarter developer community where students, senior engineers, and curious minds learn together with verified solutions and integrated AI assistance.
          </p>

          {/* Feature Highlights Pills */}
          <div className="flex flex-wrap items-center gap-2 pt-1">
            <span className="inline-flex items-center space-x-1.5 px-2.5 py-1 rounded-lg bg-[#101C30]/80 border border-white/10 text-xs font-medium text-white shadow-sm">
              <Bot className="w-3.5 h-3.5 text-[#6554FF]" />
              <span>AI Powered</span>
            </span>

            <span className="inline-flex items-center space-x-1.5 px-2.5 py-1 rounded-lg bg-[#101C30]/80 border border-white/10 text-xs font-medium text-white shadow-sm">
              <ShieldCheck className="w-3.5 h-3.5 text-[#00D4A4]" />
              <span>Community Verified</span>
            </span>

            <span className="inline-flex items-center space-x-1.5 px-2.5 py-1 rounded-lg bg-[#101C30]/80 border border-white/10 text-xs font-medium text-white shadow-sm">
              <Zap className="w-3.5 h-3.5 text-[#318BFF]" />
              <span>Smart Search</span>
            </span>

            <span className="inline-flex items-center space-x-1.5 px-2.5 py-1 rounded-lg bg-[#101C30]/80 border border-white/10 text-xs font-medium text-white shadow-sm">
              <MessageSquareQuote className="w-3.5 h-3.5 text-[#F59E0B]" />
              <span>Clean Discussions</span>
            </span>
          </div>
        </div>

        {/* Callout box for AI Copilot */}
        <div className="shrink-0 md:w-64 p-4 rounded-xl bg-[#0B1424]/80 border border-white/10 backdrop-blur-md shadow-lg flex flex-col justify-between space-y-3">
          <div>
            <div className="flex items-center space-x-2 text-xs font-bold text-white mb-1">
              <Sparkles className="w-4 h-4 text-[#318BFF]" />
              <span>QueryStack AI</span>
            </div>
            <p className="text-[11px] text-muted leading-relaxed">
              Test queries with our multi-model streaming assistant. Debug errors, get refactor suggestions, and summarize complex threads.
            </p>
          </div>

          <button
            onClick={() => navigate('/ai')}
            className="w-full py-2 px-3 rounded-lg btn-ai-gradient text-xs font-semibold text-white flex items-center justify-center space-x-1.5 hover:border-primary transition-all"
          >
            <span>Try AI Assistant</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>
      </div>
    </div>
  );
};
