import React, { useEffect, useState } from 'react';
import {
  ArrowRight,
  Check,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Clock,
  Eye,
  EyeOff,
  Lightbulb,
  Scale,
  Sparkles,
} from 'lucide-react';
import { fmt1 } from '../i18n/appStrings';
import { pillarDescription, pillarTitle } from '../i18n/experienceStrings';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette, pillarVisualPalette } from '../theme/palettes';
import {
  GROWTH_PILLARS,
  type ConceptSection,
  type GrowthPillar,
  type LearningCategoryId,
  type MicroExperimentSpec,
  type ThinkExerciseSpec,
  type TopicComparisonSpec,
  type VisualDiscoveryHighlight,
} from '../types/learning';
import { CategorySceneVisual, PillarArtwork } from './EditorialVisuals';
import { GrowthPillarEmblem } from './Visuals';

export const FivePillarsExplorerRow: React.FC<{
  activePillar?: GrowthPillar;
  onSelectPillar: (pillar: GrowthPillar) => void;
}> = ({ activePillar, onSelectPillar }) => {
  const { exp, isDark } = useCuya();

  return (
    <div className="cuya-scroll-x flex gap-2.5 overflow-x-auto pb-1.5 lg:grid lg:grid-cols-5 lg:gap-3 lg:overflow-visible lg:pb-0">
      {GROWTH_PILLARS.map((pillar) => {
        const palette = pillarVisualPalette(pillar, isDark);
        const isActive = activePillar === pillar;
        const title = pillarTitle(exp, pillar);
        return (
          <button
            key={pillar}
            type="button"
            onClick={() => onSelectPillar(pillar)}
            className="group flex w-[176px] shrink-0 flex-col items-start overflow-hidden rounded-2xl border p-2.5 text-left transition hover:shadow-sm lg:w-auto lg:p-3"
            style={{
              borderColor: isActive ? palette.accent : 'var(--cuya-outline-variant)',
              backgroundColor: isActive ? palette.container : 'var(--cuya-surface)',
            }}
          >
            <PillarArtwork
              pillar={pillar}
              alt={title}
              className="h-24 w-full shrink-0 rounded-xl lg:h-28"
            />
            <div className="mt-2.5 flex items-center gap-2">
              <GrowthPillarEmblem pillar={pillar} size="sm" />
              <div className="font-display text-sm font-bold text-[var(--cuya-on-surface)] group-hover:text-[var(--cuya-primary)]">
                {title}
              </div>
            </div>
            <p className="mt-1.5 line-clamp-2 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
              {pillarDescription(exp, pillar)}
            </p>
          </button>
        );
      })}
    </div>
  );
};

export const InteractiveVisualDiscoveryCard: React.FC<{
  discovery: VisualDiscoveryHighlight;
  onOpenTopic: (lessonId: string) => void;
}> = ({ discovery, onOpenTopic }) => {
  const { exp, isDark } = useCuya();
  const [revealed, setRevealed] = useState(false);
  const palette = categoryVisualPalette(discovery.categoryId, isDark);

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 shadow-xs">
      <CategorySceneVisual categoryId={discovery.categoryId} className="mb-3.5 h-20 w-full" />

      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex flex-wrap items-center gap-1.5 text-xs">
          <span className="font-bold" style={{ color: palette.accent }}>
            {discovery.badgeLabel}
          </span>
          <span aria-hidden="true" className="text-[var(--cuya-on-surface-variant)]">·</span>
          <span className="font-medium text-[var(--cuya-on-surface-variant)]">
            {discovery.categoryTitle}
          </span>
        </div>
        <div className="text-right">
          <div className="text-[10px] font-semibold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]">
            {discovery.visualCueTitle}
          </div>
          <div className="text-xs font-bold text-[var(--cuya-primary)]">
            {discovery.visualCueMetric}
          </div>
        </div>
      </div>

      <h3 className="font-display mt-2.5 text-lg font-bold leading-snug text-[var(--cuya-on-surface)] [text-wrap:balance]">
        {discovery.headline}
      </h3>
      <p className="mt-1.5 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">
        {discovery.coreInsight}
      </p>

      {revealed && (
        <div className="mt-4 rounded-xl border border-[var(--cuya-primary)]/25 bg-[var(--cuya-primary-container)]/50 p-3.5">
          <div className="text-xs font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
            {exp.homeVisualDiscoveryTakeawayLabel}
          </div>
          <p className="mt-1 text-sm leading-relaxed text-[var(--cuya-on-surface)]">
            {discovery.practicalTakeaway}
          </p>
        </div>
      )}

      <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
        <button
          type="button"
          onClick={() => setRevealed((r) => !r)}
          className="inline-flex items-center gap-1.5 rounded-xl border border-[var(--cuya-outline)] px-3 py-2 text-xs font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
        >
          {revealed ? <EyeOff size={14} /> : <Eye size={14} />}
          <span>{revealed ? exp.homeVisualDiscoveryHide : discovery.interactiveRevealPrompt}</span>
        </button>

        <button
          type="button"
          onClick={() => onOpenTopic(discovery.lessonId)}
          className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-primary)] px-3.5 py-2 text-xs font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
        >
          <span>{exp.exploreOpenTopicAction}</span>
          <ArrowRight size={14} />
        </button>
      </div>
    </div>
  );
};

