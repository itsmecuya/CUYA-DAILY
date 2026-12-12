import React, { useMemo, useState } from 'react';
import { BookOpen, ChevronLeft, ChevronRight, Search, X } from 'lucide-react';
import {
  CuyaCategoryCard,
  CuyaLessonCard,
  CuyaSectionHeader,
} from '../components/Cards';
import { InteractiveVisualDiscoveryCard } from '../components/GrowthComponents';
import { EmptyStateCard } from '../components/Visuals';
import { visualDiscoveries } from '../data/growthCatalog';
import { localDayKey } from '../domain/metricsCalculator';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import type { LearningCategoryId, LessonStage } from '../types/learning';

interface LearnScreenProps {
  selectedCategoryId: LearningCategoryId | null;
  onSelectCategory: (categoryId: LearningCategoryId | null) => void;
  onOpenLesson: (lessonId: string, initialStage?: LessonStage) => void;
}

export const LearnScreen: React.FC<LearnScreenProps> = ({
  selectedCategoryId,
  onSelectCategory,
  onOpenLesson,
}) => {
  const { preferences, strings, exp, categories, lessons, toggleBookmark } = useCuya();
  const [searchQuery, setSearchQuery] = useState('');

  const discoveries = useMemo(
    () => visualDiscoveries(preferences.language),
    [preferences.language],
  );
  const [deckIndex, setDeckIndex] = useState(() =>
    Math.max(0, localDayKey(Date.now())) % Math.max(1, discoveries.length),
  );
  const activeDiscovery = discoveries[deckIndex % discoveries.length];

  const recommendedLessons = useMemo(() => {
    const focusSet = new Set(preferences.focusCategoryIds);
    const unfinished = lessons.filter((l) => !l.isCompleted);
    const pool = unfinished.length > 0 ? unfinished : lessons;
    const prioritized = [...pool].sort((a, b) => {
      const aFocus = focusSet.has(a.categoryId) ? 0 : 1;
      const bFocus = focusSet.has(b.categoryId) ? 0 : 1;
      if (aFocus !== bFocus) return aFocus - bFocus;
      const aInProg = a.bestQuizScore !== null || a.isDecisionLabCompleted ? 0 : 1;
      const bInProg = b.bestQuizScore !== null || b.isDecisionLabCompleted ? 0 : 1;
      return aInProg - bInProg;
    });
    return prioritized.slice(0, 2);
  }, [lessons, preferences.focusCategoryIds]);

  const normalizedQuery = searchQuery.trim().toLowerCase();

  const filteredLessons = useMemo(() => {
    return lessons.filter((lesson) => {
      if (selectedCategoryId && lesson.categoryId !== selectedCategoryId) {
        return false;
      }
      if (!normalizedQuery) return true;
      return (
        lesson.title.toLowerCase().includes(normalizedQuery) ||
        lesson.summaryIntro.toLowerCase().includes(normalizedQuery) ||
        lesson.categoryTitle.toLowerCase().includes(normalizedQuery)
      );
    });
  }, [lessons, normalizedQuery, selectedCategoryId]);

  const isUnfiltered = !normalizedQuery && selectedCategoryId === null;

  return (
    <div className="space-y-6 pb-6">
      <header className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
            {strings.learnTitle}
          </h1>
          <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)] tabular-nums">
            {fmt1(strings.learnLessonsCountFormat, filteredLessons.length)}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2 text-xs font-medium text-[var(--cuya-on-surface-variant)]">
          <span className="text-[var(--cuya-primary)]">{exp.exploreFormatMapBadge}</span>
          <span aria-hidden="true">·</span>
          <span className="text-[var(--cuya-secondary)]">{exp.exploreFormatCompareBadge}</span>
          <span aria-hidden="true">·</span>
          <span className="text-[var(--cuya-tertiary)]">{exp.exploreFormatExperimentBadge}</span>
        </div>
      </header>

      {/* Search Bar */}
      <div className="relative">
        <Search
          size={18}
          className="pointer-events-none absolute top-1/2 left-4 -translate-y-1/2 text-[var(--cuya-on-surface-variant)]"
        />
        <input
          type="search"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder={strings.learnSearchPlaceholder}
          className="w-full rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] py-3 pr-11 pl-11 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/70 focus:border-[var(--cuya-primary)] focus:outline-none"
        />
        {searchQuery && (
          <button
            type="button"
            onClick={() => setSearchQuery('')}
            aria-label={strings.learnClearSearchCd}
            className="absolute top-1/2 right-3 -translate-y-1/2 rounded-lg p-1.5 text-[var(--cuya-on-surface-variant)] hover:bg-[var(--cuya-surface-variant)]"
          >
            <X size={16} />
          </button>
        )}
      </div>

      {/* Category Filter Chips */}
      <div className="cuya-scroll-x flex items-center gap-2 overflow-x-auto pb-1">
        <button
          type="button"
          onClick={() => onSelectCategory(null)}
          className={`whitespace-nowrap rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
            selectedCategoryId === null
              ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
              : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)] hover:border-[var(--cuya-primary)]/40'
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
              onClick={() => onSelectCategory(active ? null : cat.id)}
              className={`whitespace-nowrap rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                active
                  ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
                  : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)] hover:border-[var(--cuya-primary)]/40'
              }`}
            >
              {cat.title}
            </button>
          );
        })}
      </div>

      {/* Featured Discovery & Area Grid when unfiltered */}
      {isUnfiltered && (
        <>
          <section className="space-y-3">
            <CuyaSectionHeader
              title={exp.learnFeaturedHeader}
              trailing={
                <div className="flex items-center gap-1.5">
                  <span className="tabular-nums text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
                    {fmt2(
                      exp.exploreDeckCounterFormat,
                      (deckIndex % discoveries.length) + 1,
                      discoveries.length,
                    )}
                  </span>
                  <button
                    type="button"
                    aria-label="Previous discovery"
                    onClick={() =>
                      setDeckIndex((i) => (i - 1 + discoveries.length) % discoveries.length)
                    }
                    className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
                  >
                    <ChevronLeft size={16} />
                  </button>
                  <button
                    type="button"
                    aria-label="Next discovery"
                    onClick={() => setDeckIndex((i) => (i + 1) % discoveries.length)}
                    className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
                  >
                    <ChevronRight size={16} />
                  </button>
                </div>
              }
            />
            {activeDiscovery && (
              <InteractiveVisualDiscoveryCard
                discovery={activeDiscovery}
                onOpenTopic={(lessonId) => onOpenLesson(lessonId, 'LEARN')}
              />
            )}
          </section>

          {recommendedLessons.length > 0 && (
            <section className="space-y-3">
              <CuyaSectionHeader
                title={exp.exploreRecommendedHeader}
                subtitle={exp.exploreRecommendedSubtitle}
              />
              <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                {recommendedLessons.map((lesson) => (
                  <CuyaLessonCard
                    key={`rec_${lesson.id}`}
                    lesson={lesson}
                    onOpen={() => onOpenLesson(lesson.id, 'LEARN')}
                    onToggleBookmark={() => toggleBookmark(lesson.id)}
                  />
                ))}
              </div>
            </section>
          )}

          <section className="space-y-3">
            <CuyaSectionHeader
              title={exp.learnPillarsHeader}
              subtitle={exp.exploreAreasSubtitle}
            />
            <div className="grid grid-cols-2 gap-3 md:grid-cols-3">
              {categories.map((cat) => (
                <CuyaCategoryCard
                  key={cat.id}
                  category={cat}
                  onClick={() => onSelectCategory(cat.id)}
                />
              ))}
            </div>
          </section>
        </>
      )}

      {/* Topics List */}
      <section className="space-y-3">
        <CuyaSectionHeader
          title={exp.learnAllLessonsHeader}
          trailing={
            !isUnfiltered ? (
              <button
                type="button"
                onClick={() => {
                  setSearchQuery('');
                  onSelectCategory(null);
                }}
                className="text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
              >
                {strings.learnClearFilters}
              </button>
            ) : undefined
          }
        />

        {filteredLessons.length === 0 ? (
          <EmptyStateCard
            icon={<BookOpen size={26} />}
            title={strings.emptySearchTitle}
            subtitle={strings.emptySearchSubtitle}
            actionLabel={strings.learnClearFilters}
            onAction={() => {
              setSearchQuery('');
              onSelectCategory(null);
            }}
          />
        ) : (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            {filteredLessons.map((lesson) => (
              <CuyaLessonCard
                key={lesson.id}
                lesson={lesson}
                onOpen={() => onOpenLesson(lesson.id, 'LEARN')}
                onToggleBookmark={() => toggleBookmark(lesson.id)}
              />
            ))}
          </div>
        )}
      </section>
    </div>
  );
};
