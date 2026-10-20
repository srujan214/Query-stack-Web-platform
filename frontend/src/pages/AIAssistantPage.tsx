import React, { useState, useEffect, useRef } from 'react';
import { useSearchParams } from 'react-router-dom';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import {
  Sparkles,
  Bot,
  User,
  Send,
  Trash2,
  Copy,
  Check,
  Cpu,
  Layers,
  Zap,
} from 'lucide-react';
import { aiService, AiCapabilities } from '../services/aiService';
import { useAuthStore } from '../stores/authStore';

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  timestamp: string;
}

export const AIAssistantPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const initialQuery = searchParams.get('q') || '';
  const { user } = useAuthStore();

  const [capabilities, setCapabilities] = useState<AiCapabilities | null>(null);
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 'welcome',
      role: 'assistant',
      content:
        "Hello! I am **QueryStack AI Copilot**, your engineering and architectural assistant. Ask me anything about Java 25 language features, Spring Boot 3.4 microservices, database tuning, or paste a code snippet to debug together.",
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    },
  ]);
  const [inputPrompt, setInputPrompt] = useState(initialQuery);
  const [isStreaming, setIsStreaming] = useState(false);
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    aiService
      .getCapabilities()
      .then(setCapabilities)
      .catch(() => {});
  }, []);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages, isStreaming]);

  // If query param passed in URL, automatically send on mount
  useEffect(() => {
    if (initialQuery && messages.length === 1) {
      handleSendMessage(initialQuery);
    }
  }, [initialQuery]);

  const handleSendMessage = (textToSend?: string) => {
    const text = (textToSend || inputPrompt).trim();
    if (!text || isStreaming) return;

    const userMsg: Message = {
      id: `u-${Date.now()}`,
      role: 'user',
      content: text,
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    };

    const assistantMsgId = `a-${Date.now()}`;
    const assistantMsg: Message = {
      id: assistantMsgId,
      role: 'assistant',
      content: '',
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    };

    setMessages((prev) => [...prev, userMsg, assistantMsg]);
    setInputPrompt('');
    setIsStreaming(true);

    const cleanup = aiService.streamChat(
      text,
      (chunk) => {
        setMessages((prev) =>
          prev.map((m) =>
            m.id === assistantMsgId ? { ...m, content: m.content + chunk } : m
          )
        );
      },
      () => {
        setIsStreaming(false);
      },
      (err) => {
        setIsStreaming(false);
        setMessages((prev) =>
          prev.map((m) =>
            m.id === assistantMsgId
              ? {
                  ...m,
                  content:
                    m.content ||
                    'Connection to AI service failed. Please check backend server configuration.',
                }
              : m
          )
        );
      }
    );
  };

  const handleCopy = (content: string, id: string) => {
    navigator.clipboard.writeText(content).then(() => {
      setCopiedId(id);
      setTimeout(() => setCopiedId(null), 2000);
    });
  };

  const handleClearChat = () => {
    setMessages([
      {
        id: 'welcome',
        role: 'assistant',
        content: 'Chat session cleared. How can I assist you with your stack today?',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      },
    ]);
  };

  const samplePrompts = [
    'How do Java 25 Scoped Values improve thread safety over ThreadLocal?',
    'Explain the N+1 problem in Spring Data JPA and how @EntityGraph solves it.',
    'Write a production-grade Dockerfile for Java 25 and Spring Boot 3.4.',
    'Design a Redis rate limiting schema using Token Bucket algorithm.',
  ];

  return (
    <div className="max-w-4xl mx-auto h-[calc(100vh-8rem)] flex flex-col space-y-4">
      {/* Header and Provider Info */}
      <div className="glass-card rounded-2xl p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3 border border-white/10 shrink-0">
        <div className="flex items-center space-x-3">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-white shadow-md shadow-[#6554FF]/25">
            <Sparkles className="w-5 h-5" />
          </div>
          <div>
            <h1 className="text-base font-extrabold text-white flex items-center gap-2">
              <span>QueryStack AI Assistant</span>
              <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-[#00D4A4]/15 text-[#00D4A4] border border-[#00D4A4]/30">
                Streaming SSE
              </span>
            </h1>
            <p className="text-[11px] text-muted">
              Provider:{' '}
              <span className="text-white font-medium capitalize">
                {capabilities?.activeProvider || 'Local / Demo Engine'}
              </span>{' '}
              • Model: {capabilities?.modelName || 'QueryStack DeepReason-v1'}
            </p>
          </div>
        </div>

        <button
          onClick={handleClearChat}
          className="p-2 rounded-lg text-muted hover:text-white hover:bg-white/5 transition-colors self-end sm:self-center flex items-center space-x-1.5 text-xs"
          title="Clear Conversation"
        >
          <Trash2 className="w-3.5 h-3.5" />
          <span>Clear</span>
        </button>
      </div>

      {/* Messages Thread */}
      <div className="flex-1 overflow-y-auto glass-card rounded-2xl p-4 sm:p-6 border border-white/10 space-y-5">
        {messages.map((msg) => {
          const isUser = msg.role === 'user';
          return (
            <div
              key={msg.id}
              className={`flex items-start gap-3 ${
                isUser ? 'flex-row-reverse' : 'flex-row'
              }`}
            >
              <div
                className={`w-8 h-8 rounded-xl flex items-center justify-center text-xs font-bold text-white shrink-0 ${
                  isUser
                    ? 'bg-gradient-to-tr from-[#318BFF] to-[#00D4A4]'
                    : 'bg-gradient-to-tr from-[#6554FF] to-[#318BFF]'
                }`}
              >
                {isUser ? (
                  user ? (
                    user.displayName?.charAt(0).toUpperCase() || 'U'
                  ) : (
                    <User className="w-4 h-4" />
                  )
                ) : (
                  <Bot className="w-4 h-4" />
                )}
              </div>

              <div
                className={`max-w-[85%] rounded-2xl p-4 text-xs sm:text-sm leading-relaxed ${
                  isUser
                    ? 'bg-primary text-white rounded-tr-none shadow-md shadow-primary/20'
                    : 'bg-[#0B1424] border border-white/10 text-white rounded-tl-none shadow'
                }`}
              >
                <div className="flex items-center justify-between mb-1 text-[10px] opacity-75">
                  <span className="font-semibold">
                    {isUser ? user?.displayName || 'You' : 'QueryStack AI'}
                  </span>
                  <div className="flex items-center space-x-2">
                    <span>{msg.timestamp}</span>
                    {!isUser && msg.content && (
                      <button
                        onClick={() => handleCopy(msg.content, msg.id)}
                        className="hover:text-white"
                        title="Copy text"
                      >
                        {copiedId === msg.id ? (
                          <Check className="w-3 h-3 text-[#00D4A4]" />
                        ) : (
                          <Copy className="w-3 h-3" />
                        )}
                      </button>
                    )}
                  </div>
                </div>

                <div className="markdown-body">
                  <ReactMarkdown remarkPlugins={[remarkGfm]}>
                    {msg.content}
                  </ReactMarkdown>
                </div>
              </div>
            </div>
          );
        })}

        {isStreaming && (
          <div className="flex items-center space-x-2 text-xs text-primary-light animate-pulse pl-11">
            <Sparkles className="w-3.5 h-3.5" />
            <span>QueryStack AI is typing...</span>
          </div>
        )}

        <div ref={messagesEndRef} />
      </div>

      {/* Suggested Starter Chips */}
      {messages.length <= 2 && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 shrink-0">
          {samplePrompts.map((p, i) => (
            <button
              key={i}
              onClick={() => handleSendMessage(p)}
              className="text-left p-2.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/5 text-xs text-muted hover:text-white transition-all truncate"
            >
              💡 {p}
            </button>
          ))}
        </div>
      )}

      {/* Input Form */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleSendMessage();
        }}
        className="relative shrink-0"
      >
        <input
          type="text"
          value={inputPrompt}
          onChange={(e) => setInputPrompt(e.target.value)}
          placeholder="Ask a technical or architectural question (e.g. 'Optimize this JPA query')..."
          disabled={isStreaming}
          className="w-full pl-4 pr-12 py-3 rounded-xl bg-[#0B1424] border border-white/10 focus:border-primary text-xs sm:text-sm text-white placeholder-muted focus:outline-none shadow-lg"
        />
        <button
          type="submit"
          disabled={isStreaming || !inputPrompt.trim()}
          className="absolute right-2 top-1/2 -translate-y-1/2 p-2 rounded-lg btn-primary-gradient text-white disabled:opacity-40 transition-all shadow"
        >
          <Send className="w-4 h-4" />
        </button>
      </form>
    </div>
  );
};
