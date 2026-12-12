import assert from 'node:assert/strict';
import test from 'node:test';

import { ALL_LESSONS, CORE_CATEGORIES, getLessonRecord } from '../.tmp-test/data/catalog.js';
import {
  buildDailyMissions,
  comparisonForLesson,
  microExperiments,
  thinkExercises,
  visualDiscoveries,
} from '../.tmp-test/data/growthCatalog.js';
import {
  computeAchievements,
  computeHeatmapDays,
  computeRank,
  computeStreakSummary,
  pickMissionLesson,
} from '../.tmp-test/domain/metricsCalculator.js';
import {
  EnglishAppStrings,
  IndonesianAppStrings,
  fmt1,
  fmt2,
  fmt3,
} from '../.tmp-test/i18n/appStrings.js';
import {
  EnglishExperienceStrings,
  IndonesianExperienceStrings,
  rankTitle,
} from '../.tmp-test/i18n/experienceStrings.js';

function makeLessonSummaries(overrides = {}) {
  return ALL_LESSONS.map((l) => {
    const custom = overrides[l.id] ?? {};
    return {
      id: l.id,
      categoryId: l.categoryId,
      categoryTitle: l.categoryId,
      title: l.localizations.en.title,
      summaryIntro: l.localizations.en.summaryIntro,
      estimatedMinutes: l.estimatedMinutes,
      isCompleted: false,
      isBookmarked: false,
      bestQuizScore: null,
      totalQuizQuestions: l.quizQuestions.en.length,
      isDecisionLabCompleted: false,
      ...custom,
    };
  });
}

test('catalog preserves 6 categories and 12 complete bilingual lessons', () => {
  assert.equal(CORE_CATEGORIES.length, 6);
  assert.equal(ALL_LESSONS.length, 12);

  const categoryIds = new Set(CORE_CATEGORIES.map((c) => c.id));
  const seenIds = new Set();

  for (const lesson of ALL_LESSONS) {
    assert.ok(!seenIds.has(lesson.id), `Duplicate lesson id ${lesson.id}`);
    seenIds.add(lesson.id);
    assert.ok(categoryIds.has(lesson.categoryId), `Unknown category ${lesson.categoryId}`);
    assert.ok(lesson.estimatedMinutes > 0);

    for (const lang of ['id', 'en']) {
      const loc = lesson.localizations[lang];
      assert.ok(loc.title.trim().length > 0);
      assert.ok(loc.summaryIntro.trim().length > 0);
      assert.ok(loc.conceptSections.length > 0);
      assert.ok(loc.keyTakeaways.length > 0);
      assert.ok(loc.references.length > 0);
      assert.ok(loc.reflectionPrompt.trim().length > 0);

      const quiz = lesson.quizQuestions[lang];
      assert.ok(quiz.length > 0, `Missing quiz questions for ${lesson.id} (${lang})`);
      for (const q of quiz) {
        assert.ok(q.questionText.trim().length > 0);
        assert.ok(q.options.length >= 2);
        assert.ok(
          q.correctOptionIndex >= 0 && q.correctOptionIndex < q.options.length,
          `Invalid correctOptionIndex in ${lesson.id} (${lang})`,
        );
        assert.ok(q.explanationText.trim().length > 0);
      }

      const scenario = lesson.decisionScenario[lang];
      assert.ok(scenario.title.trim().length > 0);
      assert.ok(scenario.contextPrompt.trim().length > 0);
      assert.ok(scenario.reflectionQuestion.trim().length > 0);
      assert.ok(scenario.options.length >= 2);
      for (const opt of scenario.options) {
        assert.ok(opt.label.trim().length > 0);
        assert.ok(opt.rationaleAnalysis.trim().length > 0);
        assert.ok(opt.likelyConsequences.trim().length > 0);
        assert.ok(opt.alternativePerspective.trim().length > 0);
      }

      const comp = comparisonForLesson(lesson.id, lang);
      assert.ok(comp !== null, `Missing comparison spec for ${lesson.id} (${lang})`);
    }
  }
});

test('growth catalog entries map cleanly to lessons and build all 5 mission pillars', () => {
  for (const lang of ['id', 'en']) {
    const exps = microExperiments(lang);
    const thinks = thinkExercises(lang);
    const discs = visualDiscoveries(lang);

    assert.equal(exps.length, 12);
    assert.ok(thinks.length >= 6);
    assert.equal(discs.length, 6);

    for (const item of [...exps, ...thinks, ...discs]) {
      assert.ok(getLessonRecord(item.lessonId), `Invalid lessonId ${item.lessonId}`);
    }

    const missions = buildDailyMissions(makeLessonSummaries(), new Set(), lang, 100);
    assert.deepEqual(
      missions.map((m) => m.pillar),
      ['DO', 'THINK', 'DECIDE', 'DISCOVER', 'GROW'],
    );
  }
});

