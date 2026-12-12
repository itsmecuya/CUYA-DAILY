import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { ALL_LESSONS, CORE_CATEGORIES, getCategoryMeta, getLessonRecord } from '../data/catalog';
import { experienceStringsForLanguage } from '../i18n/experienceStrings';
import { stringsForLanguage } from '../i18n/appStrings';
import {
  LEARNING_CATEGORY_IDS,
  PREF_LIMITS,
  type AppLanguage,
  type CategorySummary,
  type DailyInsightModel,
  type GrowthActionRecord,
  type GrowthPillar,
  type LearningActivityType,
  type LearningCategoryId,
  type LearningHistoryItem,
  type LessonDetailModel,
  type LessonSummary,
  type ReflectionEntry,
  type ThemeMode,
  type UserPreferences,
  type UserProgressRecord,
} from '../types/learning';

const PREFS_STORAGE_KEY = 'cuya_daily_preferences_v1';
const ACTIVITY_STORAGE_KEY = 'cuya_daily_activity_v1';

interface StoredActivityData {
  progress: Record<string, UserProgressRecord>;
  bookmarks: Record<string, number>;
  history: LearningHistoryItem[];
}

const DEFAULT_PREFERENCES: UserPreferences = {
  themeMode: 'SYSTEM',
  language: 'id',
  readerFontScale: 1.0,
  onboardingCompleted: false,
  onlineExplorerEnabled: false,
  aiCompanionEnabled: false,
  learnerName: '',
  dailyGoalMinutes: PREF_LIMITS.DEFAULT_DAILY_GOAL_MINUTES,
  focusCategoryIds: [],
  growthActionLogs: [],
};

const DEFAULT_ACTIVITY: StoredActivityData = {
  progress: {},
  bookmarks: {},
  history: [],
};

function loadPreferences(): UserPreferences {
  try {
    const raw = window.localStorage.getItem(PREFS_STORAGE_KEY);
    if (!raw) return DEFAULT_PREFERENCES;
    const parsed = JSON.parse(raw) as Partial<UserPreferences>;
    const rawScale = typeof parsed.readerFontScale === 'number' ? parsed.readerFontScale : 1.0;
    const rawGoal =
      typeof parsed.dailyGoalMinutes === 'number'
        ? parsed.dailyGoalMinutes
        : PREF_LIMITS.DEFAULT_DAILY_GOAL_MINUTES;
    const validGoal = (PREF_LIMITS.SUPPORTED_DAILY_GOALS as readonly number[]).includes(rawGoal)
      ? rawGoal
      : PREF_LIMITS.DEFAULT_DAILY_GOAL_MINUTES;

    return {
      themeMode:
        parsed.themeMode === 'LIGHT' || parsed.themeMode === 'DARK' || parsed.themeMode === 'SYSTEM'
          ? parsed.themeMode
          : 'SYSTEM',
      language: parsed.language === 'en' ? 'en' : 'id',
      readerFontScale: Math.min(PREF_LIMITS.MAX_FONT_SCALE, Math.max(PREF_LIMITS.MIN_FONT_SCALE, rawScale)),
      onboardingCompleted: Boolean(parsed.onboardingCompleted),
      onlineExplorerEnabled: Boolean(parsed.onlineExplorerEnabled),
      aiCompanionEnabled: Boolean(parsed.aiCompanionEnabled),
      learnerName: typeof parsed.learnerName === 'string' ? parsed.learnerName.slice(0, 28) : '',
      dailyGoalMinutes: validGoal,
      focusCategoryIds: Array.isArray(parsed.focusCategoryIds)
        ? parsed.focusCategoryIds
            .filter((c): c is LearningCategoryId =>
              (LEARNING_CATEGORY_IDS as readonly string[]).includes(String(c)),
            )
            .slice(0, 3)
        : [],
      growthActionLogs: Array.isArray(parsed.growthActionLogs)
        ? parsed.growthActionLogs.filter(
            (x): x is GrowthActionRecord =>
              Boolean(x && typeof x.actionId === 'string' && typeof x.timestampEpochMs === 'number'),
          )
        : [],
    };
  } catch {
    return DEFAULT_PREFERENCES;
  }
}

