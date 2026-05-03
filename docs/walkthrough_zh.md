# ZenCard Android App — Walkthrough

## What Was Built

A complete Neumorphic Zen flashcard Android app with **forgetting curve algorithm**, 6 screens, swipe gestures, and CSV import.

### Sprint 2 Updates (Details UI & Limits Lifted)
- **Unlimited Content**: The custom character limit (previously 15 chars) on the A-Face has been removed. The text now organically scales or wraps.
- **CardDetailSheet**: Replaced the cumbersome B-face tap-to-paginate feature with a clear "Details" button. Tapping it opens a full-screen, scrollable bottom sheet to comfortably digest long-form text (e.g., from `theories.csv`). 
- **Inherited Auto-Skip**: The `CardDetailSheet` inherits the 40-second auto-skip timer. If the user stops scrolling or reading for 40 seconds, the sheet automatically dismisses itself and triggers the next card.
- **Data Seeding**: The Database version was bumped to trigger a destructive migration, automatically clearing out developer placeholder data and seeding the real production `theories.csv` content.

### Architecture

```
com.zencard.app/
├── data/                    # Data Layer
│   ├── CardEntity.kt        # Room entity with tau, favorites, soft-delete
│   ├── CardDao.kt           # 15+ queries (active, favorites, trash, search, tags)
│   ├── AppDatabase.kt       # Room DB singleton
│   ├── CardRepository.kt    # Business logic + forgetting curve P = 1 - e^(-t/τ)
│   └── CsvParser.kt         # "/" delimiter parser with per-row error handling
├── ui/
│   ├── theme/
│   │   ├── Color.kt          # Oatmeal, Sage, Coral, Gold, Dark palette
│   │   ├── Type.kt           # Heading/Body typography
│   │   └── Theme.kt          # Light/Dark schemes + neumorphic shadow modifiers
│   ├── ZenCardViewModel.kt   # Deck flow state, weighted random card selection
│   ├── LibraryViewModel.kt   # CRUD, CSV import, tag management
│   ├── ThemeViewModel.kt     # DataStore Day/Night persistence
│   └── screens/
│       ├── DeckFlowScreen.kt  # 3D flip, swipe L/R, tag dropdown, Again/Edit
│       ├── CardEditSheet.kt   # Modal with char counters + validation
│       ├── LibraryHubScreen.kt# 2x2 grid + Day/Night toggle
│       ├── CardListScreen.kt  # All Cards + Favorites with search/filter
│       ├── TrashScreen.kt     # Restore + 7-day auto-purge
│       └── CsvImportScreen.kt # File picker + preview + error display
└── MainActivity.kt           # Navigation Compose wiring all screens
```

### Key Algorithm: Forgetting Curve

```
P = 1 - e^(-t/τ)    # Probability card needs review
τ initial = 86400s (1 day)
"Again" → τ × 0.5   # Show sooner
Normal  → τ × 1.5   # Show later
Never seen → P = 1.0 # Highest priority
```

Weighted random selection picks cards proportionally to P.

Weighted random selection picks cards proportionally to P.

### Key UX: Swipe Gestures & Auto-Skip
*   **Gestures:** Left (Delete), Right (Hide 7 Days), Up (Skip).
*   **Visual Feedback:** 3 static background icons. Active swipe direction highlights its icon (115% scale + color), while others fade (85% scale + stone grey), preventing diagonal confusion.
*   **B-Face Layout:** Split into static Header/Footer and a scrolling body. This ensures vertical swiping at the top/bottom margins correctly triggers the "Skip" action rather than getting trapped by text scrolling.
*   **Auto-Skip Timer:** 40s of complete inactivity triggers an auto-skip. At 10s, a coral progress bar appears and burns down for 30s. At 40s, a PPT-like dissolve (fade+zoom out) animation plays before loading the next card. Any touch/scroll resets the timer.

## Build Verification

| Step | Result |
|------|--------|
| `processDebugResources` | ✅ Passed |
| `kspDebugKotlin` (Room) | ✅ Passed |
| `compileDebugKotlin` | ✅ 3 warnings (unused params) |
| `assembleDebug` | ✅ **BUILD SUCCESSFUL** (1m 11s) |

## Files Created

| Category | Count | Key Files |
|----------|-------|-----------|
| Gradle/Config | 6 | `build.gradle.kts`, `settings.gradle.kts`, manifest |
| Data Layer | 5 | Entity, DAO, DB, Repository, CsvParser |
| Theme | 3 | Color, Type, Theme (with neumorphic modifiers) |
| ViewModels | 3 | ZenCard, Library, Theme |
| Screens | 6 | DeckFlow, CardEdit, LibraryHub, CardList, Trash, CsvImport |
| Entry Point | 1 | MainActivity with Navigation |
| **Total** | **24** | |

## Project Location

- **Source**: `d:\du\code\ai_generated\ZenCard\`
- **APK**: `app\build\outputs\apk\debug\app-debug.apk`
- **Plan**: `docs\plans\2026-02-26-zencard-android.md`
