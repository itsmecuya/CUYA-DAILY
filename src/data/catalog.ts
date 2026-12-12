import { CORE_CATEGORIES } from './categories';
import { DIGITAL_AND_THINKING_LESSONS } from './packs/digitalAndThinking';
import { LIFE_AND_MONEY_LESSONS } from './packs/lifeAndMoney';
import { SCIENCE_AND_WORLD_LESSONS } from './packs/scienceAndWorld';
import type { CategoryMeta, LessonRecord } from '../types/learning';

export { CORE_CATEGORIES };

export const ALL_LESSONS: LessonRecord[] = [
  ...DIGITAL_AND_THINKING_LESSONS,
  ...LIFE_AND_MONEY_LESSONS,
  ...SCIENCE_AND_WORLD_LESSONS,
];

export function getCategoryMeta(categoryId: string): CategoryMeta | undefined {
  return CORE_CATEGORIES.find((c) => c.id === categoryId);
}

export function getLessonRecord(lessonId: string): LessonRecord | undefined {
  return ALL_LESSONS.find((l) => l.id === lessonId);
}
