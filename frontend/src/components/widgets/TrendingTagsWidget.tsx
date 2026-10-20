import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Hash, Flame } from 'lucide-react';
import { tagService } from '../../services/tagService';
import { TagItem } from '../../types';
import { formatCompactNumber } from '../../lib/utils';
import { useUIStore } from '../../stores/uiStore';

export const TrendingTagsWidget: React.FC = () => {
  const [tags, setTags] = useState<TagItem[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const { setActiveTagFilter } = useUIStore();

  useEffect(() => {
    tagService
      .getTrendingTags(7)
      .then((res) => {
        setTags(res);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  const handleTagClick = (tagName: string) => {
    setActiveTagFilter(tagName);
    navigate(`/questions?tag=${encodeURIComponent(tagName)}`);
  };

  return (
    <div className="p-4 rounded-xl glass-card">
      <div className="flex items-center justify-between mb-3">
        <div className="flex items-center space-x-2">
          <Flame className="w-4 h-4 text-[#EF4444]" />
          <h3 className="text-xs font-bold text-white uppercase tracking-wider">
            Trending Tags
          </h3>
        </div>
        <button
          onClick={() => navigate('/tags')}
          className="text-[11px] text-[#318BFF] hover:underline"
        >
          View all
        </button>
      </div>

      {loading ? (
        <div className="space-y-2">
          {[1, 2, 3, 4, 5].map((i) => (
            <div key={i} className="h-6 bg-white/5 rounded animate-pulse" />
          ))}
        </div>
      ) : tags.length === 0 ? (
        <p className="text-xs text-muted">No trending tags yet.</p>
      ) : (
        <div className="flex flex-wrap gap-1.5">
          {tags.map((tag) => (
            <button
              key={tag.id}
              onClick={() => handleTagClick(tag.name)}
              className="tag-pill flex items-center space-x-1.5 px-2.5 py-1 rounded-lg text-xs font-medium cursor-pointer"
            >
              <Hash className="w-3 h-3 text-[#8B7EFF]" />
              <span>{tag.name}</span>
              <span className="text-[10px] text-muted-dark font-semibold">
                {formatCompactNumber(tag.questionCount)}
              </span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
};
