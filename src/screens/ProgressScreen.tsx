import React, { useMemo, useState } from 'react';
import {
  Award,
  BookOpen,
  Clock,
  FlaskConical,
  Flame,
  GitBranch,
  History,
  Lightbulb,
  Sparkles,
  Trash2,
} from 'lucide-react';
import {
  AchievementBadgeCard,
  CuyaSectionHeader,
} from '../components/Cards';
import { PillarArtwork, PillarRadarBalanceChart } from '../components/EditorialVisuals';
import {
  AnimatedProgressRing,
  CategoryVisualEmblem,
  ConfirmModal,
  ConsistencyHeatmapGrid,
  EmptyStateCard,
  GrowthPillarEmblem,
  WeeklyActivityBarChart,
} from '../components/Visuals';
import { getLessonRecord } from '../data/catalog';
import { microExperiments, thinkExercises } from '../data/growthCatalog';
import {
  computeAchievements,
  computeHeatmapDays,
  computeRank,
  computeStreakSummary,
  mergeActivityTimestamps,
} from '../domain/metricsCalculator';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { pillarDescription, pillarTitle, rankTitle } from '../i18n/experienceStrings';
import { useCuya } from '../store/cuyaStore';
import { pillarVisualPalette } from '../theme/palettes';
import type { GrowthPillar, LessonStage, TimelineEntry } from '../types/learning';

interface ProgressScreenProps {
  onOpenLesson: (lessonId: string, initialStage?: LessonStage) => void;
  onOpenLearn: (categoryId: import('../types/learning').LearningCategoryId) => void;
  onShowNotice: (message: string) => void;
}

