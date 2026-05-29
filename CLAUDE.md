# Marble Solitaire Android App

## Project Overview
Single-player marble solitaire game for Android using Kotlin + Jetpack Compose.

## Tech Stack
- Language: Kotlin 1.9.23
- UI: Jetpack Compose (Material 3), Compose BOM 2024.02.00, compiler ext 1.5.11
- Architecture: MVVM + StateFlow
- Build: AGP 8.4.0, Gradle 8.7, JDK 17
- Min SDK: 26 (Android 8.0) · Target/Compile SDK: 34
- Package / namespace: `com.marblesolitaire`

## Build & Test (from project root)
- Build debug APK: `./gradlew :app:assembleDebug`
- Run unit tests:  `./gradlew test`
- Dependency versions live in `gradle/libs.versions.toml` (version catalog).
- `local.properties` (git-ignored) points at the Android SDK.

## Coding Standards
- Use `data class` for models
- All UI state via `StateFlow` in ViewModel
- No XML layouts — Compose only (XML is window theme + resources only)
- Use `remember` and `derivedStateOf` for local UI state
- Animations via `animateFloatAsState` / `AnimatedVisibility`

## Board Representation
- 7x7 grid (`Array<Array<CellState>>`), cross-shaped layout
- Invalid cells: 2x2 blocks at each corner
- Start: all filled except center (3,3)
- Cell states: MARBLE, EMPTY, INVALID
- NOTE: `Board` overrides `equals`/`hashCode` (content-based) — array identity is not used.

## Key Rules
- A move is valid if: source has marble, middle has marble, destination is empty
- Jump is horizontal or vertical only (no diagonal)
- On jump: source→empty, middle→empty, destination→marble
- Game ends when no valid moves remain

## Features
- Undo stack (unlimited)
- BFS hint engine (looks 3 moves ahead, with visited de-dup, runs off main thread)
- Move counter + elapsed timer
- Marble slide + pop animations
- Win detection: 1 marble remaining

## Source Layout
- `data/model/`      — Board, Cell, CellState, Move
- `data/repository/` — GameRepository (DataStore)
- `domain/`          — GameEngine, MoveValidator, HintEngine
- `viewmodel/`       — GameViewModel, GameUiState
- `ui/screen/`       — GameScreen, ResultScreen
- `ui/components/`    — BoardGrid, MarbleCell, GameControls, StatsBar
- `ui/theme/`        — Color, Theme, Type

See `IMPLEMENTATION_PLAN.md` for the phased task list (T1–T18).
