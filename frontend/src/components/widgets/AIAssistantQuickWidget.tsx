import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, Send, Bot } from 'lucide-react';

export const AIAssistantQuickWidget: React.FC = () => {
  const [prompt, setPrompt] = useState('');
  const navigate = useNavigate();

  const handleSend = (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    if (!prompt.trim()) return;
    navigate(`/ai?q=${encodeURIComponent(prompt.trim())}`);
  };

  const handleQuickChip = (text: string) => {
    navigate(`/ai?q=${encodeURIComponent(text)}`);
  };

  return (
    <div className="p-4 rounded-xl glass-card relative overflow-hidden border border-[#6554FF]/25 shadow-lg shadow-[#6554FF]/10">
      {/* Background glow accent */}
      <div className="absolute top-0 right-0 w-32 h-32 bg-[#6554FF]/10 rounded-full blur-2xl pointer-events-none" />

      <div className="flex items-center space-x-2 mb-2">
        <div className="w-6 h-6 rounded-lg bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-white">
          <Bot className="w-3.5 h-3.5" />
        </div>
        <h3 className="text-xs font-bold text-white uppercase tracking-wider flex items-center gap-1.5">
          <span>AI Knowledge Copilot</span>
          <span className="text-[9px] px-1.5 py-0.2 rounded-full bg-primary/20 text-primary-light font-bold">
            Live
          </span>
        </h3>
      </div>

      <p className="text-[11px] text-muted mb-3 leading-snug">
        Instant architectural guidance, bug analysis, and code explanations.
      </p>

      {/* Preset question pills */}
      <div className="flex flex-wrap gap-1.5 mb-3">
        {[
          'Debug NullPointerException',
          'Optimize JPA N+1 query',
          'Java 25 Scoped Values',
        ].map((chip) => (
          <button
            key={chip}
            onClick={() => handleQuickChip(chip)}
            className="text-[10px] text-muted hover:text-white px-2 py-1 rounded-md bg-white/5 hover:bg-primary/20 hover:border-primary/40 border border-white/5 transition-all text-left"
          >
            {chip}
          </button>
        ))}
      </div>

      {/* Input Form */}
      <form onSubmit={handleSend} className="relative">
        <input
          type="text"
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          placeholder="Ask a technical query..."
          className="w-full pl-3 pr-8 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none transition-colors"
        />
        <button
          type="submit"
          disabled={!prompt.trim()}
          className="absolute right-1.5 top-1/2 -translate-y-1/2 p-1.5 rounded-md text-muted hover:text-white hover:bg-primary disabled:opacity-40 disabled:hover:bg-transparent transition-all"
        >
          <Send className="w-3 h-3" />
        </button>
      </form>
    </div>
  );
};
