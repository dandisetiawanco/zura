import { useRemoteConfig } from '@/config/remote';
import { syncPublished } from '@/addons/client';
import { ChevronLeft, ChevronRight, Clock, Heart, Library, RefreshCw, X } from 'lucide-react';
import { PrefetchLink } from '@/components/PrefetchLink';
import { PlayIcon, PauseIcon } from '@/components/icons/Transport';
import { Artwork } from '@/components/music/Artwork';
import { playTrack, toTrack } from '@/components/music/play';
import { queryClient } from '@/lib/queryClient';
import { ListenLog } from '@/reco/listenLog';
import { usePlayer } from '@/state/player';
import { homeSections } from './homeSections';
import { Fragment, useEffect, useMemo, useRef, useState } from 'react';
import { Shelves, ShelfView, TrackShelf } from '@/components/music/ShelfView';
import { showsPlaylists, useHomeDismissals } from '@/state/homeDismissals';
import { LoadError, LoadMoreError, NeedsExtension } from '@/components/music/States';
import { useHome, useLibrary, useYouTubeReady } from '@/data/music/queries';
import type { MusicItem, Shelf, Track } from '@/data/music/types';
import { HomeSkeleton } from '@/skeletons/PageSkeletons';
import { ShelfSkeleton } from '@/skeletons/ShelfSkeleton';

const RECENT_TITLE = 'Recently Played';
const RECENT_LIMIT = 20;
const RECENT_SOURCE = { title: RECENT_TITLE, type: 'home' as const };

/**
 * Combines signed-in YouTube Music history with local desktop listening history
 * so Home and Recents stay alive even before pairing a phone.
 */
function useRecentlyPlayed(): Track[] {
  const history = useLibrary('recent');
  const first = history.data?.pages[0]?.data.tracks ?? [];
  const seen = new Set<string>();
  const combined: Track[] = [];
  for (const t of first) {
    if (!seen.has(t.videoId)) {
      seen.add(t.videoId);
      combined.push(t);
    }
  }
  for (const rec of ListenLog.records()) {
    if (!rec.title || seen.has(rec.videoId)) continue;
    seen.add(rec.videoId);
    combined.push({
      videoId: rec.videoId,
      title: rec.title,
      artists: rec.artist ? [{ name: rec.artist, id: null }] : [],
      album: rec.albumName ? { name: rec.albumName, id: null } : null,
      durationSec: rec.durationSec,
      explicit: false,
      thumbnail: rec.thumbnail ?? null,
      index: null,
      plays: null,
    });
    if (combined.length >= RECENT_LIMIT) break;
  }
  return combined.slice(0, RECENT_LIMIT);
}

interface RotationEntry {
  track: Track;
  sourceLabel: string;
}

function buildRotation(recent: Track[], quick: Shelf | null, shelves: Shelf[]): RotationEntry[] {
  const seen = new Set<string>();
  const items: RotationEntry[] = [];
  const addTrack = (track: Track, sourceLabel: string) => {
    if (!track.videoId || !track.title || seen.has(track.videoId)) return;
    seen.add(track.videoId);
    items.push({ track, sourceLabel });
  };
  for (const t of recent.slice(0, 6)) addTrack(t, 'Recent listening');
  const extractPlayable = (list: MusicItem[], label: string) => {
    for (const item of list) {
      if (item.kind === 'song' || item.kind === 'video' || item.kind === 'episode') {
        addTrack(toTrack(item), label);
      }
      if (items.length >= 8) break;
    }
  };
  if (quick && items.length < 8) extractPlayable(quick.items, quick.title || 'Quick picks');
  for (const shelf of shelves) {
    if (items.length >= 8) break;
    extractPlayable(shelf.items, shelf.title || 'ZURA Flow');
  }
  return items.slice(0, 8);
}

