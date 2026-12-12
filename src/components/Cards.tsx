import React from 'react';
import {
  ArrowRight,
  Bookmark,
  CheckCircle2,
  Clock,
  Flame,
  GitBranch,
  Lightbulb,
  Sparkles,
  Trophy,
} from 'lucide-react';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { badgeDescription, badgeTitle, pillarTitle } from '../i18n/experienceStrings';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette, pillarVisualPalette } from '../theme/palettes';
import {
  GROWTH_PILLARS,
  type AchievementMilestone,
  type CategorySummary,
  type DailyGrowthMission,
  type DailyInsightModel,
  type GrowthPillar,
  type LearningStreakSummary,
  type LessonSummary,
} from '../types/learning';
import { CategorySceneVisual, HeroCompanionBannerArt } from './EditorialVisuals';
import { AnimatedProgressRing, CategoryVisualEmblem, GrowthPillarEmblem } from './Visuals';

export const CuyaSectionHeader: React.FC<{
  title: string;
  subtitle?: string;
  trailing?: React.ReactNode;
}> = ({ title, subtitle, trailing }) => (
  <div className="flex items-start justify-between gap-3">
    <div>
      <h2 className="font-display text-lg font-bold tracking-tight text-[var(--cuya-on-surface)]">
        {title}
      </h2>
      {subtitle && (
        <p className="mt-0.5 text-sm text-[var(--cuya-on-surface-variant)]">{subtitle}</p>
      )}
    </div>
    {trailing}
  </div>
);

export const CuyaCategoryCard: React.FC<{
  category: CategorySummary;
  onClick: () => void;
  compact?: boolean;
}> = ({ category, onClick, compact = false }) => {
  const { isDark } = useCuya();
  const palette = categoryVisualPalette(category.id, isDark);
  const progress = category.totalLessons > 0 ? category.completedLessons / category.totalLessons : 0;

  return (
    <button
      type="button"
      onClick={onClick}
      className={`group flex flex-col justify-between overflow-hidden rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-3 text-left transition hover:border-[var(--cuya-primary)]/50 hover:shadow-sm sm:p-3.5 ${
        compact ? 'min-w-[216px] shrink-0' : 'w-full'
      }`}
    >
      <div>
        <CategorySceneVisual categoryId={category.id} className="mb-2.5 h-16 w-full" />
        <div className="flex items-center justify-between gap-2">
          <span
            className="tabular-nums text-[11px] font-bold"
            style={{ color: palette.accent }}
          >
            {category.completedLessons}/{category.totalLessons}
          </span>
        </div>
        <h3 className="font-display mt-1 text-sm font-bold leading-snug text-[var(--cuya-on-surface)] group-hover:text-[var(--cuya-primary)] sm:text-base">
          {category.title}
        </h3>
        <p className="mt-1 line-clamp-2 text-[11px] leading-relaxed text-[var(--cuya-on-surface-variant)] sm:text-xs">
          {category.subtitle}
        </p>
      </div>
      <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
        <div
          className="h-full rounded-full transition-all duration-300"
          style={{ width: `${Math.round(progress * 100)}%`, backgroundColor: palette.accent }}
        />
      </div>
    </button>
  );
};

