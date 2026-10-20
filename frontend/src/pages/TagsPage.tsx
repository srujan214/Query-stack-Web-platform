import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Hash, Search, HelpCircle } from 'lucide-react';
import { tagService } from '../services/tagService';
import { TagItem } from '../types';
import { formatCompactNumber } from '../lib/utils';
import { useUIStore } from '../stores/uiStore';

export const TagsPage: React.FC = () => {
  const [tags, setTags] = useState<TagItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const navigate = useNavigate();
  const { setActiveTagFilter } = useUIStore();

  useEffect(() => {
    tagService
      .getAllTags(0, 100)
      .then((res) => {
        setTags(res.content);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  const handleTagClick = (tagName: string) => {
    setActiveTagFilter(tagName);
    navigate(`/questions?tag=${encodeURIComponent(tagName)}`);
  };

  const filteredTags = tags.filter(
    (t) =>
      t.name.toLowerCase().includes(search.toLowerCase()) ||
      (t.description && t.description.toLowerCase().includes(search.toLowerCase()))
  );

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-white">Tags Directory</h1>
          <p className="text-xs text-muted mt-1">
            Tags categorize questions with other similar questions. Click any tag to see its questions.
          </p>
        </div>

        {/* Search */}
        <div className="relative max-w-xs w-full">
          <Search className="w-4 h-4 text-muted absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Filter tags..."
            className="w-full pl-9 pr-4 py-2 rounded-xl bg-[#101C30] border border-white/10 text-xs text-white placeholder-muted-dark focus:outline-none focus:border-primary"
          />
        </div>
      </div>

      {loading ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 animate-pulse">
          {[1, 2, 3, 4, 5, 6, 7, 8].map((i) => (
            <div key={i} className="glass-card rounded-xl p-4 space-y-2">
              <div className="h-5 w-24 bg-white/10 rounded" />
              <div className="h-3 w-full bg-white/10 rounded" />
              <div className="h-3 w-16 bg-white/10 rounded" />
            </div>
          ))}
        </div>
      ) : filteredTags.length === 0 ? (
        <div className="p-12 text-center glass-card rounded-xl">
          <p className="text-sm text-muted">No tags found matching "{search}".</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {filteredTags.map((tag) => (
            <div
              key={tag.id}
              onClick={() => handleTagClick(tag.name)}
              className="glass-card glass-card-hover rounded-xl p-4 border border-white/10 cursor-pointer flex flex-col justify-between space-y-2.5 transition-all"
            >
              <div>
                <div className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-md bg-primary/15 text-[#8B7EFF] border border-primary/30 text-xs font-bold mb-2">
                  <Hash className="w-3.5 h-3.5" />
                  <span>{tag.name}</span>
                </div>
                <p className="text-xs text-muted line-clamp-2 leading-relaxed">
                  {tag.description || `Technical discussions and solutions for ${tag.name}.`}
                </p>
              </div>

              <div className="flex items-center justify-between pt-2 border-t border-white/5 text-[11px] text-muted-dark font-medium">
                <span>{formatCompactNumber(tag.questionCount)} questions</span>
                <span className="text-[#318BFF] hover:underline">Explore →</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