/** Editorial ZURA Flow interactive rotation stage for desktop viewports. */
function RotationStage({ entries }: { entries: RotationEntry[] }) {
  const [index, setIndex] = useState(0);
  const nowPlaying = usePlayer((s) => s.nowPlaying);
  const playing = usePlayer((s) => s.status === 'playing' || s.status === 'buffering');
  const { togglePlay } = usePlayer.getState();

  const safeIndex = entries.length ? index % entries.length : 0;
  const active = entries[safeIndex];
  if (!active) return null;

  const isCurrent = nowPlaying?.videoId === active.track.videoId;
  const artistLine = active.track.artists.map((a) => a.name).join(', ') || active.sourceLabel;
  const prev = () => setIndex((i) => (i - 1 + entries.length) % entries.length);
  const next = () => setIndex((i) => (i + 1) % entries.length);

  const adjacent = entries
    .map((entry, idx) => ({ entry, idx }))
    .filter(({ idx }) => idx !== safeIndex)
    .slice(0, 3);

  return (
    <section className="ot-flow-stage" aria-label="Your Rotation">
      <div className="ot-flow-stage-head">
        <span className="ot-flow-kicker">Your Rotation</span>
        {entries.length > 1 && (
          <div className="ot-flow-pager">
            <div className="ot-flow-dots" role="tablist" aria-label="Rotation tracks">
              {entries.map((entry, i) => (
                <button
                  key={entry.track.videoId}
                  type="button"
                  role="tab"
                  aria-selected={i === safeIndex}
                  aria-label={`Show ${entry.track.title}`}
                  className="ot-flow-dot"
                  onClick={() => setIndex(i)}
                />
              ))}
            </div>
            <button type="button" className="ot-flow-nav" aria-label="Previous rotation track" onClick={prev}>
              <ChevronLeft size={16} />
            </button>
            <button type="button" className="ot-flow-nav" aria-label="Next rotation track" onClick={next}>
              <ChevronRight size={16} />
            </button>
          </div>
        )}
      </div>

      <div className="ot-flow-grid">
        <div className="ot-flow-lead">
          <button
            type="button"
            className="ot-flow-art"
            aria-label={isCurrent && playing ? `Pause ${active.track.title}` : `Play ${active.track.title}`}
            onClick={() => (isCurrent ? togglePlay() : playTrack(active.track, undefined, { title: 'Your Rotation', type: 'home' }))}
          >
            <Artwork src={active.track.thumbnail} displayWidth={220} radius="var(--radius-artwork-large)" />
          </button>
          <div className="ot-flow-meta">
            <span className="ot-flow-source">{active.sourceLabel}</span>
            <h2 className="ot-flow-title">{active.track.title}</h2>
            <p className="ot-flow-artist">{artistLine}</p>
            <div className="ot-flow-cta-row">
              <button
                type="button"
                className="ot-flow-play"
                onClick={() => (isCurrent ? togglePlay() : playTrack(active.track, undefined, { title: 'Your Rotation', type: 'home' }))}
              >
                {isCurrent && playing ? <PauseIcon size={18} /> : <PlayIcon size={18} />}
                <span>{isCurrent ? (playing ? 'Now playing' : 'Resume') : 'Play now'}</span>
              </button>
            </div>
          </div>
        </div>

        {adjacent.length > 0 && (
          <div className="ot-flow-strip" aria-label="Up in rotation">
            {adjacent.map(({ entry, idx }) => (
              <button
                key={entry.track.videoId}
                type="button"
                className="ot-flow-mini"
                onClick={() => setIndex(idx)}
                aria-label={`Select ${entry.track.title}`}
              >
                <div className="ot-flow-mini-art">
                  <Artwork src={entry.track.thumbnail} displayWidth={64} radius="var(--radius-artwork-small)" />
                </div>
                <div className="ot-flow-mini-text">
                  <strong>{entry.track.title}</strong>
                  <span>{entry.track.artists.map((a) => a.name).join(', ') || entry.sourceLabel}</span>
                </div>
              </button>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}

/** Editorial ZURA Flow Home: Your Rotation stage, 3-item personal access rail, and discovery shelves. */
export default function HomePage() {
  const runtime = useRemoteConfig((s) => s.config.data);
  const closedPlaylists = useHomeDismissals((s) => s.playlists);
  const dismissPlaylists = useHomeDismissals((s) => s.dismissPlaylists);
  const { missing } = useYouTubeReady();
  const home = useHome();
  const recent = useRecentlyPlayed();
  const sentinel = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const el = sentinel.current;
    if (!el || !home.hasNextPage || home.isFetchNextPageError) return;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry?.isIntersecting && !home.isFetchingNextPage) void home.fetchNextPage();
      },
      { root: document.getElementById('scrollable-page'), rootMargin: '600px' },
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, [home.hasNextPage, home.isFetchingNextPage, home.isFetchNextPageError, home.fetchNextPage, runtime.sections]);

  const hour = new Date().getHours();
  const greeting = hour < 5 ? 'Late night' : hour < 12 ? 'Good morning' : hour < 17 ? 'Good afternoon' : 'Good evening';
  const heading = (
    <header className="ot-home-heading">
      <div>
        <p>{greeting}</p>
        <h1>ZURA Flow</h1>
      </div>
      <div>
        <button
          className="ot-circle-button"
          aria-label="Refresh recommendations"
          disabled={home.isFetching || missing}
          onClick={() => {
            void syncPublished(true);
            void queryClient.resetQueries({ queryKey: ['music', 'home'] });
            void queryClient.invalidateQueries({ queryKey: ['music', 'library'] });
          }}
        >
          <RefreshCw size={20} className={home.isFetching ? 'animate-spin' : ''} />
        </button>
      </div>
    </header>
  );

  const featuredIds = runtime.playlists.map((p) => p.id);
  const shelves = useMemo(
    () =>
      (home.data?.pages ?? [])
        .flatMap((page) => page.data)
        .filter((shelf) => !(recent.length > 0 && shelf.title.trim().toLowerCase() === RECENT_TITLE.toLowerCase())),
    [home.data, recent.length],
  );
  const arranged = useMemo(() => homeSections(shelves), [shelves]);
  const rotation = useMemo(() => buildRotation(recent, arranged.quick ?? null, arranged.shelves), [recent, arranged.quick, arranged.shelves]);

  if (missing) {
    return (
      <>
        {heading}
        <NeedsExtension />
      </>
    );
  }
  if (home.isError && !home.data) {
    return (
      <>
        {heading}
        <LoadError error={home.error} onRetry={() => void home.refetch()} />
      </>
    );
  }
  if (!home.data) {
    return (
      <>
        {heading}
        <HomeSkeleton heading={false} />
      </>
    );
  }

  return (
    <div className="ot-home">
      <div className="ot-home-glow" aria-hidden="true">
        <i />
        <i />
        <i />
      </div>
      {heading}

      {rotation.length > 0 && <RotationStage entries={rotation} />}

      {/* 3-item personal access rail matching ZURA V4 (Radio removed from visible navigation). */}
      <nav className="ot-flow-rail" aria-label="Personal quick access">
        <PrefetchLink to="/library/songs" className="ot-flow-rail-item">
          <Heart size={18} aria-hidden="true" />
          <span>Liked</span>
        </PrefetchLink>
        <PrefetchLink to="/library/playlists" className="ot-flow-rail-item">
          <Library size={18} aria-hidden="true" />
          <span>Library</span>
        </PrefetchLink>
        <PrefetchLink to="/library/recent" className="ot-flow-rail-item">
          <Clock size={18} aria-hidden="true" />
          <span>Recents</span>
        </PrefetchLink>
      </nav>

      {recent.length > 0 && (
        <TrackShelf title="Recent listening" to="/library/recent" tracks={recent.slice(0, 12)} source={RECENT_SOURCE} radio />
      )}

      {runtime.sections
        .filter((s) => s.enabled)
        .map((section) => {
          const title = (fallback: string) => section.title || fallback;
          switch (section.id) {
            case 'quick-picks':
              return (
                <Fragment key={section.id}>
                  <div className="ot-quick-title">
                    <h2>{title('Quick picks')}</h2>
                    <PrefetchLink className="ot-circle-button" to="/library/recent" aria-label="Listening history">
                      <Clock size={20} />
                    </PrefetchLink>
                  </div>
                  {arranged.quick && <Shelves shelves={[{ ...arranged.quick, title: title('Quick picks') }]} />}
                </Fragment>
              );
            case 'mixes':
              return null;
            case 'featured-playlists':
              return (
                showsPlaylists(featuredIds, closedPlaylists) && (
                  <ShelfView
                    key={section.id}
                    shelf={{
                      title: title('From the community'),
                      strapline: null,
                      layout: 'square',
                      seeAll: null,
                      items: runtime.playlists.map((p) => ({
                        kind: 'playlist',
                        id: p.browseId,
                        title: p.title,
                        subtitle: 'ZURA picks',
                        artists: [],
                        album: null,
                        thumbnail: p.artwork || null,
                        wide: false,
                        durationSec: null,
                        explicit: false,
                      })),
                    }}
                    action={
                      <button
                        className="ot-circle-button ot-shelf-close"
                        aria-label="Dismiss featured playlists"
                        onClick={() => dismissPlaylists(featuredIds)}
                      >
                        <X size={16} strokeWidth={2.4} />
                      </button>
                    }
                  />
                )
              );
            case 'recommendations':
              return (
                <Fragment key={section.id}>
                  {section.title && <h2 className="mx-5 type-title-2-emphasized">{section.title}</h2>}
                  <Shelves shelves={arranged.shelves} />
                </Fragment>
              );
            case 'speed-dial':
            case 'spotify-mixes':
              return null;
          }
        })}
      {runtime.sections.some((s) => s.id === 'recommendations' && s.enabled) && <div ref={sentinel} />}
      {home.isFetchingNextPage && <ShelfSkeleton kind="square" />}
      {home.isFetchNextPageError && <LoadMoreError onRetry={() => void home.fetchNextPage()} />}
    </div>
  );
}
