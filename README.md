# CUYA DAILY (Android)

Offline-first bilingual (**Bahasa Indonesia / English**) Everyday Growth Platform built natively for Android with **Kotlin** and **Jetpack Compose**.

## Features

- **5-Pillar Growth Loop**: Discover, Think, Decide, Do, and Grow across 6 life & intelligence categories and 12 offline bilingual lessons.
- **Interactive Lesson Flow**: Read curated concepts with visual comparisons, take quizzes, run real-world Decision Lab scenarios, log reasoning drivers, and save personal reflections.
- **Challenge Hub**: Daily micro-experiments, thinking exercises, and decision simulations filterable by pillar.
- **Progress & Insights**: Local streak tracking, pillar mastery metrics, completion stats, and recent activity history.
- **Bilingual & Customizable**: Instant Indonesian/English switching, Light/Dark/System themes, adjustable reader font scale, daily goal targets, and focus category selection.
- **100% Offline-First Privacy**: Zero network permissions required. All progress, bookmarks, reflections, and preferences are persisted locally with Jetpack DataStore Preferences and `kotlinx.serialization`.

## Tech Stack

- **Language**: Kotlin 2.2
- **UI**: Jetpack Compose + Material 3 (Edge-to-Edge)
- **State & Persistence**: `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, Jetpack DataStore Preferences
- **Serialization & Data**: `kotlinx.serialization` loading bundled JSON packs from `app/src/main/assets/lessons/`
- **Typography**: Bundled Outfit, Plus Jakarta Sans, and Lora fonts (`app/src/main/res/font/`)