function loadActivity(): StoredActivityData {
  try {
    const raw = window.localStorage.getItem(ACTIVITY_STORAGE_KEY);
    if (!raw) return DEFAULT_ACTIVITY;
    const parsed = JSON.parse(raw) as Partial<StoredActivityData>;
    return {
      progress: parsed.progress && typeof parsed.progress === 'object' ? parsed.progress : {},
      bookmarks: parsed.bookmarks && typeof parsed.bookmarks === 'object' ? parsed.bookmarks : {},
      history: Array.isArray(parsed.history) ? parsed.history : [],
    };
  } catch {
    return DEFAULT_ACTIVITY;
  }
}

export interface CuyaContextValue {
  preferences: UserPreferences;
  isDark: boolean;
  strings: ReturnType<typeof stringsForLanguage>;
  exp: ReturnType<typeof experienceStringsForLanguage>;
  categories: CategorySummary[];
  lessons: LessonSummary[];
  bookmarkedLessons: LessonSummary[];
  savedReflections: ReflectionEntry[];
  dailyInsights: DailyInsightModel[];
  recentHistory: LearningHistoryItem[];
  activityTimestamps: number[];
  completedLessonCount: number;
  bookmarkCount: number;
  getLessonDetail: (lessonId: string) => LessonDetailModel | null;
  setThemeMode: (mode: ThemeMode) => void;
  setLanguage: (language: AppLanguage) => void;
  setReaderFontScale: (scale: number) => void;
  setOnboardingCompleted: (completed: boolean) => void;
  setOnlineExplorerEnabled: (enabled: boolean) => void;
  setAiCompanionEnabled: (enabled: boolean) => void;
  setLearnerName: (name: string) => void;
  setDailyGoalMinutes: (minutes: number) => void;
  toggleFocusCategory: (categoryId: LearningCategoryId) => void;
  toggleGrowthAction: (actionId: string, pillar: GrowthPillar, lessonId: string, note?: string) => boolean;
  toggleBookmark: (lessonId: string) => boolean;
  submitQuizResult: (lessonId: string, score: number, totalQuestions: number) => void;
  submitDecisionChoice: (lessonId: string, optionId: string) => void;
  saveDecisionReasoning: (lessonId: string, drivers: string[], reasoningNote: string) => void;
  saveReflectionNote: (lessonId: string, note: string) => void;
  markLessonCompleted: (lessonId: string) => void;
  resetPrivacyAndPreferences: () => void;
  clearAllPrivateData: () => void;
}

const CuyaContext = createContext<CuyaContextValue | null>(null);

