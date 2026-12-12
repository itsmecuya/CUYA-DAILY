import React, { useState } from 'react';
import { Compass, FlaskConical, GitBranch, Lightbulb, Sprout } from 'lucide-react';
import heroCompanionImg from '../assets/images/hero_cuya_companion_1797097000486.jpg';
import pillarDecideImg from '../assets/images/pillar_decide_1797097002342.jpg';
import pillarDiscoverImg from '../assets/images/pillar_discover_1797097000309.jpg';
import pillarDoImg from '../assets/images/pillar_do_1797097001851.jpg';
import pillarGrowImg from '../assets/images/pillar_grow_1797097002718.jpg';
import pillarThinkImg from '../assets/images/pillar_think_1797097000898.jpg';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette, pillarVisualPalette } from '../theme/palettes';
import type { GrowthPillar, LearningCategoryId } from '../types/learning';

const PILLAR_ARTWORKS: Record<GrowthPillar, string> = {
  DISCOVER: pillarDiscoverImg,
  THINK: pillarThinkImg,
  DECIDE: pillarDecideImg,
  DO: pillarDoImg,
  GROW: pillarGrowImg,
};

export const EditorialImage: React.FC<{
  src: string;
  alt: string;
  fallback: React.ReactNode;
  className?: string;
  imgClassName?: string;
  eager?: boolean;
}> = ({ src, alt, fallback, className = '', imgClassName = '', eager = true }) => {
  const [failed, setFailed] = useState(false);

  if (failed || !src) {
    return <div className={className}>{fallback}</div>;
  }

  const hasExplicitPosition = /\b(absolute|fixed|sticky)\b/.test(className);

  return (
    <div className={`${hasExplicitPosition ? '' : 'relative '}overflow-hidden ${className}`}>
      <img
        src={src}
        alt={alt}
        referrerPolicy="no-referrer"
        loading={eager ? 'eager' : 'lazy'}
        decoding="sync"
        onError={() => setFailed(true)}
        className={`absolute inset-0 h-full w-full object-cover ${imgClassName}`}
      />
    </div>
  );
};

export const HeroCompanionBannerArt: React.FC<{
  alt: string;
  className?: string;
}> = ({ alt, className = '' }) => {
  return (
    <EditorialImage
      src={heroCompanionImg}
      alt={alt}
      eager
      className={className}
      fallback={
        <div className="cuya-hero-gradient flex h-full w-full items-center justify-center">
          <Compass size={36} className="text-white/80" />
        </div>
      }
    />
  );
};

const PillarFallbackArt: React.FC<{ pillar: GrowthPillar }> = ({ pillar }) => {
  const { isDark } = useCuya();
  const palette = pillarVisualPalette(pillar, isDark);

  const Icon = (() => {
    switch (pillar) {
      case 'DISCOVER':
        return Compass;
      case 'THINK':
        return Lightbulb;
      case 'DECIDE':
        return GitBranch;
      case 'DO':
        return FlaskConical;
      case 'GROW':
        return Sprout;
    }
  })();

  return (
    <div
      className="flex h-full w-full items-center justify-center"
      style={{ backgroundColor: palette.container, color: palette.accent }}
    >
      <Icon size={28} />
    </div>
  );
};

export const PillarArtwork: React.FC<{
  pillar: GrowthPillar;
  alt: string;
  className?: string;
}> = ({ pillar, alt, className = '' }) => {
  return (
    <EditorialImage
      src={PILLAR_ARTWORKS[pillar]}
      alt={alt}
      className={className}
      fallback={<PillarFallbackArt pillar={pillar} />}
    />
  );
};

/**
 * Unique visual scene illustration for each of the 6 Everyday Life Areas.
 * Vector-crisp in both Light and Dark mode with near-zero memory footprint.
 */