export const CuyaLessonCard: React.FC<{
  lesson: LessonSummary;
  onOpen: () => void;
  onToggleBookmark: () => void;
}> = ({ lesson, onOpen, onToggleBookmark }) => {
  const { strings, exp, isDark } = useCuya();
  const palette = categoryVisualPalette(lesson.categoryId, isDark);
  const inProgress =
    !lesson.isCompleted && (lesson.bestQuizScore !== null || lesson.isDecisionLabCompleted);

  return (
    <div className="group rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 transition hover:border-[var(--cuya-primary)]/45 hover:shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <button type="button" onClick={onOpen} className="flex flex-1 items-start gap-3 text-left">
          <CategoryVisualEmblem categoryId={lesson.categoryId} size="sm" />
          <div className="min-w-0 flex-1">
            <div className="flex flex-wrap items-center gap-1.5 text-[11px] font-semibold">
              <span style={{ color: palette.accent }}>{lesson.categoryTitle}</span>
              {lesson.isCompleted ? (
                <>
                  <span aria-hidden="true" className="text-[var(--cuya-on-surface-variant)]">·</span>
                  <span className="inline-flex items-center gap-1 text-[var(--cuya-secondary)]">
                    <CheckCircle2 size={12} />
                    {strings.completedLabel}
                  </span>
                </>
              ) : inProgress ? (
                <>
                  <span aria-hidden="true" className="text-[var(--cuya-on-surface-variant)]">·</span>
                  <span className="text-[var(--cuya-tertiary)]">{exp.learnInProgressBadge}</span>
                </>
              ) : null}
            </div>
            <h3 className="font-display mt-1.5 text-base font-bold leading-snug text-[var(--cuya-on-surface)] group-hover:text-[var(--cuya-primary)]">
              {lesson.title}
            </h3>
            <p className="mt-1 line-clamp-2 text-sm text-[var(--cuya-on-surface-variant)]">
              {lesson.summaryIntro}
            </p>
          </div>
        </button>
        <button
          type="button"
          onClick={onToggleBookmark}
          aria-label={
            lesson.isBookmarked
              ? fmt1(strings.removeBookmarkCd, lesson.title)
              : fmt1(strings.addBookmarkCd, lesson.title)
          }
          className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-[var(--cuya-on-surface-variant)] transition hover:bg-[var(--cuya-surface-variant)] hover:text-[var(--cuya-primary)]"
        >
          <Bookmark
            size={19}
            className={lesson.isBookmarked ? 'fill-[var(--cuya-primary)] text-[var(--cuya-primary)]' : ''}
          />
        </button>
      </div>

      <div className="mt-3.5 flex flex-wrap items-center justify-between gap-2 border-t border-[var(--cuya-outline-variant)]/70 pt-3">
        <div className="flex flex-wrap items-center gap-2 text-xs text-[var(--cuya-on-surface-variant)]">
          <span className="inline-flex items-center gap-1 tabular-nums">
            <Clock size={13} />
            {fmt1(strings.minutesReadFormat, lesson.estimatedMinutes)}
          </span>
          <span aria-hidden="true">·</span>
          <span className="tabular-nums">
            {lesson.bestQuizScore !== null
              ? fmt2(strings.quizScoreLabelFormat, lesson.bestQuizScore, lesson.totalQuizQuestions)
              : fmt1(strings.quizCountFormat, lesson.totalQuizQuestions)}
          </span>
          <span aria-hidden="true">·</span>
          <span
            className={`inline-flex items-center gap-1 ${
              lesson.isDecisionLabCompleted ? 'font-semibold text-[var(--cuya-secondary)]' : ''
            }`}
          >
            <GitBranch size={13} />
            {strings.decisionLabBadge}
          </span>
        </div>
        <button
          type="button"
          onClick={onOpen}
          className="inline-flex items-center gap-1 text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
        >
          {exp.exploreOpenTopicAction}
          <ArrowRight size={14} />
        </button>
      </div>
    </div>
  );
};

