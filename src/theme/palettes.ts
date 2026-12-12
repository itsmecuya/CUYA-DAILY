import type { GrowthPillar, LearningCategoryId } from '../types/learning';

export interface VisualPalette {
  accent: string;
  container: string;
  onContainer: string;
}

export function categoryVisualPalette(
  categoryId: LearningCategoryId | string,
  isDark: boolean,
): VisualPalette {
  switch (categoryId) {
    case 'digital_intelligence':
      return isDark
        ? { accent: '#38BDF8', container: '#0C3654', onContainer: '#D6EEFF' }
        : { accent: '#0284C7', container: '#E0F2FE', onContainer: '#075985' };
    case 'thinking_decision_making':
      return isDark
        ? { accent: '#60A5FA', container: '#132E5C', onContainer: '#DBEAFE' }
        : { accent: '#005B96', container: '#DCECFB', onContainer: '#003B66' };
    case 'life_personal_development':
      return isDark
        ? { accent: '#2DD4BF', container: '#114242', onContainer: '#CCFBF1' }
        : { accent: '#0E7490', container: '#D9F7F7', onContainer: '#155E75' };
    case 'money_entrepreneurship':
      return isDark
        ? { accent: '#FBBF24', container: '#4B300D', onContainer: '#FEF3C7' }
        : { accent: '#B45309', container: '#FEF3C7', onContainer: '#78350F' };
    case 'science_technology':
      return isDark
        ? { accent: '#818CF8', container: '#1E295E', onContainer: '#E0E7FF' }
        : { accent: '#1D4ED8', container: '#E0E7FF', onContainer: '#1E3A8A' };
    default:
      return isDark
        ? { accent: '#34D399', container: '#0E3F37', onContainer: '#D1FAE5' }
        : { accent: '#0F766E', container: '#D5F5EC', onContainer: '#115E59' };
  }
}

export function pillarVisualPalette(pillar: GrowthPillar, isDark: boolean): VisualPalette {
  switch (pillar) {
    case 'DISCOVER':
      return isDark
        ? { accent: '#38BDF8', container: '#0C3654', onContainer: '#D6EEFF' }
        : { accent: '#0284C7', container: '#E0F2FE', onContainer: '#075985' };
    case 'THINK':
      return isDark
        ? { accent: '#818CF8', container: '#1E295E', onContainer: '#E0E7FF' }
        : { accent: '#1D4ED8', container: '#E0E7FF', onContainer: '#1E3A8A' };
    case 'DECIDE':
      return isDark
        ? { accent: '#60A5FA', container: '#132E5C', onContainer: '#DBEAFE' }
        : { accent: '#005B96', container: '#DCECFB', onContainer: '#003B66' };
    case 'DO':
      return isDark
        ? { accent: '#FBBF24', container: '#4B300D', onContainer: '#FEF3C7' }
        : { accent: '#B45309', container: '#FEF3C7', onContainer: '#78350F' };
    case 'GROW':
      return isDark
        ? { accent: '#2DD4BF', container: '#114242', onContainer: '#CCFBF1' }
        : { accent: '#0E7490', container: '#D9F7F7', onContainer: '#155E75' };
  }
}
