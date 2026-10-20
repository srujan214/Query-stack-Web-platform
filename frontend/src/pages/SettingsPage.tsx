import React, { useState } from 'react';
import { User, Lock, Sparkles, Bell, Save, Check } from 'lucide-react';
import { useAuthStore } from '../stores/authStore';
import { useUIStore } from '../stores/uiStore';

export const SettingsPage: React.FC = () => {
  const { user, updateProfile } = useAuthStore();
  const { openAuthModal } = useUIStore();

  const [displayName, setDisplayName] = useState(user?.displayName || '');
  const [bio, setBio] = useState(user?.bio || '');
  const [avatarUrl, setAvatarUrl] = useState(user?.avatarUrl || '');
  const [savedSuccess, setSavedSuccess] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  // AI Settings
  const [preferredProvider, setPreferredProvider] = useState('demo');
  const [apiKey, setApiKey] = useState('');

  if (!user) {
    return (
      <div className="max-w-md mx-auto py-16 text-center glass-card rounded-2xl p-8">
        <User className="w-12 h-12 text-muted mx-auto mb-3 opacity-60" />
        <h2 className="text-xl font-bold text-white mb-2">Settings</h2>
        <p className="text-xs text-muted mb-4">Please sign in to access your profile settings.</p>
        <button
          onClick={() => openAuthModal('login')}
          className="px-5 py-2.5 rounded-xl btn-primary-gradient text-xs font-semibold text-white shadow"
        >
          Sign In
        </button>
      </div>
    );
  }

  const handleProfileSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsSaving(true);
    try {
      await updateProfile({
        displayName: displayName.trim(),
        bio: bio.trim(),
        avatarUrl: avatarUrl.trim() || undefined,
      });
      setSavedSuccess(true);
      setTimeout(() => setSavedSuccess(false), 3000);
    } catch (err: any) {
      alert(err.message || 'Failed to update profile');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-white">Account Settings</h1>
        <p className="text-xs text-muted mt-1">
          Manage your public profile, notification preferences, and AI assistant configurations.
        </p>
      </div>

      {/* Profile Form */}
      <div className="glass-card rounded-2xl p-6 border border-white/10 space-y-4">
        <div className="flex items-center space-x-2 pb-3 border-b border-white/10">
          <User className="w-4 h-4 text-[#318BFF]" />
          <h2 className="text-sm font-bold text-white uppercase tracking-wider">
            Public Profile
          </h2>
        </div>

        <form onSubmit={handleProfileSubmit} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Username
              </label>
              <input
                type="text"
                disabled
                value={user.username}
                className="w-full px-3 py-2 rounded-lg bg-[#060B16]/60 border border-white/5 text-xs text-muted cursor-not-allowed"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                Display Name
              </label>
              <input
                type="text"
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                placeholder="e.g. Srujan"
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium text-muted mb-1">
              Email Address
            </label>
            <input
              type="text"
              disabled
              value={user.email}
              className="w-full px-3 py-2 rounded-lg bg-[#060B16]/60 border border-white/5 text-xs text-muted cursor-not-allowed"
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-muted mb-1">
              Bio / Technical Background
            </label>
            <textarea
              rows={3}
              value={bio}
              onChange={(e) => setBio(e.target.value)}
              placeholder="e.g. Senior Backend Architect specializing in Java 25, Spring Boot microservices, and distributed data."
              className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
            />
          </div>

          <div className="flex items-center justify-between pt-2">
            {savedSuccess ? (
              <span className="text-xs text-[#00D4A4] font-semibold flex items-center gap-1">
                <Check className="w-3.5 h-3.5" />
                <span>Profile updated successfully!</span>
              </span>
            ) : <span />}

            <button
              type="submit"
              disabled={isSaving}
              className="px-5 py-2 rounded-xl btn-primary-gradient text-xs font-semibold text-white shadow flex items-center space-x-1.5"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{isSaving ? 'Saving...' : 'Save Changes'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* AI Assistant Configuration */}
      <div className="glass-card rounded-2xl p-6 border border-white/10 space-y-4">
        <div className="flex items-center space-x-2 pb-3 border-b border-white/10">
          <Sparkles className="w-4 h-4 text-[#8B7EFF]" />
          <h2 className="text-sm font-bold text-white uppercase tracking-wider">
            AI Assistant Configuration
          </h2>
        </div>

        <div className="space-y-3 text-xs">
          <div>
            <label className="block text-xs font-medium text-muted mb-1">
              Preferred AI Engine
            </label>
            <select
              value={preferredProvider}
              onChange={(e) => setPreferredProvider(e.target.value)}
              className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
            >
              <option value="demo">Local QueryStack DeepReason (Zero Config / Demo)</option>
              <option value="gemini">Google Gemini 2.5 Flash / Pro</option>
              <option value="openai">OpenAI GPT-4o / Compatible API</option>
              <option value="ollama">Local Ollama (localhost:11434)</option>
            </select>
          </div>

          {preferredProvider !== 'demo' && (
            <div>
              <label className="block text-xs font-medium text-muted mb-1">
                API Key (Optional / Overrides Server Env)
              </label>
              <input
                type="password"
                value={apiKey}
                onChange={(e) => setApiKey(e.target.value)}
                placeholder="sk-..."
                className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
