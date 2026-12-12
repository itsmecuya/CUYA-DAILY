import React from 'react';
import {
  Brain,
  CheckCircle2,
  Compass,
  FlaskConical,
  GitBranch,
  Globe,
  HeartHandshake,
  Lightbulb,
  Scale,
  ShieldCheck,
  Sparkles,
  Sprout,
  Wallet,
  Zap,
} from 'lucide-react';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette, pillarVisualPalette } from '../theme/palettes';
import { HeroCompanionBannerArt } from './EditorialVisuals';
import type {
  DecisionOption,
  GrowthPillar,
  HeatmapDayCell,
  LearningCategoryId,
  WeeklyActivityDay,
} from '../types/learning';

export const AnimatedProgressRing: React.FC<{
  progress: number;
  size?: number;
  strokeWidth?: number;
  trackColor?: string;
  progressColor?: string;
  children?: React.ReactNode;
}> = ({
  progress,
  size = 76,
  strokeWidth = 7,
  trackColor = 'rgba(255,255,255,0.22)',
  progressColor = '#FFFFFF',
  children,
}) => {
  const clamped = Math.min(1, Math.max(0, progress));
  const r = (size - strokeWidth) / 2;
  const c = 2 * Math.PI * r;
  const offset = c * (1 - clamped);

  return (
    <div
      className="relative inline-flex shrink-0 items-center justify-center"
      style={{ width: size, height: size }}
    >
      <svg width={size} height={size} className="-rotate-90">
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          fill="none"
          stroke={trackColor}
          strokeWidth={strokeWidth}
        />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          fill="none"
          stroke={progressColor}
          strokeWidth={strokeWidth}
          strokeLinecap="round"
          strokeDasharray={c}
          strokeDashoffset={offset}
          className="transition-[stroke-dashoffset] duration-300 ease-out"
        />
      </svg>
      <div className="absolute inset-0 flex items-center justify-center">{children}</div>
    </div>
  );
};

export const CategoryVisualEmblem: React.FC<{
  categoryId: LearningCategoryId | string;
  size?: 'sm' | 'md' | 'lg';
}> = ({ categoryId, size = 'md' }) => {
  const { isDark } = useCuya();
  const palette = categoryVisualPalette(categoryId, isDark);

  const boxSize =
    size === 'sm' ? 'h-9 w-9 rounded-xl' : size === 'lg' ? 'h-12 w-12 rounded-2xl' : 'h-10 w-10 rounded-xl';
  const iconSize = size === 'sm' ? 18 : size === 'lg' ? 24 : 20;

  const renderIcon = () => {
    switch (categoryId) {
      case 'digital_intelligence':
        return <ShieldCheck size={iconSize} />;
      case 'thinking_decision_making':
        return <Brain size={iconSize} />;
      case 'life_personal_development':
        return <HeartHandshake size={iconSize} />;
      case 'money_entrepreneurship':
        return <Wallet size={iconSize} />;
      case 'science_technology':
        return <FlaskConical size={iconSize} />;
      default:
        return <Globe size={iconSize} />;
    }
  };

  return (
    <div
      className={`inline-flex shrink-0 items-center justify-center ${boxSize}`}
      style={{ backgroundColor: palette.container, color: palette.accent }}
    >
      {renderIcon()}
    </div>
  );
};

export const GrowthPillarEmblem: React.FC<{
  pillar: GrowthPillar;
  size?: 'sm' | 'md';
}> = ({ pillar, size = 'md' }) => {
  const { isDark } = useCuya();
  const palette = pillarVisualPalette(pillar, isDark);
  const boxSize = size === 'sm' ? 'h-8 w-8 rounded-lg' : 'h-10 w-10 rounded-xl';
  const iconSize = size === 'sm' ? 16 : 20;

  const renderIcon = () => {
    switch (pillar) {
      case 'DISCOVER':
        return <Compass size={iconSize} />;
      case 'THINK':
        return <Lightbulb size={iconSize} />;
      case 'DECIDE':
        return <GitBranch size={iconSize} />;
      case 'DO':
        return <Zap size={iconSize} />;
      case 'GROW':
        return <Sprout size={iconSize} />;
    }
  };

  return (
    <div
      className={`inline-flex shrink-0 items-center justify-center ${boxSize}`}
      style={{ backgroundColor: palette.container, color: palette.accent }}
    >
      {renderIcon()}
    </div>
  );
};

export const OnboardingHeroIllustration: React.FC = () => {
  return (
    <div className="relative mx-auto h-44 w-full max-w-md overflow-hidden rounded-3xl shadow-sm sm:h-48">
      <HeroCompanionBannerArt
        alt="CUYA DAILY growth compass illustration"
        className="h-full w-full"
      />
      <div
        className="pointer-events-none absolute inset-0 bg-gradient-to-t from-slate-950/35 via-transparent to-transparent"
        aria-hidden="true"
      />
    </div>
  );
};

