import { type TouchEvent, useEffect, useRef, useState } from 'react';
import {
  ArrowDown,
  ArrowUp,
  Blend,
  BookOpen,
  ChevronDown,
  ChevronUp,
  Heart,
  ListMusic,
  LoaderCircle,
  Music,
  Moon,
  MoreVertical,
  Pause,
  Play,
  Repeat,
  Repeat1,
  Share2,
  Shuffle,
  SkipBack,
  SkipForward,
  SlidersHorizontal,
  X,
} from 'lucide-react';
import type { CSSProperties } from 'react';
import {
  type MusicoletUiState,
  musicoletStore,
} from '../domain/musicoletStore';
import {
  type OfflineTrack,
  RepeatMode,
  parseLrcLyrics,
} from '../model/musicoletModels';
import { formatDurationMs } from '../utils/format';

interface PlayerProps {
  uiState: MusicoletUiState;
  activeTrack: OfflineTrack | null;
}

function formatDurationForScreenReader(durationMs: number): string {
  const totalSeconds = Math.max(0, Math.floor(durationMs / 1000));
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  const parts: string[] = [];

  if (minutes > 0) {
    parts.push(`${minutes} minute${minutes === 1 ? '' : 's'}`);
  }
  if (seconds > 0 || minutes === 0) {
    parts.push(`${seconds} second${seconds === 1 ? '' : 's'}`);
  }
  return parts.join(' ');
}

export function MiniPlayerBar({ uiState, activeTrack }: PlayerProps) {
  const pointerType = useRef<string | null>(null);
  if (!activeTrack) return null;

  const maxDuration = Math.max(uiState.durationMs, 1_000);
  const position = Math.max(0, Math.min(uiState.positionMs, maxDuration));
  const progressPct = Math.min(100, Math.max(0, (position / maxDuration) * 100));

  return (
    <div
      role="region"
      aria-label="Now playing mini player"
      className="fixed bottom-0 left-0 right-0 z-40 flex flex-col-reverse border-t border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-card)]"
    >
      <div
        className="mornica-mini-player-row relative z-10 min-h-16 max-w-6xl mx-auto px-3 py-2 flex items-center justify-between gap-2 pointer-events-none"
        style={{ paddingBottom: 'calc(8px + env(safe-area-inset-bottom))' }}
      >
        <button
          type="button"
          onClick={() => musicoletStore.setNowPlayingOpen(true)}
          id="mini-player-open-button"
          className="mornica-mini-player-metadata flex-1 min-w-0 flex items-center gap-3 text-left rounded-xl pointer-events-auto"
        >
          <div className="w-12 h-12 rounded-lg bg-[var(--mornica-slate-card-elevated)] border border-[var(--mornica-slate-border)] flex items-center justify-center shrink-0">
            <Music className="w-5 h-5 text-[var(--mornica-emerald)]" aria-hidden="true" />
          </div>
          <span className="sr-only">Open Now Playing: </span>
          <div
            aria-live="polite"
            aria-atomic="true"
            className="min-w-0 flex-1"
          >
            <div className="text-sm font-bold text-[var(--mornica-text-light)] truncate">
              {activeTrack.title}
            </div>
            <div className="text-xs font-medium text-[var(--mornica-text-muted)] truncate">
              {activeTrack.artist}
            </div>
          </div>
        </button>

        <div className="mornica-mini-player-controls flex items-center gap-2 shrink-0 pointer-events-auto">
          <button
            type="button"
            onClick={() => musicoletStore.skipPrevious()}
            aria-label="Previous track"
            className="min-w-[46px] min-h-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <SkipBack className="w-5 h-5" aria-hidden="true" />
          </button>

          <button
            type="button"
            onClick={() => musicoletStore.togglePlayPause()}
            aria-label={uiState.isPlaying ? 'Pause' : 'Play'}
            aria-pressed={uiState.isPlaying}
            className="min-w-[46px] min-h-[46px] rounded-full bg-[var(--mornica-emerald)] text-[var(--mornica-midnight-bg)] flex items-center justify-center hover:brightness-105 active:scale-95 transition-transform"
          >
            {uiState.isBuffering ? (
              <LoaderCircle className="w-5 h-5 animate-spin" aria-hidden="true" />
            ) : uiState.isPlaying ? (
              <Pause className="w-5 h-5 fill-current" aria-hidden="true" />
            ) : (
              <Play
                className="w-5 h-5 fill-current translate-x-[1px]"
                aria-hidden="true"
              />
            )}
          </button>

          <button
            type="button"
            onClick={() => musicoletStore.skipNext(false)}
            aria-label="Next track"
            className="min-w-[46px] min-h-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <SkipForward className="w-5 h-5" aria-hidden="true" />
          </button>
        </div>
        <span className="sr-only" aria-live="polite" aria-atomic="true">
          {uiState.isBuffering
            ? 'Buffering'
            : uiState.isPlaying
              ? 'Playing'
              : 'Paused'}
        </span>
      </div>

      <div className="relative h-[2px] bg-[var(--mornica-slate-border)]">
        <div
          aria-hidden="true"
          className="h-full bg-[var(--mornica-emerald)] transition-[width] duration-150"
          style={{ width: `${progressPct}%` }}
        />
        <input
          type="range"
          min={0}
          max={maxDuration}
          value={position}
          onPointerDown={(event) => {
            pointerType.current = event.pointerType;
          }}
          onPointerUp={(event) => {
            const inputType = pointerType.current ?? event.pointerType;
            pointerType.current = null;
            if (inputType === 'touch') {
              musicoletStore.setNowPlayingOpen(true);
            }
          }}
          onPointerCancel={() => {
            pointerType.current = null;
          }}
          onChange={(event) => {
            if (pointerType.current !== 'touch') {
              musicoletStore.seekTo(Number(event.target.value));
            }
          }}
          role="slider"
          aria-label="Playback progress"
          aria-valuemin={0}
          aria-valuemax={maxDuration}
          aria-valuenow={position}
          aria-valuetext={`${formatDurationForScreenReader(position)} of ${formatDurationForScreenReader(maxDuration)}`}
          aria-describedby="mini-player-progress-help"
          className="mornica-mini-scrubber"
        />
        <span id="mini-player-progress-help" className="sr-only">
          Use the arrow keys to seek. Touch opens Now Playing for precise seeking.
        </span>
      </div>
    </div>
  );
}

