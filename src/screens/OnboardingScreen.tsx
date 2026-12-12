import React, { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Compass,
  GitBranch,
  ShieldCheck,
  Sparkles,
  Sprout,
} from 'lucide-react';
import { OnboardingHeroIllustration } from '../components/Visuals';
import { fmt1 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import { PREF_LIMITS, type ThemeMode } from '../types/learning';

export const OnboardingScreen: React.FC = () => {
  const {
    preferences,
    strings,
    exp,
    setLanguage,
    setThemeMode,
    setLearnerName,
    setDailyGoalMinutes,
    setOnboardingCompleted,
  } = useCuya();

  const [step, setStep] = useState<0 | 1 | 2>(0);
  const [nameInput, setNameInput] = useState(preferences.learnerName);

  const handleFinish = () => {
    setLearnerName(nameInput);
    setOnboardingCompleted(true);
  };

  const handleNext = () => {
    if (step === 1) {
      setLearnerName(nameInput);
    }
    if (step < 2) {
      setStep((s) => (s + 1) as 0 | 1 | 2);
    } else {
      handleFinish();
    }
  };

  const themeOptions: { mode: ThemeMode; label: string }[] = [
    { mode: 'SYSTEM', label: strings.themeSystem },
    { mode: 'LIGHT', label: strings.themeLight },
    { mode: 'DARK', label: strings.themeDark },
  ];

  return (
    <div className="flex min-h-screen flex-col items-center justify-between bg-[var(--cuya-bg)] px-4 py-6 sm:px-6 sm:py-8">
      {/* Top Bar */}
      <header className="flex w-full max-w-2xl items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="cuya-hero-gradient flex h-9 w-9 items-center justify-center rounded-xl text-white shadow-xs">
            <Compass size={19} />
          </div>
          <div>
            <div className="font-display text-sm font-bold tracking-wide text-[var(--cuya-on-surface)]">
              {strings.appName}
            </div>
            <div className="text-[11px] font-medium text-[var(--cuya-on-surface-variant)]">
              {exp.platformPositioningBadge}
            </div>
          </div>
        </div>

        <button
          type="button"
          onClick={handleFinish}
          className="rounded-xl px-3 py-1.5 text-xs font-semibold text-[var(--cuya-primary)] transition hover:bg-[var(--cuya-primary-container)]"
        >
          {strings.onboardingSkip}
        </button>
      </header>

      {/* Main Card Content */}
      <main className="my-6 w-full max-w-2xl flex-1 flex flex-col justify-center">
        <div className="rounded-3xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-6 shadow-sm sm:p-8">
          {/* Progress dots */}
          <div className="mb-6 flex items-center justify-center gap-2">
            {[0, 1, 2].map((idx) => (
              <span
                key={idx}
                className={`h-2 rounded-full transition-all ${
                  idx === step
                    ? 'w-8 bg-[var(--cuya-primary)]'
                    : idx < step
                      ? 'w-2.5 bg-[var(--cuya-primary)]/50'
                      : 'w-2.5 bg-[var(--cuya-outline-variant)]'
                }`}
              />
            ))}
          </div>

          {step === 0 && (
            <div className="space-y-5 text-center">
              <OnboardingHeroIllustration />

              <div className="inline-flex items-center gap-1.5 rounded-full bg-[var(--cuya-primary-container)] px-3 py-1 text-xs font-semibold text-[var(--cuya-on-primary-container)]">
                <Sparkles size={13} />
                <span>{strings.learningPrinciple}</span>
              </div>

              <div>
                <h1 className="font-display text-2xl font-bold tracking-tight text-[var(--cuya-on-surface)] sm:text-3xl">
                  {strings.onboardingWelcomeTitle}
                </h1>
                <p className="mx-auto mt-2.5 max-w-lg text-sm leading-relaxed text-[var(--cuya-on-surface-variant)] sm:text-base">
                  {strings.onboardingWelcomeBody}
                </p>
              </div>

              <div className="mx-auto max-w-lg rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4 text-left">
                <div className="flex items-center gap-2 text-xs font-bold text-[var(--cuya-primary)]">
                  <ShieldCheck size={16} />
                  <span>{strings.offlineBadgeTitle}</span>
                </div>
                <p className="mt-1 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
                  {strings.offlineBadgeSubtitle}
                </p>
              </div>

              <p className="text-[11px] font-semibold tracking-wider text-[var(--cuya-on-surface-variant)] uppercase">
                {strings.developerCredit}
              </p>
            </div>
          )}

          {step === 1 && (
            <div className="space-y-6">
              <div className="text-center">
                <h1 className="font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
                  {strings.onboardingSetupTitle}
                </h1>
                <p className="mt-1.5 text-sm text-[var(--cuya-on-surface-variant)]">
                  {strings.onboardingSetupSubtitle}
                </p>
              </div>

              {/* Language */}
              <div>
                <label className="block text-xs font-bold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]">
                  {strings.onboardingLanguageLabel}
                </label>
                <div className="mt-2 grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => setLanguage('id')}
                    className={`rounded-2xl border px-4 py-3 text-left text-sm font-semibold transition ${
                      preferences.language === 'id'
                        ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                        : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                    }`}
                  >
                    {strings.languageIndonesian}
                  </button>
                  <button
                    type="button"
                    onClick={() => setLanguage('en')}
                    className={`rounded-2xl border px-4 py-3 text-left text-sm font-semibold transition ${
                      preferences.language === 'en'
                        ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                        : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                    }`}
                  >
                    {strings.languageEnglish}
                  </button>
                </div>
              </div>

              {/* Nickname */}
              <div>
                <label
                  htmlFor="onboarding-name"
                  className="block text-xs font-bold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]"
                >
                  {exp.onboardingNamePrompt}
                </label>
                <input
                  id="onboarding-name"
                  type="text"
                  maxLength={28}
                  value={nameInput}
                  onChange={(e) => setNameInput(e.target.value)}
                  placeholder={exp.profileLearnerNamePlaceholder}
                  className="mt-2 w-full rounded-2xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface)] px-4 py-3 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
                />
              </div>

              {/* Daily Goal */}
              <div>
                <label className="block text-xs font-bold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]">
                  {exp.onboardingGoalPrompt}
                </label>
                <div className="mt-2 grid grid-cols-3 gap-3">
                  {PREF_LIMITS.SUPPORTED_DAILY_GOALS.map((mins) => {
                    const active = preferences.dailyGoalMinutes === mins;
                    return (
                      <button
                        key={mins}
                        type="button"
                        onClick={() => setDailyGoalMinutes(mins)}
                        className={`tabular-nums rounded-2xl border px-3 py-2.5 text-center text-sm font-bold transition ${
                          active
                            ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                            : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                        }`}
                      >
                        {fmt1(exp.profileDailyGoalOptionFormat, mins)}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Theme */}
              <div>
                <label className="block text-xs font-bold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]">
                  {strings.onboardingThemeLabel}
                </label>
                <div className="mt-2 grid grid-cols-3 gap-3">
                  {themeOptions.map((item) => {
                    const active = preferences.themeMode === item.mode;
                    return (
                      <button
                        key={item.mode}
                        type="button"
                        onClick={() => setThemeMode(item.mode)}
                        className={`rounded-2xl border px-3 py-2.5 text-center text-sm font-semibold transition ${
                          active
                            ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                            : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                        }`}
                      >
                        {item.label}
                      </button>
                    );
                  })}
                </div>
              </div>
            </div>
          )}

          {step === 2 && (
            <div className="space-y-5">
              <div className="text-center">
                <span className="inline-flex items-center gap-1.5 rounded-full bg-[var(--cuya-secondary-container)] px-3 py-1 text-xs font-semibold text-[var(--cuya-on-secondary-container)]">
                  {exp.supportingTagline}
                </span>
                <h1 className="font-display mt-3 text-2xl font-bold text-[var(--cuya-on-surface)]">
                  {strings.onboardingIntroTitle}
                </h1>
              </div>

              <div className="space-y-3">
                <div className="flex items-start gap-3.5 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--cuya-primary-container)] text-[var(--cuya-primary)]">
                    <Compass size={20} />
                  </div>
                  <div>
                    <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
                      {strings.onboardingPillarConceptTitle}
                    </h3>
                    <p className="mt-1 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
                      {strings.onboardingPillarConceptBody}
                    </p>
                  </div>
                </div>

                <div className="flex items-start gap-3.5 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--cuya-tertiary-container)] text-[var(--cuya-tertiary)]">
                    <GitBranch size={20} />
                  </div>
                  <div>
                    <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
                      {strings.onboardingPillarQuizTitle}
                    </h3>
                    <p className="mt-1 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
                      {strings.onboardingPillarQuizBody}
                    </p>
                  </div>
                </div>

                <div className="flex items-start gap-3.5 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--cuya-secondary-container)] text-[var(--cuya-secondary)]">
                    <Sprout size={20} />
                  </div>
                  <div>
                    <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
                      {strings.onboardingPillarDecisionTitle}
                    </h3>
                    <p className="mt-1 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
                      {strings.onboardingPillarDecisionBody}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* Navigation Controls */}
          <div className="mt-7 flex items-center justify-between gap-3 border-t border-[var(--cuya-outline-variant)] pt-5">
            {step > 0 ? (
              <button
                type="button"
                onClick={() => setStep((s) => (s - 1) as 0 | 1 | 2)}
                className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-outline)] px-4 py-2.5 text-sm font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
              >
                <ArrowLeft size={16} />
                <span>{strings.onboardingBack}</span>
              </button>
            ) : (
              <div />
            )}

            <button
              type="button"
              onClick={handleNext}
              className="inline-flex items-center gap-2 rounded-xl bg-[var(--cuya-primary)] px-5 py-2.5 text-sm font-semibold text-[var(--cuya-on-primary)] shadow-xs transition hover:opacity-90"
            >
              <span>
                {step === 2 ? strings.onboardingStartLearning : strings.onboardingNext}
              </span>
              <ArrowRight size={16} />
            </button>
          </div>
        </div>
      </main>

      <footer className="text-center text-xs text-[var(--cuya-on-surface-variant)]">
        {exp.platformIdentityMotto}
      </footer>
    </div>
  );
};
