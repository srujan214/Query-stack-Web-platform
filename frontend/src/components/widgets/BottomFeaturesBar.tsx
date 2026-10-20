import React from 'react';
import { Layers, Cpu, Database, Server, Flame, Sparkles } from 'lucide-react';

export const BottomFeaturesBar: React.FC = () => {
  const stack = [
    { label: 'Java 25 JDK Platform', icon: Cpu, color: 'text-[#6554FF]' },
    { label: 'Spring Boot 3.4 & Security', icon: Server, color: 'text-[#00D4A4]' },
    { label: 'MySQL 8.4 Relational Core', icon: Database, color: 'text-[#318BFF]' },
    { label: 'Redis High-Speed Caching', icon: Flame, color: 'text-[#EF4444]' },
    { label: 'AI Streaming & Providers', icon: Sparkles, color: 'text-[#8B7EFF]' },
    { label: 'React 19 & Tailwind CSS', icon: Layers, color: 'text-[#38BDF8]' },
  ];

  return (
    <div className="mt-12 pt-6 border-t border-white/10 pb-16 lg:pb-6 text-center select-none">
      <p className="text-[11px] font-bold uppercase tracking-wider text-muted-dark mb-3">
        QueryStack Enterprise Architecture
      </p>

      <div className="flex flex-wrap items-center justify-center gap-3 sm:gap-6 text-xs text-muted">
        {stack.map((item, idx) => {
          const Icon = item.icon;
          return (
            <div
              key={idx}
              className="flex items-center space-x-2 px-3 py-1.5 rounded-lg bg-[#101C30]/50 border border-white/5"
            >
              <Icon className={`w-3.5 h-3.5 ${item.color}`} />
              <span className="font-medium text-white">{item.label}</span>
            </div>
          );
        })}
      </div>

      <p className="text-[11px] text-muted-dark mt-4">
        QueryStack © 2026. Next-Generation Community Knowledge Platform. Ask Better. Learn Faster. Build Together.
      </p>
    </div>
  );
};