test('Indonesian and English localization tables have exact key parity and formatting helpers work', () => {
  const appIdKeys = Object.keys(IndonesianAppStrings).sort();
  const appEnKeys = Object.keys(EnglishAppStrings).sort();
  assert.deepEqual(appIdKeys, appEnKeys);
  for (const k of appIdKeys) {
    assert.ok(IndonesianAppStrings[k].trim().length > 0, `Empty id app string: ${k}`);
    assert.ok(EnglishAppStrings[k].trim().length > 0, `Empty en app string: ${k}`);
  }

  const expIdKeys = Object.keys(IndonesianExperienceStrings).sort();
  const expEnKeys = Object.keys(EnglishExperienceStrings).sort();
  assert.deepEqual(expIdKeys, expEnKeys);
  for (const k of expIdKeys) {
    assert.ok(IndonesianExperienceStrings[k].trim().length > 0, `Empty id exp string: ${k}`);
    assert.ok(EnglishExperienceStrings[k].trim().length > 0, `Empty en exp string: ${k}`);
  }

  assert.equal(fmt1('Target %d mnt/hari', 10), 'Target 10 mnt/hari');
  assert.equal(fmt1('Saved to %s', 'Digital Literacy'), 'Saved to Digital Literacy');
  assert.equal(
    fmt2(EnglishExperienceStrings.progressRankFormat, 2, rankTitle(EnglishExperienceStrings, 2)),
    'Stage 2 • Daily Builder',
  );
  assert.equal(
    fmt3(IndonesianAppStrings.challengeSummaryFormat, 3, 2, 12),
    '3/12 Cek Nalar • 2/12 Decision Lab',
  );
});

test('streak, heatmap, rank, achievements, and mission selector compute deterministic metrics', () => {
  const fixedNow = new Date(2026, 4, 15, 14, 0, 0).getTime();
  const dayMs = 24 * 60 * 60 * 1000;

  const emptyStreak = computeStreakSummary([], 'en', fixedNow);
  assert.equal(emptyStreak.currentStreakDays, 0);
  assert.equal(emptyStreak.longestStreakDays, 0);
  assert.equal(emptyStreak.activeDaysCount, 0);
  assert.equal(emptyStreak.isActiveToday, false);
  assert.equal(emptyStreak.weeklyDays.length, 7);

  const threeDayTimestamps = [fixedNow, fixedNow - dayMs, fixedNow - 2 * dayMs];
  const activeStreak = computeStreakSummary(threeDayTimestamps, 'id', fixedNow);
  assert.equal(activeStreak.currentStreakDays, 3);
  assert.equal(activeStreak.longestStreakDays, 3);
  assert.equal(activeStreak.activeDaysCount, 3);
  assert.equal(activeStreak.isActiveToday, true);

  const yesterdayOnlyStreak = computeStreakSummary([fixedNow - dayMs, fixedNow - 2 * dayMs], 'en', fixedNow);
  assert.equal(yesterdayOnlyStreak.currentStreakDays, 2);
  assert.equal(yesterdayOnlyStreak.isActiveToday, false);

  const heatmap = computeHeatmapDays(threeDayTimestamps, 28, fixedNow);
  assert.equal(heatmap.length, 28);
  assert.equal(heatmap[27].isToday, true);
  assert.equal(heatmap[27].activityCount, 1);

  assert.equal(computeRank(0, 12).level, 1);
  assert.equal(computeRank(2, 12).level, 2);
  assert.equal(computeRank(5, 12).level, 3);
  assert.equal(computeRank(9, 12).level, 4);
  assert.equal(computeRank(12, 12).level, 5);

  const emptyLessons = makeLessonSummaries();
  const lockedBadges = computeAchievements(emptyLessons, emptyStreak);
  assert.equal(lockedBadges.length, 6);
  assert.ok(lockedBadges.every((b) => !b.isUnlocked));

  const partialLessons = makeLessonSummaries({
    td_01: { bestQuizScore: 2, isDecisionLabCompleted: true },
  });
  const missionPick = pickMissionLesson(partialLessons);
  assert.ok(missionPick);
  assert.equal(missionPick.lesson.id, 'td_01');
  assert.equal(missionPick.isContinuing, true);

  const allCompleted = makeLessonSummaries(
    Object.fromEntries(
      ALL_LESSONS.map((l) => [
        l.id,
        {
          isCompleted: true,
          bestQuizScore: l.quizQuestions.en.length,
          isDecisionLabCompleted: true,
        },
      ]),
    ),
  );
  const unlockedBadges = computeAchievements(allCompleted, activeStreak);
  assert.ok(unlockedBadges.every((b) => b.isUnlocked));
});