export const TopicComparisonCard: React.FC<{
  comparison: TopicComparisonSpec;
  categoryId: LearningCategoryId | string;
}> = ({ comparison, categoryId }) => {
  const { exp, isDark } = useCuya();
  const [selectedSide, setSelectedSide] = useState<'instinct' | 'intentional'>('intentional');
  const palette = categoryVisualPalette(categoryId, isDark);

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
      <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
        <Scale size={15} />
        <span>{exp.exploreComparisonHeader}</span>
      </div>
      <h3 className="font-display mt-1.5 text-base font-bold text-[var(--cuya-on-surface)]">
        {comparison.title}
      </h3>

      <div className="mt-3 grid grid-cols-1 gap-3 sm:grid-cols-2">
        <button
          type="button"
          onClick={() => setSelectedSide('instinct')}
          className={`rounded-xl border p-3.5 text-left transition ${
            selectedSide === 'instinct'
              ? 'border-[var(--cuya-tertiary)] bg-[var(--cuya-tertiary-container)]/50'
              : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)]'
          }`}
        >
          <div className="text-xs font-bold text-[var(--cuya-tertiary)]">
            {comparison.instinctTitle}
          </div>
          <p className="cuya-reader-subtext mt-1.5 text-[var(--cuya-on-surface)]">
            {comparison.instinctPoint}
          </p>
        </button>

        <button
          type="button"
          onClick={() => setSelectedSide('intentional')}
          className="rounded-xl border p-3.5 text-left transition"
          style={{
            borderColor:
              selectedSide === 'intentional' ? palette.accent : 'var(--cuya-outline-variant)',
            backgroundColor:
              selectedSide === 'intentional' ? palette.container : 'var(--cuya-surface-tinted)',
          }}
        >
          <div className="text-xs font-bold" style={{ color: palette.accent }}>
            {comparison.intentionalTitle}
          </div>
          <p className="cuya-reader-subtext mt-1.5 text-[var(--cuya-on-surface)]">
            {comparison.intentionalPoint}
          </p>
        </button>
      </div>
    </div>
  );
};

