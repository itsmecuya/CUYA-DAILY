import { visualDiscoveries } from '../data/growthCatalog';
import type {
  AchievementMilestone,
  AppLanguage,
  DailyGrowthMission,
  DailyInsightModel,
  GrowthActionRecord,
  HeatmapDayCell,
  LearnerRank,
  LearningStreakSummary,
  LessonSummary,
  VisualDiscoveryHighlight,
  WeeklyActivityDay,
} from '../types/learning';

export function localDayKey(epochMs: number): number {
  const d = new Date(epochMs);
  const localMidnight = new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime();
  return Math.floor(localMidnight / (24 * 60 * 60 * 1000));
}

function dateForDayKey(dayKeyVal: number): Date {
  // Using local midnight reconstruction safely via offset from today
  const now = new Date();
  const todayKey = localDayKey(now.getTime());
  const diffDays = dayKeyVal - todayKey;
  return new Date(now.getFullYear(), now.getMonth(), now.getDate() + diffDays);
}

function dayShortName(dayOfWeek: number, language: AppLanguage): string {
  // JS getDay(): 0 = Sun, 1 = Mon ... 6 = Sat
  if (language === 'id') {
    return ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'][dayOfWeek] ?? 'Min';
  }
  return ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'][dayOfWeek] ?? 'Sun';
}

export function computeStreakSummary(
  activityTimestampsEpochMs: number[],
  language: AppLanguage,
  nowEpochMs: number = Date.now(),
): LearningStreakSummary {
  const todayKey = localDayKey(nowEpochMs);
  const countsByDay = new Map<number, number>();
  for (const ts of activityTimestampsEpochMs) {
    if (ts <= 0) continue;
    const key = localDayKey(ts);
    countsByDay.set(key, (countsByDay.get(key) ?? 0) + 1);
  }

  const todayCount = countsByDay.get(todayKey) ?? 0;
  const isActiveToday = todayCount > 0;

  let anchorDay = isActiveToday ? todayKey : todayKey - 1;
  let currentStreak = 0;
  while ((countsByDay.get(anchorDay) ?? 0) > 0) {
    currentStreak += 1;
    anchorDay -= 1;
  }

  const sortedDays = Array.from(countsByDay.keys()).sort((a, b) => a - b);
  let longestStreak = 0;
  let run = 0;
  let previousDay: number | null = null;
  for (const day of sortedDays) {
    if (previousDay === null || day === previousDay + 1) {
      run += 1;
    } else {
      run = 1;
    }
    if (run > longestStreak) longestStreak = run;
    previousDay = day;
  }

  const weeklyDays: WeeklyActivityDay[] = [];
  for (let daysAgo = 6; daysAgo >= 0; daysAgo--) {
    const targetKey = todayKey - daysAgo;
    const sampleDate = dateForDayKey(targetKey);
    weeklyDays.push({
      dayShortLabel: dayShortName(sampleDate.getDay(), language),
      dayOfMonthLabel: String(sampleDate.getDate()),
      activityCount: countsByDay.get(targetKey) ?? 0,
      isToday: daysAgo === 0,
    });
  }

  return {
    currentStreakDays: currentStreak,
    longestStreakDays: Math.max(longestStreak, currentStreak),
    activeDaysCount: countsByDay.size,
    isActiveToday,
    todayActivityCount: todayCount,
    weeklyDays,
  };
}

export function computeAchievements(
  lessons: LessonSummary[],
  streakSummary: LearningStreakSummary,
): AchievementMilestone[] {
  const totalLessons = Math.max(1, lessons.length);
  const completedCount = lessons.filter((l) => l.isCompleted).length;
  const perfectQuizCount = lessons.filter(
    (l) => l.totalQuizQuestions > 0 && l.bestQuizScore === l.totalQuizQuestions,
  ).length;
  const decisionLabCount = lessons.filter((l) => l.isDecisionLabCompleted).length;
  const touchedCategories = new Set(
    lessons
      .filter((l) => l.isCompleted || l.bestQuizScore !== null || l.isDecisionLabCompleted)
      .map((l) => l.categoryId),
  ).size;
  const bestStreak = Math.max(streakSummary.currentStreakDays, streakSummary.longestStreakDays);

  return [
    {
      id: 'FIRST_SPARK',
      currentProgress: Math.min(completedCount, 1),
      targetProgress: 1,
      isUnlocked: completedCount >= 1,
    },
    {
      id: 'QUIZ_SHARPSHOOTER',
      currentProgress: Math.min(perfectQuizCount, 1),
      targetProgress: 1,
      isUnlocked: perfectQuizCount >= 1,
    },
    {
      id: 'DECISION_EXPLORER',
      currentProgress: Math.min(decisionLabCount, 3),
      targetProgress: 3,
      isUnlocked: decisionLabCount >= 3,
    },
    {
      id: 'STREAK_RHYTHM',
      currentProgress: Math.min(bestStreak, 3),
      targetProgress: 3,
      isUnlocked: bestStreak >= 3,
    },
    {
      id: 'CROSS_PILLAR',
      currentProgress: Math.min(touchedCategories, 3),
      targetProgress: 3,
      isUnlocked: touchedCategories >= 3,
    },
    {
      id: 'CORE_MASTER',
      currentProgress: Math.min(completedCount, totalLessons),
      targetProgress: totalLessons,
      isUnlocked: lessons.length > 0 && completedCount >= lessons.length,
    },
  ];
}

