import React, { useMemo, useState } from 'react';
import { ArrowLeft, Bookmark, RotateCcw } from 'lucide-react';
import { CuyaLessonCard } from '../components/Cards';
import { EmptyStateCard } from '../components/Visuals';
import { fmt1 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import type { LearningCategoryId, LessonStage } from '../types/learning';

interface BookmarksScreenProps {
  onBack: () => void;
  onOpenLesson: (lessonId: string, initialStage?: LessonStage) => void;
  onOpenLearn: () => void;
}

export const BookmarksScreen: React.FC<BookmarksScreenProps> = ({
  onBack,
  onOpenLesson,
  onOpenLearn,
}) => {
  const { strings, exp, categories, bookmarkedLessons, toggleBookmark } = useCuya();
  const [selectedCategoryId, setSelectedCategoryId] = useState<LearningCategoryId | null>(null);
  const [undoTarget, setUndoTarget] = useState<{ lessonId: string; title: string } | null>(null);

  const filteredBookmarks = useMemo(() => {
    if (!selectedCategoryId) return bookmarkedLessons;
    return bookmarkedLessons.filter((l) => l.categoryId === selectedCategoryId);
  }, [bookmarkedLessons, selectedCategoryId]);

  const handleToggle = (lessonId: string, title: string) => {
    const nowBookmarked = toggleBookmark(lessonId);
    if (!nowBookmarked) {
      setUndoTarget({ lessonId, title });
    } else if (undoTarget?.lessonId === lessonId) {
      setUndoTarget(null);
    }
  };

  return (
    <div className="space-y-6 pb-8">
      <header className="flex items-start gap-3">
        <button
          type="button"
          onClick={onBack}
          aria-label={strings.backCd}
          className="mt-0.5 inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
        >
          <ArrowLeft size={18} />
        </button>
        <div>
          <h1 className="font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {strings.bookmarksTitle}
          </h1>
          <p className="mt-0.5 text-sm text-[var(--cuya-on-surface-variant)]">
            {exp.bookmarksSubtitle}
          </p>
        </div>
      </header>

      {/* Undo Banner */}
      {undoTarget && (
        <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[var(--cuya-primary)]/30 bg-[var(--cuya-primary-container)] px-4 py-3 text-sm text-[var(--cuya-on-primary-container)]">
          <span className="font-medium">
            {fmt1(strings.bookmarksUndoBannerFormat, undoTarget.title)}
          </span>
          <button
            type="button"
            onClick={() => {
              toggleBookmark(undoTarget.lessonId);
              setUndoTarget(null);
            }}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-primary)] px-3 py-1.5 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
          >
            <RotateCcw size={13} />
            <span>{strings.undoLabel}</span>
          </button>
        </div>
      )}

      {/* Category Filter Chips */}
      {bookmarkedLessons.length > 0 && (
        <div className="cuya-scroll-x flex items-center gap-2 overflow-x-auto pb-1">
          <button
            type="button"
            onClick={() => setSelectedCategoryId(null)}
            className={`whitespace-nowrap rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
              selectedCategoryId === null
                ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
                : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)]'
            }`}
          >
            {strings.learnAllCategories}
          </button>
          {categories.map((cat) => {
            const active = selectedCategoryId === cat.id;
            return (
              <button
                key={cat.id}
                type="button"
                onClick={() => setSelectedCategoryId(active ? null : cat.id)}
                className={`whitespace-nowrap rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                  active
                    ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
                    : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)]'
                }`}
              >
                {cat.title}
              </button>
            );
          })}
        </div>
      )}

      {filteredBookmarks.length === 0 ? (
        <EmptyStateCard
          icon={<Bookmark size={26} />}
          title={strings.emptyBookmarksTitle}
          subtitle={strings.emptyBookmarksSubtitle}
          actionLabel={
            selectedCategoryId !== null
              ? strings.bookmarksClearFilterAction
              : strings.bookmarksExploreAction
          }
          onAction={
            selectedCategoryId !== null ? () => setSelectedCategoryId(null) : onOpenLearn
          }
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {filteredBookmarks.map((lesson) => (
            <CuyaLessonCard
              key={lesson.id}
              lesson={lesson}
              onOpen={() => onOpenLesson(lesson.id, 'LEARN')}
              onToggleBookmark={() => handleToggle(lesson.id, lesson.title)}
            />
          ))}
        </div>
      )}
    </div>
  );
};
