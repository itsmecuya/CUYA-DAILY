export type AppLanguage = 'id' | 'en';

export type ThemeMode = 'LIGHT' | 'DARK' | 'SYSTEM';

export type LearningCategoryId =
  | 'digital_intelligence'
  | 'thinking_decision_making'
  | 'life_personal_development'
  | 'money_entrepreneurship'
  | 'science_technology'
  | 'world_civics_environment';

export const LEARNING_CATEGORY_IDS: LearningCategoryId[] = [
  'digital_intelligence',
  'thinking_decision_making',
  'life_personal_development',
  'money_entrepreneurship',
  'science_technology',
  'world_civics_environment',
];

export type GrowthPillar = 'DISCOVER' | 'THINK' | 'DECIDE' | 'DO' | 'GROW';

export const GROWTH_PILLARS: GrowthPillar[] = ['DISCOVER', 'THINK', 'DECIDE', 'DO', 'GROW'];

export type MissionTargetAction =
  | 'OPEN_DISCOVERY'
  | 'OPEN_THINK_CHALLENGE'
  | 'OPEN_DECISION_LAB'
  | 'OPEN_MICRO_EXPERIMENT'
  | 'OPEN_REFLECTION';

export type ThinkExerciseKind =
  | 'VERIFY_CLAIMS'
  | 'TWO_PERSPECTIVES'
  | 'LOGIC_TRAP'
  | 'FEYNMAN_EXPLAIN';

export type LearningActivityType =
  | 'LESSON_STARTED'
  | 'LESSON_COMPLETED'
  | 'QUIZ_COMPLETED'
  | 'DECISION_LAB_COMPLETED'
  | 'REFLECTION_SAVED';

export type LessonStage = 'LEARN' | 'QUIZ' | 'DECISION_LAB' | 'REFLECT';

export type AchievementId =
  | 'FIRST_SPARK'
  | 'QUIZ_SHARPSHOOTER'
  | 'DECISION_EXPLORER'
  | 'STREAK_RHYTHM'
  | 'CROSS_PILLAR'
  | 'CORE_MASTER';

export interface ConceptSection {
  heading: string;
  body: string;
  practicalExample?: string;
}

export interface LearningReference {
  title: string;
  source: string;
  license: string;
  url?: string;
}

export interface DecisionOption {
  id: string;
  label: string;
  rationaleAnalysis: string;
  likelyConsequences: string;
  alternativePerspective: string;
  cognitiveBiases: string[];
}

export interface CategoryMeta {
  id: LearningCategoryId;
  sortOrder: number;
  iconKey: string;
  accentHex: string;
  localizations: Record<AppLanguage, { title: string; subtitle: string }>;
}

export interface CategorySummary {
  id: LearningCategoryId;
  sortOrder: number;
  iconKey: string;
  accentHex: string;
  title: string;
  subtitle: string;
  totalLessons: number;
  completedLessons: number;
}

export interface LessonLocalization {
  title: string;
  summaryIntro: string;
  conceptSections: ConceptSection[];
  keyTakeaways: string[];
  references: LearningReference[];
  reflectionPrompt: string;
}

export interface QuizQuestionModel {
  id: string;
  orderIndex: number;
  questionText: string;
  options: string[];
  correctOptionIndex: number;
  explanationText: string;
}

export interface DecisionScenarioModel {
  id: string;
  title: string;
  contextPrompt: string;
  reflectionQuestion: string;
  options: DecisionOption[];
}

export interface LessonRecord {
  id: string;
  categoryId: LearningCategoryId;
  orderIndex: number;
  estimatedMinutes: number;
  localizations: Record<AppLanguage, LessonLocalization>;
  quizQuestions: Record<AppLanguage, QuizQuestionModel[]>;
  decisionScenario: Record<AppLanguage, DecisionScenarioModel>;
}

export interface LessonSummary {
  id: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  title: string;
  summaryIntro: string;
  estimatedMinutes: number;
  isCompleted: boolean;
  isBookmarked: boolean;
  bestQuizScore: number | null;
  totalQuizQuestions: number;
  isDecisionLabCompleted: boolean;
}

