import React, { useMemo, useState } from 'react';
import {
  ArrowRight,
  Award,
  Bookmark,
  Check,
  Compass,
  GitBranch,
  Settings,
  ShieldCheck,
  Sparkles,
} from 'lucide-react';
import {
  AchievementBadgeCard,
  CuyaCategoryCard,
  CuyaSectionHeader,
  DailyInsightCard,
  DailyMissionHeroSurface,
  StreakIndicatorCard,
} from '../components/Cards';
import {
  FivePillarsExplorerRow,
  InteractiveVisualDiscoveryCard,
} from '../components/GrowthComponents';
import { buildDailyMissions } from '../data/growthCatalog';
import {
  computeAchievements,
  computeRank,
  computeStreakSummary,
  localDayKey,
  mergeActivityTimestamps,
  pickDailyInsight,
  pickDailyVisualDiscovery,
  pickMissionLesson,
  pickPrimaryGrowthMission,
} from '../domain/metricsCalculator';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { greetingByHour, rankTitle } from '../i18n/experienceStrings';
import { useCuya } from '../store/cuyaStore';
import type {
  DailyGrowthMission,
  GrowthPillar,
  LearningCategoryId,
  LessonStage,
} from '../types/learning';

export type ChallengeFocus = 'ALL' | 'THINK' | 'DECIDE' | 'DO';

