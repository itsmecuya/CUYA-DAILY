import React, { useState } from 'react';
import { Eye, Layers, Sparkles } from 'lucide-react';
import { useCuya } from '../store/cuyaStore';
import { categoryVisualPalette } from '../theme/palettes';
import type { LearningCategoryId } from '../types/learning';

/**
 * Interactive visual explanation diagrams customized for every one of the 12 CUYA DAILY topics.
 * Turns long theoretical concepts into clear visual mental models and diagrams.
 */
export const LessonConceptInfographic: React.FC<{
  lessonId: string;
  categoryId: LearningCategoryId | string;
}> = ({ lessonId, categoryId }) => {
  const { preferences, isDark } = useCuya();
  const id = preferences.language === 'id';
  const palette = categoryVisualPalette(categoryId, isDark);

  const [stepIdx, setStepIdx] = useState(0);
  const [altMode, setAltMode] = useState(false);

  const surfaceBg = isDark ? '#0D1927' : '#F8FBFE';
  const cardBg = isDark ? '#15253A' : '#FFFFFF';
  const mutedText = isDark ? '#94A3B8' : '#475569';
  const strongText = isDark ? '#E8F1F8' : '#0F172A';
  const warnAccent = isDark ? '#FBBF24' : '#B45309';

  const headerTitle = id ? 'Model Visual Konsep' : 'Visual Concept Model';

  const renderContent = () => {
    switch (lessonId) {
      case 'di_01': {
        const moves = [
          { key: 'S', label: 'Stop', desc: id ? 'Tahan emosi 30 detik sebelum meneruskan.' : 'Pause 30s before reacting or sharing.' },
          { key: 'I', label: id ? 'Investigasi' : 'Investigate', desc: id ? 'Buka tab baru, cek reputasi penerbit.' : 'Open a new tab to check who published it.' },
          { key: 'F', label: id ? 'Cari Liputan' : 'Find Coverage', desc: id ? 'Bandingkan dengan 2 media independen.' : 'Compare across independent sources.' },
          { key: 'T', label: id ? 'Lacak Sumber' : 'Trace Origin', desc: id ? 'Verifikasi tanggal dan konteks primer.' : 'Verify original date and primary paper.' },
        ];
        const activeMove = moves[stepIdx % moves.length];
        return (
          <div className="space-y-3">
            <div className="grid grid-cols-4 gap-2">
              {moves.map((m, idx) => {
                const selected = (stepIdx % moves.length) === idx;
                return (
                  <button
                    key={m.key}
                    type="button"
                    onClick={() => setStepIdx(idx)}
                    className="flex flex-col items-center rounded-xl border p-2.5 text-center transition"
                    style={{
                      borderColor: selected ? palette.accent : 'var(--cuya-outline-variant)',
                      backgroundColor: selected ? palette.container : cardBg,
                      color: selected ? palette.onContainer : strongText,
                    }}
                  >
                    <span className="font-display text-base font-bold">{m.key}</span>
                    <span className="mt-0.5 text-[11px] font-medium leading-tight">{m.label}</span>
                  </button>
                );
              })}
            </div>
            <div
              className="flex items-center justify-between gap-3 rounded-xl border px-3.5 py-2.5 text-xs"
              style={{ borderColor: palette.accent, backgroundColor: cardBg }}
            >
              <div>
                <span className="font-bold" style={{ color: palette.accent }}>
                  {activeMove.key} · {activeMove.label}:{' '}
                </span>
                <span className="text-[var(--cuya-on-surface)]">{activeMove.desc}</span>
              </div>
              <span className="shrink-0 tabular-nums font-semibold text-[var(--cuya-on-surface-variant)]">
                {(stepIdx % moves.length) + 1}/4
              </span>
            </div>
          </div>
        );
      }

      case 'di_02': {
        const layers = [
          { ring: 'L1', title: id ? 'Sandi Unik' : 'Unique Passphrase', pct: 35 },
          { ring: 'L2', title: id ? 'Autentikasi 2FA' : '2FA Verification', pct: 70 },
          { ring: 'L3', title: id ? 'Audit Izin Minimal' : 'Least-Privilege Audit', pct: 100 },
        ];
        return (
          <div className="grid grid-cols-1 items-center gap-3 sm:grid-cols-12">
            <svg viewBox="0 0 140 110" className="mx-auto h-24 w-32 sm:col-span-4" aria-hidden="true">
              <circle cx="70" cy="55" r="46" fill={palette.container} fillOpacity="0.45" stroke={palette.accent} strokeWidth="1.5" strokeDasharray="3 3" />
              <circle cx="70" cy="55" r="32" fill={palette.container} fillOpacity="0.7" stroke={palette.accent} strokeWidth="1.8" />
              <circle cx="70" cy="55" r="18" fill={palette.accent} fillOpacity="0.22" stroke={palette.accent} strokeWidth="2.2" />
              <path d="M63 55 L68 60 L78 49" fill="none" stroke={palette.accent} strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
            <div className="space-y-2 sm:col-span-8">
              {layers.map((l) => (
                <div key={l.ring} className="rounded-xl border border-[var(--cuya-outline-variant)] px-3 py-2 text-xs" style={{ backgroundColor: cardBg }}>
                  <div className="flex items-center justify-between font-semibold">
                    <span className="text-[var(--cuya-on-surface)]">
                      {l.ring} · {l.title}
                    </span>
                    <span className="tabular-nums" style={{ color: palette.accent }}>+{l.pct}%</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        );
      }

      case 'td_01': {
        return (
          <div className="space-y-3">
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setAltMode(false)}
                className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                  !altMode ? 'bg-[var(--cuya-primary)] text-white' : 'border border-[var(--cuya-outline-variant)] text-[var(--cuya-on-surface-variant)]'
                }`}
              >
                {id ? 'Penalaran Analogi' : 'By Analogy'}
              </button>
              <button
                type="button"
                onClick={() => setAltMode(true)}
                className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                  altMode ? 'bg-[var(--cuya-primary)] text-white' : 'border border-[var(--cuya-outline-variant)] text-[var(--cuya-on-surface-variant)]'
                }`}
              >
                {id ? 'Prinsip Pertama' : 'First Principles'}
              </button>
            </div>
            <svg viewBox="0 0 320 82" className="w-full rounded-xl" style={{ backgroundColor: surfaceBg }} aria-hidden="true">
              {!altMode ? (
                <>
                  <rect x="20" y="22" width="84" height="38" rx="8" fill={cardBg} stroke={warnAccent} strokeWidth="1.6" />
                  <text x="62" y="45" textAnchor="middle" fill={strongText} fontSize="11" fontWeight="600">{id ? 'Pola Lama' : 'Existing Form'}</text>
                  <path d="M108 41 H198" stroke={warnAccent} strokeWidth="2" strokeDasharray="4 3" />
                  <polygon points="198,36 208,41 198,46" fill={warnAccent} />
                  <rect x="212" y="22" width="88" height="38" rx="8" fill={cardBg} stroke={warnAccent} strokeWidth="1.6" />
                  <text x="256" y="45" textAnchor="middle" fill={strongText} fontSize="11" fontWeight="600">{id ? 'Salin Asumsi' : 'Copied Limits'}</text>
                </>
              ) : (
                <>
                  <rect x="14" y="22" width="68" height="38" rx="8" fill={cardBg} stroke={palette.accent} strokeWidth="1.6" />
                  <text x="48" y="45" textAnchor="middle" fill={strongText} fontSize="10.5" fontWeight="700">{id ? 'Urai Masalah' : 'Deconstruct'}</text>
                  <line x1="84" y1="41" x2="112" y2="41" stroke={palette.accent} strokeWidth="1.8" />
                  <circle cx="132" cy="24" r="9" fill={palette.container} stroke={palette.accent} strokeWidth="1.5" />
                  <circle cx="156" cy="41" r="9" fill={palette.container} stroke={palette.accent} strokeWidth="1.5" />
                  <circle cx="132" cy="58" r="9" fill={palette.container} stroke={palette.accent} strokeWidth="1.5" />
                  <text x="172" y="44" fill={mutedText} fontSize="10" fontWeight="600">{id ? 'Fakta Dasar' : 'Base Truths'}</text>
                  <line x1="234" y1="41" x2="250" y2="41" stroke={palette.accent} strokeWidth="1.8" />
                  <rect x="252" y="18" width="56" height="46" rx="9" fill={palette.container} stroke={palette.accent} strokeWidth="2" />
                  <text x="280" y="44" textAnchor="middle" fill={palette.onContainer} fontSize="10.5" fontWeight="700">{id ? 'Solusi Baru' : 'Rebuild'}</text>
                </>
              )}
            </svg>
          </div>
        );
      }

      case 'td_02': {
        return (
          <svg viewBox="0 0 320 96" className="w-full rounded-xl" style={{ backgroundColor: surfaceBg }} aria-hidden="true">
            <text x="16" y="18" fill={mutedText} fontSize="10" fontWeight="700">{id ? 'BUKTI MASUK' : 'INCOMING EVIDENCE'}</text>
            <line x1="16" y1="38" x2="96" y2="38" stroke={palette.accent} strokeWidth="2.5" />
            <line x1="16" y1="62" x2="96" y2="62" stroke={warnAccent} strokeWidth="2.5" strokeDasharray="3 3" />
            {/* Bias Filter Shield */}
            <rect x="108" y="22" width="24" height="58" rx="6" fill={palette.container} stroke={palette.accent} strokeWidth="1.8" />
            <text x="120" y="54" textAnchor="middle" fill={palette.onContainer} fontSize="9.5" fontWeight="700">BIAS</text>
            {/* Confirming evidence passes straight through */}
            <line x1="134" y1="38" x2="210" y2="38" stroke={palette.accent} strokeWidth="2.5" />
            <text x="216" y="41" fill={strongText} fontSize="10" fontWeight="600">{id ? 'Diterima (Cocok)' : 'Accepted (Fits)'}</text>
            {/* Challenging evidence deflected without Steelman check */}
            <path d="M134 62 Q158 76 176 86" fill="none" stroke={warnAccent} strokeWidth="2" strokeDasharray="3 3" />
            <text x="184" y="76" fill={warnAccent} fontSize="10" fontWeight="600">{id ? 'Ditolak (Uji Steelman!)' : 'Filtered (Use Steelman!)'}</text>
          </svg>
        );
      }

      case 'lp_01': {
        const stages = id
          ? ['Pemicu Konteks', 'Langkah 2 Menit', 'Imbalan Jelas']
          : ['Context Cue', '2-Min Entry', 'Clear Reward'];
        return (
          <div className="space-y-2.5">
            <div className="grid grid-cols-3 gap-2">
              {stages.map((label, i) => (
                <div
                  key={label}
                  className="rounded-xl border border-[var(--cuya-outline-variant)] p-2.5 text-center"
                  style={{ backgroundColor: cardBg }}
                >
                  <div className="tabular-nums text-[11px] font-bold" style={{ color: palette.accent }}>
                    0{i + 1}
                  </div>
                  <div className="mt-0.5 text-xs font-semibold text-[var(--cuya-on-surface)]">{label}</div>
                </div>
              ))}
            </div>
            <div className="flex items-center justify-between gap-3 rounded-xl border border-[var(--cuya-outline-variant)] px-3 py-2 text-xs" style={{ backgroundColor: cardBg }}>
              <span className="text-[var(--cuya-on-surface-variant)]">
                {id ? 'Gesekan Lingkungan:' : 'Environment Friction:'}
              </span>
              <div className="flex items-center gap-2 font-semibold">
                <span className="text-[var(--cuya-secondary)]">{id ? 'Kebiasaan Baik = Mudah' : 'Good = Low Friction'}</span>
                <span className="text-[var(--cuya-on-surface-variant)]">·</span>
                <span className="text-[var(--cuya-tertiary)]">{id ? 'Distraksi = +1 Langkah' : 'Distraction = +1 Step'}</span>
              </div>
            </div>
          </div>
        );
      }

      case 'lp_02': {
        return (
          <div className="space-y-2.5">
            <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
              <div className="rounded-xl border border-[var(--cuya-outline-variant)] p-3" style={{ backgroundColor: cardBg }}>
                <div className="text-[11px] font-bold text-[var(--cuya-tertiary)]">
                  {id ? 'Multitasking Tanpa Jeda' : 'Context Switching'}
                </div>
                <div className="mt-2 flex h-3 overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                  <div className="h-full w-4/5 bg-[var(--cuya-tertiary)]" />
                </div>
                <div className="mt-1.5 text-[11px] text-[var(--cuya-on-surface-variant)]">
                  {id ? 'Energi terkuras oleh gangguan berulang' : 'Rapid attention drain'}
                </div>
              </div>
              <div className="rounded-xl border p-3" style={{ borderColor: palette.accent, backgroundColor: cardBg }}>
                <div className="text-[11px] font-bold" style={{ color: palette.accent }}>
                  {id ? 'Blok Fokus + Pemulihan' : 'Focus Block + Recovery'}
                </div>
                <div className="mt-2 flex h-3 gap-1 overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                  <div className="h-full w-3/5 rounded-l-full" style={{ backgroundColor: palette.accent }} />
                  <div className="h-full w-2/5 rounded-r-full bg-[var(--cuya-secondary)]/55" />
                </div>
                <div className="mt-1.5 text-[11px] text-[var(--cuya-on-surface-variant)]">
                  {id ? 'Output tinggi + jeda pemulihan sadar' : 'Sustained output + reset'}
                </div>
              </div>
            </div>
          </div>
        );
      }

      case 'me_01': {
        return (
          <div className="space-y-2.5">
            <div className="flex h-4 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
              <div className="h-full w-[55%] bg-[var(--cuya-primary)]" title="Essentials" />
              <div className="h-full w-[25%] bg-[var(--cuya-secondary)]" title="Emergency Buffer" />
              <div className="h-full w-[20%] bg-[var(--cuya-tertiary)]" title="Intentional Choices" />
            </div>
            <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] font-semibold">
              <span className="text-[var(--cuya-primary)]">55% {id ? 'Kebutuhan Inti' : 'Essentials'}</span>
              <span className="text-[var(--cuya-secondary)]">25% {id ? 'Dana Penyangga' : 'Safety Buffer'}</span>
              <span className="text-[var(--cuya-tertiary)]">20% {id ? 'Pilihan Sadar & Peluang' : 'Opportunity & Growth'}</span>
            </div>
          </div>
        );
      }

      case 'me_02': {
        const steps = [
          { n: '1', name: id ? 'Wawancara Nyata' : 'User Interviews', cost: id ? 'Biaya Rp0' : '$0 Cost', risk: 'Low' },
          { n: '2', name: id ? 'Uji Pra-Pesan Kecil' : 'Micro Pilot Test', cost: id ? 'Skala Kecil' : 'Small Test', risk: 'Checked' },
          { n: '3', name: id ? 'Bangun Penuh' : 'Full Build', cost: id ? 'Tervalidasi' : 'Validated', risk: 'Earned' },
        ];
        return (
          <div className="grid grid-cols-3 gap-2">
            {steps.map((s) => (
              <div
                key={s.n}
                className="rounded-xl border border-[var(--cuya-outline-variant)] p-2.5"
                style={{ backgroundColor: cardBg }}
              >
                <div className="tabular-nums text-[11px] font-bold" style={{ color: palette.accent }}>
                  0{s.n} · {s.cost}
                </div>
                <div className="mt-1 text-xs font-bold leading-tight text-[var(--cuya-on-surface)]">{s.name}</div>
              </div>
            ))}
          </div>
        );
      }

      case 'st_01': {
        return (
          <svg viewBox="0 0 320 104" className="w-full rounded-xl" style={{ backgroundColor: surfaceBg }} aria-hidden="true">
            <rect x="96" y="8" width="128" height="28" rx="8" fill={palette.container} stroke={palette.accent} strokeWidth="1.8" />
            <text x="160" y="25" textAnchor="middle" fill={palette.onContainer} fontSize="10.5" fontWeight="700">
              {id ? 'Cuaca Panas (Faktor Ke-3)' : 'Hot Weather (Confounder)'}
            </text>
            <line x1="132" y1="36" x2="72" y2="64" stroke={palette.accent} strokeWidth="2" />
            <line x1="188" y1="36" x2="248" y2="64" stroke={palette.accent} strokeWidth="2" />
            <rect x="14" y="66" width="112" height="28" rx="8" fill={cardBg} stroke={palette.accent} strokeWidth="1.5" />
            <text x="70" y="83" textAnchor="middle" fill={strongText} fontSize="10" fontWeight="600">
              {id ? 'Penjualan Es Krim ↑' : 'Ice Cream Sales ↑'}
            </text>
            <rect x="194" y="66" width="112" height="28" rx="8" fill={cardBg} stroke={palette.accent} strokeWidth="1.5" />
            <text x="250" y="83" textAnchor="middle" fill={strongText} fontSize="10" fontWeight="600">
              {id ? 'Risiko Berenang ↑' : 'Swim Incidents ↑'}
            </text>
            <line x1="128" y1="80" x2="192" y2="80" stroke={warnAccent} strokeWidth="1.8" strokeDasharray="4 3" />
            <text x="160" y="75" textAnchor="middle" fill={warnAccent} fontSize="9.5" fontWeight="700">
              {id ? '≠ Sebab' : '≠ Cause'}
            </text>
          </svg>
        );
      }

      case 'st_02': {
        return (
          <div className="grid grid-cols-1 gap-2 sm:grid-cols-3">
            <div className="rounded-xl border border-[var(--cuya-outline-variant)] p-2.5 text-xs" style={{ backgroundColor: cardBg }}>
              <div className="font-bold" style={{ color: palette.accent }}>1. {id ? 'Prediksi Kata' : 'Next-Token Odds'}</div>
              <div className="mt-1 text-[var(--cuya-on-surface-variant)]">
                {id ? 'Menyusun kalimat mulus berbasis pola statistik.' : 'Generates fluent wording from probability.'}
              </div>
            </div>
            <div className="rounded-xl border border-[var(--cuya-outline-variant)] p-2.5 text-xs" style={{ backgroundColor: cardBg }}>
              <div className="font-bold text-[var(--cuya-tertiary)]">2. {id ? 'Celah Halusinasi' : 'Confidence Gap'}</div>
              <div className="mt-1 text-[var(--cuya-on-surface-variant)]">
                {id ? 'Tetap terdengar yakin saat angka/rujukan meleset.' : 'Fluent tone can mask invented citations.'}
              </div>
            </div>
            <div className="rounded-xl border p-2.5 text-xs" style={{ borderColor: palette.accent, backgroundColor: palette.container }}>
              <div className="font-bold" style={{ color: palette.onContainer }}>3. {id ? 'Gerbang Verifikasi' : 'Human Source Check'}</div>
              <div className="mt-1" style={{ color: palette.onContainer }}>
                {id ? 'Cek fakta ke sumber primer sebelum dipakai.' : 'Verify key claims against primary docs.'}
              </div>
            </div>
          </div>
        );
      }

      case 'wc_01': {
        return (
          <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
            <div className="rounded-xl border border-[var(--cuya-outline-variant)] p-3 text-xs" style={{ backgroundColor: cardBg }}>
              <div className="font-bold text-[var(--cuya-tertiary)]">
                {id ? 'Tanpa Aturan Bersama' : 'Unchecked Commons'}
              </div>
              <div className="mt-2 h-2.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                <div className="h-full w-1/5 bg-[var(--cuya-tertiary)]" />
              </div>
              <div className="mt-1.5 text-[var(--cuya-on-surface-variant)]">
                {id ? 'Ambil cepat → sumber daya cepat habis' : 'Overuse shrinks shared capacity'}
              </div>
            </div>
            <div className="rounded-xl border p-3 text-xs" style={{ borderColor: palette.accent, backgroundColor: cardBg }}>
              <div className="font-bold" style={{ color: palette.accent }}>
                {id ? 'Tata Kelola Ostrom' : 'Community Stewardship'}
              </div>
              <div className="mt-2 h-2.5 w-full overflow-hidden rounded-full bg-[var(--cuya-surface-variant)]">
                <div className="h-full w-5/6" style={{ backgroundColor: palette.accent }} />
              </div>
              <div className="mt-1.5 text-[var(--cuya-on-surface-variant)]">
                {id ? 'Batas jelas + umpan balik adil → lestari' : 'Clear norms + shared upkeep sustain access'}
              </div>
            </div>
          </div>
        );
      }

      case 'wc_02':
      default: {
        return (
          <svg viewBox="0 0 320 84" className="w-full rounded-xl" style={{ backgroundColor: surfaceBg }} aria-hidden="true">
            <rect x="12" y="24" width="84" height="36" rx="8" fill={cardBg} stroke={palette.accent} strokeWidth="1.6" />
            <text x="54" y="45" textAnchor="middle" fill={strongText} fontSize="10.5" fontWeight="700">{id ? 'Aturan Utama' : 'Policy Rule'}</text>
            <line x1="96" y1="42" x2="116" y2="42" stroke={palette.accent} strokeWidth="1.8" />
            <rect x="116" y="24" width="84" height="36" rx="8" fill={palette.container} stroke={palette.accent} strokeWidth="1.6" />
            <text x="158" y="45" textAnchor="middle" fill={palette.onContainer} fontSize="10.5" fontWeight="700">{id ? 'Respon Insentif' : 'Incentive Shift'}</text>
            <path d="M200 42 L222 24 M200 42 L222 60" stroke={palette.accent} strokeWidth="1.6" />
            <text x="226" y="26" fill={palette.accent} fontSize="9.5" fontWeight="700">{id ? 'Dampak Utama' : 'Target Effect'}</text>
            <text x="226" y="63" fill={warnAccent} fontSize="9.5" fontWeight="700">{id ? 'Dampak Ke-2' : 'Side Effect'}</text>
          </svg>
        );
      }
    }
  };

  return (
    <section
      className="rounded-2xl border border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface-tinted)] p-4 sm:p-5"
      aria-label={headerTitle}
    >
      <div className="mb-3 flex items-center justify-between gap-2">
        <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-[var(--cuya-primary)]">
          {lessonId.startsWith('di') ? <Eye size={14} /> : lessonId.startsWith('td') ? <Sparkles size={14} /> : <Layers size={14} />}
          <span>{headerTitle}</span>
        </div>
        <span className="text-[11px] font-medium text-[var(--cuya-on-surface-variant)]">
          {id ? 'Peta Interaktif' : 'Visual Explainer'}
        </span>
      </div>
      {renderContent()}
    </section>
  );
};