export interface LessonDetailModel {
  id: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  language: AppLanguage;
  title: string;
  summaryIntro: string;
  estimatedMinutes: number;
  conceptSections: ConceptSection[];
  keyTakeaways: string[];
  references: LearningReference[];
  reflectionPrompt: string;
  quizQuestions: QuizQuestionModel[];
  decisionScenario: DecisionScenarioModel | null;
  isCompleted: boolean;
  isBookmarked: boolean;
  bestQuizScore: number | null;
  selectedDecisionOptionId: string | null;
  decisionDrivers: string[];
  decisionReasoningNote: string;
  reflectionNote: string | null;
}

export interface ReflectionEntry {
  lessonId: string;
  lessonTitle: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  note: string;
  updatedAtEpochMs: number;
}

export interface LearningHistoryItem {
  id: number;
  lessonId: string;
  lessonTitle: string;
  activityType: LearningActivityType;
  summaryLabel: string;
  scoreValue: number | null;
  createdAtEpochMs: number;
}

export interface DailyInsightModel {
  lessonId: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  lessonTitle: string;
  insightText: string;
  practicalTip?: string;
}

export interface WeeklyActivityDay {
  dayShortLabel: string;
  dayOfMonthLabel: string;
  activityCount: number;
  isToday: boolean;
}

export interface LearningStreakSummary {
  currentStreakDays: number;
  longestStreakDays: number;
  activeDaysCount: number;
  isActiveToday: boolean;
  todayActivityCount: number;
  weeklyDays: WeeklyActivityDay[];
}

export interface AchievementMilestone {
  id: AchievementId;
  currentProgress: number;
  targetProgress: number;
  isUnlocked: boolean;
}

export interface LearnerRank {
  level: number;
  completedCount: number;
  nextTargetCount: number;
}

export interface DailyGrowthMission {
  id: string;
  pillar: GrowthPillar;
  linkedLessonId: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  title: string;
  purpose: string;
  estimatedMinutes: number;
  ctaLabel: string;
  targetAction: MissionTargetAction;
  isCompleted: boolean;
}

export interface VisualDiscoveryHighlight {
  id: string;
  lessonId: string;
  categoryId: LearningCategoryId;
  categoryTitle: string;
  badgeLabel: string;
  headline: string;
  coreInsight: string;
  visualCueTitle: string;
  visualCueMetric: string;
  interactiveRevealPrompt: string;
  practicalTakeaway: string;
}

export interface TopicComparisonSpec {
  title: string;
  instinctTitle: string;
  instinctPoint: string;
  intentionalTitle: string;
  intentionalPoint: string;
}

export interface MicroExperimentSpec {
  id: string;
  lessonId: string;
  categoryId: LearningCategoryId;
  title: string;
  context: string;
  actionSteps: string[];
  estimatedMinutes: number;
  reflectionPrompt: string;
}

export interface ThinkExerciseSpec {
  id: string;
  lessonId: string;
  categoryId: LearningCategoryId;
  kind: ThinkExerciseKind;
  title: string;
  context: string;
  prompt: string;
  promptsOrOptions: string[];
  idealInsight: string;
  estimatedMinutes: number;
}

export interface GrowthActionRecord {
  actionId: string;
  pillar: GrowthPillar;
  lessonId: string;
  timestampEpochMs: number;
  note: string;
}

export interface HeatmapDayCell {
  dayOffsetFromToday: number;
  activityCount: number;
  isToday: boolean;
}

export interface UserProgressRecord {
  isCompleted: boolean;
  bestQuizScore: number | null;
  selectedDecisionOptionId: string | null;
  decisionDrivers?: string[];
  decisionReasoningNote?: string;
  reflectionNote: string | null;
  updatedAtEpochMs: number;
}

export interface UserPreferences {
  themeMode: ThemeMode;
  language: AppLanguage;
  readerFontScale: number;
  onboardingCompleted: boolean;
  onlineExplorerEnabled: boolean;
  aiCompanionEnabled: boolean;
  learnerName: string;
  dailyGoalMinutes: number;
  focusCategoryIds: LearningCategoryId[];
  growthActionLogs: GrowthActionRecord[];
}

export const PREF_LIMITS = {
  MIN_FONT_SCALE: 0.85,
  MAX_FONT_SCALE: 1.4,
  DEFAULT_DAILY_GOAL_MINUTES: 5,
  SUPPORTED_DAILY_GOALS: [5, 10, 15] as const,
};

export interface TimelineEntry {
  key: string;
  title: string;
  subtitle: string;
  categoryId: LearningCategoryId;
  lessonId: string;
  timestampEpochMs: number;
  isGrowthAction: boolean;
  pillar?: GrowthPillar;
}
