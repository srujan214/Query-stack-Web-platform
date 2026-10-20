import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Users2, HelpCircle, UserPlus, Check, Plus, Search } from 'lucide-react';
import { communityService } from '../services/communityService';
import { CommunitySummary, PagedResult } from '../types';
import { formatCompactNumber } from '../lib/utils';
import { useAuthStore } from '../stores/authStore';
import { useUIStore } from '../stores/uiStore';

export const CommunitiesPage: React.FC = () => {
  const [communities, setCommunities] = useState<CommunitySummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newCommunityName, setNewCommunityName] = useState('');
  const [newCommunityDesc, setNewCommunityDesc] = useState('');

  const { user } = useAuthStore();
  const { openAuthModal } = useUIStore();
  const navigate = useNavigate();

  useEffect(() => {
    communityService
      .getAllCommunities(0, 50)
      .then((res) => {
        setCommunities(res.content);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  const handleToggleJoin = async (comm: CommunitySummary) => {
    if (!user) {
      openAuthModal('login');
      return;
    }

    const wasMember = comm.isMember;
    setCommunities((prev) =>
      prev.map((c) =>
        c.id === comm.id
          ? {
              ...c,
              isMember: !wasMember,
              memberCount: wasMember ? c.memberCount - 1 : c.memberCount + 1,
            }
          : c
      )
    );

    try {
      if (wasMember) {
        await communityService.leaveCommunity(comm.id);
      } else {
        await communityService.joinCommunity(comm.id);
      }
    } catch {
      // Rollback
      setCommunities((prev) =>
        prev.map((c) => (c.id === comm.id ? comm : c))
      );
    }
  };

  const handleCreateCommunity = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      openAuthModal('login');
      return;
    }
    if (!newCommunityName.trim() || !newCommunityDesc.trim()) return;

    try {
      const created = await communityService.createCommunity({
        name: newCommunityName.trim(),
        description: newCommunityDesc.trim(),
      });
      setCommunities((prev) => [created, ...prev]);
      setShowCreateModal(false);
      setNewCommunityName('');
      setNewCommunityDesc('');
    } catch (err: any) {
      alert(err.message || 'Failed to create community');
    }
  };

  const filteredCommunities = communities.filter(
    (c) =>
      c.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.description.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-white">Developer Communities</h1>
          <p className="text-xs text-muted mt-1">
            Join topic-based groups to collaborate with domain specialists.
          </p>
        </div>

        <button
          onClick={() => {
            if (!user) openAuthModal('login');
            else setShowCreateModal(true);
          }}
          className="px-4 py-2 rounded-xl btn-primary-gradient text-xs font-semibold text-white flex items-center space-x-2 shadow-md self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>Create Community</span>
        </button>
      </div>

      {/* Search Input */}
      <div className="relative max-w-md">
        <Search className="w-4 h-4 text-muted absolute left-3 top-1/2 -translate-y-1/2" />
        <input
          type="text"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          placeholder="Filter communities by name or topic..."
          className="w-full pl-9 pr-4 py-2 rounded-xl bg-[#101C30] border border-white/10 text-xs text-white placeholder-muted-dark focus:outline-none focus:border-primary"
        />
      </div>

      {/* Communities Grid */}
      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3, 4, 5, 6].map((i) => (
            <div key={i} className="glass-card rounded-xl p-5 animate-pulse space-y-3">
              <div className="h-4 w-32 bg-white/10 rounded" />
              <div className="h-3 w-full bg-white/10 rounded" />
              <div className="h-8 w-24 bg-white/10 rounded" />
            </div>
          ))}
        </div>
      ) : filteredCommunities.length === 0 ? (
        <div className="p-12 text-center glass-card rounded-xl">
          <p className="text-sm font-semibold text-white">No communities match your search.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filteredCommunities.map((comm) => (
            <div
              key={comm.id}
              className="glass-card glass-card-hover rounded-xl p-5 border border-white/10 flex flex-col justify-between space-y-4"
            >
              <div>
                <div className="flex items-center space-x-2.5 mb-2">
                  <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-[#6554FF] to-[#318BFF] flex items-center justify-center text-white font-bold text-sm shadow-sm">
                    {comm.name.charAt(0).toUpperCase()}
                  </div>
                  <div>
                    <h3
                      onClick={() => navigate(`/questions?community=${comm.slug}`)}
                      className="text-sm font-bold text-white hover:text-primary-light cursor-pointer transition-colors"
                    >
                      c/{comm.name}
                    </h3>
                    <div className="flex items-center space-x-2 text-[10px] text-muted">
                      <span>{formatCompactNumber(comm.memberCount)} members</span>
                      <span>•</span>
                      <span>{formatCompactNumber(comm.questionCount)} questions</span>
                    </div>
                  </div>
                </div>

                <p className="text-xs text-muted line-clamp-3 leading-relaxed">
                  {comm.description}
                </p>
              </div>

              <div className="flex items-center justify-between pt-3 border-t border-white/5">
                <button
                  onClick={() => navigate(`/questions?community=${comm.slug}`)}
                  className="text-xs text-[#318BFF] hover:underline font-medium"
                >
                  View Feed →
                </button>

                <button
                  onClick={() => handleToggleJoin(comm)}
                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center space-x-1.5 transition-all ${
                    comm.isMember
                      ? 'bg-white/10 text-white hover:bg-danger/20 hover:text-danger border border-white/10'
                      : 'btn-primary-gradient text-white shadow-sm'
                  }`}
                >
                  {comm.isMember ? (
                    <>
                      <Check className="w-3.5 h-3.5 text-[#00D4A4]" />
                      <span>Joined</span>
                    </>
                  ) : (
                    <>
                      <UserPlus className="w-3.5 h-3.5" />
                      <span>Join</span>
                    </>
                  )}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create Community Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm">
          <div className="w-full max-w-md bg-[#0B1424] border border-white/15 rounded-2xl p-6 space-y-4 shadow-2xl">
            <h2 className="text-base font-bold text-white">Create a New Community</h2>
            <form onSubmit={handleCreateCommunity} className="space-y-3">
              <div>
                <label className="block text-xs font-medium text-muted mb-1">
                  Community Name *
                </label>
                <input
                  type="text"
                  value={newCommunityName}
                  onChange={(e) => setNewCommunityName(e.target.value)}
                  placeholder="e.g. distributed-systems"
                  required
                  className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-muted mb-1">
                  Description *
                </label>
                <textarea
                  rows={3}
                  value={newCommunityDesc}
                  onChange={(e) => setNewCommunityDesc(e.target.value)}
                  placeholder="What is the mission and topic scope of this group?"
                  required
                  className="w-full px-3 py-2 rounded-lg bg-[#060B16] border border-white/10 text-xs text-white focus:outline-none focus:border-primary"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-3 py-1.5 rounded-lg text-xs text-muted hover:text-white"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-1.5 rounded-lg btn-primary-gradient text-xs font-semibold text-white shadow"
                >
                  Create
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
