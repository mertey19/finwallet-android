# FinWallet — Expense Tracker (Android)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blueviolet.svg)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84.svg)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-0A66C2.svg)](#architecture)
[![License](https://img.shields.io/badge/License-MIT-informational.svg)](#license)

FinWallet is a production-grade Android expense tracking app that combines manual expense logging with on-device receipt OCR, smart parsing, and actionable spending analytics.

Built for portfolio-level quality with a modern Compose UI, offline-first local persistence, and robust architecture.

## Features

- **Manual expenses** — amount (minor units), category, merchant, note, date, and payment type (cash, card, digital wallet, bank transfer, other).
- **Receipt scanning** — CameraX capture or gallery image, ML Kit Text Recognition, heuristic parsing for merchant/total/date/tax, review screen before save, and graceful handling of low-quality captures.
- **Persistence** — Room database for expenses and seeded categories; DataStore for currency, theme, notification toggles, parsing preferences.
- **Analytics** — current vs previous month, category share (progress visualization), daily spending line chart (Canvas), filters on history.
- **Reminders** — WorkManager periodic work with user-visible notifications (weekly review, optional daily logging nudge), gated by master notification toggle.
- **UX** — Material 3, dynamic color on Android 12+, dark/light/system theme, bottom navigation for core areas, type-safe Navigation with Kotlin Serialization.

## Architecture

- **MVVM + UDF** — composables render state; `ViewModel`s expose `StateFlow` UI state; user events flow up; no business logic in UI beyond wiring.
- **Layers** — `ui` (Compose, theme, navigation), `domain` (models, validation, repository contracts), `data` (Room, DataStore, OCR, repository implementations), `di` (Hilt modules), `work` (WorkManager).
- **Repository pattern** — `ExpenseRepository` abstracts Room and joins category names for display-friendly models.
- **Parsing** — `ReceiptParser` is a dedicated, testable component so rules/ML can evolve without touching UI or OCR plumbing.
- **OCR handoff** — `OcrDraftStore` passes a one-shot draft from scan confirmation into the add screen (in-memory; process death clears it—by design for simplicity).

### Why these choices

- **Compose + Material 3** delivers a modern, themeable UI suitable for portfolio screenshots.
- **Room + DataStore** matches Google’s recommended split: structured relational data vs lightweight preferences.
- **Hilt** keeps constructor-injected dependencies consistent across ViewModels, workers, and services.
- **WorkManager** aligns with background policy: periodic reminders without abusing exact alarms or foreground services.

## Stack

| Area | Technology |
|------|------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| DI | Dagger Hilt |
| Async | Coroutines, StateFlow |
| Navigation | Navigation Compose + Kotlin Serialization (type-safe routes) |
| DB | Room |
| Preferences | DataStore |
| OCR | ML Kit Text Recognition (Latin) |
| Camera | CameraX |
| Background | WorkManager + Hilt Worker |
| Logging | Timber (debug) |

## OCR flow

1. User captures or picks an image.
2. ML Kit extracts full text on-device (`TextRecognitionService`).
3. `assessOcrQuality` flags sparse text / few lines for user messaging.
4. `ReceiptParser` applies regex/heuristics for totals, tax lines, dates, merchant header.
5. Review screen shows parsed fields + notes; user taps **Continue** → draft stored → **Add expense** opens with editable values and OCR text attached on save.

## Screens

| Screen | Role |
|--------|------|
| Dashboard | Month summary, vs previous month, recent transactions, entry points |
| Add expense | Validated form, category chips, payment type chips |
| Scan receipt | Camera preview, capture/gallery, OCR review |
| History | Date presets, category/payment filters, list |
| Analytics | Month totals, category share, daily line chart |
| Settings | Currency, theme, notifications, parsing options |
| Detail | Edit/delete existing expense |

## Setup

1. **Prerequisites** — Android Studio Ladybug+ (or compatible), **JDK 17+** (AGP 8.7 requires JVM 11+; JDK 17 recommended), Android SDK with API **35** installed.
2. Clone or copy this project and open the root `ExpenseTrackerPro` folder in Android Studio.
3. Ensure `local.properties` contains `sdk.dir=...` (Android Studio creates this automatically).
4. Sync Gradle, select a device/emulator (API 26+), run **`app`**.

### Command line

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Use a JDK 17 `JAVA_HOME` when running Gradle from the terminal.

## Tests

- **Unit** — `ExpenseValidator`, `ReceiptParser`, Room DAO (Robolectric in-memory), repository integration (Robolectric).
- **Android instrumented** — `HiltTestRunner` is wired for on-device tests; extend with `@HiltAndroidTest` as you grow coverage.

Run unit tests: `./gradlew testDebugUnitTest`.

## Screenshots

Add your own under `docs/screenshots/` (not included by default). Recommended captures: Dashboard, Scan review, Analytics, Settings (light + dark).

## Known limitations

- **OCR accuracy** depends on print quality, glare, and layout; parsing uses heuristics—not accounting-grade extraction.
- **Draft handoff** is in-memory only (not persisted across process death).
- **WorkManager** periodic intervals are inexact; exact-time reminders would need additional scheduling UX and platform constraints.
- **Currency display** uses `NumberFormat` with ISO codes; FX conversion is out of scope (single reporting currency per session via settings).

## Roadmap

- Optional cloud backup (encrypted) behind explicit opt-in.
- Richer merchant learning (on-device) and user-corrected training loop.
- Budgets per category with alerts.
- Export (CSV/OFX) and multi-currency reporting rules.

## License

This sample is provided as-is for portfolio and learning use; attach your preferred license when publishing.