export const CategorySceneVisual: React.FC<{
  categoryId: LearningCategoryId | string;
  className?: string;
}> = ({ categoryId, className = '' }) => {
  const { isDark } = useCuya();
  const palette = categoryVisualPalette(categoryId, isDark);
  const bgSoft = isDark ? 'rgba(15, 29, 46, 0.72)' : 'rgba(255, 255, 255, 0.6)';

  const renderScene = () => {
    switch (categoryId) {
      case 'digital_intelligence':
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <rect x="14" y="14" width="56" height="48" rx="8" fill={bgSoft} stroke={palette.accent} strokeWidth="1.5" strokeOpacity="0.45" />
            <line x1="22" y1="26" x2="54" y2="26" stroke={palette.accent} strokeWidth="2.5" strokeLinecap="round" strokeOpacity="0.5" />
            <line x1="22" y1="36" x2="48" y2="36" stroke={palette.accent} strokeWidth="2" strokeLinecap="round" strokeOpacity="0.3" />
            <path d="M70 38 H104" stroke={palette.accent} strokeWidth="1.75" strokeDasharray="3 3" />
            <path d="M126 12 L152 22 V38 C152 51 140 60 126 65 C112 60 100 51 100 38 V22 Z" fill={bgSoft} stroke={palette.accent} strokeWidth="2" />
            <path d="M117 38 L124 45 L137 31" fill="none" stroke={palette.accent} strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        );
      case 'thinking_decision_making':
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <circle cx="90" cy="38" r="24" fill="none" stroke={palette.accent} strokeWidth="1.5" strokeDasharray="4 4" strokeOpacity="0.45" />
            <polygon points="90,14 114,56 66,56" fill={bgSoft} stroke={palette.accent} strokeWidth="2" strokeLinejoin="round" />
            <line x1="16" y1="30" x2="72" y2="38" stroke={palette.accent} strokeWidth="2" strokeOpacity="0.45" />
            <line x1="16" y1="46" x2="72" y2="38" stroke={palette.accent} strokeWidth="2" strokeOpacity="0.3" />
            <line x1="108" y1="38" x2="162" y2="22" stroke={palette.accent} strokeWidth="2.2" strokeLinecap="round" />
            <line x1="108" y1="38" x2="162" y2="38" stroke={palette.accent} strokeWidth="2.2" strokeLinecap="round" />
            <line x1="108" y1="38" x2="162" y2="54" stroke={palette.accent} strokeWidth="2.2" strokeLinecap="round" />
            <circle cx="162" cy="22" r="3" fill={palette.accent} />
            <circle cx="162" cy="38" r="3" fill={palette.accent} />
            <circle cx="162" cy="54" r="3" fill={palette.accent} />
          </svg>
        );
      case 'life_personal_development':
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <rect x="20" y="48" width="32" height="14" rx="5" fill={bgSoft} stroke={palette.accent} strokeWidth="1.6" strokeOpacity="0.5" />
            <rect x="58" y="36" width="32" height="26" rx="5" fill={bgSoft} stroke={palette.accent} strokeWidth="1.8" strokeOpacity="0.7" />
            <rect x="96" y="22" width="32" height="40" rx="5" fill={bgSoft} stroke={palette.accent} strokeWidth="2" />
            <path d="M138 56 C138 38 148 24 162 18" fill="none" stroke={palette.accent} strokeWidth="2.2" strokeLinecap="round" />
            <path d="M162 18 C154 20 149 27 151 35 C159 33 164 26 162 18 Z" fill={palette.accent} fillOpacity="0.85" />
            <circle cx="36" cy="22" r="9" fill="none" stroke={palette.accent} strokeWidth="1.8" strokeDasharray="16 6" />
          </svg>
        );
      case 'money_entrepreneurship':
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <rect x="22" y="22" width="34" height="40" rx="7" fill={bgSoft} stroke={palette.accent} strokeWidth="1.8" />
            <rect x="27" y="40" width="24" height="17" rx="3" fill={palette.accent} fillOpacity="0.35" />
            <path d="M56 38 H86 L112 22 M86 38 L112 54" fill="none" stroke={palette.accent} strokeWidth="2" strokeLinecap="round" />
            <rect x="114" y="13" width="44" height="19" rx="6" fill={bgSoft} stroke={palette.accent} strokeWidth="1.8" />
            <rect x="114" y="44" width="44" height="19" rx="6" fill={bgSoft} stroke={palette.accent} strokeWidth="1.5" strokeDasharray="3 2" />
            <circle cx="151" cy="22.5" r="3" fill={palette.accent} />
          </svg>
        );
      case 'science_technology':
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <path d="M20 56 C48 54 64 20 94 24 C122 28 136 14 160 16" fill="none" stroke={palette.accent} strokeWidth="2.2" strokeLinecap="round" />
            <path d="M20 60 C52 56 76 48 106 46 C130 44 144 38 160 36" fill="none" stroke={palette.accent} strokeWidth="1.8" strokeDasharray="4 3" strokeOpacity="0.7" />
            <circle cx="94" cy="24" r="4" fill={palette.accent} />
            <circle cx="106" cy="46" r="4" fill={bgSoft} stroke={palette.accent} strokeWidth="2" />
            <circle cx="138" cy="20" r="14" fill="none" stroke={palette.accent} strokeWidth="1.2" strokeOpacity="0.3" />
            <line x1="20" y1="64" x2="162" y2="64" stroke={palette.accent} strokeWidth="1.2" strokeOpacity="0.35" />
          </svg>
        );
      default:
        return (
          <svg viewBox="0 0 180 76" className="h-full w-full" aria-hidden="true">
            <circle cx="90" cy="38" r="24" fill={bgSoft} stroke={palette.accent} strokeWidth="1.8" />
            <ellipse cx="90" cy="38" rx="11" ry="24" fill="none" stroke={palette.accent} strokeWidth="1.3" strokeOpacity="0.65" />
            <line x1="66" y1="38" x2="114" y2="38" stroke={palette.accent} strokeWidth="1.3" strokeOpacity="0.65" />
            <circle cx="44" cy="26" r="7" fill={bgSoft} stroke={palette.accent} strokeWidth="1.5" />
            <circle cx="136" cy="50" r="7" fill={bgSoft} stroke={palette.accent} strokeWidth="1.5" />
            <path d="M51 28 L68 34 M129 48 L112 42" stroke={palette.accent} strokeWidth="1.4" strokeDasharray="3 2" />
          </svg>
        );
    }
  };

  return (
    <div
      className={`relative overflow-hidden rounded-xl ${className}`}
      style={{ backgroundColor: palette.container }}
    >
      {renderScene()}
    </div>
  );
};