export function computeRank(completedCount: number, totalCount: number): LearnerRank {
  const safeCompleted = Math.max(0, completedCount);
  const safeTotal = Math.max(1, totalCount);
  if (safeCompleted === 0) return { level: 1, completedCount: 0, nextTargetCount: 1 };
  if (safeCompleted < 4) return { level: 2, completedCount: safeCompleted, nextTargetCount: 4 };
  if (safeCompleted < 8) return { level: 3, completedCount: safeCompleted, nextTargetCount: 8 };
  if (safeCompleted < safeTotal) {
    return { level: 4, completedCount: safeCompleted, nextTargetCount: safeTotal };
  }
  return { level: 5, completedCount: safeCompleted, nextTargetCount: safeTotal };
}

export function pickMissionLesson(
  lessons: LessonSummary[],
): { lesson: LessonSummary; isContinuing: boolean } | null {
  if (lessons.length === 0) return null;
  const inProgress = lessons.find(
    (l) => !l.isCompleted && (l.bestQuizScore !== null || l.isDecisionLabCompleted),
  );
  if (inProgress) return { lesson: inProgress, isContinuing: true };
  const nextUnfinished = lessons.find((l) => !l.isCompleted);
  if (nextUnfinished) return { lesson: nextUnfinished, isContinuing: false };
  return { lesson: lessons[0], isContinuing: false };
}

export function computeHeatmapDays(
  activityTimestampsEpochMs: number[],
  daysCount: number = 28,
  nowEpochMs: number = Date.now(),
): HeatmapDayCell[] {
  const safeDays = Math.min(42, Math.max(7, daysCount));
  const todayKey = localDayKey(nowEpochMs);
  const countsByDay = new Map<number, number>();
  for (const ts of activityTimestampsEpochMs) {
    if (ts <= 0) continue;
    const key = localDayKey(ts);
    countsByDay.set(key, (countsByDay.get(key) ?? 0) + 1);
  }
  const cells: HeatmapDayCell[] = [];
  for (let daysAgo = safeDays - 1; daysAgo >= 0; daysAgo--) {
    const targetKey = todayKey - daysAgo;
    cells.push({
      dayOffsetFromToday: daysAgo,
      activityCount: countsByDay.get(targetKey) ?? 0,
      isToday: daysAgo === 0,
    });
  }
  return cells;
}

export function mergeActivityTimestamps(
  historyTimestamps: number[],
  growthRecords: GrowthActionRecord[],
): number[] {
  return [...historyTimestamps, ...growthRecords.map((r) => r.timestampEpochMs)];
}

export function pickDailyVisualDiscovery(
  language: AppLanguage,
  nowEpochMs: number = Date.now(),
): VisualDiscoveryHighlight {
  const list = visualDiscoveries(language);
  const idx = Math.max(0, localDayKey(nowEpochMs)) % list.length;
  return list[idx];
}

export function pickPrimaryGrowthMission(
  missions: DailyGrowthMission[],
  nowEpochMs: number = Date.now(),
): DailyGrowthMission | null {
  if (missions.length === 0) return null;
  const unfinished = missions.filter((m) => !m.isCompleted);
  const pool = unfinished.length > 0 ? unfinished : missions;
  const dayIdx = Math.max(0, localDayKey(nowEpochMs));
  return pool[dayIdx % pool.length];
}

export function pickDailyInsight(
  insights: DailyInsightModel[],
  nowEpochMs: number = Date.now(),
): DailyInsightModel | null {
  if (insights.length === 0) return null;
  const dayIndex = Math.max(0, localDayKey(nowEpochMs));
  return insights[dayIndex % insights.length];
}