export const InteractiveConceptExplorer: React.FC<{
  sections: ConceptSection[];
  categoryId: LearningCategoryId | string;
}> = ({ sections, categoryId }) => {
  const { exp, strings, isDark } = useCuya();
  const [activeIndex, setActiveIndex] = useState(0);
  const [exampleOpen, setExampleOpen] = useState(false);
  const palette = categoryVisualPalette(categoryId, isDark);

  if (sections.length === 0) return null;
  const safeIdx = Math.min(activeIndex, sections.length - 1);
  const current = sections[safeIdx];

  const sentences = current.body
    .split(/(?<=[.!?])\s+(?=[A-Z“"'])/)
    .map((s) => s.trim())
    .filter(Boolean);
  const leadSentence = sentences[0] ?? current.body;
  const supportingSentences = sentences.slice(1);

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
      {/* Idea tabs */}
      <div className="flex flex-wrap gap-2 border-b border-[var(--cuya-outline-variant)] pb-3">
        {sections.map((sec, idx) => {
          const isCurrent = idx === safeIdx;
          return (
            <button
              key={sec.heading}
              type="button"
              onClick={() => {
                setActiveIndex(idx);
                setExampleOpen(false);
              }}
              className="rounded-xl px-3 py-1.5 text-xs font-semibold transition"
              style={
                isCurrent
                  ? { backgroundColor: palette.container, color: palette.onContainer }
                  : {
                      backgroundColor: 'var(--cuya-surface-variant)',
                      color: 'var(--cuya-on-surface-variant)',
                    }
              }
            >
              {fmt1(exp.lessonDiagramStepPrefix, idx + 1)}
            </button>
          );
        })}
      </div>

      <h3 className="font-display cuya-reader-title mt-4 font-bold text-[var(--cuya-on-surface)] [text-wrap:balance]">
        {current.heading}
      </h3>
      <p className="cuya-reader-text mt-2.5 font-medium text-[var(--cuya-on-surface)]">
        {leadSentence}
      </p>
      {supportingSentences.length > 0 && (
        <ul className="mt-3 space-y-2 border-t border-[var(--cuya-outline-variant)]/60 pt-3">
          {supportingSentences.map((line, lineIdx) => (
            <li
              key={lineIdx}
              className="cuya-reader-subtext flex items-start gap-2.5 text-[var(--cuya-on-surface-variant)]"
            >
              <span
                className="mt-2 h-1.5 w-1.5 shrink-0 rounded-full"
                style={{ backgroundColor: palette.accent }}
                aria-hidden="true"
              />
              <span>{line}</span>
            </li>
          ))}
        </ul>
      )}

      {current.practicalExample && (
        <div className="mt-4">
          <button
            type="button"
            onClick={() => setExampleOpen((o) => !o)}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[var(--cuya-surface-tinted)] px-3 py-2 text-xs font-semibold text-[var(--cuya-primary)] transition hover:bg-[var(--cuya-primary-container)]"
          >
            <Lightbulb size={14} />
            <span>
              {exampleOpen ? exp.lessonInteractiveCheckHide : exp.lessonInteractiveCheckReveal}
            </span>
            {exampleOpen ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
          </button>

          {exampleOpen && (
            <div className="mt-2.5 rounded-xl border border-[var(--cuya-primary)]/25 bg-[var(--cuya-primary-container)]/40 p-3.5">
              <div className="text-[11px] font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
                {strings.lessonPracticalExampleLabel}
              </div>
              <p className="cuya-reader-subtext mt-1 text-[var(--cuya-on-surface)]">
                {current.practicalExample}
              </p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export const MicroExperimentActionCard: React.FC<{
  experiment: MicroExperimentSpec;
  isCompleted: boolean;
  savedNote: string;
  onToggleComplete: (note: string) => void;
}> = ({ experiment, isCompleted, savedNote, onToggleComplete }) => {
  const { exp, strings, isDark } = useCuya();
  const [note, setNote] = useState(savedNote);
  const palette = categoryVisualPalette(experiment.categoryId, isDark);

  useEffect(() => {
    setNote(savedNote);
  }, [savedNote]);

  return (
    <div
      className={`rounded-2xl border p-5 transition ${
        isCompleted
          ? 'border-[var(--cuya-secondary)]/50 bg-[var(--cuya-secondary-container)]/35'
          : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)]'
      }`}
    >
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span
          className="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-semibold"
          style={{ backgroundColor: palette.container, color: palette.onContainer }}
        >
          <Sparkles size={12} />
          {exp.experimentStepsHeader}
        </span>
        <span className="inline-flex items-center gap-1 text-xs font-medium text-[var(--cuya-on-surface-variant)] tabular-nums">
          <Clock size={13} />
          {fmt1(strings.minutesReadFormat, experiment.estimatedMinutes)}
        </span>
      </div>

      <h3 className="font-display mt-3 text-base font-bold text-[var(--cuya-on-surface)]">
        {experiment.title}
      </h3>
      <p className="mt-1 text-sm text-[var(--cuya-on-surface-variant)]">{experiment.context}</p>

      <ol className="mt-3 space-y-2">
        {experiment.actionSteps.map((step, i) => (
          <li
            key={i}
            className="flex items-start gap-2.5 text-sm text-[var(--cuya-on-surface)]"
          >
            <span className="mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[var(--cuya-primary-container)] text-[11px] font-bold text-[var(--cuya-on-primary-container)] tabular-nums">
              {i + 1}
            </span>
            <span className="leading-relaxed">{step}</span>
          </li>
        ))}
      </ol>

      <div className="mt-4">
        <label className="block text-xs font-medium text-[var(--cuya-on-surface-variant)]">
          {experiment.reflectionPrompt}
        </label>
        <input
          type="text"
          value={note}
          onChange={(e) => setNote(e.target.value)}
          placeholder={exp.experimentNotePlaceholder}
          className="mt-1.5 w-full rounded-xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface)] px-3 py-2 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
        />
      </div>

      <div className="mt-4 flex items-center justify-end">
        <button
          type="button"
          onClick={() => onToggleComplete(note)}
          className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 text-xs font-semibold transition ${
            isCompleted
              ? 'bg-[var(--cuya-secondary)] text-white hover:opacity-90'
              : 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)] hover:opacity-90'
          }`}
        >
          <CheckCircle2 size={15} />
          <span>{isCompleted ? exp.experimentTriedBadge : exp.experimentMarkTriedAction}</span>
        </button>
      </div>
    </div>
  );
};

export const ThinkExerciseCard: React.FC<{
  exercise: ThinkExerciseSpec;
  isCompleted: boolean;
  savedNote?: string;
  onToggleComplete: (note: string) => void;
}> = ({ exercise, isCompleted, savedNote = '', onToggleComplete }) => {
  const { exp, strings, isDark } = useCuya();
  const initialOptIdx =
    exercise.kind !== 'FEYNMAN_EXPLAIN' && savedNote
      ? exercise.promptsOrOptions.findIndex((o) => o === savedNote)
      : -1;
  const [selectedIdx, setSelectedIdx] = useState<number | null>(
    initialOptIdx >= 0 ? initialOptIdx : null,
  );
  const [feynmanText, setFeynmanText] = useState(
    exercise.kind === 'FEYNMAN_EXPLAIN' ? savedNote : '',
  );
  const [showInsight, setShowInsight] = useState(isCompleted);
  const palette = categoryVisualPalette(exercise.categoryId, isDark);

  useEffect(() => {
    if (exercise.kind === 'FEYNMAN_EXPLAIN') {
      setFeynmanText(savedNote);
    } else {
      const idx = savedNote ? exercise.promptsOrOptions.findIndex((o) => o === savedNote) : -1;
      setSelectedIdx(idx >= 0 ? idx : null);
    }
  }, [exercise.kind, exercise.promptsOrOptions, savedNote]);

  return (
    <div
      className={`rounded-2xl border p-5 transition ${
        isCompleted
          ? 'border-[var(--cuya-secondary)]/50 bg-[var(--cuya-secondary-container)]/35'
          : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)]'
      }`}
    >
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span
          className="rounded-full px-2.5 py-1 text-xs font-semibold"
          style={{ backgroundColor: palette.container, color: palette.onContainer }}
        >
          {exp.pillarThinkTitle} Lab
        </span>
        <span className="inline-flex items-center gap-1 text-xs text-[var(--cuya-on-surface-variant)] tabular-nums">
          <Clock size={13} />
          {fmt1(strings.minutesReadFormat, exercise.estimatedMinutes)}
        </span>
      </div>

      <h3 className="font-display mt-3 text-base font-bold text-[var(--cuya-on-surface)]">
        {exercise.title}
      </h3>
      <p className="mt-1 text-xs text-[var(--cuya-on-surface-variant)]">{exercise.context}</p>
      <p className="mt-2.5 text-sm font-semibold text-[var(--cuya-on-surface)]">
        {exercise.prompt}
      </p>

      {exercise.kind === 'FEYNMAN_EXPLAIN' ? (
        <textarea
          rows={3}
          value={feynmanText}
          onChange={(e) => setFeynmanText(e.target.value)}
          placeholder={exp.thinkFeynmanPlaceholder}
          className="mt-3 w-full rounded-xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface)] p-3 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
        />
      ) : (
        <div className="mt-3 space-y-2">
          {exercise.promptsOrOptions.map((opt, idx) => {
            const active = selectedIdx === idx;
            return (
              <button
                key={opt}
                type="button"
                onClick={() => setSelectedIdx(idx)}
                className={`flex w-full items-center gap-2.5 rounded-xl border px-3.5 py-2.5 text-left text-sm transition ${
                  active
                    ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)] font-semibold'
                    : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)] hover:border-[var(--cuya-primary)]/40'
                }`}
              >
                <span
                  className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border text-xs ${
                    active
                      ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary)] text-white'
                      : 'border-[var(--cuya-outline)]'
                  }`}
                >
                  {active ? <Check size={12} /> : idx + 1}
                </span>
                <span>{opt}</span>
              </button>
            );
          })}
        </div>
      )}

      {showInsight && (
        <div className="mt-3.5 rounded-xl border border-[var(--cuya-primary)]/25 bg-[var(--cuya-primary-container)]/40 p-3.5">
          <div className="text-xs font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
            {exp.thinkIdealInsightLabel}
          </div>
          <p className="mt-1 text-sm leading-relaxed text-[var(--cuya-on-surface)]">
            {exercise.idealInsight}
          </p>
        </div>
      )}

      <div className="mt-4 flex flex-wrap items-center justify-between gap-2">
        <button
          type="button"
          onClick={() => setShowInsight((s) => !s)}
          className="inline-flex items-center gap-1.5 rounded-xl border border-[var(--cuya-outline)] px-3 py-2 text-xs font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
        >
          {showInsight ? <EyeOff size={14} /> : <Eye size={14} />}
          <span>{showInsight ? exp.thinkCheckHideAction : exp.thinkCheckRevealAction}</span>
        </button>

        <button
          type="button"
          onClick={() =>
            onToggleComplete(
              exercise.kind === 'FEYNMAN_EXPLAIN'
                ? feynmanText
                : selectedIdx !== null
                  ? exercise.promptsOrOptions[selectedIdx] ?? ''
                  : '',
            )
          }
          className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 text-xs font-semibold transition ${
            isCompleted
              ? 'bg-[var(--cuya-secondary)] text-white hover:opacity-90'
              : 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)] hover:opacity-90'
          }`}
        >
          <CheckCircle2 size={14} />
          <span>{isCompleted ? exp.thinkCompletedLabel : exp.thinkMarkDoneAction}</span>
        </button>
      </div>
    </div>
  );
};
