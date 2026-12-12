import React, { useCallback, useEffect, useState } from 'react';
import {
  Bookmark,
  Compass,
  Flame,
  Home,
  Settings,
  TrendingUp,
  User,
} from 'lucide-react';
import { BookmarksScreen } from './screens/BookmarksScreen';
import { ChallengeScreen } from './screens/ChallengeScreen';
import { HomeScreen, type ChallengeFocus } from './screens/HomeScreen';
import { LearnScreen } from './screens/LearnScreen';
import { LessonDetailScreen } from './screens/LessonDetailScreen';
import { OnboardingScreen } from './screens/OnboardingScreen';
import { ProfileScreen } from './screens/ProfileScreen';
import { ProgressScreen } from './screens/ProgressScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { useCuya } from './store/cuyaStore';
import type { LearningCategoryId, LessonStage } from './types/learning';

type TabId = 'home' | 'learn' | 'challenge' | 'progress' | 'profile';

type RouteState =
  | { view: 'tab'; tab: TabId }
  | { view: 'bookmarks' }
  | { view: 'settings' }
  | { view: 'lesson'; lessonId: string; initialStage: LessonStage };

export const App: React.FC = () => {
  const { preferences, strings, bookmarkCount } = useCuya();

  const [route, setRoute] = useState<RouteState>({ view: 'tab', tab: 'home' });
  const [returnTab, setReturnTab] = useState<TabId>('home');
  const [learnCategory, setLearnCategory] = useState<LearningCategoryId | null>(null);
  const [challengeFocus, setChallengeFocus] = useState<ChallengeFocus>('ALL');
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    if (!notice) return;
    const timer = window.setTimeout(() => setNotice(null), 3200);
    return () => window.clearTimeout(timer);
  }, [notice]);

  const showNotice = useCallback((msg: string) => {
    setNotice(msg);
  }, []);

  const currentTab: TabId = route.view === 'tab' ? route.tab : returnTab;

  const navigateTab = useCallback((tab: TabId) => {
    setReturnTab(tab);
    setRoute({ view: 'tab', tab });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);

  const openLesson = useCallback(
    (lessonId: string, initialStage: LessonStage = 'LEARN') => {
      if (route.view === 'tab') {
        setReturnTab(route.tab);
      }
      setRoute({ view: 'lesson', lessonId, initialStage });
      window.scrollTo({ top: 0, behavior: 'smooth' });
    },
    [route],
  );

  const openLearn = useCallback((categoryId: LearningCategoryId | null = null) => {
    setLearnCategory(categoryId);
    setReturnTab('learn');
    setRoute({ view: 'tab', tab: 'learn' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);

  const openChallenge = useCallback((focus: ChallengeFocus = 'ALL') => {
    setChallengeFocus(focus);
    setReturnTab('challenge');
    setRoute({ view: 'tab', tab: 'challenge' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);

  const openBookmarks = useCallback(() => {
    if (route.view === 'tab') {
      setReturnTab(route.tab);
    }
    setRoute({ view: 'bookmarks' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [route]);

  const openSettings = useCallback(() => {
    if (route.view === 'tab') {
      setReturnTab(route.tab);
    }
    setRoute({ view: 'settings' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [route]);

  const goBackToTab = useCallback(() => {
    setRoute({ view: 'tab', tab: returnTab });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [returnTab]);

  if (!preferences.onboardingCompleted) {
    return <OnboardingScreen />;
  }

  const tabs: { id: TabId; label: string; icon: React.ReactNode }[] = [
    { id: 'home', label: strings.navHome, icon: <Home size={18} /> },
    { id: 'learn', label: strings.navLearn, icon: <Compass size={18} /> },
    { id: 'challenge', label: strings.navChallenge, icon: <Flame size={18} /> },
    { id: 'progress', label: strings.navProgress, icon: <TrendingUp size={18} /> },
    { id: 'profile', label: strings.navProfile, icon: <User size={18} /> },
  ];

  const isTopLevelTab = route.view === 'tab';

  return (
    <div className="flex min-h-screen flex-col bg-[var(--cuya-bg)] text-[var(--cuya-on-surface)]">
      {/* Desktop Top Navigation Bar */}
      <header className="sticky top-0 z-30 hidden border-b border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)]/95 backdrop-blur-sm md:block">
        <div className="mx-auto flex h-16 max-w-5xl items-center justify-between gap-4 px-6">
          <button
            type="button"
            onClick={() => navigateTab('home')}
            className="flex shrink-0 items-center gap-2.5 text-left"
          >
            <div className="cuya-hero-gradient flex h-9 w-9 items-center justify-center rounded-xl text-white shadow-xs">
              <Compass size={18} />
            </div>
            <div>
              <div className="font-display text-sm font-bold tracking-wide text-[var(--cuya-on-surface)]">
                {strings.appName}
              </div>
              <div className="text-[11px] text-[var(--cuya-on-surface-variant)]">
                {strings.tagline}
              </div>
            </div>
          </button>

          <nav className="flex items-center gap-1" aria-label="Primary navigation">
            {tabs.map((tab) => {
              const active = route.view === 'tab' && currentTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => navigateTab(tab.id)}
                  className={`inline-flex items-center gap-2 whitespace-nowrap rounded-xl px-3.5 py-2 text-xs font-semibold transition ${
                    active
                      ? 'bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                      : 'text-[var(--cuya-on-surface-variant)] hover:bg-[var(--cuya-surface-variant)] hover:text-[var(--cuya-on-surface)]'
                  }`}
                >
                  {tab.icon}
                  <span>{tab.label}</span>
                </button>
              );
            })}
          </nav>

          <div className="flex shrink-0 items-center gap-2">
            <button
              type="button"
              onClick={openBookmarks}
              aria-label={strings.homeBookmarksCd}
              title={strings.homeBookmarksCd}
              className={`inline-flex h-9 items-center gap-1.5 rounded-xl border px-3 text-xs font-semibold transition ${
                route.view === 'bookmarks'
                  ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                  : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] hover:border-[var(--cuya-primary)]/40'
              }`}
            >
              <Bookmark size={15} className="text-[var(--cuya-primary)]" />
              <span className="tabular-nums">{bookmarkCount}</span>
            </button>
            <button
              type="button"
              onClick={openSettings}
              aria-label={strings.homeSettingsCd}
              title={strings.homeSettingsCd}
              className={`inline-flex h-9 w-9 items-center justify-center rounded-xl border transition ${
                route.view === 'settings'
                  ? 'border-[var(--cuya-primary)] bg-[var(--cuya-primary-container)] text-[var(--cuya-on-primary-container)]'
                  : 'border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)] text-[var(--cuya-on-surface)] hover:border-[var(--cuya-primary)]/40'
              }`}
            >
              <Settings size={16} />
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Container */}
      <main
        className={`mx-auto w-full max-w-5xl flex-1 px-4 pt-5 sm:px-6 ${
          isTopLevelTab ? 'pb-24 md:pb-10' : 'pb-10'
        }`}
      >
        {route.view === 'tab' && route.tab === 'home' && (
          <HomeScreen
            onOpenLesson={openLesson}
            onOpenLearn={openLearn}
            onOpenChallenge={openChallenge}
            onOpenBookmarks={openBookmarks}
            onOpenSettings={openSettings}
            onOpenProgress={() => navigateTab('progress')}
          />
        )}

        {route.view === 'tab' && route.tab === 'learn' && (
          <LearnScreen
            selectedCategoryId={learnCategory}
            onSelectCategory={setLearnCategory}
            onOpenLesson={openLesson}
          />
        )}

        {route.view === 'tab' && route.tab === 'challenge' && (
          <ChallengeScreen
            focus={challengeFocus}
            onChangeFocus={setChallengeFocus}
            onOpenLesson={openLesson}
          />
        )}

        {route.view === 'tab' && route.tab === 'progress' && (
          <ProgressScreen
            onOpenLesson={openLesson}
            onOpenLearn={(catId) => openLearn(catId)}
            onShowNotice={showNotice}
          />
        )}

        {route.view === 'tab' && route.tab === 'profile' && (
          <ProfileScreen
            onOpenBookmarks={openBookmarks}
            onOpenProgress={() => navigateTab('progress')}
            onOpenSettings={openSettings}
            onShowNotice={showNotice}
          />
        )}

        {route.view === 'bookmarks' && (
          <BookmarksScreen
            onBack={goBackToTab}
            onOpenLesson={openLesson}
            onOpenLearn={() => openLearn(null)}
          />
        )}

        {route.view === 'settings' && (
          <SettingsScreen onBack={goBackToTab} onShowNotice={showNotice} />
        )}

        {route.view === 'lesson' && (
          <LessonDetailScreen
            lessonId={route.lessonId}
            initialStage={route.initialStage}
            onBack={goBackToTab}
            onShowNotice={showNotice}
          />
        )}
      </main>

      {/* Mobile Bottom Navigation Bar */}
      {isTopLevelTab && (
        <nav
          aria-label="Mobile navigation"
          className="fixed inset-x-0 bottom-0 z-30 border-t border-[var(--cuya-outline-variant)] bg-[var(--cuya-surface)]/95 backdrop-blur-sm md:hidden"
        >
          <div className="mx-auto grid h-16 max-w-lg grid-cols-5">
            {tabs.map((tab) => {
              const active = currentTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => navigateTab(tab.id)}
                  className={`flex flex-col items-center justify-center gap-1 text-[11px] font-semibold transition ${
                    active
                      ? 'text-[var(--cuya-primary)]'
                      : 'text-[var(--cuya-on-surface-variant)]'
                  }`}
                >
                  <span
                    className={`flex h-7 w-12 items-center justify-center rounded-full transition ${
                      active ? 'bg-[var(--cuya-primary-container)]' : ''
                    }`}
                  >
                    {tab.icon}
                  </span>
                  <span className="truncate">{tab.label}</span>
                </button>
              );
            })}
          </div>
        </nav>
      )}

      {/* Toast Notification */}
      {notice && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-20 left-1/2 z-50 -translate-x-1/2 rounded-2xl bg-[var(--cuya-on-surface)] px-4 py-2.5 text-xs font-semibold text-[var(--cuya-surface)] shadow-lg md:bottom-6"
        >
          {notice}
        </div>
      )}
    </div>
  );
};
