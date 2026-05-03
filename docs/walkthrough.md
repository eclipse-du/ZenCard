# ZenCard Android App — Walkthrough

## What Was Built

A complete Neumorphic Zen flashcard Android app with **forgetting curve algorithm**, 6 screens, swipe gestures, and CSV import.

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