export const CuyaProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [preferences, setPreferences] = useState<UserPreferences>(() => loadPreferences());
  const [activity, setActivity] = useState<StoredActivityData>(() => loadActivity());
  const [systemDark, setSystemDark] = useState<boolean>(() =>
    typeof window !== 'undefined' && window.matchMedia
      ? window.matchMedia('(prefers-color-scheme: dark)').matches
      : false,
  );

  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return;
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const handler = (e: MediaQueryListEvent) => setSystemDark(e.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);

  const isDark =
    preferences.themeMode === 'DARK'
      ? true
      : preferences.themeMode === 'LIGHT'
        ? false
        : systemDark;

  // Sync .dark class & reader font scale CSS vars & HTML lang attribute
  useEffect(() => {
    const root = document.documentElement;
    if (isDark) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
    root.lang = preferences.language;
    const scale = preferences.readerFontScale;
    const uiScale = 1 + (scale - 1) * 0.5;
    root.style.setProperty('--cuya-reader-scale', scale.toFixed(2));
    root.style.setProperty('--cuya-ui-scale', uiScale.toFixed(2));
  }, [isDark, preferences.language, preferences.readerFontScale]);

  // Persist to localStorage
  useEffect(() => {
    try {
      window.localStorage.setItem(PREFS_STORAGE_KEY, JSON.stringify(preferences));
    } catch {
      // Ignore storage quota issues gracefully
    }
  }, [preferences]);

  useEffect(() => {
    try {
      window.localStorage.setItem(ACTIVITY_STORAGE_KEY, JSON.stringify(activity));
    } catch {
      // Ignore storage quota issues gracefully
    }
  }, [activity]);

  const lang = preferences.language;
  const strings = useMemo(() => stringsForLanguage(lang), [lang]);
  const exp = useMemo(() => experienceStringsForLanguage(lang), [lang]);

  const categories = useMemo<CategorySummary[]>(() => {
    return [...CORE_CATEGORIES]
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map((cat) => {
        const catLessons = ALL_LESSONS.filter((l) => l.categoryId === cat.id);
        const completedCount = catLessons.filter((l) => activity.progress[l.id]?.isCompleted).length;
        return {
          id: cat.id,
          sortOrder: cat.sortOrder,
          iconKey: cat.iconKey,
          accentHex: cat.accentHex,
          title: cat.localizations[lang].title,
          subtitle: cat.localizations[lang].subtitle,
          totalLessons: catLessons.length,
          completedLessons: completedCount,
        };
      });
  }, [activity.progress, lang]);

  const lessons = useMemo<LessonSummary[]>(() => {
    return ALL_LESSONS.map((lesson) => {
      const loc = lesson.localizations[lang];
      const catMeta = getCategoryMeta(lesson.categoryId);
      const prog = activity.progress[lesson.id];
      const isBookmarked = Boolean(activity.bookmarks[lesson.id]);
      return {
        id: lesson.id,
        categoryId: lesson.categoryId,
        categoryTitle: catMeta?.localizations[lang].title ?? lesson.categoryId,
        title: loc.title,
        summaryIntro: loc.summaryIntro,
        estimatedMinutes: lesson.estimatedMinutes,
        isCompleted: Boolean(prog?.isCompleted),
        isBookmarked,
        bestQuizScore: prog?.bestQuizScore ?? null,
        totalQuizQuestions: lesson.quizQuestions[lang].length,
        isDecisionLabCompleted: Boolean(prog?.selectedDecisionOptionId),
      };
    });
  }, [activity.bookmarks, activity.progress, lang]);

  const bookmarkedLessons = useMemo<LessonSummary[]>(() => {
    return lessons
      .filter((l) => l.isBookmarked)
      .sort((a, b) => (activity.bookmarks[b.id] ?? 0) - (activity.bookmarks[a.id] ?? 0));
  }, [activity.bookmarks, lessons]);

  const savedReflections = useMemo<ReflectionEntry[]>(() => {
    const entries: ReflectionEntry[] = [];
    for (const [lessonId, prog] of Object.entries(activity.progress)) {
      const note = prog?.reflectionNote?.trim();
      if (!note) continue;
      const lesson = getLessonRecord(lessonId);
      if (!lesson) continue;
      const catMeta = getCategoryMeta(lesson.categoryId);
      entries.push({
        lessonId,
        lessonTitle: lesson.localizations[lang].title,
        categoryId: lesson.categoryId,
        categoryTitle: catMeta?.localizations[lang].title ?? lesson.categoryId,
        note,
        updatedAtEpochMs: prog.updatedAtEpochMs,
      });
    }
    return entries.sort((a, b) => b.updatedAtEpochMs - a.updatedAtEpochMs);
  }, [activity.progress, lang]);

  const dailyInsights = useMemo<DailyInsightModel[]>(() => {
    return ALL_LESSONS.map((lesson) => {
      const loc = lesson.localizations[lang];
      const catMeta = getCategoryMeta(lesson.categoryId);
      const firstTakeaway = loc.keyTakeaways[0] ?? loc.conceptSections[0]?.body ?? '';
      const tip = loc.conceptSections.find((c) => Boolean(c.practicalExample))?.practicalExample;
      return {
        lessonId: lesson.id,
        categoryId: lesson.categoryId,
        categoryTitle: catMeta?.localizations[lang].title ?? lesson.categoryId,
        lessonTitle: loc.title,
        insightText: firstTakeaway,
        practicalTip: tip,
      };
    });
  }, [lang]);

  const recentHistory = useMemo<LearningHistoryItem[]>(() => {
    return [...activity.history]
      .map((item) => {
        const lesson = getLessonRecord(item.lessonId);
        return {
          ...item,
          lessonTitle: lesson?.localizations[lang].title ?? item.lessonTitle,
        };
      })
      .sort((a, b) => b.createdAtEpochMs - a.createdAtEpochMs)
      .slice(0, 50);
  }, [activity.history, lang]);

  const activityTimestamps = useMemo<number[]>(() => {
    return activity.history.map((h) => h.createdAtEpochMs);
  }, [activity.history]);

  const completedLessonCount = useMemo(
    () => lessons.filter((l) => l.isCompleted).length,
    [lessons],
  );
  const bookmarkCount = useMemo(() => Object.keys(activity.bookmarks).length, [activity.bookmarks]);

  const getLessonDetail = useCallback(
    (lessonId: string): LessonDetailModel | null => {
      const lesson = getLessonRecord(lessonId);
      if (!lesson) return null;
      const loc = lesson.localizations[lang];
      const catMeta = getCategoryMeta(lesson.categoryId);
      const prog = activity.progress[lesson.id];
      return {
        id: lesson.id,
        categoryId: lesson.categoryId,
        categoryTitle: catMeta?.localizations[lang].title ?? lesson.categoryId,
        language: lang,
        title: loc.title,
        summaryIntro: loc.summaryIntro,
        estimatedMinutes: lesson.estimatedMinutes,
        conceptSections: loc.conceptSections,
        keyTakeaways: loc.keyTakeaways,
        references: loc.references,
        reflectionPrompt: loc.reflectionPrompt,
        quizQuestions: lesson.quizQuestions[lang],
        decisionScenario: lesson.decisionScenario[lang] ?? null,
        isCompleted: Boolean(prog?.isCompleted),
        isBookmarked: Boolean(activity.bookmarks[lesson.id]),
        bestQuizScore: prog?.bestQuizScore ?? null,
        selectedDecisionOptionId: prog?.selectedDecisionOptionId ?? null,
        decisionDrivers: prog?.decisionDrivers ?? [],
        decisionReasoningNote: prog?.decisionReasoningNote ?? '',
        reflectionNote: prog?.reflectionNote ?? null,
      };
    },
    [activity.bookmarks, activity.progress, lang],
  );

  const setThemeMode = useCallback((themeMode: ThemeMode) => {
    setPreferences((p) => ({ ...p, themeMode }));
  }, []);

  const setLanguage = useCallback((language: AppLanguage) => {
    setPreferences((p) => ({ ...p, language }));
  }, []);

  const setReaderFontScale = useCallback((scale: number) => {
    const clamped = Math.min(
      PREF_LIMITS.MAX_FONT_SCALE,
      Math.max(PREF_LIMITS.MIN_FONT_SCALE, Math.round(scale * 100) / 100),
    );
    setPreferences((p) => ({ ...p, readerFontScale: clamped }));
  }, []);

  const setOnboardingCompleted = useCallback((onboardingCompleted: boolean) => {
    setPreferences((p) => ({ ...p, onboardingCompleted }));
  }, []);

  const setOnlineExplorerEnabled = useCallback((onlineExplorerEnabled: boolean) => {
    setPreferences((p) => ({ ...p, onlineExplorerEnabled }));
  }, []);

  const setAiCompanionEnabled = useCallback((aiCompanionEnabled: boolean) => {
    setPreferences((p) => ({ ...p, aiCompanionEnabled }));
  }, []);

  const setLearnerName = useCallback((name: string) => {
    setPreferences((p) => ({ ...p, learnerName: name.trim().slice(0, 28) }));
  }, []);

  const setDailyGoalMinutes = useCallback((minutes: number) => {
    const validGoal = (PREF_LIMITS.SUPPORTED_DAILY_GOALS as readonly number[]).includes(minutes)
      ? minutes
      : PREF_LIMITS.DEFAULT_DAILY_GOAL_MINUTES;
    setPreferences((p) => ({ ...p, dailyGoalMinutes: validGoal }));
  }, []);

  const toggleFocusCategory = useCallback((categoryId: LearningCategoryId) => {
    setPreferences((p) => {
      const exists = p.focusCategoryIds.includes(categoryId);
      if (exists) {
        return {
          ...p,
          focusCategoryIds: p.focusCategoryIds.filter((c) => c !== categoryId),
        };
      }
      if (p.focusCategoryIds.length >= 3) {
        return {
          ...p,
          focusCategoryIds: [...p.focusCategoryIds.slice(1), categoryId],
        };
      }
      return {
        ...p,
        focusCategoryIds: [...p.focusCategoryIds, categoryId],
      };
    });
  }, []);

  const toggleGrowthAction = useCallback(
    (actionId: string, pillar: GrowthPillar, lessonId: string, note = ''): boolean => {
      const exists = preferences.growthActionLogs.some((g) => g.actionId === actionId);
      const nowDone = !exists;
      const cleanNote = note.replaceAll('|', ' ').replaceAll('\n', ' ').trim().slice(0, 140);
      setPreferences((prev) => {
        const stillExists = prev.growthActionLogs.some((g) => g.actionId === actionId);
        if (stillExists) {
          return {
            ...prev,
            growthActionLogs: prev.growthActionLogs.filter((g) => g.actionId !== actionId),
          };
        }
        const record: GrowthActionRecord = {
          actionId,
          pillar,
          lessonId,
          timestampEpochMs: Date.now(),
          note: cleanNote,
        };
        return {
          ...prev,
          growthActionLogs: [record, ...prev.growthActionLogs],
        };
      });
      return nowDone;
    },
    [preferences.growthActionLogs],
  );

  const toggleBookmark = useCallback(
    (lessonId: string): boolean => {
      const exists = Boolean(activity.bookmarks[lessonId]);
      const nowBookmarked = !exists;
      setActivity((prev) => {
        const stillExists = Boolean(prev.bookmarks[lessonId]);
        const nextBookmarks = { ...prev.bookmarks };
        if (stillExists) {
          delete nextBookmarks[lessonId];
        } else {
          nextBookmarks[lessonId] = Date.now();
        }
        return { ...prev, bookmarks: nextBookmarks };
      });
      return nowBookmarked;
    },
    [activity.bookmarks],
  );

  const appendHistory = (
    prev: StoredActivityData,
    lessonId: string,
    activityType: LearningActivityType,
    summaryLabel: string,
    scoreValue: number | null = null,
  ): LearningHistoryItem[] => {
    const lesson = getLessonRecord(lessonId);
    const title = lesson?.localizations[lang].title ?? lessonId;
    const now = Date.now();
    const item: LearningHistoryItem = {
      id: now + Math.floor(Math.random() * 1000),
      lessonId,
      lessonTitle: title,
      activityType,
      summaryLabel,
      scoreValue,
      createdAtEpochMs: now,
    };
    return [item, ...prev.history].slice(0, 200);
  };

  const submitQuizResult = useCallback(
    (lessonId: string, score: number, totalQuestions: number) => {
      setActivity((prev) => {
        const current = prev.progress[lessonId] ?? {
          isCompleted: false,
          bestQuizScore: null,
          selectedDecisionOptionId: null,
          reflectionNote: null,
          updatedAtEpochMs: Date.now(),
        };
        const best = current.bestQuizScore === null ? score : Math.max(current.bestQuizScore, score);
        const now = Date.now();
        const nextProgress: Record<string, UserProgressRecord> = {
          ...prev.progress,
          [lessonId]: {
            ...current,
            bestQuizScore: best,
            updatedAtEpochMs: now,
          },
        };
        const label = `${score}/${totalQuestions}`;
        return {
          ...prev,
          progress: nextProgress,
          history: appendHistory(prev, lessonId, 'QUIZ_COMPLETED', label, score),
        };
      });
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [lang],
  );

  const submitDecisionChoice = useCallback(
    (lessonId: string, optionId: string) => {
      setActivity((prev) => {
        const current = prev.progress[lessonId] ?? {
          isCompleted: false,
          bestQuizScore: null,
          selectedDecisionOptionId: null,
          reflectionNote: null,
          updatedAtEpochMs: Date.now(),
        };
        const now = Date.now();
        const lesson = getLessonRecord(lessonId);
        const chosenOpt = lesson?.decisionScenario[lang].options.find((o) => o.id === optionId);
        const summaryLabel = chosenOpt?.label.slice(0, 80) ?? optionId;
        return {
          ...prev,
          progress: {
            ...prev.progress,
            [lessonId]: {
              ...current,
              selectedDecisionOptionId: optionId,
              updatedAtEpochMs: now,
            },
          },
          history: appendHistory(prev, lessonId, 'DECISION_LAB_COMPLETED', summaryLabel),
        };
      });
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [lang],
  );

  const saveDecisionReasoning = useCallback(
    (lessonId: string, drivers: string[], reasoningNote: string) => {
      const cleanNote = reasoningNote.trim().slice(0, 180);
      setActivity((prev) => {
        const current = prev.progress[lessonId] ?? {
          isCompleted: false,
          bestQuizScore: null,
          selectedDecisionOptionId: null,
          decisionDrivers: [],
          decisionReasoningNote: '',
          reflectionNote: null,
          updatedAtEpochMs: Date.now(),
        };
        return {
          ...prev,
          progress: {
            ...prev.progress,
            [lessonId]: {
              ...current,
              decisionDrivers: drivers,
              decisionReasoningNote: cleanNote,
              updatedAtEpochMs: Date.now(),
            },
          },
        };
      });
    },
    [],
  );

  const saveReflectionNote = useCallback(
    (lessonId: string, note: string) => {
      const clean = note.trim();
      if (!clean) return;
      setActivity((prev) => {
        const current = prev.progress[lessonId] ?? {
          isCompleted: false,
          bestQuizScore: null,
          selectedDecisionOptionId: null,
          reflectionNote: null,
          updatedAtEpochMs: Date.now(),
        };
        const now = Date.now();
        return {
          ...prev,
          progress: {
            ...prev.progress,
            [lessonId]: {
              ...current,
              reflectionNote: clean,
              updatedAtEpochMs: now,
            },
          },
          history: appendHistory(
            prev,
            lessonId,
            'REFLECTION_SAVED',
            strings.progressActivityReflectionSaved,
          ),
        };
      });
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [strings.progressActivityReflectionSaved, lang],
  );

  const markLessonCompleted = useCallback(
    (lessonId: string) => {
      setActivity((prev) => {
        const current = prev.progress[lessonId] ?? {
          isCompleted: false,
          bestQuizScore: null,
          selectedDecisionOptionId: null,
          reflectionNote: null,
          updatedAtEpochMs: Date.now(),
        };
        if (current.isCompleted) return prev;
        const now = Date.now();
        return {
          ...prev,
          progress: {
            ...prev.progress,
            [lessonId]: {
              ...current,
              isCompleted: true,
              updatedAtEpochMs: now,
            },
          },
          history: appendHistory(
            prev,
            lessonId,
            'LESSON_COMPLETED',
            strings.progressActivityLessonDone,
          ),
        };
      });
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [strings.progressActivityLessonDone, lang],
  );

  const resetPrivacyAndPreferences = useCallback(() => {
    setPreferences((prev) => ({
      ...DEFAULT_PREFERENCES,
      onboardingCompleted: prev.onboardingCompleted,
      growthActionLogs: prev.growthActionLogs,
    }));
  }, []);

  const clearAllPrivateData = useCallback(() => {
    setActivity(DEFAULT_ACTIVITY);
    setPreferences((prev) => ({
      ...prev,
      growthActionLogs: [],
    }));
  }, []);

  const value: CuyaContextValue = {
    preferences,
    isDark,
    strings,
    exp,
    categories,
    lessons,
    bookmarkedLessons,
    savedReflections,
    dailyInsights,
    recentHistory,
    activityTimestamps,
    completedLessonCount,
    bookmarkCount,
    getLessonDetail,
    setThemeMode,
    setLanguage,
    setReaderFontScale,
    setOnboardingCompleted,
    setOnlineExplorerEnabled,
    setAiCompanionEnabled,
    setLearnerName,
    setDailyGoalMinutes,
    toggleFocusCategory,
    toggleGrowthAction,
    toggleBookmark,
    submitQuizResult,
    submitDecisionChoice,
    saveDecisionReasoning,
    saveReflectionNote,
    markLessonCompleted,
    resetPrivacyAndPreferences,
    clearAllPrivateData,
  };

  return <CuyaContext.Provider value={value}>{children}</CuyaContext.Provider>;
};

export function useCuya(): CuyaContextValue {
  const ctx = useContext(CuyaContext);
  if (!ctx) throw new Error('useCuya must be used inside CuyaProvider');
  return ctx;
}