export interface PillarRadarDatum {
  pillar: GrowthPillar;
  label: string;
  pct: number;
  color: string;
}

/**
 * Clean 5-pillar pentagonal radar visualization for ProgressScreen,
 * turning abstract percentage bars into an intuitive balanced growth compass.
 */
export const PillarRadarBalanceChart: React.FC<{
  data: PillarRadarDatum[];
}> = ({ data }) => {
  const { isDark } = useCuya();
  const cx = 148;
  const cy = 118;
  const maxR = 70;
  const count = Math.max(3, data.length);

  const angleAt = (idx: number) => (-Math.PI / 2) + (idx * 2 * Math.PI) / count;
  const pointAt = (idx: number, radius: number) => {
    const a = angleAt(idx);
    return {
      x: cx + Math.cos(a) * radius,
      y: cy + Math.sin(a) * radius,
    };
  };

  const rings = [0.33, 0.66, 1];
  const gridColor = isDark ? 'rgba(148, 163, 184, 0.22)' : 'rgba(15, 23, 42, 0.12)';

  const polygonPoints = data
    .map((d, i) => {
      // Show a crisp minimum seed dot/shape even before completion so users see the 5 axes
      const scaled = Math.max(0.14, Math.min(1, d.pct / 100)) * maxR;
      const p = pointAt(i, scaled);
      return `${p.x.toFixed(1)},${p.y.toFixed(1)}`;
    })
    .join(' ');

  return (
    <svg viewBox="0 0 296 236" className="mx-auto w-full max-w-[290px]" role="img" aria-label="Five growth pillars radar">
      {/* Concentric pentagon rings */}
      {rings.map((r) => {
        const pts = data
          .map((_, i) => {
            const p = pointAt(i, maxR * r);
            return `${p.x.toFixed(1)},${p.y.toFixed(1)}`;
          })
          .join(' ');
        return (
          <polygon
            key={r}
            points={pts}
            fill="none"
            stroke={gridColor}
            strokeWidth="1"
          />
        );
      })}

      {/* Spokes */}
      {data.map((_, i) => {
        const p = pointAt(i, maxR);
        return (
          <line
            key={i}
            x1={cx}
            y1={cy}
            x2={p.x}
            y2={p.y}
            stroke={gridColor}
            strokeWidth="1"
          />
        );
      })}

      {/* User Growth Area */}
      <polygon
        points={polygonPoints}
        fill="var(--cuya-primary)"
        fillOpacity={isDark ? 0.28 : 0.2}
        stroke="var(--cuya-primary)"
        strokeWidth="2.2"
        strokeLinejoin="round"
      />

      {/* Vertex markers + Pillar Labels */}
      {data.map((d, i) => {
        const scaled = Math.max(0.14, Math.min(1, d.pct / 100)) * maxR;
        const valPt = pointAt(i, scaled);
        const labelPt = pointAt(i, maxR + 21);
        const anchor =
          Math.abs(labelPt.x - cx) < 10 ? 'middle' : labelPt.x > cx ? 'start' : 'end';

        return (
          <g key={d.pillar}>
            <circle cx={valPt.x} cy={valPt.y} r="4.5" fill={d.color} stroke="var(--cuya-surface)" strokeWidth="1.5" />
            <text
              x={labelPt.x}
              y={labelPt.y}
              textAnchor={anchor}
              dominantBaseline="middle"
              fill="var(--cuya-on-surface)"
              fontSize="10.5"
              fontWeight="700"
            >
              {d.label}
            </text>
          </g>
        );
      })}
    </svg>
  );
};
