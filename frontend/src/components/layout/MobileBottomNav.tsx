import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { Home, HelpCircle, PlusCircle, Sparkles, User } from 'lucide-react';
import { useAuthStore } from '../../stores/authStore';
import { useUIStore } from '../../stores/uiStore';
import { cn } from '../../lib/utils';

export const MobileBottomNav: React.FC = () => {
  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();
  const navigate = useNavigate();

  const handleAsk = () => {
    if (!user) {
      openAuthModal('login');
    } else {
      navigate('/questions/ask');
    }
  };

  return (
    <nav className="lg:hidden fixed bottom-0 left-0 right-0 z-30 bg-[#0B1424]/95 backdrop-blur-md border-t border-white/10 px-2 py-1.5 flex items-center justify-around">
      <NavLink
        to="/"
        end
        className={({ isActive }) =>
          cn(
            'flex flex-col items-center py-1 px-3 rounded-lg text-[10px] font-medium transition-colors',
            isActive ? 'text-[#318BFF]' : 'text-muted hover:text-white'
          )
        }
      >
        <Home className="w-5 h-5 mb-0.5" />
        <span>Home</span>
      </NavLink>

      <NavLink
        to="/questions"
        className={({ isActive }) =>
          cn(
            'flex flex-col items-center py-1 px-3 rounded-lg text-[10px] font-medium transition-colors',
            isActive ? 'text-[#318BFF]' : 'text-muted hover:text-white'
          )
        }
      >
        <HelpCircle className="w-5 h-5 mb-0.5" />
        <span>Questions</span>
      </NavLink>

      {/* Floating center Ask button */}
      <button
        onClick={handleAsk}
        className="-mt-5 p-3 rounded-full btn-primary-gradient shadow-lg shadow-primary/40 text-white active:scale-95 transition-transform"
        aria-label="Ask Question"
      >
        <PlusCircle className="w-6 h-6" />
      </button>

      <NavLink
        to="/ai"
        className={({ isActive }) =>
          cn(
            'flex flex-col items-center py-1 px-3 rounded-lg text-[10px] font-medium transition-colors',
            isActive ? 'text-[#318BFF]' : 'text-muted hover:text-white'
          )
        }
      >
        <Sparkles className="w-5 h-5 mb-0.5 text-[#8B7EFF]" />
        <span>AI Copilot</span>
      </NavLink>

      <button
        onClick={() => {
          if (!user) openAuthModal('login');
          else navigate(`/users/${user.username}`);
        }}
        className="flex flex-col items-center py-1 px-3 rounded-lg text-[10px] font-medium text-muted hover:text-white transition-colors"
      >
        <User className="w-5 h-5 mb-0.5" />
        <span>{user ? 'Profile' : 'Sign In'}</span>
      </button>
    </nav>
  );
};