export const EmptyStateCard: React.FC<{
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  actionLabel?: string;
  onAction?: () => void;
}> = ({ icon, title, subtitle, actionLabel, onAction }) => (
  <div className="flex flex-col items-center justify-center rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] px-6 py-10 text-center">
    <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[var(--cuya-primary-container)] text-[var(--cuya-primary)]">
      {icon}
    </div>
    <h3 className="font-display text-lg font-semibold text-[var(--cuya-on-surface)]">{title}</h3>
    <p className="mt-1.5 max-w-md text-sm text-[var(--cuya-on-surface-variant)]">{subtitle}</p>
    {actionLabel && onAction && (
      <button
        type="button"
        onClick={onAction}
        className="mt-5 inline-flex items-center justify-center rounded-xl bg-[var(--cuya-primary)] px-4 py-2.5 text-sm font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
      >
        {actionLabel}
      </button>
    )}
  </div>
);

export const DecisionSituationDiagram: React.FC<{
  title: string;
  options: DecisionOption[];
  selectedOptionId: string | null;
}> = ({ title, options, selectedOptionId }) => {
  const { exp, preferences } = useCuya();
  const isId = preferences.language === 'id';
  const selectedIdx = options.findIndex((o) => o.id === selectedOptionId);
  const selectedBranchX = selectedIdx === 0 ? 50 : selectedIdx === 1 ? 150 : selectedIdx === 2 ? 250 : null;

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4">
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2 text-xs">
        <div className="inline-flex items-center gap-2 font-semibold uppercase tracking-wide text-[var(--cuya-primary)]">
          <GitBranch size={15} />
          <span>{exp.decisionLabSituationMapTitle}</span>
        </div>
        <span className="text-[11px] font-medium text-[var(--cuya-on-surface-variant)]">
          {options.length} {isId ? 'jalur keputusan' : 'decision paths'}
        </span>
      </div>
      <div className="flex flex-col items-center">
        <div className="w-full max-w-md rounded-xl border border-[var(--cuya-primary)]/40 bg-[var(--cuya-surface)] px-4 py-2.5 text-center text-sm font-semibold text-[var(--cuya-on-surface)] shadow-xs">
          {title}
        </div>
        {/* Branching SVG connector with active path illumination */}
        <svg
          viewBox="0 0 300 32"
          className="h-8 w-full max-w-md text-[var(--cuya-outline)]"
          fill="none"
          aria-hidden="true"
        >
          <path d="M150 0 V15" stroke="currentColor" strokeWidth="1.5" />
          <path d="M50 15 H250" stroke="currentColor" strokeWidth="1.5" className="hidden sm:inline" />
          <path d="M50 15 V32" stroke="currentColor" strokeWidth="1.5" className="hidden sm:inline" />
          <path d="M150 15 V32" stroke="currentColor" strokeWidth="1.5" />
          <path d="M250 15 V32" stroke="currentColor" strokeWidth="1.5" className="hidden sm:inline" />
          {selectedBranchX !== null && (
            <>
              <path
                d={`M150 0 V15 H${selectedBranchX} V32`}
                stroke="var(--cuya-primary)"
                strokeWidth="2.5"
                strokeLinecap="round"
                className="hidden sm:inline"
              />
              <path
                d="M150 0 V32"
                stroke="var(--cuya-primary)"
                strokeWidth="2.5"
                className="sm:hidden"
              />
            </>
          )}
          <circle cx="150" cy="15" r="3.5" fill="var(--cuya-primary)" />
        </svg>
        <div className="grid w-full grid-cols-1 gap-2 sm:grid-cols-3">
          {options.map((opt, idx) => {
            const isSelected = opt.id === selectedOptionId;
            return (
              <div
                key={opt.id}
                className={`rounded-xl border px-3 py-2.5 text-xs transition ${
                  isSelected
                    ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)] font-semibold shadow-xs'
                    : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface-variant)]'
                }`}
              >
                <div className="mb-1.5 flex items-center justify-between gap-1 text-[11px]">
                  <span className="font-bold">
                    {isId ? `Jalur ${idx + 1}` : `Path ${idx + 1}`}
                  </span>
                  {opt.cognitiveBiases.length > 0 && (
                    <span className="tabular-nums font-semibold text-[var(--cuya-tertiary)]">
                      {opt.cognitiveBiases.length} {isId ? 'bias' : 'biases'}
                    </span>
                  )}
                </div>
                <div className="line-clamp-2 leading-snug">{opt.label}</div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export const DecisionPathComparisonCard: React.FC<{
  options: DecisionOption[];
  primaryOptionId: string | null;
}> = ({ options, primaryOptionId }) => {
  const { exp, strings } = useCuya();
  const [leftId, setLeftId] = React.useState<string>(
    primaryOptionId ?? options[0]?.id ?? '',
  );
  const [rightId, setRightId] = React.useState<string>(() => {
    const first = primaryOptionId ?? options[0]?.id ?? '';
    return options.find((o) => o.id !== first)?.id ?? options[0]?.id ?? '';
  });

  React.useEffect(() => {
    if (primaryOptionId) {
      setLeftId(primaryOptionId);
      setRightId((prev) =>
        prev === primaryOptionId
          ? options.find((o) => o.id !== primaryOptionId)?.id ?? prev
          : prev,
      );
    }
  }, [options, primaryOptionId]);

  if (options.length < 2) return null;
  const leftOpt = options.find((o) => o.id === leftId) ?? options[0];
  const rightOpt = options.find((o) => o.id === rightId) ?? options[1];

  return (
    <div className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-5 space-y-4">
      <div className="flex flex-wrap items-start justify-between gap-2">
        <div>
          <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-[var(--cuya-secondary)]">
            <Scale size={15} />
            <span>{exp.decisionLabCompareTitle}</span>
          </div>
          <p className="mt-0.5 text-xs text-[var(--cuya-on-surface-variant)]">
            {exp.decisionLabCompareSubtitle}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        {[
          { opt: leftOpt, setId: setLeftId, side: 'A' },
          { opt: rightOpt, setId: setRightId, side: 'B' },
        ].map(({ opt, setId, side }) => (
          <div
            key={side}
            className="flex flex-col justify-between rounded-xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4 space-y-3"
          >
            <div>
              <select
                aria-label={`${exp.decisionLabCompareTitle} ${side}`}
                value={opt.id}
                onChange={(e) => setId(e.target.value)}
                className="w-full rounded-lg border border-[var(--cuya-outline)] bg-[var(--cuya-surface)] px-3 py-2 text-xs font-bold text-[var(--cuya-on-surface)] focus:border-[var(--cuya-primary)] focus:outline-none"
              >
                {options.map((o, idx) => (
                  <option key={o.id} value={o.id}>
                    {idx + 1}. {o.label}
                  </option>
                ))}
              </select>

              <div className="mt-3">
                <div className="text-[11px] font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
                  {strings.lessonDecisionRationaleTitle}
                </div>
                <p className="mt-1 text-xs leading-relaxed text-[var(--cuya-on-surface)]">
                  {opt.rationaleAnalysis}
                </p>
              </div>

              <div className="mt-3">
                <div className="text-[11px] font-bold uppercase tracking-wide text-[var(--cuya-tertiary)]">
                  {strings.lessonDecisionConsequencesTitle}
                </div>
                <p className="mt-1 text-xs leading-relaxed text-[var(--cuya-on-surface)]">
                  {opt.likelyConsequences}
                </p>
              </div>
            </div>

            {opt.cognitiveBiases.length > 0 && (
              <div className="flex flex-wrap gap-1.5 border-t border-[var(--cuya-outline-variant)] pt-2.5">
                {opt.cognitiveBiases.map((b) => (
                  <span
                    key={b}
                    className="rounded-md bg-[var(--cuya-tertiary-container)] px-2 py-0.5 text-[11px] font-semibold text-[var(--cuya-on-tertiary-container)]"
                  >
                    {b}
                  </span>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};

export const ConsistencyHeatmapGrid: React.FC<{
  cells: HeatmapDayCell[];
  lessLabel: string;
  moreLabel: string;
}> = ({ cells, lessLabel, moreLabel }) => {
  const getCellStyle = (count: number) => {
    if (count <= 0) return 'bg-[var(--cuya-surface-variant)]';
    if (count === 1) return 'bg-[var(--cuya-primary)]/35';
    if (count === 2) return 'bg-[var(--cuya-primary)]/65';
    return 'bg-[var(--cuya-primary)]';
  };

  return (
    <div>
      <div className="grid grid-cols-7 gap-2">
        {cells.map((cell) => (
          <div
            key={cell.dayOffsetFromToday}
            title={`${cell.activityCount}`}
            className={`aspect-square w-full max-w-[38px] rounded-lg transition ${getCellStyle(cell.activityCount)} ${
              cell.isToday ? 'ring-2 ring-[var(--cuya-primary)] ring-offset-2 ring-offset-[var(--cuya-surface)]' : ''
            }`}
          />
        ))}
      </div>
      <div className="mt-3 flex items-center justify-end gap-1.5 text-xs text-[var(--cuya-on-surface-variant)]">
        <span>{lessLabel}</span>
        <span className="h-3 w-3 rounded-xs bg-[var(--cuya-surface-variant)]" />
        <span className="h-3 w-3 rounded-xs bg-[var(--cuya-primary)]/35" />
        <span className="h-3 w-3 rounded-xs bg-[var(--cuya-primary)]/65" />
        <span className="h-3 w-3 rounded-xs bg-[var(--cuya-primary)]" />
        <span>{moreLabel}</span>
      </div>
    </div>
  );
};

export const WeeklyActivityBarChart: React.FC<{
  days: WeeklyActivityDay[];
  emptyMessage: string;
}> = ({ days, emptyMessage }) => {
  const total = days.reduce((acc, d) => acc + d.activityCount, 0);
  const maxCount = Math.max(1, ...days.map((d) => d.activityCount));

  if (total === 0) {
    return (
      <div className="rounded-xl bg-[var(--cuya-surface-tinted)] px-4 py-5 text-center text-sm text-[var(--cuya-on-surface-variant)]">
        {emptyMessage}
      </div>
    );
  }

  return (
    <div className="grid grid-cols-7 items-end gap-2 pt-4">
      {days.map((day, idx) => {
        const pct = day.activityCount > 0 ? Math.max(18, Math.round((day.activityCount / maxCount) * 100)) : 8;
        return (
          <div key={`${day.dayOfMonthLabel}_${idx}`} className="flex flex-col items-center gap-1.5">
            <span className="tabular-nums text-[11px] font-semibold text-[var(--cuya-on-surface-variant)]">
              {day.activityCount > 0 ? day.activityCount : ''}
            </span>
            <div className="flex h-24 w-full max-w-[28px] items-end rounded-lg bg-[var(--cuya-surface-variant)] p-0.5">
              <div
                className={`w-full rounded-md transition-all duration-300 ${
                  day.activityCount > 0
                    ? day.isToday
                      ? 'bg-[var(--cuya-secondary)]'
                      : 'bg-[var(--cuya-primary)]'
                    : 'bg-transparent'
                }`}
                style={{ height: `${pct}%` }}
              />
            </div>
            <div className="text-center leading-tight">
              <div
                className={`text-[11px] font-medium ${
                  day.isToday ? 'font-bold text-[var(--cuya-primary)]' : 'text-[var(--cuya-on-surface-variant)]'
                }`}
              >
                {day.dayShortLabel}
              </div>
              <div className="tabular-nums text-[10px] text-[var(--cuya-on-surface-variant)]/80">
                {day.dayOfMonthLabel}
              </div>
            </div>
          </div>
        );
      })}
    </div>
  );
};

export const CelebrationModal: React.FC<{
  open: boolean;
  title: string;
  subtitle: string;
  dismissLabel: string;
  onDismiss: () => void;
}> = ({ open, title, subtitle, dismissLabel, onDismiss }) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-xs"
      role="dialog"
      aria-modal="true"
    >
      <div className="w-full max-w-sm rounded-3xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-6 text-center shadow-xl">
        <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-[var(--cuya-secondary-container)] text-[var(--cuya-secondary)]">
          <Sparkles size={30} />
        </div>
        <h2 className="font-display text-xl font-bold text-[var(--cuya-on-surface)]">{title}</h2>
        <p className="mt-2 text-sm text-[var(--cuya-on-surface-variant)]">{subtitle}</p>
        <button
          type="button"
          onClick={onDismiss}
          className="mt-6 inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[var(--cuya-primary)] px-4 py-3 text-sm font-semibold text-[var(--cuya-on-primary)] transition hover:opacity-90"
        >
          <CheckCircle2 size={18} />
          {dismissLabel}
        </button>
      </div>
    </div>
  );
};

export const ConfirmModal: React.FC<{
  open: boolean;
  title: string;
  body: string;
  confirmLabel: string;
  cancelLabel: string;
  destructive?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}> = ({ open, title, body, confirmLabel, cancelLabel, destructive = false, onConfirm, onCancel }) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-xs"
      role="dialog"
      aria-modal="true"
    >
      <div className="w-full max-w-md rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] p-6 shadow-xl">
        <h3 className="font-display text-lg font-bold text-[var(--cuya-on-surface)]">{title}</h3>
        <p className="mt-2 text-sm leading-relaxed text-[var(--cuya-on-surface-variant)]">{body}</p>
        <div className="mt-6 flex items-center justify-end gap-3">
          <button
            type="button"
            onClick={onCancel}
            className="rounded-xl border border-[var(--cuya-outline)] px-4 py-2 text-sm font-medium text-[var(--cuya-on-surface)] transition hover:bg-[var(--cuya-surface-variant)]"
          >
            {cancelLabel}
          </button>
          <button
            type="button"
            onClick={onConfirm}
            className={`rounded-xl px-4 py-2 text-sm font-semibold transition hover:opacity-90 ${
              destructive
                ? 'bg-[var(--cuya-error)] text-white'
                : 'bg-[var(--cuya-primary)] text-[var(--cuya-on-primary)]'
            }`}
          >
            {confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
};