const SPEED_OPTIONS = [0.75, 1.0, 1.25, 1.5] as const;

export function NowPlayingFullModal({ uiState, activeTrack }: PlayerProps) {
  const [showLyrics, setShowLyrics] = useState(false);
  const [isQueueOpen, setIsQueueOpen] = useState(false);
  const [isSpeedOpen, setIsSpeedOpen] = useState(false);
  const [isMoreOpen, setIsMoreOpen] = useState(false);
  const touchStartY = useRef<number | null>(null);
  const closeButtonRef = useRef<HTMLButtonElement>(null);
  const queueButtonRef = useRef<HTMLButtonElement>(null);
  const queueCloseButtonRef = useRef<HTMLButtonElement>(null);
  const wasOpen = useRef(false);
  const wasQueueOpen = useRef(false);

  useEffect(() => {
    if (uiState.isNowPlayingOpen && !wasOpen.current) {
      closeButtonRef.current?.focus();
    } else if (!uiState.isNowPlayingOpen && wasOpen.current) {
      document.getElementById('mini-player-open-button')?.focus();
    }
    wasOpen.current = uiState.isNowPlayingOpen;
  }, [uiState.isNowPlayingOpen]);

  useEffect(() => {
    if (isQueueOpen && !wasQueueOpen.current) {
      queueCloseButtonRef.current?.focus();
    } else if (!isQueueOpen && wasQueueOpen.current) {
      queueButtonRef.current?.focus();
    }
    wasQueueOpen.current = isQueueOpen;
  }, [isQueueOpen]);

  if (!uiState.isNowPlayingOpen || !activeTrack) return null;

  const activeQueue =
    uiState.queues.find((queue) => queue.id === uiState.activeQueueId) ??
    uiState.queues[0];
  const maxDuration = Math.max(uiState.durationMs, 1_000);
  const position = Math.max(0, Math.min(uiState.positionMs, maxDuration));
  const sliderPct = Math.min(100, Math.max(0, (position / maxDuration) * 100));
  const isSaved = uiState.favoriteTrackIds.includes(activeTrack.id);
  const parsedLyrics = parseLrcLyrics(activeTrack.lyricsText);
  const activeLyricIndex = parsedLyrics.reduce(
    (activeIndex, line, index) =>
      line.timeMs !== null && position >= line.timeMs ? index : activeIndex,
    -1,
  );
  const sleepRemaining =
    uiState.sleepTimerRemainingSec === null
      ? null
      : formatDurationMs(uiState.sleepTimerRemainingSec * 1000);
  const speedLabel =
    uiState.playbackRate === 1
      ? '1.0×'
      : `${uiState.playbackRate}×`;

  const handleTouchStart = (event: TouchEvent<HTMLDivElement>) => {
    if (
      event.target instanceof Element &&
      event.target.closest('[data-np-scrollable]')
    ) {
      touchStartY.current = null;
      return;
    }
    touchStartY.current = event.touches[0]?.clientY ?? null;
  };

  const handleTouchEnd = (event: TouchEvent<HTMLDivElement>) => {
    const startY = touchStartY.current;
    const endY = event.changedTouches[0]?.clientY;
    touchStartY.current = null;
    if (startY !== null && endY !== undefined && endY - startY > 120) {
      musicoletStore.setNowPlayingOpen(false);
    }
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Now Playing"
      onKeyDown={(event) => {
        if (event.key === 'Tab') {
          const target =
            event.target instanceof HTMLElement ? event.target : null;
          const focusScope =
            target?.closest<HTMLElement>('[role="dialog"]') ??
            event.currentTarget;
          const focusable = Array.from(
            focusScope.querySelectorAll<HTMLElement>(
              'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])',
            ),
          ).filter((element) => element.getClientRects().length > 0);
          const first = focusable[0];
          const last = focusable[focusable.length - 1];
          const active = document.activeElement;

          if (!first || !last) {
            event.preventDefault();
          } else if (event.shiftKey && active === first) {
            event.preventDefault();
            last.focus();
          } else if (!event.shiftKey && active === last) {
            event.preventDefault();
            first.focus();
          }
          return;
        }

        if (event.key !== 'Escape') return;
        if (isQueueOpen) {
          setIsQueueOpen(false);
        } else if (isMoreOpen) {
          setIsMoreOpen(false);
        } else if (isSpeedOpen) {
          setIsSpeedOpen(false);
        } else {
          return;
        }
        event.stopPropagation();
      }}
      onTouchStart={handleTouchStart}
      onTouchEnd={handleTouchEnd}
      className="fixed inset-0 z-50 overflow-y-auto bg-[var(--mornica-midnight-bg)]"
    >
      <span className="sr-only" aria-live="polite" aria-atomic="true">
        {uiState.isBuffering
          ? 'Buffering'
          : uiState.isPlaying
            ? 'Playing'
            : 'Paused'}
      </span>
      <header className="sticky top-0 z-20 h-14 bg-[var(--mornica-slate-header)]/90 backdrop-blur">
        <div className="relative mx-auto flex h-full max-w-2xl items-center justify-between px-3">
          <button
            type="button"
            onClick={() => musicoletStore.setNowPlayingOpen(false)}
            aria-label="Close Now Playing"
            ref={closeButtonRef}
            className="min-w-[46px] min-h-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card)]"
          >
            <ChevronDown className="w-6 h-6" aria-hidden="true" />
          </button>

          <div className="min-w-0 px-2 text-center">
            <div className="text-sm font-semibold text-[var(--mornica-text-muted)]">
              Now Playing
            </div>
            <div className="text-xs text-[var(--mornica-text-light)] truncate">
              {activeQueue?.name ?? 'Offline queue'}
            </div>
          </div>

          <div className="relative flex items-center gap-1">
            <button
              type="button"
              onClick={() => musicoletStore.toggleFavorite(activeTrack.id)}
              aria-label={isSaved ? 'Remove favorite' : 'Add to favorites'}
              aria-pressed={isSaved}
              className="min-w-[46px] min-h-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)]"
            >
              <Heart
                className={`w-5 h-5 ${
                  isSaved
                    ? 'fill-[var(--mornica-danger-red)] text-[var(--mornica-danger-red)]'
                    : ''
                }`}
                aria-hidden="true"
              />
            </button>
            <button
              type="button"
              onClick={() => setIsMoreOpen((open) => !open)}
              aria-label="More Now Playing actions"
              aria-expanded={isMoreOpen}
              className="min-w-[46px] min-h-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)]"
            >
              <MoreVertical className="w-5 h-5" aria-hidden="true" />
            </button>
            {isMoreOpen && (
              <div className="absolute right-0 top-full z-30 mt-1 w-56 rounded-xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-header)] p-1 shadow-xl">
                <button
                  type="button"
                  onClick={() => {
                    musicoletStore.setSharingTrackId(activeTrack.id);
                    setIsMoreOpen(false);
                  }}
                  className="flex min-h-[46px] w-full items-center gap-3 rounded-lg px-3 text-left text-sm text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card)]"
                >
                  <Share2 className="w-4 h-4 text-[var(--mornica-emerald)]" aria-hidden="true" />
                  Share track
                </button>
                <button
                  type="button"
                  onClick={() => {
                    musicoletStore.setEqModalOpen(true, 'EQUALIZER');
                    setIsMoreOpen(false);
                  }}
                  className="flex min-h-[46px] w-full items-center gap-3 rounded-lg px-3 text-left text-sm text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card)]"
                >
                  <SlidersHorizontal className="w-4 h-4 text-[var(--mornica-emerald)]" aria-hidden="true" />
                  Equalizer
                </button>
                <button
                  type="button"
                  onClick={() => {
                    musicoletStore.setEqModalOpen(true, 'CROSSFADE');
                    setIsMoreOpen(false);
                  }}
                  className="flex min-h-[46px] w-full items-center gap-3 rounded-lg px-3 text-left text-sm text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card)]"
                >
                  <Blend className="w-4 h-4 text-[var(--mornica-cyan)]" aria-hidden="true" />
                  Crossfade
                </button>
                <button
                  type="button"
                  onClick={() => {
                    musicoletStore.setSleepTimerModalOpen(true);
                    setIsMoreOpen(false);
                  }}
                  className="flex min-h-[46px] w-full items-center gap-3 rounded-lg px-3 text-left text-sm text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card)]"
                >
                  <Moon className="w-4 h-4 text-[var(--mornica-cyan)]" aria-hidden="true" />
                  Sleep timer
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      <main
        className="mx-auto flex w-full max-w-[500px] flex-col items-center gap-6 px-6 pt-5"
        style={{ paddingBottom: 'calc(24px + env(safe-area-inset-bottom))' }}
      >
        <button
          type="button"
          onClick={() => musicoletStore.setNowPlayingOpen(false)}
          aria-label="Tap to close Now Playing"
          className="group relative aspect-square w-[min(70vw,400px)] max-w-[400px] overflow-hidden rounded-3xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-card)] shadow-xl"
        >
          <span className="flex h-full w-full items-center justify-center">
            <Music className="h-16 w-16 text-[var(--mornica-emerald)]" aria-hidden="true" />
          </span>
          <span className="absolute bottom-4 left-0 right-0 text-center text-xs font-semibold tracking-widest text-[var(--mornica-text-muted)]">
            TAP ARTWORK TO CLOSE
          </span>
        </button>

        <section
          aria-live="polite"
          aria-atomic="true"
          className="w-full space-y-1 text-center"
        >
          <h1 className="text-balance text-2xl sm:text-3xl font-extrabold tracking-tight text-[var(--mornica-text-light)]">
            {activeTrack.title}
          </h1>
          <p className="text-base text-[var(--mornica-text-muted)]">
            {activeTrack.artist}
          </p>
          {activeTrack.album && (
            <p className="text-xs text-[var(--mornica-text-muted)]">
              {activeTrack.album}
            </p>
          )}
        </section>

        <section className="w-full space-y-1">
          <input
            type="range"
            min={0}
            max={maxDuration}
            value={position}
            onChange={(event) =>
              musicoletStore.seekTo(Number(event.target.value))
            }
            aria-label="Playback position"
            aria-valuetext={`${formatDurationMs(position)} of ${formatDurationMs(maxDuration)}`}
            className="w-full min-h-[46px] mornica-slider mornica-slider-emerald"
            style={{ '--range-progress': `${sliderPct}%` } as CSSProperties}
          />
          <div className="flex justify-between px-1 text-xs font-tabular text-[var(--mornica-text-muted)]">
            <span>{formatDurationMs(position)}</span>
            <span>{formatDurationMs(maxDuration)}</span>
          </div>
        </section>

        <div className="flex w-full items-center justify-center gap-6">
          <button
            type="button"
            onClick={() => musicoletStore.skipPrevious()}
            aria-label="Previous track"
            className="min-w-[48px] min-h-[48px] flex items-center justify-center rounded-full text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <SkipBack className="w-6 h-6" aria-hidden="true" />
          </button>
          <button
            type="button"
            onClick={() => musicoletStore.togglePlayPause()}
            aria-label={uiState.isPlaying ? 'Pause' : 'Play'}
            className="h-[72px] w-[72px] rounded-full bg-[var(--mornica-emerald)] text-[var(--mornica-midnight-bg)] flex items-center justify-center shadow-lg hover:brightness-105 active:scale-95 transition-transform"
          >
            {uiState.isBuffering ? (
              <LoaderCircle className="w-8 h-8 animate-spin" aria-hidden="true" />
            ) : uiState.isPlaying ? (
              <Pause className="w-8 h-8 fill-current" aria-hidden="true" />
            ) : (
              <Play
                className="w-8 h-8 fill-current translate-x-[2px]"
                aria-hidden="true"
              />
            )}
          </button>
          <button
            type="button"
            onClick={() => musicoletStore.skipNext(false)}
            aria-label="Next track"
            className="min-w-[48px] min-h-[48px] flex items-center justify-center rounded-full text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <SkipForward className="w-6 h-6" aria-hidden="true" />
          </button>
        </div>

        <div className="grid w-full grid-cols-5 gap-1">
          <button
            type="button"
            onClick={() => setIsSpeedOpen((open) => !open)}
            aria-label={`Playback speed ${speedLabel}`}
            aria-expanded={isSpeedOpen}
            className="flex min-h-[54px] min-w-0 flex-col items-center justify-center gap-1 rounded-xl text-xs font-bold text-[var(--mornica-text-light)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <span className="font-tabular text-sm">{speedLabel}</span>
            <span className="text-[10px] text-[var(--mornica-text-muted)]">Speed</span>
          </button>
          <button
            type="button"
            onClick={() => musicoletStore.toggleShuffle()}
            aria-label={uiState.shuffleEnabled ? 'Turn shuffle off' : 'Turn shuffle on'}
            aria-pressed={uiState.shuffleEnabled}
            className={`flex min-h-[54px] min-w-0 flex-col items-center justify-center gap-1 rounded-xl hover:bg-[var(--mornica-slate-card-elevated)] ${
              uiState.shuffleEnabled
                ? 'text-[var(--mornica-emerald)]'
                : 'text-[var(--mornica-text-muted)]'
            }`}
          >
            <Shuffle className="w-5 h-5" aria-hidden="true" />
            <span className="text-[10px]">Shuffle</span>
          </button>
          <button
            type="button"
            onClick={() => musicoletStore.cycleRepeatMode()}
            aria-label={`Repeat ${uiState.repeatMode.toLowerCase()}`}
            aria-pressed={uiState.repeatMode !== RepeatMode.OFF}
            className={`flex min-h-[54px] min-w-0 flex-col items-center justify-center gap-1 rounded-xl hover:bg-[var(--mornica-slate-card-elevated)] ${
              uiState.repeatMode !== RepeatMode.OFF
                ? 'text-[var(--mornica-emerald)]'
                : 'text-[var(--mornica-text-muted)]'
            }`}
          >
            {uiState.repeatMode === RepeatMode.ONE ? (
              <Repeat1 className="w-5 h-5" aria-hidden="true" />
            ) : (
              <Repeat className="w-5 h-5" aria-hidden="true" />
            )}
            <span className="text-[10px]">
              {uiState.repeatMode === RepeatMode.OFF
                ? 'Repeat off'
                : uiState.repeatMode === RepeatMode.ALL
                  ? 'Repeat all'
                  : 'Repeat one'}
            </span>
          </button>
          <button
            type="button"
            onClick={() => musicoletStore.setSleepTimerModalOpen(true)}
            aria-label={
              sleepRemaining
                ? `Sleep timer, ${sleepRemaining} remaining`
                : 'Set sleep timer'
            }
            className="relative flex min-h-[54px] min-w-0 flex-col items-center justify-center gap-1 rounded-xl text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <Moon className="w-5 h-5" aria-hidden="true" />
            <span className="text-[10px]">
              {sleepRemaining ?? 'Sleep'}
            </span>
          </button>
          <button
            type="button"
            onClick={() => setIsQueueOpen(true)}
            ref={queueButtonRef}
            aria-label={`Open queue with ${activeQueue?.trackIds.length ?? 0} tracks`}
            className="flex min-h-[54px] min-w-0 flex-col items-center justify-center gap-1 rounded-xl text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card-elevated)]"
          >
            <ListMusic className="w-5 h-5" aria-hidden="true" />
            <span className="text-[10px]">Queue</span>
          </button>
        </div>

        {isSpeedOpen && (
          <div
            role="group"
            aria-label="Playback speed"
            className="grid w-full grid-cols-4 gap-2 rounded-xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-card)] p-2"
          >
            {SPEED_OPTIONS.map((speed) => {
              const selected = uiState.playbackRate === speed;
              return (
                <button
                  key={speed}
                  type="button"
                  onClick={() => {
                    musicoletStore.setPlaybackRate(speed);
                    setIsSpeedOpen(false);
                  }}
                  aria-pressed={selected}
                  className={`min-h-[46px] rounded-lg text-sm font-bold font-tabular transition-colors ${
                    selected
                      ? 'bg-[var(--mornica-emerald)] text-[var(--mornica-midnight-bg)]'
                      : 'text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card-elevated)]'
                  }`}
                >
                  {speed}×
                </button>
              );
            })}
          </div>
        )}

        {parsedLyrics.length > 0 ? (
          <section className="w-full">
            <button
              type="button"
              onClick={() => setShowLyrics((visible) => !visible)}
              aria-expanded={showLyrics}
              className="flex min-h-[46px] w-full items-center justify-center gap-2 rounded-xl text-sm font-semibold text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)] hover:text-[var(--mornica-text-light)]"
            >
              <BookOpen className="w-4 h-4" aria-hidden="true" />
              {showLyrics ? 'Hide Lyrics' : 'Show Lyrics'}
              {showLyrics ? (
                <ChevronUp className="w-4 h-4" aria-hidden="true" />
              ) : (
                <ChevronDown className="w-4 h-4" aria-hidden="true" />
              )}
            </button>
            {showLyrics && (
              <div
                data-np-scrollable
                className="mt-2 max-h-[40vh] w-full space-y-1 overflow-y-auto rounded-2xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-card)] p-4"
              >
                {parsedLyrics.map((line, index) => {
                  const isCurrent = index === activeLyricIndex;
                  return (
                    <button
                      key={`${index}-${line.text}`}
                      type="button"
                      disabled={line.timeMs === null}
                      onClick={() => {
                        if (line.timeMs !== null) {
                          musicoletStore.seekTo(line.timeMs);
                        }
                      }}
                      className={`flex min-h-[46px] w-full items-center text-left transition-colors disabled:cursor-default ${
                        isCurrent
                          ? 'text-lg font-bold text-[var(--mornica-text-light)]'
                          : 'text-base text-[var(--mornica-text-muted)] hover:text-[var(--mornica-text-light)]'
                      }`}
                    >
                      {line.text}
                    </button>
                  );
                })}
              </div>
            )}
          </section>
        ) : (
          <section className="w-full rounded-2xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-card)] p-4 text-center">
            <p className="text-sm text-[var(--mornica-text-muted)]">
              No lyrics available for this track.
            </p>
            <button
              type="button"
              onClick={() => musicoletStore.setEditingTrackId(activeTrack.id)}
              className="mt-2 min-h-[46px] rounded-xl px-4 text-sm font-semibold text-[var(--mornica-emerald)] hover:bg-[var(--mornica-slate-card-elevated)]"
            >
              Add lyrics
            </button>
          </section>
        )}
      </main>

      {isQueueOpen && (
        <div
          role="presentation"
          onClick={(event) => {
            if (event.target === event.currentTarget) setIsQueueOpen(false);
          }}
          className="fixed inset-0 z-[60] flex items-end justify-center bg-black/50 sm:items-center"
        >
          <section
            role="dialog"
            aria-modal="true"
            aria-label={`${activeQueue?.name ?? 'Offline'} queue`}
            data-np-scrollable
            className="max-h-[85vh] w-full max-w-xl overflow-y-auto rounded-t-3xl border border-[var(--mornica-slate-border)] bg-[var(--mornica-slate-header)] p-5 pb-[calc(20px+env(safe-area-inset-bottom))] sm:rounded-3xl"
          >
            <div className="mb-3 flex items-center justify-between gap-3">
              <div>
                <h2 className="text-lg font-extrabold text-[var(--mornica-text-light)]">
                  Queue
                </h2>
                <p className="text-sm text-[var(--mornica-text-muted)]">
                  {activeQueue?.name ?? 'Offline queue'} ·{' '}
                  {activeQueue?.trackIds.length ?? 0} tracks
                </p>
              </div>
              <button
                type="button"
                onClick={() => setIsQueueOpen(false)}
                aria-label="Close queue"
                ref={queueCloseButtonRef}
                className="min-h-[46px] min-w-[46px] flex items-center justify-center rounded-xl text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)]"
              >
                <X className="w-5 h-5" aria-hidden="true" />
              </button>
            </div>

            {!activeQueue || activeQueue.trackIds.length === 0 ? (
              <p className="py-8 text-center text-sm text-[var(--mornica-text-muted)]">
                Your offline queue is empty. Add music from your library to keep
                listening without a connection.
              </p>
            ) : (
              <div className="divide-y divide-[var(--mornica-slate-border)]">
                {activeQueue.trackIds.map((trackId, index) => {
                  const track = uiState.tracks.find(
                    (candidate) => candidate.id === trackId,
                  );
                  if (!track) return null;
                  const isCurrent = track.id === activeTrack.id;

                  return (
                    <div
                      key={`${track.id}-${index}`}
                      className="flex items-center gap-1 py-1"
                    >
                      <button
                        type="button"
                        onClick={() => {
                          musicoletStore.playTrackInActiveQueue(track.id, 0);
                          setIsQueueOpen(false);
                        }}
                        className="flex min-h-[56px] min-w-0 flex-1 items-center gap-3 rounded-lg px-2 text-left hover:bg-[var(--mornica-slate-card)]"
                      >
                        <span className="w-6 shrink-0 text-right text-xs font-tabular text-[var(--mornica-text-muted)]">
                          {index + 1}
                        </span>
                        <span className="min-w-0 flex-1">
                          <span
                            className={`block truncate text-sm font-bold ${
                              isCurrent
                                ? 'text-[var(--mornica-emerald)]'
                                : 'text-[var(--mornica-text-light)]'
                            }`}
                          >
                            {track.title}
                          </span>
                          <span className="block truncate text-xs text-[var(--mornica-text-muted)]">
                            {track.artist}
                          </span>
                        </span>
                        {isCurrent && (
                          <span className="h-2 w-2 shrink-0 rounded-full bg-[var(--mornica-emerald)]" />
                        )}
                      </button>
                      <button
                        type="button"
                        disabled={index === 0}
                        onClick={() =>
                          musicoletStore.reorderInQueue(
                            activeQueue.id,
                            index,
                            index - 1,
                          )
                        }
                        aria-label={`Move ${track.title} up`}
                        className="min-h-[46px] min-w-[46px] flex items-center justify-center rounded-lg text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)] disabled:opacity-40"
                      >
                        <ArrowUp className="w-4 h-4" aria-hidden="true" />
                      </button>
                      <button
                        type="button"
                        disabled={index === activeQueue.trackIds.length - 1}
                        onClick={() =>
                          musicoletStore.reorderInQueue(
                            activeQueue.id,
                            index,
                            index + 1,
                          )
                        }
                        aria-label={`Move ${track.title} down`}
                        className="min-h-[46px] min-w-[46px] flex items-center justify-center rounded-lg text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)] disabled:opacity-40"
                      >
                        <ArrowDown className="w-4 h-4" aria-hidden="true" />
                      </button>
                      <button
                        type="button"
                        onClick={() =>
                          musicoletStore.removeFromQueue(
                            activeQueue.id,
                            track.id,
                          )
                        }
                        aria-label={`Remove ${track.title} from queue`}
                        className="min-h-[46px] min-w-[46px] flex items-center justify-center rounded-lg text-[var(--mornica-text-muted)] hover:bg-[var(--mornica-slate-card)] hover:text-[var(--mornica-danger-red)]"
                      >
                        <X className="w-4 h-4" aria-hidden="true" />
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
