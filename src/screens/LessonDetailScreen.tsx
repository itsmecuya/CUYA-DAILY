import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Bookmark,
  BookOpen,
  Check,
  CheckCircle2,
  Clock,
  ExternalLink,
  GitBranch,
  HelpCircle,
  RefreshCw,
  Sparkles,
  XCircle,
} from 'lucide-react';
import {
  MicroExperimentActionCard,
  InteractiveConceptExplorer,
  TopicComparisonCard,
} from '../components/GrowthComponents';
import { CategorySceneVisual, PillarArtwork } from '../components/EditorialVisuals';
import { LessonConceptInfographic } from '../components/LessonInfographics';
import {
  CategoryVisualEmblem,
  CelebrationModal,
  DecisionPathComparisonCard,
  DecisionSituationDiagram,
  EmptyStateCard,
} from '../components/Visuals';
import { comparisonForLesson, microExperimentForLesson } from '../data/growthCatalog';
import { fmt1, fmt2 } from '../i18n/appStrings';
import { useCuya } from '../store/cuyaStore';
import type { LessonStage } from '../types/learning';

interface LessonDetailScreenProps {
  lessonId: string;
  initialStage: LessonStage;
  onBack: () => void;
  onShowNotice: (message: string) => void;
}

export const LessonDetailScreen: React.FC<LessonDetailScreenProps> = ({
  lessonId,
  initialStage,
  onBack,
  onShowNotice,
}) => {
  const {
    preferences,
    strings,
    exp,
    getLessonDetail,
    toggleBookmark,
    toggleGrowthAction,
    submitQuizResult,
    submitDecisionChoice,
    saveDecisionReasoning,
    saveReflectionNote,
    markLessonCompleted,
  } = useCuya();

  const detail = getLessonDetail(lessonId);

  const [stage, setStage] = useState<LessonStage>(initialStage);
  const [selectedQuizAnswers, setSelectedQuizAnswers] = useState<Record<string, number>>({});
  const [quizSubmitted, setQuizSubmitted] = useState(false);
  const [reflectionDraft, setReflectionDraft] = useState(detail?.reflectionNote ?? '');
  const [reasoningTags, setReasoningTags] = useState<string[]>(detail?.decisionDrivers ?? []);
  const [reasoningNote, setReasoningNote] = useState(detail?.decisionReasoningNote ?? '');
  const [celebration, setCelebration] = useState<{
    open: boolean;
    title: string;
    subtitle: string;
  }>({ open: false, title: '', subtitle: '' });

  // Reset local interactive state when opening another lesson or changing initialStage
  useEffect(() => {
    setStage(initialStage);
  }, [initialStage, lessonId]);

  useEffect(() => {
    setSelectedQuizAnswers({});
    setQuizSubmitted(false);
    setReasoningTags(detail?.decisionDrivers ?? []);
    setReasoningNote(detail?.decisionReasoningNote ?? '');
    setReflectionDraft(detail?.reflectionNote ?? '');
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [lessonId]);

  const comparison = useMemo(
    () => (detail ? comparisonForLesson(detail.id, preferences.language) : null),
    [detail, preferences.language],
  );

  const microExperiment = useMemo(
    () => (detail ? microExperimentForLesson(detail.id, preferences.language) : undefined),
    [detail, preferences.language],
  );

  const experimentLog = useMemo(
    () =>
      microExperiment
        ? preferences.growthActionLogs.find((g) => g.actionId === microExperiment.id)
        : undefined,
    [microExperiment, preferences.growthActionLogs],
  );

  if (!detail) {
    return (
      <div className="space-y-4 py-6">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] px-3.5 py-2 text-xs font-semibold text-[var(--cuya-on-surface)]"
        >
          <ArrowLeft size={16} />
          <span>{strings.backCd}</span>
        </button>
        <EmptyStateCard
          icon={<BookOpen size={26} />}
          title={strings.lessonNotFoundTitle}
          subtitle={strings.lessonNotFoundSubtitle}
          actionLabel={strings.backCd}
          onAction={onBack}
        />
      </div>
    );
  }

  const stages: { key: LessonStage; label: string }[] = [
    { key: 'LEARN', label: strings.lessonStageLearn },
    { key: 'QUIZ', label: strings.lessonStageQuiz },
    { key: 'DECISION_LAB', label: strings.lessonStageDecisionLab },
    { key: 'REFLECT', label: strings.lessonStageReflect },
  ];

  const questions = detail.quizQuestions;
  const answeredCount = questions.filter((q) => selectedQuizAnswers[q.id] !== undefined).length;
  const quizScore = questions.reduce(
    (sum, q) => sum + (selectedQuizAnswers[q.id] === q.correctOptionIndex ? 1 : 0),
    0,
  );

  const selectedDecisionOpt =
    detail.decisionScenario?.options.find((o) => o.id === detail.selectedDecisionOptionId) ?? null;

  const driverTagLabels = [
    exp.decisionLabTagSpeed,
    exp.decisionLabTagTrust,
    exp.decisionLabTagEvidence,
    exp.decisionLabTagSafety,
  ];

  const handleSubmitQuiz = () => {
    if (answeredCount < questions.length) return;
    setQuizSubmitted(true);
    submitQuizResult(detail.id, quizScore, questions.length);
    if (quizScore === questions.length && questions.length > 0) {
      setCelebration({
        open: true,
        title: exp.celebrationQuizTitle,
        subtitle: exp.celebrationQuizSubtitle,
      });
    }
  };

  const handleRetryQuiz = () => {
    setSelectedQuizAnswers({});
    setQuizSubmitted(false);
  };

  const handleSaveReflection = () => {
    if (!reflectionDraft.trim()) return;
    saveReflectionNote(detail.id, reflectionDraft);
    onShowNotice(strings.lessonReflectionSaved);
  };

  const handleCompleteLesson = () => {
    const wasCompleted = detail.isCompleted;
    if (reflectionDraft.trim() && reflectionDraft.trim() !== (detail.reflectionNote ?? '').trim()) {
      saveReflectionNote(detail.id, reflectionDraft);
    }
    markLessonCompleted(detail.id);
    if (!wasCompleted) {
      setCelebration({
        open: true,
        title: exp.celebrationLessonTitle,
        subtitle: exp.celebrationLessonSubtitle,
      });
    }
  };

  return (
    <div className="space-y-5 pb-10">
      {/* Top Sticky Bar */}
      <header className="sticky top-0 z-20 -mx-4 border-b border-[var(--cuya-outline-variant)] bg-[var(--cuya-bg)]/95 px-4 py-3 backdrop-blur-sm sm:mx-0 sm:rounded-2xl sm:border sm:px-5">
        <div className="flex items-center justify-between gap-3">
          <div className="flex min-w-0 items-center gap-3">
            <button
              type="button"
              onClick={onBack}
              aria-label={strings.backCd}
              className="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] transition hover:border-[var(--cuya-primary)]/50"
            >
              <ArrowLeft size={17} />
            </button>
            <div className="min-w-0">
              <div className="truncate text-[11px] font-semibold text-[var(--cuya-primary)]">
                {detail.categoryTitle}
              </div>
              <h1 className="truncate font-display text-base font-bold text-[var(--cuya-on-surface)] sm:text-lg">
                {detail.title}
              </h1>
            </div>
          </div>

          <button
            type="button"
            onClick={() => toggleBookmark(detail.id)}
            aria-label={
              detail.isBookmarked
                ? fmt1(strings.removeBookmarkCd, detail.title)
                : fmt1(strings.addBookmarkCd, detail.title)
            }
            className="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)] transition hover:border-[var(--cuya-primary)]/50"
          >
            <Bookmark
              size={18}
              className={
                detail.isBookmarked ? 'fill-[var(--cuya-primary)] text-[var(--cuya-primary)]' : ''
              }
            />
          </button>
        </div>

        {/* 4-Stage Stepper */}
        <div className="mt-3 grid grid-cols-4 gap-1.5">
          {stages.map((st, idx) => {
            const active = stage === st.key;
            return (
              <button
                key={st.key}
                type="button"
                onClick={() => setStage(st.key)}
                className={`rounded-xl px-2 py-2 text-center text-xs font-semibold transition ${
                  active
                    ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)] shadow-xs'
                    : 'bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)] hover:bg-[var(--cuya-surface-variant)]'
                }`}
              >
                <span className="hidden sm:inline">{idx + 1}. </span>
                <span className="truncate">{st.label}</span>
              </button>
            );
          })}
        </div>
      </header>

      {/* Flow Banner + Completed Banner */}
      <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-[var(--cuya-surface-tinted)] px-4 py-2 text-xs font-semibold text-[var(--cuya-primary)]">
        <span>{exp.lessonFlowBanner}</span>
        <span className="inline-flex items-center gap-1 tabular-nums text-[var(--cuya-on-surface-variant)]">
          <Clock size={13} />
          {fmt1(strings.minutesReadFormat, detail.estimatedMinutes)}
        </span>
      </div>

      {detail.isCompleted && (
        <div className="flex items-start gap-3 rounded-2xl border border-[var(--cuya-secondary)]/40 bg-[var(--cuya-secondary-container)]/45 p-4">
          <CheckCircle2 size={20} className="mt-0.5 shrink-0 text-[var(--cuya-secondary)]" />
          <div>
            <div className="font-display text-sm font-bold text-[var(--cuya-on-secondary-container)]">
              {strings.lessonCompletedBannerTitle}
            </div>
            <p className="mt-0.5 text-xs leading-relaxed text-[var(--cuya-on-surface-variant)]">
              {strings.lessonCompletedBannerBody}
            </p>
          </div>
        </div>
      )}

      {/* STAGE 1: LEARN */}
      {stage === 'LEARN' && (
        <div className="space-y-5">
          <section className="overflow-hidden rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-4 sm:p-5">
            <CategorySceneVisual categoryId={detail.categoryId} className="mb-4 h-20 w-full sm:h-24" />
            <div className="flex items-start gap-3.5">
              <CategoryVisualEmblem categoryId={detail.categoryId} size="lg" />
              <div>
                <h2 className="font-display text-xl font-bold text-[var(--cuya-on-surface)] [text-wrap:balance] sm:text-2xl">
                  {detail.title}
                </h2>
                <p className="cuya-reader-subtext mt-1.5 text-[var(--cuya-on-surface-variant)]">
                  {detail.summaryIntro}
                </p>
              </div>
            </div>
          </section>

          <LessonConceptInfographic
            lessonId={detail.id}
            categoryId={detail.categoryId}
          />

          <InteractiveConceptExplorer
            sections={detail.conceptSections}
            categoryId={detail.categoryId}
          />

          {comparison && (
            <TopicComparisonCard comparison={comparison} categoryId={detail.categoryId} />
          )}

          {microExperiment && (
            <div className="space-y-2">
              <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
                {exp.exploreTryExperimentTitle}
              </h3>
              <MicroExperimentActionCard
                experiment={microExperiment}
                isCompleted={Boolean(experimentLog)}
                savedNote={experimentLog?.note ?? ''}
                onToggleComplete={(note) =>
                  toggleGrowthAction(microExperiment.id, 'DO', detail.id, note)
                }
              />
            </div>
          )}

          {/* Key Takeaways */}
          <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
            <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
              {strings.lessonKeyTakeawaysTitle}
            </h3>
            <ul className="mt-3 space-y-2.5">
              {detail.keyTakeaways.map((point, idx) => (
                <li key={idx} className="flex items-start gap-2.5 text-sm">
                  <CheckCircle2
                    size={17}
                    className="mt-0.5 shrink-0 text-[var(--cuya-secondary)]"
                  />
                  <span className="cuya-reader-subtext text-[var(--cuya-on-surface)]">{point}</span>
                </li>
              ))}
            </ul>
          </section>

          {/* References */}
          {detail.references.length > 0 && (
            <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-5">
              <h3 className="font-display text-sm font-bold text-[var(--cuya-on-surface)]">
                {strings.lessonReferencesTitle}
              </h3>
              <ul className="mt-3 space-y-2.5">
                {detail.references.map((ref, idx) => (
                  <li
                    key={idx}
                    className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] px-3.5 py-2.5 text-xs"
                  >
                    <div className="min-w-0 flex-1">
                      <div className="font-semibold text-[var(--cuya-on-surface)]">{ref.title}</div>
                      <div className="mt-0.5 text-[var(--cuya-on-surface-variant)]">
                        {ref.source} • {ref.license}
                      </div>
                    </div>
                    {ref.url && (
                      <a
                        href={ref.url}
                        target="_blank"
                        rel="noopener noreferrer"
                        aria-label={ref.title}
                        className="inline-flex shrink-0 items-center gap-1 rounded-lg bg-[var(--cuya-primary-container)] px-2.5 py-1.5 font-semibold text-[var(--cuya-on-primary-container)] transition hover:opacity-85"
                      >
                        <ExternalLink size={13} />
                      </a>
                    )}
                  </li>
                ))}
              </ul>
            </section>
          )}

          <div className="flex justify-end">
            <button
              type="button"
              onClick={() => setStage('QUIZ')}
              className="inline-flex items-center gap-2 rounded-xl bg-[var(--cuya-primary)] px-5 py-3 text-sm font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
            >
              <span>{strings.lessonProceedToQuiz}</span>
              <ArrowRight size={16} />
            </button>
          </div>
        </div>
      )}

      {/* STAGE 2: QUIZ */}
      {stage === 'QUIZ' && (
        <div className="space-y-5">
          <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2 text-sm font-bold text-[var(--cuya-primary)]">
                <HelpCircle size={18} />
                <span>{strings.lessonQuizTitle}</span>
              </div>
              <span className="tabular-nums text-xs font-semibold text-[var(--cuya-on-surface-variant)]">
                {fmt2(strings.lessonQuizAnsweredFormat, answeredCount, questions.length)}
              </span>
            </div>
            <p className="mt-1.5 text-sm text-[var(--cuya-on-surface-variant)]">
              {strings.lessonQuizInstruction}
            </p>
            <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
              <div
                className="h-full rounded-full bg-[var(--cuya-primary)] transition-all"
                style={{
                  width: `${questions.length > 0 ? Math.round((answeredCount / questions.length) * 100) : 0}%`,
                }}
              />
            </div>
          </section>

          {questions.map((q, qIdx) => {
            const chosenIdx = selectedQuizAnswers[q.id];
            return (
              <div
                key={q.id}
                className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5"
              >
                <div className="text-xs font-bold text-[var(--cuya-primary)] tabular-nums">
                  {qIdx + 1} / {questions.length}
                </div>
                <h3 className="font-display cuya-reader-text mt-1.5 font-bold text-[var(--cuya-on-surface)]">
                  {q.questionText}
                </h3>

                <div className="mt-3.5 space-y-2">
                  {q.options.map((opt, optIdx) => {
                    const isSelected = chosenIdx === optIdx;
                    const isCorrect = optIdx === q.correctOptionIndex;

                    let cardStyle =
                      'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]';
                    if (quizSubmitted) {
                      if (isCorrect) {
                        cardStyle =
                          'border-[var(--cuya-success)] bg-[var(--cuya-secondary-container)]/60 text-[var(--cuya-on-surface)] font-semibold';
                      } else if (isSelected && !isCorrect) {
                        cardStyle =
                          'border-[var(--cuya-error)] bg-[var(--cuya-error-container)]/60 text-[var(--cuya-on-error-container)]';
                      }
                    } else if (isSelected) {
                      cardStyle =
                        'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)] font-semibold';
                    }

                    return (
                      <button
                        key={optIdx}
                        type="button"
                        disabled={quizSubmitted}
                        onClick={() =>
                          setSelectedQuizAnswers((prev) => ({ ...prev, [q.id]: optIdx }))
                        }
                        className={`flex w-full items-center justify-between gap-3 rounded-xl border px-4 py-3 text-left text-sm transition ${cardStyle}`}
                      >
                        <span>{opt}</span>
                        {quizSubmitted && isCorrect && (
                          <CheckCircle2 size={17} className="shrink-0 text-[var(--cuya-success)]" />
                        )}
                        {quizSubmitted && isSelected && !isCorrect && (
                          <XCircle size={17} className="shrink-0 text-[var(--cuya-error)]" />
                        )}
                      </button>
                    );
                  })}
                </div>

                {quizSubmitted && (
                  <div className="mt-3.5 rounded-xl border border-[var(--cuya-primary)]/25 bg-[var(--cuya-surface-tinted)] p-3.5">
                    <div className="text-[11px] font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
                      {strings.lessonQuizExplanationLabel}
                    </div>
                    <p className="cuya-reader-subtext mt-1 text-[var(--cuya-on-surface)]">
                      {q.explanationText}
                    </p>
                  </div>
                )}
              </div>
            );
          })}

          {quizSubmitted && (
            <div className="rounded-2xl border border-[var(--cuya-secondary)]/40 bg-[var(--cuya-secondary-container)]/40 p-4 text-center">
              <div className="font-display text-base font-bold text-[var(--cuya-on-secondary-container)] tabular-nums">
                {fmt2(strings.lessonQuizResultFormat, quizScore, questions.length)}
              </div>
            </div>
          )}

          <div className="flex flex-wrap items-center justify-between gap-3">
            {quizSubmitted ? (
              <button
                type="button"
                onClick={handleRetryQuiz}
                className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-outline)] px-4 py-2.5 text-sm font-semibold text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
              >
                <RefreshCw size={15} />
                <span>{strings.lessonQuizRetry}</span>
              </button>
            ) : (
              <button
                type="button"
                disabled={answeredCount < questions.length}
                onClick={handleSubmitQuiz}
                className="inline-flex items-center gap-2 rounded-xl bg-[var(--cuya-primary)] px-5 py-2.5 text-sm font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-45"
              >
                <Check size={16} />
                <span>{strings.lessonQuizSubmit}</span>
              </button>
            )}

            <button
              type="button"
              onClick={() => setStage('DECISION_LAB')}
              className="inline-flex items-center gap-2 rounded-xl bg-[var(--cuya-primary-container)] px-4 py-2.5 text-sm font-semibold text-[var(--cuya-on-primary-container)] transition hover:opacity-85"
            >
              <span>{strings.lessonProceedToDecisionLab}</span>
              <ArrowRight size={16} />
            </button>
          </div>
        </div>
      )}

      {/* STAGE 3: DECISION LAB */}
      {stage === 'DECISION_LAB' && (
        <div className="space-y-5">
          {!detail.decisionScenario ? (
            <EmptyStateCard
              icon={<GitBranch size={26} />}
              title={strings.lessonDecisionEmptyTitle}
              subtitle={strings.lessonDecisionEmptySubtitle}
            />
          ) : (
            <>
              <div className="grid grid-cols-3 gap-1.5 rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-2 text-[10.5px] font-semibold sm:text-xs">
                {exp.decisionLabStepMapLabel.split('•').map((stepLabel, sIdx) => {
                  const clean = stepLabel.trim();
                  const stepDone =
                    sIdx === 0 ||
                    (sIdx === 1 && (Boolean(selectedDecisionOpt) || reasoningTags.length > 0)) ||
                    (sIdx === 2 && Boolean(selectedDecisionOpt));
                  return (
                    <div
                      key={clean}
                      className={`flex items-center justify-center gap-1 rounded-xl px-1.5 py-1.5 text-center leading-tight transition ${
                        stepDone
                          ? 'bg-[var(--cuya-tertiary-container)] text-[var(--cuya-on-tertiary-container)]'
                          : 'bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface-variant)]'
                      }`}
                    >
                      {stepDone && <Check size={11} className="shrink-0" />}
                      <span>{clean}</span>
                    </div>
                  );
                })}
              </div>

              {/* Context Brief */}
              <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-3.5">
                <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                  <div className="min-w-0 flex-1">
                    <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-[var(--cuya-tertiary)]">
                      <GitBranch size={15} />
                      <span>{exp.decisionLabBriefTitle}</span>
                    </div>
                    <h2 className="font-display mt-1 text-xl font-bold text-[var(--cuya-on-surface)] [text-wrap:balance]">
                      {detail.decisionScenario.title}
                    </h2>
                  </div>
                  <PillarArtwork
                    pillar="DECIDE"
                    alt={exp.decisionLabBriefTitle}
                    className="h-20 w-full shrink-0 rounded-xl sm:h-20 sm:w-28"
                  />
                </div>
                <p className="cuya-reader-text text-[var(--cuya-on-surface)]/95">
                  {detail.decisionScenario.contextPrompt}
                </p>
                <div className="rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-3.5">
                  <div className="text-[11px] font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
                    {strings.lessonDecisionQuestionLabel}
                  </div>
                  <p className="mt-1 text-sm font-semibold text-[var(--cuya-on-surface)]">
                    {detail.decisionScenario.reflectionQuestion}
                  </p>
                </div>
              </section>

              <DecisionSituationDiagram
                title={detail.decisionScenario.title}
                options={detail.decisionScenario.options}
                selectedOptionId={detail.selectedDecisionOptionId}
              />

              {/* Reasoning Drivers (persisted checkpoint) */}
              <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <h3 className="font-display text-sm font-bold text-[var(--cuya-on-surface)]">
                      {exp.decisionLabReasoningTitle}
                    </h3>
                    <p className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
                      {exp.decisionLabReasoningSubtitle}
                    </p>
                  </div>
                  {(reasoningTags.length > 0 || reasoningNote.trim().length > 0) && (
                    <span className="inline-flex items-center gap-1 rounded-full bg-[var(--cuya-secondary-container)] px-2.5 py-1 text-[11px] font-semibold text-[var(--cuya-on-secondary-container)]">
                      <Check size={12} />
                      {exp.decisionLabCheckpointSaved}
                    </span>
                  )}
                </div>
                <div className="flex flex-wrap gap-2">
                  {driverTagLabels.map((tag) => {
                    const active = reasoningTags.includes(tag);
                    return (
                      <button
                        key={tag}
                        type="button"
                        onClick={() => {
                          const next = active
                            ? reasoningTags.filter((t) => t !== tag)
                            : [...reasoningTags, tag];
                          setReasoningTags(next);
                          saveDecisionReasoning(detail.id, next, reasoningNote);
                        }}
                        className={`rounded-full px-3 py-1.5 text-xs font-semibold transition ${
                          active
                            ? 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
                            : 'border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] text-[var(--cuya-on-surface)]'
                        }`}
                      >
                        {tag}
                      </button>
                    );
                  })}
                </div>
                <input
                  type="text"
                  value={reasoningNote}
                  onChange={(e) => setReasoningNote(e.target.value)}
                  onBlur={() => saveDecisionReasoning(detail.id, reasoningTags, reasoningNote)}
                  placeholder={exp.decisionLabReasoningPlaceholder}
                  className="w-full rounded-xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface-tinted)] px-3.5 py-2 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
                />
              </section>

              {/* Decision Paths */}
              <section className="space-y-3">
                <div>
                  <h3 className="font-display text-base font-bold text-[var(--cuya-on-surface)]">
                    {exp.decisionLabPathsHeader}
                  </h3>
                  <p className="text-xs text-[var(--cuya-on-surface-variant)]">
                    {exp.decisionLabExplorePrompt}
                  </p>
                </div>

                <div className="space-y-2.5">
                  {detail.decisionScenario.options.map((opt) => {
                    const isSelected = opt.id === detail.selectedDecisionOptionId;
                    return (
                      <button
                        key={opt.id}
                        type="button"
                        onClick={() => submitDecisionChoice(detail.id, opt.id)}
                        className={`flex w-full items-start justify-between gap-3 rounded-2xl border p-4 text-left transition ${
                          isSelected
                            ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)]/50 shadow-xs'
                            : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] hover:border-[var(--cuya-primary)]/45'
                        }`}
                      >
                        <span className="text-sm font-semibold text-[var(--cuya-on-surface)]">
                          {opt.label}
                        </span>
                        {isSelected && (
                          <span className="shrink-0 rounded-full bg-[var(--cuya-primary)] px-2.5 py-1 text-[11px] font-bold text-[var(--cuya-on-primary)]">
                            {exp.decisionLabYourChoiceBadge}
                          </span>
                        )}
                      </button>
                    );
                  })}
                </div>

                <p className="text-xs italic text-[var(--cuya-on-surface-variant)]">
                  {exp.decisionLabNotRightOrWrongNote}
                </p>
              </section>

              {/* Impact Analysis */}
              {selectedDecisionOpt && (
                <section className="rounded-2xl border border-[var(--cuya-primary)]/35 bg-[var(--cuya-surface)] p-5 space-y-4">
                  <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                    <div className="rounded-xl border border-[var(--cuya-primary)]/25 bg-[var(--cuya-surface-tinted)] p-3.5">
                      <div className="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
                        <CheckCircle2 size={14} />
                        <span>{strings.lessonDecisionRationaleTitle}</span>
                      </div>
                      <p className="cuya-reader-subtext mt-1.5 text-[var(--cuya-on-surface)]">
                        {selectedDecisionOpt.rationaleAnalysis}
                      </p>
                    </div>

                    <div className="rounded-xl border border-[var(--cuya-tertiary)]/30 bg-[var(--cuya-tertiary-container)]/35 p-3.5">
                      <div className="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-[var(--cuya-tertiary)]">
                        <GitBranch size={14} />
                        <span>{strings.lessonDecisionConsequencesTitle}</span>
                      </div>
                      <p className="cuya-reader-subtext mt-1.5 text-[var(--cuya-on-surface)]">
                        {selectedDecisionOpt.likelyConsequences}
                      </p>
                    </div>
                  </div>

                  <div className="rounded-xl bg-[var(--cuya-surface-tinted)] p-4">
                    <div className="text-xs font-bold uppercase tracking-wide text-[var(--cuya-secondary)]">
                      {strings.lessonDecisionAlternativeTitle}
                    </div>
                    <p className="font-editorial mt-1.5 text-sm leading-relaxed text-[var(--cuya-on-surface)]">
                      “{selectedDecisionOpt.alternativePerspective}”
                    </p>
                  </div>

                  {selectedDecisionOpt.cognitiveBiases.length > 0 && (
                    <div>
                      <div className="text-xs font-bold uppercase tracking-wide text-[var(--cuya-on-surface-variant)]">
                        {exp.decisionLabBiasRadarTitle}
                      </div>
                      <div className="mt-2 flex flex-wrap gap-2">
                        {selectedDecisionOpt.cognitiveBiases.map((bias) => (
                          <span
                            key={bias}
                            className="rounded-lg bg-[var(--cuya-tertiary-container)] px-2.5 py-1 text-xs font-semibold text-[var(--cuya-on-tertiary-container)]"
                          >
                            {bias}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </section>
              )}

              <DecisionPathComparisonCard
                options={detail.decisionScenario.options}
                primaryOptionId={detail.selectedDecisionOptionId}
              />

              <p className="rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] px-4 py-2.5 text-xs text-[var(--cuya-on-surface-variant)]">
                {exp.decisionLabAdvisoryDisclaimer}
              </p>

              <div className="flex justify-end">
                <button
                  type="button"
                  onClick={() => setStage('REFLECT')}
                  className="inline-flex items-center gap-2 rounded-xl bg-[var(--cuya-primary)] px-5 py-3 text-sm font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
                >
                  <span>{exp.decisionLabOpenReflectionAction}</span>
                  <ArrowRight size={16} />
                </button>
              </div>
            </>
          )}
        </div>
      )}

      {/* STAGE 4: REFLECT */}
      {stage === 'REFLECT' && (
        <div className="space-y-5">
          <section className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-4">
            <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wide text-[var(--cuya-secondary)]">
              <Sparkles size={15} />
              <span>{strings.lessonReflectTitle}</span>
            </div>

            <blockquote className="font-editorial rounded-xl bg-[var(--cuya-surface-tinted)] p-4 text-base leading-relaxed text-[var(--cuya-on-surface)]">
              {detail.reflectionPrompt}
            </blockquote>

            <textarea
              rows={5}
              value={reflectionDraft}
              onChange={(e) => setReflectionDraft(e.target.value)}
              placeholder={strings.lessonReflectPlaceholder}
              className="w-full rounded-2xl border border-[var(--cuya-outline)] bg-[var(--cuya-surface)] p-4 text-sm text-[var(--cuya-on-surface)] placeholder:text-[var(--cuya-on-surface-variant)]/60 focus:border-[var(--cuya-primary)] focus:outline-none"
            />

            <div className="flex flex-wrap items-center justify-between gap-3">
              <button
                type="button"
                disabled={!reflectionDraft.trim()}
                onClick={handleSaveReflection}
                className="inline-flex items-center gap-2 rounded-xl border border-[var(--cuya-primary)] px-4 py-2.5 text-sm font-semibold text-[var(--cuya-primary)] transition hover:bg-[var(--cuya-primary-container)] disabled:cursor-not-allowed disabled:opacity-45"
              >
                <span>{strings.lessonSaveReflection}</span>
              </button>

              <button
                type="button"
                onClick={handleCompleteLesson}
                className={`inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold transition ${
                  detail.isCompleted
                    ? 'bg-[var(--cuya-secondary)] text-white'
                    : 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)] hover:opacity-90'
                }`}
              >
                <CheckCircle2 size={16} />
                <span>
                  {detail.isCompleted
                    ? strings.lessonAlreadyCompleted
                    : strings.lessonMarkCompleted}
                </span>
              </button>
            </div>
          </section>
        </div>
      )}

      <CelebrationModal
        open={celebration.open}
        title={celebration.title}
        subtitle={celebration.subtitle}
        dismissLabel={exp.celebrationDismiss}
        onDismiss={() => setCelebration((c) => ({ ...c, open: false }))}
      />
    </div>
  );
};
