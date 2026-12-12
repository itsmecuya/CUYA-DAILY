import React, { useMemo, useState } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Compass,
  GitBranch,
  HelpCircle,
  Sparkles,
} from 'lucide-react';
import { AchievementBadgeCard, CuyaSectionHeader } from '../components/Cards';
import {
  MicroExperimentActionCard,
  ThinkExerciseCard,
} from '../components/GrowthComponents';
import { HeroCompanionBannerArt, PillarArtwork } from '../components/EditorialVisuals';
import { EmptyStateCard } from '../components/Visuals';
import { microExperiments, thinkExercises } from '../data/growthCatalog';
import {
  computeAchievements,
  computeStreakSummary,
  mergeActivityTimestamps,
} from '../domain/metricsCalculator';
import { fmt3 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import type { LessonStage } from '../types/learning';
import type { ChallengeFocus } from './HomeScreen';

type DecisionFilter = 'ALL' | 'PENDING_QUIZ' | 'PENDING_DECISION' | 'COMPLETED';

interface ChallengeScreenProps {
  focus: ChallengeFocus;
  onChangeFocus: (focus: ChallengeFocus) => void;
  onOpenLesson: (lessonId: string, initialStage?: LessonStage) => void;
}

export const ChallengeScreen: React.FC<ChallengeScreenProps> = ({
  focus,
  onChangeFocus,
  onOpenLesson,
}) => {
  const {
    preferences,
    strings,
    exp,
    lessons,
    activityTimestamps,
    toggleGrowthAction,
  } = useCuya();

  const [decisionFilter, setDecisionFilter] = useState<DecisionFilter>('ALL');

  const completedLogsByAction = useMemo(() => {
    const map = new Map<string, string>();
    for (const log of preferences.growthActionLogs) {
      map.set(log.actionId, log.note);
    }
    return map;
  }, [preferences.growthActionLogs]);

  const exercises = useMemo(() => thinkExercises(preferences.language), [preferences.language]);
  const experiments = useMemo(() => microExperiments(preferences.language), [preferences.language]);

  const mergedTimestamps = useMemo(
    () => mergeActivityTimestamps(activityTimestamps, preferences.growthActionLogs),
    [activityTimestamps, preferences.growthActionLogs],
  );

  const streak = useMemo(
    () => computeStreakSummary(mergedTimestamps, preferences.language),
    [mergedTimestamps, preferences.language],
  );

  const achievements = useMemo(() => computeAchievements(lessons, streak), [lessons, streak]);

  const quizDoneCount = lessons.filter((l) => l.bestQuizScore !== null).length;
  const decisionDoneCount = lessons.filter((l) => l.isDecisionLabCompleted).length;

  const filteredChallengeLessons = useMemo(() => {
    return lessons.filter((l) => {
      switch (decisionFilter) {
        case 'PENDING_QUIZ':
          return l.bestQuizScore === null;
        case 'PENDING_DECISION':
          return !l.isDecisionLabCompleted;
        case 'COMPLETED':
          return l.bestQuizScore !== null && l.isDecisionLabCompleted;
        case 'ALL':
        default:
          return true;
      }
    });
  }, [decisionFilter, lessons]);

  const nextSuggested = useMemo(() => {
    const pendingExp = experiments.find((e) => !completedLogsByAction.has(e.id));
    if (pendingExp) {
      return {
        title: pendingExp.title,
        subtitle: pendingExp.context,
        action: () => onChangeFocus('DO'),
      };
    }
    const pendingThink = exercises.find((t) => !completedLogsByAction.has(t.id));
    if (pendingThink) {
      return {
        title: pendingThink.title,
        subtitle: pendingThink.context,
        action: () => onChangeFocus('THINK'),
      };
    }
    const pendingDecision = lessons.find((l) => !l.isDecisionLabCompleted);
    if (pendingDecision) {
      return {
        title: pendingDecision.title,
        subtitle: strings.challengeDecisionPending,
        action: () => onOpenLesson(pendingDecision.id, 'DECISION_LAB'),
      };
    }
    return null;
  }, [completedLogsByAction, exercises, experiments, lessons, onChangeFocus, onOpenLesson, strings.challengeDecisionPending]);

  const focusTabs: { key: ChallengeFocus; label: string }[] = [
    { key: 'ALL', label: exp.challengeFocusAll },
    { key: 'THINK', label: exp.challengeFocusThink },
    { key: 'DECIDE', label: exp.challengeFocusDecide },
    { key: 'DO', label: exp.challengeFocusDo },
  ];

  const decisionFilters: { key: DecisionFilter; label: string }[] = [
    { key: 'ALL', label: strings.challengeFilterAll },
    { key: 'PENDING_QUIZ', label: strings.challengeFilterPendingQuiz },
    { key: 'PENDING_DECISION', label: strings.challengeFilterPendingDecision },
    { key: 'COMPLETED', label: strings.challengeFilterCompleted },
  ];

  return (
    <div className="space-y-6 pb-6">
      <header>
        <h1 className="font-display text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
          {strings.challengeTitle}
        </h1>
        <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)]">
          {strings.challengeSubtitle}
        </p>
      </header>

      {/* Next Suggested Action Spotlight + Overall Challenge Meter */}
      <div className="cuya-hero-gradient relative overflow-hidden rounded-2xl p-5 text-white shadow-sm">
        <HeroCompanionBannerArt
          alt=""
          className="pointer-events-none absolute inset-0 h-full w-full opacity-40"
        />
        <div
          className="pointer-events-none absolute inset-0 bg-gradient-to-br from-[#003B66]/90 via-[#004E82]/82 to-[#0E7490]/72"
          aria-hidden="true"
        />

        <div className="relative z-10 flex flex-col items-start gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="min-w-0 flex-1">
            <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-amber-200">
              <Sparkles size={14} />
              <span>
                {nextSuggested ? exp.challengeQuestTitle : exp.challengeQuestEmptyTitle}
              </span>
            </div>
            <h2 className="font-display mt-1.5 text-lg font-bold leading-snug [text-wrap:balance]">
              {nextSuggested
                ? nextSuggested.title
                : fmt3(strings.challengeSummaryFormat, quizDoneCount, decisionDoneCount, lessons.length)}
            </h2>
            {nextSuggested && (
              <p className="mt-1 text-sm text-sky-50/95">{nextSuggested.subtitle}</p>
            )}
          </div>
          {nextSuggested && (
            <button
              type="button"
              onClick={nextSuggested.action}
              className="inline-flex shrink-0 items-center gap-1.5 rounded-xl bg-white px-4 py-2.5 text-xs font-bold text-[#004E82] transition hover:bg-sky-50"
            >
              <span>{exp.challengeQuestAction}</span>
              <ArrowRight size={14} />
            </button>
          )}
        </div>

        {/* Visual Challenge Completion Meter */}
        <div className="relative z-10 mt-4 border-t border-white/15 pt-3 text-xs text-sky-100">
          <div className="flex flex-wrap items-center justify-between gap-2 tabular-nums">
            <span>
              {exp.challengeFocusThink}: {exercises.filter((t) => completedLogsByAction.has(t.id)).length}/{exercises.length}
              {' · '}
              {exp.challengeFocusDo}: {experiments.filter((e) => completedLogsByAction.has(e.id)).length}/{experiments.length}
            </span>
            <span>
              {strings.decisionLabBadge}: {decisionDoneCount}/{lessons.length}
            </span>
          </div>
        </div>
      </div>

      {/* Focus Mode Switcher */}
      <div className="cuya-scroll-x flex items-center gap-2 overflow-x-auto pb-1">
        {focusTabs.map((tab) => {
          const active = focus === tab.key;
          return (
            <button
              key={tab.key}
              type="button"
              onClick={() => onChangeFocus(tab.key)}
              className={`whitespace-nowrap rounded-full px-4 py-2 text-xs font-semibold transition ${
                active
                  ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
                  : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)] hover:border-[var(--cuya-primary)]/40'
              }`}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      {/* Think Labs Section */}
      {(focus === 'ALL' || focus === 'THINK') && (
        <section className="space-y-3">
          <div className="flex items-start gap-3 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-3.5">
            <PillarArtwork
              pillar="THINK"
              alt={exp.challengeThinkLabHeader}
              className="h-14 w-16 shrink-0 rounded-xl"
            />
            <div className="min-w-0 flex-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="font-display text-base font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-lg">
                  {exp.challengeThinkLabHeader}
                </h2>
                {focus === 'ALL' && (
                  <button
                    type="button"
                    onClick={() => onChangeFocus('THINK')}
                    className="inline-flex shrink-0 items-center gap-1 text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
                  >
                    <span className="tabular-nums">
                      {exp.challengeFocusThink} ({exercises.length})
                    </span>
                    <ArrowRight size={13} />
                  </button>
                )}
              </div>
              <p className="mt-0.5 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)] sm:text-sm">
                {exp.challengeThinkLabSubtitle}
              </p>
            </div>
          </div>
          <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
            {(focus === 'ALL'
              ? [...exercises]
                  .sort(
                    (a, b) =>
                      Number(completedLogsByAction.has(a.id)) -
                      Number(completedLogsByAction.has(b.id)),
                  )
                  .slice(0, 2)
              : exercises
            ).map((exercise) => (
              <ThinkExerciseCard
                key={exercise.id}
                exercise={exercise}
                isCompleted={completedLogsByAction.has(exercise.id)}
                savedNote={completedLogsByAction.get(exercise.id) ?? ''}
                onToggleComplete={(note) =>
                  toggleGrowthAction(exercise.id, 'THINK', exercise.lessonId, note)
                }
              />
            ))}
          </div>
        </section>
      )}

      {/* Do Micro-Experiments Section */}
      {(focus === 'ALL' || focus === 'DO') && (
        <section className="space-y-3">
          <div className="flex items-start gap-3 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-3.5">
            <PillarArtwork
              pillar="DO"
              alt={exp.challengeMicroExpHeader}
              className="h-14 w-16 shrink-0 rounded-xl"
            />
            <div className="min-w-0 flex-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="font-display text-base font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-lg">
                  {exp.challengeMicroExpHeader}
                </h2>
                {focus === 'ALL' && (
                  <button
                    type="button"
                    onClick={() => onChangeFocus('DO')}
                    className="inline-flex shrink-0 items-center gap-1 text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
                  >
                    <span className="tabular-nums">
                      {exp.challengeFocusDo} ({experiments.length})
                    </span>
                    <ArrowRight size={13} />
                  </button>
                )}
              </div>
              <p className="mt-0.5 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)] sm:text-sm">
                {exp.challengeMicroExpSubtitle}
              </p>
            </div>
          </div>
          <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
            {(focus === 'ALL'
              ? [...experiments]
                  .sort(
                    (a, b) =>
                      Number(completedLogsByAction.has(a.id)) -
                      Number(completedLogsByAction.has(b.id)),
                  )
                  .slice(0, 2)
              : experiments
            ).map((experiment) => (
              <MicroExperimentActionCard
                key={experiment.id}
                experiment={experiment}
                isCompleted={completedLogsByAction.has(experiment.id)}
                savedNote={completedLogsByAction.get(experiment.id) ?? ''}
                onToggleComplete={(note) =>
                  toggleGrowthAction(experiment.id, 'DO', experiment.lessonId, note)
                }
              />
            ))}
          </div>
        </section>
      )}

      {/* Decision Labs & Think Checks Section */}
      {(focus === 'ALL' || focus === 'DECIDE') && (
        <section className="space-y-3">
          <CuyaSectionHeader
            title={strings.decisionLabBadge}
            subtitle={fmt3(
              strings.challengeSummaryFormat,
              quizDoneCount,
              decisionDoneCount,
              lessons.length,
            )}
            trailing={
              focus === 'ALL' ? (
                <button
                  type="button"
                  onClick={() => onChangeFocus('DECIDE')}
                  className="inline-flex shrink-0 items-center gap-1 text-xs font-semibold text-[var(--cuya-primary)] hover:underline"
                >
                  <span className="tabular-nums">
                    {exp.challengeFocusDecide} ({lessons.length})
                  </span>
                  <ArrowRight size={13} />
                </button>
              ) : undefined
            }
          />

          <div className="cuya-scroll-x flex items-center gap-2 overflow-x-auto pb-1">
            {decisionFilters.map((f) => {
              const active = decisionFilter === f.key;
              return (
                <button
                  key={f.key}
                  type="button"
                  onClick={() => setDecisionFilter(f.key)}
                  className={`whitespace-nowrap rounded-xl px-3 py-1.5 text-xs font-semibold transition ${
                    active
                      ? 'bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                      : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)]'
                  }`}
                >
                  {f.label}
                </button>
              );
            })}
          </div>

          {filteredChallengeLessons.length === 0 ? (
            <EmptyStateCard
              icon={<Compass size={26} />}
              title={strings.challengeEmptyTitle}
              subtitle={strings.challengeEmptySubtitle}
              actionLabel={strings.challengeFilterAll}
              onAction={() => setDecisionFilter('ALL')}
            />
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
              {(focus === 'ALL' ? filteredChallengeLessons.slice(0, 4) : filteredChallengeLessons).map(
                (lesson) => {
                const quizDone = lesson.bestQuizScore !== null;
                const decisionDone = lesson.isDecisionLabCompleted;
                return (
                  <div
                    key={lesson.id}
                    className="flex flex-col justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4"
                  >
                    <div>
                      <div className="text-xs font-semibold text-[var(--cuya-primary)]">
                        {lesson.categoryTitle}
                      </div>
                      <h3 className="font-display mt-1 text-base font-bold text-[var(--cuya-on-surface)]">
                        {lesson.title}
                      </h3>

                      <div className="mt-3 flex flex-wrap gap-2 text-xs">
                        <span
                          className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 font-medium ${
                            quizDone
                              ? 'bg-[var(--cuya-secondary-container)] text-[var(--cuya-on-secondary-container)]'
                              : 'bg-[var(--cuya-surface-variant)] text-[var(--cuya-on-surface-variant)]'
                          }`}
                        >
                          {quizDone ? <CheckCircle2 size={13} /> : <HelpCircle size={13} />}
                          {quizDone ? strings.challengeQuizDone : strings.challengeQuizPending}
                        </span>
                        <span
                          className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 font-medium ${
                            decisionDone
                              ? 'bg-[var(--cuya-secondary-container)] text-[var(--cuya-on-secondary-container)]'
                              : 'bg-[var(--cuya-surface-variant)] text-[var(--cuya-on-surface-variant)]'
                          }`}
                        >
                          {decisionDone ? <CheckCircle2 size={13} /> : <GitBranch size={13} />}
                          {decisionDone
                            ? strings.challengeDecisionDone
                            : strings.challengeDecisionPending}
                        </span>
                      </div>
                    </div>

                    <div className="mt-4 flex flex-wrap gap-2 border-t border-[var(--cuya-outline-variant)]/70 pt-3">
                      <button
                        type="button"
                        onClick={() => onOpenLesson(lesson.id, 'QUIZ')}
                        className="flex-1 rounded-xl border border-[var(--cuya-outline)] px-3 py-2 text-xs font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
                      >
                        {quizDone ? strings.challengeReviewAction : strings.challengeTakeQuizAction}
                      </button>
                      <button
                        type="button"
                        onClick={() => onOpenLesson(lesson.id, 'DECISION_LAB')}
                        className="flex-1 rounded-xl bg-[var(--cuya-primary)] px-3 py-2 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
                      >
                        {decisionDone
                          ? strings.challengeReviewAction
                          : strings.challengeOpenDecisionAction}
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </section>
      )}

      {/* Achievement Badges */}
      <section className="space-y-3">
        <CuyaSectionHeader title={exp.challengeBadgesHeader} />
        <div className="cuya-scroll-x flex gap-3 overflow-x-auto pb-2">
          {achievements.map((m) => (
            <AchievementBadgeCard key={m.id} milestone={m} />
          ))}
        </div>
      </section>
    </div>
  );
};