export const ProgressScreen: React.FC<ProgressScreenProps> = ({
  onOpenLesson,
  onOpenLearn,
  onShowNotice,
}) => {
  const {
    preferences,
    isDark,
    strings,
    exp,
    categories,
    lessons,
    savedReflections,
    recentHistory,
    activityTimestamps,
    completedLessonCount,
    clearAllPrivateData,
  } = useCuya();

  const [confirmClearOpen, setConfirmClearOpen] = useState(false);

  const mergedTimestamps = useMemo(
    () => mergeActivityTimestamps(activityTimestamps, preferences.growthActionLogs),
    [activityTimestamps, preferences.growthActionLogs],
  );

  const streak = useMemo(
    () => computeStreakSummary(mergedTimestamps, preferences.language),
    [mergedTimestamps, preferences.language],
  );

  const heatmapCells = useMemo(
    () => computeHeatmapDays(mergedTimestamps, 28),
    [mergedTimestamps],
  );

  const achievements = useMemo(() => computeAchievements(lessons, streak), [lessons, streak]);
  const rank = useMemo(
    () => computeRank(completedLessonCount, lessons.length),
    [completedLessonCount, lessons.length],
  );

  const totalCount = Math.max(1, lessons.length);
  const overallRatio = completedLessonCount / totalCount;
  const quizDoneCount = lessons.filter((l) => l.bestQuizScore !== null).length;
  const decisionCompletedCount = lessons.filter((l) => l.isDecisionLabCompleted).length;
  const experimentsDoneCount = preferences.growthActionLogs.filter(
    (g) => g.pillar === 'DO',
  ).length;
  const thinkDoneCount = preferences.growthActionLogs.filter((g) => g.pillar === 'THINK').length;

  const allExperimentsCount = useMemo(
    () => microExperiments(preferences.language).length,
    [preferences.language],
  );
  const allThinkCount = useMemo(
    () => thinkExercises(preferences.language).length,
    [preferences.language],
  );

  const pillarBreakdown = useMemo(() => {
    const discoverTarget = Math.max(1, lessons.length);
    const thinkTarget = Math.max(1, allThinkCount + lessons.length);
    const decideTarget = Math.max(1, lessons.length);
    const doTarget = Math.max(1, allExperimentsCount);
    const growCurrent = savedReflections.length + streak.activeDaysCount;
    const growTarget = Math.max(1, lessons.length + 7);

    const rows: {
      pillar: GrowthPillar;
      current: number;
      target: number;
      pct: number;
      counterLabel: string;
    }[] = [
      {
        pillar: 'DISCOVER',
        current: completedLessonCount,
        target: discoverTarget,
        pct: Math.min(100, Math.round((completedLessonCount / discoverTarget) * 100)),
        counterLabel: `${completedLessonCount}/${discoverTarget}`,
      },
      {
        pillar: 'THINK',
        current: thinkDoneCount + quizDoneCount,
        target: thinkTarget,
        pct: Math.min(100, Math.round(((thinkDoneCount + quizDoneCount) / thinkTarget) * 100)),
        counterLabel: `${thinkDoneCount + quizDoneCount}/${thinkTarget}`,
      },
      {
        pillar: 'DECIDE',
        current: decisionCompletedCount,
        target: decideTarget,
        pct: Math.min(100, Math.round((decisionCompletedCount / decideTarget) * 100)),
        counterLabel: `${decisionCompletedCount}/${decideTarget}`,
      },
      {
        pillar: 'DO',
        current: experimentsDoneCount,
        target: doTarget,
        pct: Math.min(100, Math.round((experimentsDoneCount / doTarget) * 100)),
        counterLabel: `${experimentsDoneCount}/${doTarget}`,
      },
      {
        pillar: 'GROW',
        current: growCurrent,
        target: growTarget,
        pct: Math.min(100, Math.round((growCurrent / growTarget) * 100)),
        counterLabel: `${savedReflections.length} + ${streak.activeDaysCount}d`,
      },
    ];
    return rows;
  }, [
    allExperimentsCount,
    allThinkCount,
    completedLessonCount,
    decisionCompletedCount,
    experimentsDoneCount,
    lessons.length,
    quizDoneCount,
    savedReflections.length,
    streak.activeDaysCount,
    thinkDoneCount,
  ]);

  const strongestCategory = useMemo(() => {
    let best: { id: import('../types/learning').LearningCategoryId; title: string; score: number } | null =
      null;
    for (const cat of categories) {
      const catLessons = lessons.filter((l) => l.categoryId === cat.id);
      const score = catLessons.reduce(
        (acc, l) =>
          acc +
          (l.isCompleted ? 3 : 0) +
          (l.bestQuizScore !== null ? 1 : 0) +
          (l.isDecisionLabCompleted ? 1 : 0),
        0,
      );
      if (score > 0 && (!best || score > best.score)) {
        best = { id: cat.id, title: cat.title, score };
      }
    }
    return best;
  }, [categories, lessons]);

  const timelineEntries = useMemo<TimelineEntry[]>(() => {
    const expMap = new Map(microExperiments(preferences.language).map((e) => [e.id, e]));
    const thinkMap = new Map(thinkExercises(preferences.language).map((t) => [t.id, t]));

    const growthEntries: TimelineEntry[] = preferences.growthActionLogs.map((log, idx) => {
      const lesson = getLessonRecord(log.lessonId);
      const specTitle =
        log.pillar === 'DO'
          ? expMap.get(log.actionId)?.title
          : thinkMap.get(log.actionId)?.title;
      const prefix =
        log.pillar === 'DO'
          ? exp.progressTimelineGrowthExperiment
          : exp.progressTimelineGrowthThink;

      return {
        key: `growth_${log.actionId}_${log.timestampEpochMs}_${idx}`,
        title: specTitle ?? lesson?.localizations[preferences.language].title ?? log.lessonId,
        subtitle: log.note ? `${prefix} • ${log.note}` : prefix,
        categoryId: lesson?.categoryId ?? 'digital_intelligence',
        lessonId: log.lessonId,
        timestampEpochMs: log.timestampEpochMs,
        isGrowthAction: true,
        pillar: log.pillar,
      };
    });

    const historyEntries: TimelineEntry[] = recentHistory.map((item) => {
      const lesson = getLessonRecord(item.lessonId);
      const actionLabel = (() => {
        switch (item.activityType) {
          case 'LESSON_COMPLETED':
            return strings.progressActivityLessonDone;
          case 'QUIZ_COMPLETED':
            return `${strings.progressActivityQuizDone} (${item.summaryLabel})`;
          case 'DECISION_LAB_COMPLETED':
            return `${strings.progressActivityDecisionDone}: ${item.summaryLabel}`;
          case 'REFLECTION_SAVED':
            return strings.progressActivityReflectionSaved;
          default:
            return item.summaryLabel;
        }
      })();

      return {
        key: `hist_${item.id}_${item.createdAtEpochMs}`,
        title: item.lessonTitle,
        subtitle: actionLabel,
        categoryId: lesson?.categoryId ?? 'digital_intelligence',
        lessonId: item.lessonId,
        timestampEpochMs: item.createdAtEpochMs,
        isGrowthAction: false,
      };
    });

    return [...growthEntries, ...historyEntries]
      .sort((a, b) => b.timestampEpochMs - a.timestampEpochMs)
      .slice(0, 30);
  }, [
    exp.progressTimelineGrowthExperiment,
    exp.progressTimelineGrowthThink,
    preferences.growthActionLogs,
    preferences.language,
    recentHistory,
    strings.progressActivityDecisionDone,
    strings.progressActivityLessonDone,
    strings.progressActivityQuizDone,
    strings.progressActivityReflectionSaved,
  ]);

  const formatTimestamp = (ms: number) => {
    try {
      return new Intl.DateTimeFormat(preferences.language === 'id' ? 'id-ID' : 'en-US', {
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
      }).format(new Date(ms));
    } catch {
      return '';
    }
  };

  return (
    <div className="space-y-6 pb-6">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
            {strings.progressTitle}
          </h1>
          <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)]">
            {strings.progressMasterySubtitle}
          </p>
        </div>

        <button
          type="button"
          onClick={() => setConfirmClearOpen(true)}
          className="inline-flex items-center gap-1.5 rounded-xl border border-[var(--cuya-error)]/40 px-3 py-2 text-xs font-semibold text-[var(--cuya-error)] transition hover:bg-[var(--cuya-error-container)]"
        >
          <Trash2 size={14} />
          <span>{strings.progressClearPrivateData}</span>
        </button>
      </header>

      {/* Hero Mastery & Stats Card */}
      <section className="cuya-hero-gradient rounded-3xl p-5 text-white shadow-md sm:p-6">
        <div className="flex flex-col gap-5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <AnimatedProgressRing progress={overallRatio} size={86} strokeWidth={7}>
              <span className="tabular-nums text-base font-bold text-white">
                {Math.round(overallRatio * 100)}%
              </span>
            </AnimatedProgressRing>
            <div>
              <div className="inline-flex items-center gap-1.5 rounded-full bg-white/15 px-2.5 py-1 text-xs font-semibold">
                <Award size={13} />
                <span>
                  {fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level))}
                </span>
              </div>
              <h2 className="font-display mt-2 text-xl font-bold">
                {strings.progressMasteryTitle}
              </h2>
              <p className="mt-0.5 text-xs text-sky-100 tabular-nums">
                {fmt1(exp.progressActivitiesCountFormat, mergedTimestamps.length)}
              </p>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
            <div className="rounded-2xl bg-white/12 px-3.5 py-2.5 backdrop-blur-xs">
              <div className="flex items-center gap-1.5 text-[11px] text-sky-100">
                <Flame size={13} />
                <span>{exp.progressStreakLabel}</span>
              </div>
              <div className="mt-1 tabular-nums text-lg font-bold">
                {streak.currentStreakDays}
              </div>
            </div>

            <div className="rounded-2xl bg-white/12 px-3.5 py-2.5 backdrop-blur-xs">
              <div className="flex items-center gap-1.5 text-[11px] text-sky-100">
                <GitBranch size={13} />
                <span>{strings.decisionLabBadge}</span>
              </div>
              <div className="mt-1 tabular-nums text-lg font-bold">
                {decisionCompletedCount}/{lessons.length}
              </div>
            </div>

            <div className="rounded-2xl bg-white/12 px-3.5 py-2.5 backdrop-blur-xs">
              <div className="flex items-center gap-1.5 text-[11px] text-sky-100">
                <FlaskConical size={13} />
                <span>{exp.progressExperimentsCountLabel}</span>
              </div>
              <div className="mt-1 tabular-nums text-lg font-bold">{experimentsDoneCount}</div>
            </div>

            <div className="rounded-2xl bg-white/12 px-3.5 py-2.5 backdrop-blur-xs">
              <div className="flex items-center gap-1.5 text-[11px] text-sky-100">
                <Lightbulb size={13} />
                <span>{exp.progressThinkCountLabel}</span>
              </div>
              <div className="mt-1 tabular-nums text-lg font-bold">{thinkDoneCount}</div>
            </div>
          </div>
        </div>

        {/* Real Personal Growth Insights Strip */}
        <div className="mt-4 flex flex-wrap items-center justify-between gap-2 rounded-2xl bg-white/12 px-4 py-3 text-xs text-sky-50">
          <div className="flex items-center gap-2">
            <Sparkles size={14} className="shrink-0 text-amber-200" />
            {mergedTimestamps.length === 0 && savedReflections.length === 0 ? (
              <span>{exp.progressInsightEmpty}</span>
            ) : (
              <span>
                {fmt1(exp.progressInsightActiveDaysFormat, streak.activeDaysCount)}
                {strongestCategory
                  ? ` • ${fmt1(exp.progressInsightStrongestFormat, strongestCategory.title)}`
                  : ''}
              </span>
            )}
          </div>
          {strongestCategory && (
            <button
              type="button"
              onClick={() => onOpenLearn(strongestCategory.id)}
              className="rounded-lg bg-white/15 px-2.5 py-1 text-[11px] font-semibold text-white transition hover:bg-white/25"
            >
              {strings.homeBrowseCatalogAction}
            </button>
          )}
        </div>
      </section>

      {/* Five-Pillar Growth Development: Visual Radar + Pillar Breakdown */}
      <section className="space-y-4">
        <CuyaSectionHeader
          title={exp.progressPillarsTitle}
          subtitle={exp.progressPillarsSubtitle}
        />
        <div className="grid grid-cols-1 gap-4 lg:grid-cols-12 lg:items-center">
          <div className="flex flex-col items-center justify-center rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 lg:col-span-4">
            <PillarRadarBalanceChart
              data={pillarBreakdown.map((item) => ({
                pillar: item.pillar,
                label: pillarTitle(exp, item.pillar),
                pct: item.pct,
                color: pillarVisualPalette(item.pillar, isDark).accent,
              }))}
            />
          </div>

          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:col-span-8">
            {pillarBreakdown.map((item) => {
              const palette = pillarVisualPalette(item.pillar, isDark);
              const title = pillarTitle(exp, item.pillar);
              return (
                <div
                  key={item.pillar}
                  className={`flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-3.5 ${
                    item.pillar === 'GROW' ? 'col-span-2 sm:col-span-1' : ''
                  }`}
                >
                  <div>
                    <PillarArtwork
                      pillar={item.pillar}
                      alt={title}
                      className="mb-2.5 h-16 w-full rounded-xl"
                    />
                    <div className="flex items-center justify-between gap-2">
                      <GrowthPillarEmblem pillar={item.pillar} size="sm" />
                      <span
                        className="tabular-nums text-xs font-bold"
                        style={{ color: palette.accent }}
                      >
                        {item.counterLabel}
                      </span>
                    </div>
                    <h3 className="font-display mt-2 text-sm font-bold text-[var(--cuya-on-surface)]">
                      {title}
                    </h3>
                    <p className="mt-1 line-clamp-2 text-[11px] leading-relaxed text-[var(--cuya-on-surface-variant)]">
                      {pillarDescription(exp, item.pillar)}
                    </p>
                  </div>
                  <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                    <div
                      className="h-full rounded-full transition-all duration-300"
                      style={{ width: `${item.pct}%`, backgroundColor: palette.accent }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Heatmap & Weekly Chart Grid */}
      <section className="grid grid-cols-1 gap-5 lg:grid-cols-2">
        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
          <CuyaSectionHeader
            title={exp.progressHeatmapTitle}
            subtitle={exp.progressHeatmapSubtitle}
          />
          <div className="mt-4">
            <ConsistencyHeatmapGrid
              cells={heatmapCells}
              lessLabel={exp.progressHeatmapLess}
              moreLabel={exp.progressHeatmapMore}
            />
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
          <CuyaSectionHeader
            title={exp.progressWeeklyChartTitle}
            subtitle={exp.progressWeeklyChartSubtitle}
          />
          <div className="mt-4">
            <WeeklyActivityBarChart
              days={streak.weeklyDays}
              emptyMessage={exp.progressWeeklyChartEmpty}
            />
          </div>
        </div>
      </section>

      {/* Category Mastery */}
      <section className="space-y-3">
        <CuyaSectionHeader title={strings.progressCategoryMasteryTitle} />
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {categories.map((cat) => {
            const pct =
              cat.totalLessons > 0
                ? Math.round((cat.completedLessons / cat.totalLessons) * 100)
                : 0;
            return (
              <button
                key={cat.id}
                type="button"
                onClick={() => onOpenLearn(cat.id)}
                className="flex items-center gap-3.5 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 text-left transition hover:border-[var(--cuya-primary)]/50"
              >
                <CategoryVisualEmblem categoryId={cat.id} />
                <div className="min-w-0 flex-1">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="truncate font-display text-sm font-bold text-[var(--cuya-on-surface)]">
                      {cat.title}
                    </h3>
                    <span className="tabular-nums text-xs font-bold text-[var(--cuya-primary)]">
                      {cat.completedLessons}/{cat.totalLessons}
                    </span>
                  </div>
                  <div className="mt-2 h-1.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                    <div
                      className="h-full rounded-full bg-[var(--cuya-primary)] transition-all"
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* Personal Reflection Journal */}
      <section className="space-y-3">
        <CuyaSectionHeader title={exp.progressReflectionsTitle} />
        {savedReflections.length === 0 ? (
          <div className="flex items-start gap-3 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--cuya-primary-container)] text-[var(--cuya-primary)]">
              <BookOpen size={18} />
            </div>
            <p className="text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
              {exp.progressReflectionsEmpty}
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            {savedReflections.map((entry) => (
              <button
                key={entry.lessonId}
                type="button"
                onClick={() => onOpenLesson(entry.lessonId, 'REFLECT')}
                className="flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 text-left transition hover:border-[var(--cuya-primary)]/50"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex min-w-0 items-center gap-2">
                      <CategoryVisualEmblem categoryId={entry.categoryId} size="sm" />
                      <div className="min-w-0">
                        <div className="truncate text-xs font-semibold text-[var(--cuya-primary)]">
                          {entry.categoryTitle}
                        </div>
                        <div className="truncate font-display text-sm font-bold text-[var(--cuya-on-surface)]">
                          {entry.lessonTitle}
                        </div>
                      </div>
                    </div>
                    <span className="shrink-0 text-[11px] font-medium text-[var(--cuya-on-surface-variant)] tabular-nums">
                      {formatTimestamp(entry.updatedAtEpochMs)}
                    </span>
                  </div>
                  <p className="mt-3 line-clamp-3 rounded-xl bg-[var(--cuya-surface-tinted)] px-3 py-2.5 text-xs leading-relaxed text-[var(--cuya-on-surface)]">
                    “{entry.note}”
                  </p>
                </div>
              </button>
            ))}
          </div>
        )}
      </section>

      {/* Achievements */}
      <section className="space-y-3">
        <CuyaSectionHeader title={exp.homeAchievementsTitle} />
        <div className="cuya-scroll-x flex gap-3 overflow-x-auto pb-2">
          {achievements.map((m) => (
            <AchievementBadgeCard key={m.id} milestone={m} />
          ))}
        </div>
      </section>

      {/* Real Activity Timeline */}
      <section className="space-y-3">
        <CuyaSectionHeader title={strings.progressHistoryTitle} />
        {timelineEntries.length === 0 ? (
          <EmptyStateCard
            icon={<History size={26} />}
            title={strings.emptyHistoryTitle}
            subtitle={strings.emptyHistorySubtitle}
          />
        ) : (
          <div className="space-y-2.5">
            {timelineEntries.map((entry) => (
              <button
                key={entry.key}
                type="button"
                onClick={() => onOpenLesson(entry.lessonId, 'LEARN')}
                className="flex w-full items-center justify-between gap-3 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-3.5 text-left transition hover:border-[var(--cuya-primary)]/45"
              >
                <div className="flex min-w-0 items-center gap-3">
                  <CategoryVisualEmblem categoryId={entry.categoryId} size="sm" />
                  <div className="min-w-0">
                    <div className="truncate text-sm font-bold text-[var(--cuya-on-surface)]">
                      {entry.title}
                    </div>
                    <div className="truncate text-xs text-[var(--cuya-on-surface-variant)]">
                      {entry.subtitle}
                    </div>
                  </div>
                </div>
                <span className="inline-flex shrink-0 items-center gap-1 text-[11px] font-medium text-[var(--cuya-on-surface-variant)] tabular-nums">
                  <Clock size={12} />
                  {formatTimestamp(entry.timestampEpochMs)}
                </span>
              </button>
            ))}
          </div>
        )}
      </section>

      <ConfirmModal
        open={confirmClearOpen}
        title={strings.settingsDeleteDialogTitle}
        body={strings.settingsDeleteDialogBody}
        confirmLabel={strings.settingsDeleteDialogConfirm}
        cancelLabel={strings.settingsDeleteDialogCancel}
        destructive
        onCancel={() => setConfirmClearOpen(false)}
        onConfirm={() => {
          clearAllPrivateData();
          setConfirmClearOpen(false);
          onShowNotice(strings.privateDataClearedNotice);
        }}
      />
    </div>
  );
};
