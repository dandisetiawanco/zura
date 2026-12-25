import { Headphones, RefreshCw, Search, X } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { PageHeader } from '@/components/PageHeader';
import { Shelves } from '@/components/music/ShelfView';
import { EmptyState, LoadError, NeedsExtension } from '@/components/music/States';
import { TrackList } from '@/components/music/TrackList';
import { CircleLockup, SquareLockup, VideoLockup } from '@/components/music/Lockups';
import { usePodcasts, useYouTubeReady } from '@/data/music/queries';
import { ShelfSkeleton } from '@/skeletons/ShelfSkeleton';
import { seeAllGrid, seeAllTracks } from './pageStyles';

const TOPICS = [
  { id: '', label: 'Featured' },
  { id: 'technology', label: 'Technology' },
  { id: 'music', label: 'Music' },
  { id: 'news', label: 'News' },
  { id: 'comedy', label: 'Comedy' },
  { id: 'science', label: 'Science' },
  { id: 'business', label: 'Business' },
] as const;

/** Podcasts hub: YouTube Music shows and episodes with topic filtering and live search. */
export default function PodcastsPage() {
  const { missing } = useYouTubeReady();
  const [topic, setTopic] = useState('');
  const [draft, setDraft] = useState('');
  const podcasts = usePodcasts(topic);

  const onSubmit = (event: FormEvent) => {
    event.preventDefault();
    setTopic(draft.trim());
  };

  const clearSearch = () => {
    setDraft('');
    setTopic('');
  };

  return (
    <div className="ot-podcasts">
      <div className="flex items-end justify-between pr-(--body-gutter)">
        <PageHeader title="Podcasts" />
        <button
          type="button"
          className="ot-circle-button mb-1"
          aria-label="Refresh podcasts"
          disabled={podcasts.isFetching || missing}
          onClick={() => void podcasts.refetch()}
        >
          <RefreshCw size={18} className={podcasts.isFetching ? 'animate-spin' : ''} />
        </button>
      </div>

      <div className="mx-(--body-gutter) mt-4 flex flex-wrap items-center gap-3">
        <form className="ot-podcast-search" role="search" onSubmit={onSubmit}>
          <Search size={16} className="text-tertiary" aria-hidden="true" />
          <input
            type="search"
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            placeholder="Search podcasts and episodes"
            aria-label="Search podcasts and episodes"
          />
          {(draft || topic) && (
            <button type="button" onClick={clearSearch} aria-label="Clear podcast search">
              <X size={15} />
            </button>
          )}
        </form>
        <div className="ot-podcast-chips" role="tablist" aria-label="Podcast topics">
          {TOPICS.map((item) => {
            const active = topic.toLowerCase() === item.id;
            return (
              <button
                key={item.label}
                type="button"
                role="tab"
                aria-selected={active}
                className="ot-chip"
                onClick={() => {
                  setTopic(item.id);
                  setDraft(item.id);
                }}
              >
                {item.label}
              </button>
            );
          })}
        </div>
      </div>

      {missing ? (
        <NeedsExtension what="podcasts" />
      ) : podcasts.isError && !podcasts.data ? (
        <LoadError error={podcasts.error} onRetry={() => void podcasts.refetch()} />
      ) : !podcasts.data ? (
        <div className="mt-6" aria-busy="true">
          <ShelfSkeleton kind="square" />
          <ShelfSkeleton kind="square" />
        </div>
      ) : !podcasts.data.shelves.length && !podcasts.data.grid.length && !podcasts.data.tracks.length ? (
        <EmptyState
          title="No podcasts found"
          detail={topic ? `Nothing matched "${topic}". Try another topic or show name.` : 'Podcasts are unavailable in this region right now.'}
        />
      ) : (
        <div className="mt-2">
          {podcasts.data.shelves.length > 0 && <Shelves shelves={podcasts.data.shelves} />}
          {podcasts.data.grid.length > 0 && (
            <ul className={seeAllGrid}>
              {podcasts.data.grid.map((item, i) => (
                <li key={`${item.id}-${i}`}>
                  {item.kind === 'artist' ? (
                    <CircleLockup item={item} />
                  ) : item.wide ? (
                    <VideoLockup item={item} />
                  ) : (
                    <SquareLockup item={item} />
                  )}
                </li>
              ))}
            </ul>
          )}
          {podcasts.data.tracks.length > 0 && (
            <div className={seeAllTracks}>
              <h2 className="mb-3 flex items-center gap-2 type-title-2-emphasized">
                <Headphones size={18} aria-hidden="true" />
                Episodes
              </h2>
              <TrackList tracks={podcasts.data.tracks} variant="playlist" source={{ title: podcasts.data.title, type: 'other' }} />
            </div>
          )}
        </div>
      )}
    </div>
  );
}
