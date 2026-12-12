import React, { useState } from 'react';
import {
  ArrowLeft,
  Check,
  Globe,
  Info,
  Moon,
  RotateCcw,
  Shield,
  Sun,
  SunMoon,
  Trash2,
  Type,
} from 'lucide-react';
import { ConfirmModal } from '../components/Visuals';
import { fmt1 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import { PREF_LIMITS, type ThemeMode } from '../types/learning';

interface SettingsScreenProps {
  onBack: () => void;
  onShowNotice: (message: string) => void;
}

export const SettingsScreen: React.FC<SettingsScreenProps> = ({ onBack, onShowNotice }) => {
  const {
    preferences,
    strings,
    exp,
    setThemeMode,
    setLanguage,
    setReaderFontScale,
    setLearnerName,
    setDailyGoalMinutes,
    setOnlineExplorerEnabled,
    setAiCompanionEnabled,
    resetPrivacyAndPreferences,
    clearAllPrivateData,
  } = useCuya();

  const [nameDraft, setNameDraft] = useState(preferences.learnerName);
  const [confirmClearOpen, setConfirmClearOpen] = useState(false);

  const themeOptions: { mode: ThemeMode; label: string; icon: React.ReactNode }[] = [
    { mode: 'LIGHT', label: strings.themeLight, icon: <Sun size={16} /> },
    { mode: 'DARK', label: strings.themeDark, icon: <Moon size={16} /> },
    { mode: 'SYSTEM', label: strings.themeSystem, icon: <SunMoon size={16} /> },
  ];

  const handleSaveName = (e: React.FormEvent) => {
    e.preventDefault();
    setLearnerName(nameDraft);
    onShowNotice(`${exp.profileLearnerNameSave}: ${nameDraft.trim() || exp.profileDefaultLearnerName}`);
  };

  return (
    <div className="space-y-6 pb-8">
      {/* Top Bar */}
      <header className="flex items-center gap-3">
        <button
          type="button"
          onClick={onBack}
          aria-label={strings.backCd}
          className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
        >
          <ArrowLeft size={18} />
        </button>
        <h1 className="font-display text-2xl font-bold text-[var(--cuya-on-surface)]">
          {strings.settingsTitle}
        </h1>
      </header>

      {/* Personalization */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-4">
        <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
          {exp.profileGrowthIdentityHeader}
        </h2>

        <form onSubmit={handleSaveName} className="space-y-1.5">
          <label
            htmlFor="settings-nickname"
            className="block text-xs font-semibold text-[var(--cuya-on-surface-variant)]"
          >
            {exp.profileLearnerNameLabel}
          </label>
          <div className="flex gap-2">
            <input
              id="settings-nickname"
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
          <div className="grid grid-cols-3 gap-2.5">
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
                      : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                  }`}
                >
                  {fmt1(exp.profileDailyGoalOptionFormat, mins)}
                </button>
              );
            })}
          </div>
        </div>
      </section>

      {/* Appearance Theme */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-3">
        <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
          {strings.settingsAppearanceSection}
        </h2>
        <div className="grid grid-cols-3 gap-2.5">
          {themeOptions.map((item) => {
            const active = preferences.themeMode === item.mode;
            return (
              <button
                key={item.mode}
                type="button"
                onClick={() => setThemeMode(item.mode)}
                className={`flex items-center justify-center gap-2 rounded-xl border px-3 py-2.5 text-xs font-semibold transition ${
                  active
                    ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                    : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                }`}
              >
                {item.icon}
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>
      </section>

      {/* Language */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-3">
        <div className="flex items-center gap-2">
          <Globe size={17} className="text-[var(--cuya-primary)]" />
          <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
            {strings.settingsLanguageSection}
          </h2>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={() => setLanguage('id')}
            className={`rounded-xl border px-4 py-2.5 text-sm font-semibold transition ${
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
            className={`rounded-xl border px-4 py-2.5 text-sm font-semibold transition ${
              preferences.language === 'en'
                ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
            }`}
          >
            {strings.languageEnglish}
          </button>
        </div>
      </section>

      {/* Reader Font Scale */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-4">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <Type size={17} className="text-[var(--cuya-primary)]" />
            <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
              {strings.settingsReaderFontSection}
            </h2>
          </div>
          <span className="tabular-nums rounded-full bg-[var(--cuya-primary-container)] px-2.5 py-1 text-xs font-bold text-[var(--cuya-on-primary-container)]">
            {fmt1(strings.settingsFontScaleValueFormat, Math.round(preferences.readerFontScale * 100))}
          </span>
        </div>

        <input
          type="range"
          min={PREF_LIMITS.MIN_FONT_SCALE}
          max={PREF_LIMITS.MAX_FONT_SCALE}
          step={0.05}
          value={preferences.readerFontScale}
          onChange={(e) => setReaderFontScale(parseFloat(e.target.value))}
          aria-label={strings.settingsReaderFontSection}
          className="w-full accent-[var(--cuya-primary)]"
        />

        <div className="rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4">
          <p className="cuya-reader-text text-[var(--cuya-on-surface)]">
            {strings.settingsFontPreviewSample}
          </p>
        </div>
      </section>

      {/* Privacy & Future Stage Controls */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-4">
        <div className="flex items-center gap-2">
          <Shield size={17} className="text-[var(--cuya-secondary)]" />
          <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
            {strings.settingsPrivacySection}
          </h2>
        </div>

        <label className="flex cursor-pointer items-start justify-between gap-4 rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-3.5">
          <div>
            <div className="text-sm font-semibold text-[var(--cuya-on-surface)]">
              {strings.settingsOnlineExplorerTitle}
            </div>
            <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
              {strings.settingsOnlineExplorerSubtitle}
            </div>
          </div>
          <input
            type="checkbox"
            checked={preferences.onlineExplorerEnabled}
            onChange={(e) => setOnlineExplorerEnabled(e.target.checked)}
            className="mt-1 h-4 w-4 accent-[var(--cuya-primary)]"
          />
        </label>

        <label className="flex cursor-pointer items-start justify-between gap-4 rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-3.5">
          <div>
            <div className="text-sm font-semibold text-[var(--cuya-on-surface)]">
              {strings.settingsAiCompanionTitle}
            </div>
            <div className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
              {strings.settingsAiCompanionSubtitle}
            </div>
          </div>
          <input
            type="checkbox"
            checked={preferences.aiCompanionEnabled}
            onChange={(e) => setAiCompanionEnabled(e.target.checked)}
            className="mt-1 h-4 w-4 accent-[var(--cuya-primary)]"
          />
        </label>

        <div className="flex flex-wrap gap-3 pt-2">
          <button
            type="button"
            onClick={() => {
              resetPrivacyAndPreferences();
              setNameDraft('');
              onShowNotice(strings.settingsPreferencesResetNotice);
            }}
            className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-outline)] px-4 py-2.5 text-xs font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
          >
            <RotateCcw size={15} />
            <span>{strings.settingsResetPreferences}</span>
          </button>

          <button
            type="button"
            onClick={() => setConfirmClearOpen(true)}
            className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-error)]/40 bg-[var(--cuya-error-container)]/40 px-4 py-2.5 text-xs font-semibold text-[var(--cuya-error)] transition hover:bg-[var(--cuya-error-container)]"
          >
            <Trash2 size={15} />
            <span>{strings.settingsDeletePrivateData}</span>
          </button>
        </div>
      </section>

      {/* About Application */}
      <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-5 space-y-2.5">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Info size={17} className="text-[var(--cuya-primary)]" />
            <h2 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
              {exp.settingsAppInfoSection}
            </h2>
          </div>
          <span className="rounded-full bg-[var(--cuya-primary-container)] px-2.5 py-0.5 text-[11px] font-semibold text-[var(--cuya-on-primary-container)]">
            {exp.settingsAppVersionLabel}
          </span>
        </div>

        <div className="text-sm font-bold text-[var(--cuya-on-surface)]">
          {strings.appName} — {strings.tagline}
        </div>
        <div className="text-xs font-medium text-[var(--cuya-secondary)]">
          {strings.learningPrinciple}
        </div>
        <p className="text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
          {exp.supportingTagline} {exp.platformIdentityMotto}
        </p>
        <div className="pt-1 text-[11px] font-semibold tracking-wider text-[var(--cuya-on-surface-variant)] uppercase">
          {strings.developerCredit}
        </div>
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