export const DailyMissionHeroSurface: React.FC<{
  mission: DailyGrowthMission;
  allMissions: DailyGrowthMission[];
  completedCount: number;
  totalCount: number;
  dailyGoalMinutes: number;
  onSelectPillar: (pillar: GrowthPillar) => void;
  onStartMission: (mission: DailyGrowthMission) => void;
}> = ({
  mission,
  allMissions,
  completedCount,
  totalCount,
  dailyGoalMinutes,
  onSelectPillar,
  onStartMission,
}) => {
  const { exp, strings } = useCuya();
  const ratio = totalCount > 0 ? completedCount / totalCount : 0;

  return (
    <section className="cuya-hero-gradient relative overflow-hidden rounded-3xl p-5 text-white shadow-md sm:p-6">
      {/* Art-directed background illustration + measured AA contrast scrim */}
      <HeroCompanionBannerArt
        alt=""
        className="pointer-events-none absolute inset-0 h-full w-full opacity-45"
      />
      <div
        className="pointer-events-none absolute inset-0 bg-gradient-to-br from-[#003B66]/90 via-[#004E82]/82 to-[#0E7490]/68"
        aria-hidden="true"
      />

      <div className="relative z-10 flex flex-col gap-5 sm:flex-row sm:items-center sm:justify-between">
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-2 text-xs font-semibold text-sky-100">
            <span className="inline-flex items-center gap-1.5 text-amber-200">
              <Sparkles size={13} />
              {exp.heroMissionBadge}
            </span>
            <span aria-hidden="true">·</span>
            <span>
              {pillarTitle(exp, mission.pillar)} / {mission.categoryTitle}
            </span>
          </div>
          <h2 className="font-display mt-2.5 text-xl font-bold leading-snug [text-wrap:balance] sm:text-2xl">
            {mission.title}
          </h2>
          <p className="mt-1.5 max-w-xl text-sm leading-relaxed text-sky-50/95">{mission.purpose}</p>

          <div className="mt-4 flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={() => onStartMission(mission)}
              className="inline-flex items-center gap-2 rounded-xl bg-white px-4 py-2.5 text-sm font-bold text-[#004E82] shadow-xs transition hover:bg-sky-50"
            >
              <span>{mission.ctaLabel}</span>
              <ArrowRight size={16} />
            </button>
            <span className="inline-flex items-center gap-1.5 text-xs font-medium text-sky-100 tabular-nums">
              <Clock size={14} />
              {fmt1(strings.minutesReadFormat, mission.estimatedMinutes)} ·{' '}
              {fmt1(exp.heroDailyTargetFormat, dailyGoalMinutes)}
            </span>
          </div>
        </div>

        <div className="flex items-center gap-4 self-start rounded-2xl bg-slate-950/25 p-3.5 backdrop-blur-xs sm:self-center">
          <AnimatedProgressRing progress={ratio} size={74} strokeWidth={6}>
            <span className="tabular-nums text-sm font-bold text-white">
              {Math.round(ratio * 100)}%
            </span>
          </AnimatedProgressRing>
          <div className="text-xs">
            <div className="font-semibold text-white">{strings.homeProgressOverviewTitle}</div>
            <div className="mt-0.5 text-sky-100/90 tabular-nums">
              {fmt2(strings.homeProgressSummaryFormat, completedCount, totalCount)}
            </div>
          </div>
        </div>
      </div>

      {/* Switch Mission Mode across the 5 pillars */}
      <div className="relative z-10 mt-5 border-t border-white/15 pt-4">
        <div className="mb-2 text-[11px] font-semibold uppercase tracking-wider text-sky-100/85">
          {exp.homeMissionModesTitle}
        </div>
        <div className="flex flex-wrap gap-2">
          {GROWTH_PILLARS.map((pillar) => {
            const exists = allMissions.some((m) => m.pillar === pillar);
            if (!exists) return null;
            const active = mission.pillar === pillar;
            return (
              <button
                key={pillar}
                type="button"
                onClick={() => onSelectPillar(pillar)}
                className={`whitespace-nowrap rounded-full px-3 py-1.5 text-xs font-semibold transition ${
                  active
                    ? 'bg-white text-[#004E82] shadow-xs'
                    : 'bg-white/15 text-white hover:bg-white/25'
                }`}
              >
                {pillarTitle(exp, pillar)}
              </button>
            );
          })}
        </div>
      </div>
    </section>
  );
};

