import React, { useMemo, useState } from 'react';
import {
  ArrowRight,
  Bookmark,
  Check,
  CheckCircle2,
  FlaskConical,
  Flame,
  HelpCircle,
  Lightbulb,
  Settings,
  ShieldCheck,
  TrendingUp,
} from 'lucide-react';
import { AchievementBadgeCard, CuyaSectionHeader } from '../components/Cards';
import { CategorySceneVisual, PillarArtwork } from '../components/EditorialVisuals';
import { CategoryVisualEmblem } from '../components/Visuals';
import {
  computeAchievements,
  computeRank,
  computeStreakSummary,
  mergeActivityTimestamps,
} from '../domain/metricsCalculator';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { rankTitle } from '../i18n/experienceStrings';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette } from '../theme/palettes';
import { PREF_LIMITS } from '../types/learning';

interface ProfileScreenProps {
  onOpenBookmarks: () => void;
  onOpenProgress: () => void;
  onOpenSettings: () => void;
  onShowNotice: (message: string) => void;
}

export const ProfileScreen: React.FC<ProfileScreenProps> = ({
  onOpenBookmarks,
  onOpenProgress,
  onOpenSettings,
  onShowNotice,
}) => {
  const {
    preferences,
    isDark,
    strings,
    exp,
    categories,
    lessons,
    activityTimestamps,
    completedLessonCount,
    bookmarkCount,
    setLearnerName,
    setDailyGoalMinutes,
    toggleFocusCategory,
  } = useCuya();

  const [nameDraft, setNameDraft] = useState(preferences.learnerName);

  const mergedTimestamps = useMemo(
    () => mergeActivityTimestamps(activityTimestamps, preferences.growthActionLogs),
    [activityTimestamps, preferences.growthActionLogs],
  );

  const streak = useMemo(
    () => computeStreakSummary(mergedTimestamps, preferences.language),
    [mergedTimestamps, preferences.language],
  );

  const achievements = useMemo(() => computeAchievements(lessons, streak), [lessons, streak]);
  const rank = useMemo(
    () => computeRank(completedLessonCount, lessons.length),
    [completedLessonCount, lessons.length],
  );

  const quizDoneCount = lessons.filter((l) => l.bestQuizScore !== null).length;
  const experimentsDoneCount = preferences.growthActionLogs.filter((g) => g.pillar === 'DO').length;
  const thinkDoneCount = preferences.growthActionLogs.filter((g) => g.pillar === 'THINK').length;

  const displayName = preferences.learnerName.trim() || exp.profileDefaultLearnerName;
  const initials = useMemo(() => {
    const clean = displayName.trim();
    if (!clean) return 'CD';
    const parts = clean.split(/\s+/);
    if (parts.length >= 2) {
      return `${parts[0][0] ?? ''}${parts[1][0] ?? ''}`.toUpperCase();
    }
    return clean.slice(0, 2).toUpperCase();
  }, [displayName]);

  const handleSaveName = (e: React.FormEvent) => {
    e.preventDefault();
    setLearnerName(nameDraft);
    onShowNotice(`${exp.profileLearnerNameSave}: ${nameDraft.trim() || exp.profileDefaultLearnerName}`);
  };

  return (
    <div className="space-y-6 pb-6">
      <header>
        <h1 className="font-display text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
          {strings.profileTitle}
        </h1>
        <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)]">
          {strings.profileSubtitle}
        </p>
      </header>

      {/* Expressive Personal Growth Identity Hero Card */}
      <section className="overflow-hidden rounded-3xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 shadow-xs sm:p-6">
        <div className="flex flex-col gap-5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <div className="cuya-hero-gradient flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl font-display text-xl font-bold text-white shadow-sm">
              {initials}
            </div>
            <div>
              <div className="text-xs font-bold text-[var(--cuya-primary)]">
                {fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level))}
              </div>
              <h2 className="font-display mt-1 text-xl font-bold text-[var(--cuya-on-surface)]">
                {displayName}
              </h2>
              <p className="mt-0.5 text-xs font-medium text-[var(--cuya-secondary)]">
                {strings.profileLocalBadge}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3.5 sm:max-w-sm">
            <PillarArtwork
              pillar="GROW"
              alt={exp.platformIdentityMotto}
              className="h-16 w-20 shrink-0 rounded-xl"
            />
            <p className="font-editorial text-xs italic leading-relaxed text-[var(--cuya-on-surface-variant)] sm:text-sm">
              “{exp.platformIdentityMotto}”
            </p>
          </div>
        </div>

        {/* Nickname & Daily Goal Controls */}
        <div className="mt-5 grid grid-cols-1 gap-4 border-t border-[var(--cuya-outline-variant)] pt-5 md:grid-cols-2">
          <form onSubmit={handleSaveName} className="space-y-1.5">
            <label
              htmlFor="profile-nickname"
              className="block text-xs font-semibold text-[var(--cuya-on-surface-variant)]"
            >
              {exp.profileLearnerNameLabel}
            </label>
            <div className="flex gap-2">
              <input
                id="profile-nickname"
                type="text"
                maxLength={28}
                value={nameDraft}
                onChange={(e) => setNameDraft(e.target.value)}
                placeholder={exp.profileLearnerNamePlaceholder}
                className="min-w-0 flex-1 rounded-xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface-tinted)] px-3.5 py-2 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
              />
              <button
                type="submit"
                className="inline-flex shrink-0 items-center gap-1.5 rounded-xl bg-[var(--cuya-primary)] px-4 py-2 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
              >
                <Check size={14} />
                <span>{exp.profileLearnerNameSave}</span>
              </button>
            </div>
          </form>

          <div className="space-y-1.5">
            <div className="text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
              {exp.profileDailyGoalTitle}
            </div>
            <div className="grid grid-cols-3 gap-2">
              {PREF_LIMITS.SUPPORTED_DAILY_GOALS.map((mins) => {
                const active = preferences.dailyGoalMinutes === mins;
                return (
                  <button
                    key={mins}
                    type="button"
                    onClick={() => setDailyGoalMinutes(mins)}
                    className={`tabular-nums rounded-xl border px-3 py-2 text-xs font-bold transition ${
                      active
                        ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                        : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)] hover:border-[var(--cuya-primary)]/40'
                    }`}
                  >
                    {fmt1(exp.profileDailyGoalOptionFormat, mins)}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </section>

      {/* Personal Focus Areas (Max 3) */}
      <section className="rounded-3xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-3">
        <div className="flex items-start justify-between gap-3">
          <CuyaSectionHeader
            title={exp.profileFocusAreasTitle}
            subtitle={exp.profileFocusAreasSubtitle}
          />
          <span className="tabular-nums shrink-0 rounded-full bg-[var(--cuya-primary-container)] px-2.5 py-1 text-xs font-bold text-[var(--cuya-on-primary-container)]">
            {preferences.focusCategoryIds.length}/3
          </span>
        </div>

        <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2 lg:grid-cols-3">
          {categories.map((cat) => {
            const selected = preferences.focusCategoryIds.includes(cat.id);
            const palette = categoryVisualPalette(cat.id, isDark);
            return (
              <button
                key={cat.id}
                type="button"
                onClick={() => toggleFocusCategory(cat.id)}
                className={`flex flex-col justify-between gap-2.5 rounded-2xl border p-3.5 text-left transition ${
                  selected
                    ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)]/55 shadow-xs'
                    : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] hover:border-[var(--cuya-primary)]/45'
                }`}
              >
                <CategorySceneVisual categoryId={cat.id} className="h-12 w-full" />
                <div className="flex items-center justify-between gap-3">
                  <div className="flex min-w-0 items-center gap-2.5">
                    <CategoryVisualEmblem categoryId={cat.id} size="sm" />
                    <div className="min-w-0">
                      <div className="truncate font-display text-xs font-bold text-[var(--cuya-on-surface)]">
                        {cat.title}
                      </div>
                      <div className="truncate text-[11px] text-[var(--cuya-on-surface-variant)]">
                        {cat.completedLessons}/{cat.totalLessons} {strings.completedLabel}
                      </div>
                    </div>
                  </div>
                  <span
                    className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full border text-xs transition"
                    style={
                      selected
                        ? { backgroundColor: palette.accent, borderColor: palette.accent, color: '#FFFFFF' }
                        : { borderColor: 'var(--cuya-outline)' }
                    }
                  >
                    {selected && <Check size={13} />}
                  </span>
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* 6 Stat Cards */}
      <section className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <CheckCircle2 size={18} className="text-[var(--cuya-primary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {completedLessonCount}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {strings.profileCompletedStatLabel}
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <Flame size={18} className="text-[var(--cuya-tertiary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {streak.currentStreakDays}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {exp.profileStreakStatLabel}
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <FlaskConical size={18} className="text-[var(--cuya-secondary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {experimentsDoneCount}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {exp.progressExperimentsCountLabel}
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <Lightbulb size={18} className="text-[var(--cuya-primary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {thinkDoneCount}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {exp.progressThinkCountLabel}
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <HelpCircle size={18} className="text-[var(--cuya-secondary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {quizDoneCount}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {exp.profileQuizStatLabel}
          </div>
        </div>

        <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4">
          <Bookmark size={18} className="text-[var(--cuya-primary)]" />
          <div className="mt-2 tabular-nums font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
            {bookmarkCount}
          </div>
          <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {strings.profileBookmarksStatLabel}
          </div>
        </div>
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

      {/* Quick Actions */}
      <section className="space-y-3">
        <CuyaSectionHeader title={strings.profileQuickActionsTitle} />
        <div className="grid grid-cols-1 gap-3 md:grid-cols-3">
          <button
            type="button"
            onClick={onOpenBookmarks}
            className="flex items-center justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 text-left transition hover:border-[var(--cuya-primary)]/50"
          >
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[var(--cuya-primary-container)] text-[var(--cuya-primary)]">
                <Bookmark size={18} />
              </div>
              <span className="text-sm font-bold text-[var(--cuya-on-surface)]">
                {strings.profileOpenBookmarks}
              </span>
            </div>
            <ArrowRight size={16} className="text-[var(--cuya-on-surface-variant)]" />
          </button>

          <button
            type="button"
            onClick={onOpenProgress}
            className="flex items-center justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 text-left transition hover:border-[var(--cuya-primary)]/50"
          >
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[var(--cuya-secondary-container)] text-[var(--cuya-secondary)]">
                <TrendingUp size={18} />
              </div>
              <span className="text-sm font-bold text-[var(--cuya-on-surface)]">
                {strings.profileOpenProgress}
              </span>
            </div>
            <ArrowRight size={16} className="text-[var(--cuya-on-surface-variant)]" />
          </button>

          <button
            type="button"
            onClick={onOpenSettings}
            className="flex items-center justify-between rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 text-left transition hover:border-[var(--cuya-primary)]/50"
          >
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[var(--cuya-tertiary-container)] text-[var(--cuya-tertiary)]">
                <Settings size={18} />
              </div>
              <span className="text-sm font-bold text-[var(--cuya-on-surface)]">
                {strings.profileOpenSettings}
              </span>
            </div>
            <ArrowRight size={16} className="text-[var(--cuya-on-surface-variant)]" />
          </button>
        </div>
      </section>

      {/* Privacy & Rp0 Commitment */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-5">
        <div className="flex items-center gap-2 text-sm font-bold text-[var(--cuya-secondary)]">
          <ShieldCheck size={18} />
          <span>{strings.profilePrivacyGuaranteeTitle}</span>
        </div>
        <p className="mt-2 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
          {strings.profilePrivacyGuaranteeBody}
        </p>
        <p className="mt-3 text-[11px] font-semibold tracking-wider text-[var(--cuya-on-surface-variant)] uppercase">
          {strings.developerCredit}
        </p>
      </section>
    </div>
  );
};
