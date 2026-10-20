import React, { useState } from 'react';
import { X, Sparkles, Shield, UserCheck, AlertCircle } from 'lucide-react';
import { useAuthStore } from '../../stores/authStore';
import { useUIStore } from '../../stores/uiStore';

export const AuthModal: React.FC = () => {
  const { isAuthModalOpen, closeAuthModal, authModalTab, openAuthModal } = useUIStore();
  const { login, register, loginDemo, isLoading, error } = useAuthStore();

  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');

  const [regUsername, setRegUsername] = useState('');
  const [regEmail, setRegEmail] = useState('');
  const [regDisplayName, setRegDisplayName] = useState('');
  const [regPassword, setRegPassword] = useState('');

  const [formError, setFormError] = useState<string | null>(null);

  if (!isAuthModalOpen) return null;

  const handleLoginSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    if (!identifier.trim() || !password) {
      setFormError('Please enter both identifier and password.');
      return;
    }

    try {
      await login(identifier.trim(), password);
      closeAuthModal();
    } catch (err: any) {
      setFormError(err.message || 'Login failed. Please check credentials.');
    }
  };

  const handleRegisterSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    if (!regUsername.trim() || !regEmail.trim() || !regPassword) {
      setFormError('Please fill in all required fields.');
      return;
    }

    try {
      await register({
        username: regUsername.trim(),
        email: regEmail.trim(),
        password: regPassword,
        displayName: regDisplayName.trim() || undefined,
      });
      closeAuthModal();
    } catch (err: any) {
      setFormError(err.message || 'Registration failed.');
    }
  };

  const handleDemoLogin = async (type: 'srujan' | 'admin') => {
    setFormError(null);
    try {
      await loginDemo(type);
      closeAuthModal();
    } catch (err: any) {
      setFormError(err.message || 'Demo login failed.');
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-150">
      <div className="fixed inset-0" onClick={closeAuthModal} />

      <div className="relative w-full max-w-md bg-[#0B1424] border border-white/15 rounded-2xl shadow-2xl p-6 z-10 animate-in zoom-in-95 duration-150">
        {/* Header */}
        <div className="flex items-center justify-between pb-4 border-b border-white/10">
          <div className="flex items-center space-x-2">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-white">
              <Sparkles className="w-4 h-4" />
            </div>
            <div>
              <h2 className="font-extrabold text-white text-base">
                Query<span className="text-[#318BFF]">Stack</span>
              </h2>
              <p className="text-[11px] text-muted">Join the developer network</p>
            </div>
          </div>

          <button
            onClick={closeAuthModal}
            className="p-1 rounded-lg text-muted hover:text-white hover:bg-white/10"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Tab Switcher */}
        <div className="flex rounded-lg bg-[#060B16] p-1 my-4 border border-white/5">
          <button
            onClick={() => {
              setFormError(null);
              openAuthModal('login');
            }}
            className={`flex-1 py-1.5 text-xs font-semibold rounded-md transition-all ${
              authModalTab === 'login'
                ? 'bg-[#101C30] text-white shadow'
                : 'text-muted hover:text-white'
            }`}
          >
            Sign In
          </button>
          <button
            onClick={() => {
              setFormError(null);
              openAuthModal('register');
            }}
            className={`flex-1 py-1.5 text-xs font-semibold rounded-md transition-all ${
              authModalTab === 'register'
                ? 'bg-[#101C30] text-white shadow'
                : 'text-muted hover:text-white'
            }`}
          >
            Create Account
          </button>
        </div>

        {/* Error notification */}
        {(formError || error) && (
          <div className="mb-4 p-2.5 rounded-lg bg-danger/10 border border-danger/30 flex items-center space-x-2 text-xs text-danger">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{formError || error}</span>
          </div>
        )}

        {/* 1-Click Demo Accounts */}
        <div className="mb-4 p-3 rounded-xl bg-[#101C30]/80 border border-white/10">
          <p className="text-[11px] font-bold text-muted uppercase tracking-wider mb-2">
            Instant Demo Logins
          </p>
          <div className="grid grid-cols-2 gap-2">
            <button
              onClick={() => handleDemoLogin('srujan')}
              disabled={isLoading}
              className="flex items-center justify-center space-x-1.5 py-1.5 px-2 rounded-lg bg-primary/20 hover:bg-primary/30 border border-primary/40 text-xs font-semibold text-white transition-all active:scale-95"
            >
              <UserCheck className="w-3.5 h-3.5 text-[#00D4A4]" />
              <span>Srujan (Level 12)</span>
            </button>

            <button
              onClick={() => handleDemoLogin('admin')}
              disabled={isLoading}
              className="flex items-center justify-center space-x-1.5 py-1.5 px-2 rounded-lg bg-[#EF4444]/20 hover:bg-[#EF4444]/30 border border-[#EF4444]/40 text-xs font-semibold text-white transition-all active:scale-95"
            >
              <Shield className="w-3.5 h-3.5 text-[#EF4444]" />
              <span>Admin Account</span>
            </button>
          </div>
        </div>

        {/* Form */}
        {authModalTab === 'login' ? (
          <form onSubmit={handleLoginSubmit} className="space-y-3">
            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Username or Email
              </label>
              <input
                type="text"
                value={identifier}
                onChange={(e) => setIdentifier(e.target.value)}
                placeholder="srujan or srujan@example.com"
                required
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Password
              </label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••••••"
                required
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-2.5 rounded-xl btn-primary-gradient font-bold text-xs text-white shadow-md hover:shadow-primary/40 transition-all mt-4"
            >
              {isLoading ? 'Signing In...' : 'Sign In to QueryStack'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleRegisterSubmit} className="space-y-3">
            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Username *
              </label>
              <input
                type="text"
                value={regUsername}
                onChange={(e) => setRegUsername(e.target.value)}
                placeholder="johndoe"
                required
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Email Address *
              </label>
              <input
                type="email"
                value={regEmail}
                onChange={(e) => setRegEmail(e.target.value)}
                placeholder="john@example.com"
                required
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Display Name (Optional)
              </label>
              <input
                type="text"
                value={regDisplayName}
                onChange={(e) => setRegDisplayName(e.target.value)}
                placeholder="John Doe"
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Password * (min 8 chars)
              </label>
              <input
                type="password"
                value={regPassword}
                onChange={(e) => setRegPassword(e.target.value)}
                placeholder="••••••••••••"
                required
                minLength={8}
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 focus:border-primary text-xs text-white placeholder-muted-dark focus:outline-none"
              />
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-2.5 rounded-xl btn-primary-gradient font-bold text-xs text-white shadow-md hover:shadow-primary/40 transition-all mt-4"
            >
              {isLoading ? 'Creating Account...' : 'Create Free Account'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