interface HomeScreenProps {
  onOpenLesson: (lessonId: string, initialStage?: LessonStage) => void;
  onOpenLearn: (categoryId?: LearningCategoryId | null) => void;
  onOpenChallenge: (focus?: ChallengeFocus) => void;
  onOpenBookmarks: () => void;
  onOpenSettings: () => void;
  onOpenProgress: () => void;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  onOpenLesson,
  onOpenLearn,
  onOpenChallenge,
  onOpenBookmarks,
  onOpenSettings,
  onOpenProgress,
}) => {
  const {
    preferences,
    strings,
    exp,
    categories,
    lessons,
    dailyInsights,
    activityTimestamps,
    completedLessonCount,
    bookmarkCount,
    saveReflectionNote,
  } = useCuya();

  const [selectedPillar, setSelectedPillar] = useState<GrowthPillar | null>(null);
  const [quickReflection, setQuickReflection] = useState('');
  const [quickReflectionSavedTitle, setQuickReflectionSavedTitle] = useState<string | null>(null);

  const nowMs = useMemo(() => Date.now(), []);
  const dayKey = localDayKey(nowMs);

  const completedGrowthIds = useMemo(
    () => new Set(preferences.growthActionLogs.map((l) => l.actionId)),
    [preferences.growthActionLogs],
  );

  const mergedTimestamps = useMemo(
    () => mergeActivityTimestamps(activityTimestamps, preferences.growthActionLogs),
    [activityTimestamps, preferences.growthActionLogs],
  );

  const streak = useMemo(
    () => computeStreakSummary(mergedTimestamps, preferences.language, nowMs),
    [mergedTimestamps, preferences.language, nowMs],
  );

  const achievements = useMemo(
    () => computeAchievements(lessons, streak),
    [lessons, streak],
  );

  const rank = useMemo(
    () => computeRank(completedLessonCount, lessons.length),
    [completedLessonCount, lessons.length],
  );

  const missions = useMemo(
    () => buildDailyMissions(lessons, completedGrowthIds, preferences.language, dayKey),
    [lessons, completedGrowthIds, preferences.language, dayKey],
  );

  const activeMission = useMemo(() => {
    if (selectedPillar) {
      const match = missions.find((m) => m.pillar === selectedPillar);
      if (match) return match;
    }
    return pickPrimaryGrowthMission(missions, nowMs) ?? missions[0] ?? null;
  }, [missions, nowMs, selectedPillar]);

  const dailyDiscovery = useMemo(
    () => pickDailyVisualDiscovery(preferences.language, nowMs),
    [preferences.language, nowMs],
  );

  const dailyInsight = useMemo(
    () => pickDailyInsight(dailyInsights, nowMs),
    [dailyInsights, nowMs],
  );

  const continuePick = useMemo(() => pickMissionLesson(lessons), [lessons]);

  const decisionSpotlightLesson = useMemo(() => {
    const excludeId = continuePick?.lesson.id;
    return (
      lessons.find((l) => !l.isDecisionLabCompleted && l.id !== excludeId) ??
      lessons.find((l) => !l.isDecisionLabCompleted) ??
      lessons.find((l) => l.id !== excludeId) ??
      lessons[0] ??
      null
    );
  }, [continuePick, lessons]);

  const continueTargetStage: LessonStage = useMemo(() => {
    if (!continuePick) return 'LEARN';
    const l = continuePick.lesson;
    if (l.bestQuizScore === null && continuePick.isContinuing) return 'QUIZ';
    if (!l.isDecisionLabCompleted && l.bestQuizScore !== null) return 'DECISION_LAB';
    if (l.isDecisionLabCompleted && !l.isCompleted) return 'REFLECT';
    return 'LEARN';
  }, [continuePick]);

  const unlockedBadgesCount = achievements.filter((a) => a.isUnlocked).length;
  const greeting = greetingByHour(exp, new Date().getHours(), preferences.learnerName);

  const handleSaveQuickReflection = (e: React.FormEvent) => {
    e.preventDefault();
    const targetLessonId = activeMission?.linkedLessonId ?? continuePick?.lesson.id;
    const targetTitle = activeMission?.title ?? continuePick?.lesson.title ?? strings.appName;
    if (!targetLessonId || !quickReflection.trim()) return;
    saveReflectionNote(targetLessonId, quickReflection);
    setQuickReflection('');
    setQuickReflectionSavedTitle(targetTitle);
  };

  const handleStartMission = (mission: DailyGrowthMission) => {
    switch (mission.targetAction) {
      case 'OPEN_MICRO_EXPERIMENT':
        onOpenChallenge('DO');
        break;
      case 'OPEN_THINK_CHALLENGE':
        onOpenChallenge('THINK');
        break;
      case 'OPEN_DECISION_LAB':
        onOpenLesson(mission.linkedLessonId, 'DECISION_LAB');
        break;
      case 'OPEN_REFLECTION':
        onOpenLesson(mission.linkedLessonId, 'REFLECT');
        break;
      case 'OPEN_DISCOVERY':
      default:
        onOpenLesson(mission.linkedLessonId, 'LEARN');
        break;
    }
  };

  const handleExplorePillar = (pillar: GrowthPillar) => {
    setSelectedPillar(pillar);
    if (pillar === 'DO') {
      onOpenChallenge('DO');
    } else if (pillar === 'THINK') {
      onOpenChallenge('THINK');
    } else if (pillar === 'DECIDE') {
      if (decisionSpotlightLesson) {
        onOpenLesson(decisionSpotlightLesson.id, 'DECISION_LAB');
      } else {
        onOpenChallenge('DECIDE');
      }
    } else if (pillar === 'GROW') {
      onOpenProgress();
    } else {
      onOpenLearn(null);
    }
  };

  return (
    <div className="space-y-6 pb-6">
      {/* Header Greeting & Quick Actions */}
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div className="min-w-0 flex-1">
          <div className="inline-flex items-center gap-1.5 rounded-full bg-[var(--cuya-primary-container)] px-3 py-1 text-xs font-semibold text-[var(--cuya-on-primary-container)]">
            <Award size={13} />
            <span>{fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level))}</span>
          </div>
          <h1 className="font-display mt-2.5 text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
            {greeting}
          </h1>
          <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)]">
            {strings.homeGreetingSubtitle}
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onOpenBookmarks}
            aria-label={strings.homeBookmarksCd}
            title={strings.homeBookmarksCd}
            className="inline-flex h-10 items-center gap-2 rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] px-3 text-xs font-semibold text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
          >
            <Bookmark size={16} className="text-[var(--cuya-primary)]" />
            <span className="tabular-nums">{bookmarkCount}</span>
          </button>
          <button
            type="button"
            onClick={onOpenSettings}
            aria-label={strings.homeSettingsCd}
            title={strings.homeSettingsCd}
            className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
          >
            <Settings size={18} />
          </button>
        </div>
      </header>

      {/* Compact Offline & Today Journey Pill Strip */}
      <div className="flex flex-wrap items-center justify-between gap-2 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] px-4 py-2.5 text-xs">
        <div className="flex items-center gap-2 font-semibold text-[var(--cuya-secondary)]">
          <ShieldCheck size={16} />
          <span>{strings.offlineBadgeTitle}</span>
        </div>
        <div className="flex flex-wrap items-center gap-3 text-[var(--cuya-on-surface-variant)] tabular-nums">
          <span>{fmt1(exp.homeTodayCountFormat, streak.todayActivityCount)}</span>
          <span aria-hidden="true">•</span>
          <span>{fmt1(strings.homeBookmarksCountFormat, bookmarkCount)}</span>
        </div>
      </div>

      {/* Primary Hero Mission */}
      {activeMission && (
        <DailyMissionHeroSurface
          mission={activeMission}
          allMissions={missions}
          completedCount={completedLessonCount}
          totalCount={lessons.length}
          dailyGoalMinutes={preferences.dailyGoalMinutes}
          onSelectPillar={(p) => setSelectedPillar(p)}
          onStartMission={handleStartMission}
        />
      )}

      {/* Visual Discovery + Streak Two-Column Grid on Desktop */}
      <section className="grid grid-cols-1 gap-5 lg:grid-cols-12">
        <div className="lg:col-span-7">
          <InteractiveVisualDiscoveryCard
            discovery={dailyDiscovery}
            onOpenTopic={(lessonId) => onOpenLesson(lessonId, 'LEARN')}
          />
        </div>
        <div className="lg:col-span-5">
          <StreakIndicatorCard streak={streak} />
        </div>
      </section>

      {/* 5 Everyday Growth Pillars */}
      <section className="space-y-3">
        <CuyaSectionHeader title={exp.homePillarsTitle} subtitle={exp.homePillarsSubtitle} />
        <FivePillarsExplorerRow
          activePillar={selectedPillar ?? undefined}
          onSelectPillar={handleExplorePillar}
        />
      </section>

      {/* Continue Journey + Today's Quick Reflection */}
      <section className="grid grid-cols-1 gap-5 lg:grid-cols-2">
        {continuePick && (
          <div className="flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
            <div>
              <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[var(--cuya-primary)]">
                <Compass size={15} />
                <span>{exp.homeContinueTitle}</span>
              </div>
              <h3 className="font-display mt-2.5 text-lg font-bold text-[var(--cuya-on-surface)]">
                {continuePick.lesson.title}
              </h3>
              <p className="mt-1 line-clamp-2 text-sm text-[var(--cuya-on-surface-variant)]">
                {continuePick.lesson.summaryIntro}
              </p>
            </div>
            <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-[var(--cuya-outline-variant)]/70 pt-3.5">
              <span className="rounded-lg bg-[var(--cuya-primary-container)] px-2.5 py-1 text-xs font-semibold text-[var(--cuya-on-primary-container)]">
                {continuePick.lesson.categoryTitle}
              </span>
              <button
                type="button"
                onClick={() => onOpenLesson(continuePick.lesson.id, continueTargetStage)}
                className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-primary)] px-4 py-2 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
              >
                <span>
                  {continuePick.isContinuing
                    ? strings.homeContinueLessonAction
                    : strings.homeStartLessonAction}
                </span>
                <ArrowRight size={14} />
              </button>
            </div>
          </div>
        )}

        <form
          onSubmit={handleSaveQuickReflection}
          className="flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5"
        >
          <div>
            <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[var(--cuya-secondary)]">
              <Sparkles size={15} />
              <span>{exp.homeQuickReflectTitle}</span>
            </div>
            <p className="mt-1 text-xs text-[var(--cuya-on-surface-variant)]">
              {exp.homeQuickReflectSubtitle}
            </p>
            <textarea
              rows={2}
              value={quickReflection}
              onChange={(e) => {
                setQuickReflection(e.target.value);
                if (quickReflectionSavedTitle) setQuickReflectionSavedTitle(null);
              }}
              placeholder={strings.lessonReflectPlaceholder}
              className="mt-3 w-full rounded-xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface-tinted)] px-3.5 py-2.5 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
            />
          </div>
          <div className="mt-3 flex flex-wrap items-center justify-between gap-2">
            {quickReflectionSavedTitle ? (
              <span className="inline-flex items-center gap-1 text-xs font-semibold text-[var(--cuya-secondary)]">
                <Check size={14} />
                {fmt1(exp.homeQuickReflectSavedBadge, quickReflectionSavedTitle)}
              </span>
            ) : (
              <button
                type="button"
                onClick={onOpenProgress}
                className="text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
              >
                {strings.navProgress}
              </button>
            )}
            <button
              type="submit"
              disabled={!quickReflection.trim()}
              className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-secondary)] px-4 py-2 text-xs font-semibold text-white transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-45"
            >
              <span>{strings.lessonSaveReflection}</span>
            </button>
          </div>
        </form>
      </section>

      {/* Decision Lab Spotlight + Daily Insight */}
      <section className="grid grid-cols-1 gap-5 lg:grid-cols-2">
        {decisionSpotlightLesson && (
          <div className="flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
            <div>
              <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[var(--cuya-tertiary)]">
                <GitBranch size={15} />
                <span>{strings.homeDecisionSpotlightTitle}</span>
              </div>
              <h3 className="font-display mt-2.5 text-lg font-bold text-[var(--cuya-on-surface)]">
                {decisionSpotlightLesson.title}
              </h3>
              <p className="mt-1.5 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
                {strings.homeDecisionSpotlightSubtitle}
              </p>
            </div>
            <div className="mt-4 flex items-center justify-between gap-3">
              <span className="rounded-lg bg-[var(--cuya-tertiary-container)] px-2.5 py-1 text-xs font-semibold text-[var(--cuya-on-tertiary-container)]">
                {decisionSpotlightLesson.categoryTitle}
              </span>
              <button
                type="button"
                onClick={() => onOpenLesson(decisionSpotlightLesson.id, 'DECISION_LAB')}
                className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-primary)] px-4 py-2 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
              >
                <span>{strings.homeOpenDecisionLabAction}</span>
                <ArrowRight size={14} />
              </button>
            </div>
          </div>
        )}

        {dailyInsight && (
          <DailyInsightCard
            insight={dailyInsight}
            onOpenTopic={(lessonId) => onOpenLesson(lessonId, 'LEARN')}
          />
        )}
      </section>

      {/* Six Everyday Life Pillars (compact horizontal showcase so Home stays focused) */}
      <section className="space-y-3">
        <CuyaSectionHeader
          title={strings.homeCategoriesTitle}
          subtitle={exp.exploreAreasSubtitle}
          trailing={
            <button
              type="button"
              onClick={() => onOpenLearn(null)}
              className="inline-flex items-center gap-1 text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
            >
              <span>{strings.homeBrowseCatalogAction}</span>
              <ArrowRight size={13} />
            </button>
          }
        />
        <div className="cuya-scroll-x flex gap-3 overflow-x-auto pb-2">
          {categories.map((cat) => (
            <CuyaCategoryCard
              key={cat.id}
              category={cat}
              compact
              onClick={() => onOpenLearn(cat.id)}
            />
          ))}
        </div>
      </section>

      {/* Real Milestones Carousel */}
      <section className="space-y-3">
        <CuyaSectionHeader
          title={exp.homeAchievementsTitle}
          trailing={
            <span className="tabular-nums rounded-full bg-[var(--cuya-secondary-container)] px-2.5 py-1 text-xs font-semibold text-[var(--cuya-on-secondary-container)]">
              {fmt2(exp.homeAchievementsUnlockedFormat, unlockedBadgesCount, achievements.length)}
            </span>
          }
        />
        <div className="cuya-scroll-x flex gap-3 overflow-x-auto pb-2">
          {achievements.map((m) => (
            <AchievementBadgeCard key={m.id} milestone={m} />
          ))}
        </div>
      </section>
    </div>
  );
};