export const StreakIndicatorCard: React.FC<{
  streak: LearningStreakSummary;
}> = ({ streak }) => {
  const { exp } = useCuya();

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 sm:p-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div
            className={`flex h-11 w-11 items-center justify-center rounded-2xl ${
              streak.currentStreakDays > 0
                ? 'bg-[var(--cuya-tertiary-container)] text-[var(--cuya-tertiary)]'
                : 'bg-[var(--cuya-primary-container)] text-[var(--cuya-primary)]'
            }`}
          >
            <Flame size={22} />
          </div>
          <div>
            <div className="text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
              {exp.streakSectionTitle}
            </div>
            <div className="font-display text-lg font-bold text-[var(--cuya-on-surface)] tabular-nums">
              {streak.currentStreakDays > 0
                ? fmt1(exp.streakDaysFormat, streak.currentStreakDays)
                : exp.streakZeroTitle}
            </div>
          </div>
        </div>

        <div className="text-right">
          <span
            className={`inline-flex items-center rounded-full px-2.5 py-1 text-xs font-semibold ${
              streak.isActiveToday
                ? 'bg-[var(--cuya-secondary-container)] text-[var(--cuya-on-secondary-container)]'
                : 'bg-[var(--cuya-surface-variant)] text-[var(--cuya-on-surface-variant)]'
            }`}
          >
            {streak.isActiveToday ? exp.streakActiveToday : exp.streakReadyToday}
          </span>
          <div className="mt-1 text-xs text-[var(--cuya-on-surface-variant)] tabular-nums">
            {fmt1(exp.streakBestFormat, streak.longestStreakDays)}
          </div>
        </div>
      </div>

      {/* 7-day strip */}
      <div className="mt-4 grid grid-cols-7 gap-2">
        {streak.weeklyDays.map((day, i) => {
          const active = day.activityCount > 0;
          return (
            <div
              key={`${day.dayOfMonthLabel}_${i}`}
              className={`flex flex-col items-center rounded-xl border py-2 text-center ${
                active
                  ? 'border-[var(--cuya-primary)]/40 bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                  : day.isToday
                    ? 'border-[var(--cuya-primary)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                    : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)]/50 text-[var(--cuya-on-surface-variant)]'
              }`}
            >
              <span className="text-[11px] font-medium">{day.dayShortLabel}</span>
              <span className="mt-0.5 tabular-nums text-xs font-bold">{day.dayOfMonthLabel}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export const DailyInsightCard: React.FC<{
  insight: DailyInsightModel;
  onOpenTopic: (lessonId: string) => void;
}> = ({ insight, onOpenTopic }) => {
  const { exp } = useCuya();
  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
      <div className="flex items-center justify-between gap-2">
        <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[var(--cuya-secondary)]">
          <Lightbulb size={15} />
          {exp.dailyInsightTitle}
        </span>
        <span className="text-xs font-medium text-[var(--cuya-on-surface-variant)]">
          {insight.categoryTitle}
        </span>
      </div>
      <blockquote className="font-editorial mt-3 text-base leading-relaxed text-[var(--cuya-on-surface)] sm:text-lg">
        “{insight.insightText}”
      </blockquote>
      {insight.practicalTip && (
        <p className="mt-3 rounded-xl bg-[var(--cuya-surface-tinted)] px-3.5 py-2.5 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
          {insight.practicalTip}
        </p>
      )}
      <div className="mt-4 flex items-center justify-between gap-3">
        <span className="truncate text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
          {insight.lessonTitle}
        </span>
        <button
          type="button"
          onClick={() => onOpenTopic(insight.lessonId)}
          className="inline-flex shrink-0 items-center gap-1.5 rounded-xl bg-[var(--cuya-primary-container)] px-3 py-1.5 text-xs font-semibold text-[var(--cuya-on-primary-container)] transition hover:opacity-85"
        >
          {exp.dailyInsightAction}
          <ArrowRight size={13} />
        </button>
      </div>
    </div>
  );
};

export const AchievementBadgeCard: React.FC<{
  milestone: AchievementMilestone;
}> = ({ milestone }) => {
  const { exp } = useCuya();
  const title = badgeTitle(exp, milestone.id);
  const desc = badgeDescription(exp, milestone.id);
  const pct =
    milestone.targetProgress > 0
      ? Math.round((milestone.currentProgress / milestone.targetProgress) * 100)
      : 0;

  return (
    <div
      className={`flex min-w-[205px] shrink-0 flex-col justify-between rounded-2xl border p-4 transition ${
        milestone.isUnlocked
          ? 'border-[var(--cuya-secondary)]/40 bg-[var(--cuya-secondary-container)]/45'
          : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)]'
      }`}
    >
      <div>
        <div className="flex items-center justify-between gap-2">
          <div
            className={`flex h-9 w-9 items-center justify-center rounded-xl ${
              milestone.isUnlocked
                ? 'bg-[var(--cuya-secondary)] text-white'
                : 'bg-[var(--cuya-surface-variant)] text-[var(--cuya-on-surface-variant)]'
            }`}
          >
            <Trophy size={17} />
          </div>
          {milestone.isUnlocked ? (
            <span className="rounded-full bg-[var(--cuya-secondary-container)] px-2 py-0.5 text-[11px] font-bold text-[var(--cuya-on-secondary-container)]">
              {exp.badgeUnlockedLabel}
            </span>
          ) : (
            <span className="tabular-nums text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
              {milestone.currentProgress}/{milestone.targetProgress}
            </span>
          )}
        </div>
        <h4 className="font-display mt-3 text-sm font-bold text-[var(--cuya-on-surface)]">
          {title}
        </h4>
        <p className="mt-1 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
          {desc}
        </p>
      </div>
      <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
        <div
          className={`h-full rounded-full transition-all ${
            milestone.isUnlocked ? 'bg-[var(--cuya-secondary)]' : 'bg-[var(--cuya-primary)]'
          }`}
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
};

export const GrowthPillarChipButton: React.FC<{
  pillar: GrowthPillar;
  active?: boolean;
  onClick: () => void;
}> = ({ pillar, active = false, onClick }) => {
  const { exp, isDark } = useCuya();
  const palette = pillarVisualPalette(pillar, isDark);

  return (
    <button
      type="button"
      onClick={onClick}
      className="flex items-center gap-2 rounded-xl border px-3 py-2 text-left transition"
      style={{
        borderColor: active ? palette.accent : 'var(--cuya-outline-variant)',
        backgroundColor: active ? palette.container : 'var(--cuya-surface)',
      }}
    >
      <GrowthPillarEmblem pillar={pillar} size="sm" />
      <span className="text-xs font-bold text-[var(--cuya-on-surface)]">
        {pillarTitle(exp, pillar)}
      </span>
    </button>
  );
};
