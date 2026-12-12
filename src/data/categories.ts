import type { CategoryMeta } from '../types/learning';

export const CORE_CATEGORIES: CategoryMeta[] = [
  {
    id: 'digital_intelligence',
    sortOrder: 1,
    iconKey: 'shield_search',
    accentHex: '#0284C7',
    localizations: {
      id: {
        title: 'Kecerdasan Digital',
        subtitle: 'Verifikasi informasi, privasi data, dan keamanan digital sehari-hari.',
      },
      en: {
        title: 'Digital Intelligence',
        subtitle: 'Information verification, data privacy, and everyday digital security.',
      },
    },
  },
  {
    id: 'thinking_decision_making',
    sortOrder: 2,
    iconKey: 'psychology',
    accentHex: '#005B96',
    localizations: {
      id: {
        title: 'Berpikir & Pengambilan Keputusan',
        subtitle: 'Model mental, penalaran logis, dan kesadaran terhadap bias kognitif.',
      },
      en: {
        title: 'Thinking & Decision Making',
        subtitle: 'Mental models, structured reasoning, and awareness of cognitive biases.',
      },
    },
  },
  {
    id: 'life_personal_development',
    sortOrder: 3,
    iconKey: 'self_improvement',
    accentHex: '#0E7490',
    localizations: {
      id: {
        title: 'Kehidupan & Pengembangan Diri',
        subtitle: 'Arsitektur kebiasaan, fokus, dan ketahanan energi mental jangka panjang.',
      },
      en: {
        title: 'Life & Personal Development',
        subtitle: 'Habit architecture, deliberate focus, and sustainable mental energy.',
      },
    },
  },
  {
    id: 'money_entrepreneurship',
    sortOrder: 4,
    iconKey: 'account_balance_wallet',
    accentHex: '#0369A1',
    localizations: {
      id: {
        title: 'Keuangan & Kewirausahaan',
        subtitle: 'Arus kas pribadi, biaya peluang, dan validasi masalah usaha.',
      },
      en: {
        title: 'Money & Entrepreneurship',
        subtitle: 'Personal cash flow, opportunity cost, and customer problem validation.',
      },
    },
  },
  {
    id: 'science_technology',
    sortOrder: 5,
    iconKey: 'science',
    accentHex: '#1D4ED8',
    localizations: {
      id: {
        title: 'Sains & Teknologi',
        subtitle: 'Literasi bukti ilmiah, kausalitas, dan pemahaman realistis tentang AI.',
      },
      en: {
        title: 'Science & Technology',
        subtitle: 'Scientific evidence literacy, causation, and realistic AI understanding.',
      },
    },
  },
  {
    id: 'world_civics_environment',
    sortOrder: 6,
    iconKey: 'public',
    accentHex: '#0F766E',
    localizations: {
      id: {
        title: 'Dunia, Kewargaan & Lingkungan',
        subtitle: 'Tata kelola sumber daya bersama, kebijakan publik, dan dampak sistemik.',
      },
      en: {
        title: 'World, Civics & Environment',
        subtitle: 'Shared resource governance, public policy incentives, and systemic effects.',
      },
    },
  },
];
