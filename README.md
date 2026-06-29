# Expense Tracker

A small, modern **Android expense tracker** built with Jetpack Compose. Log what you
spend, see your month total update live, browse past months, and visualise where your
money goes — all stored locally on the device, no account or network required.

## Features

- **Add, edit & delete expenses** — amount, category, and an optional note.
- **Live monthly total** — the current month's spending is summed reactively as you add entries.
- **History** — completed months are rolled up into per-month summaries automatically once the calendar rolls over.
- **Insights** — a spend-by-category **donut chart** with a legend, plus a **month-over-month trend** bar chart for the last 6 months. Charts are drawn with Compose primitives (no third-party charting library).
- **Currency selector** — switch the displayed symbol between USD and INR; the choice is persisted.
- **Light & dark themes** — a custom gradient palette that stays legible in both modes.

## Tech stack

| Concern              | Choice                                            |
| -------------------- | ------------------------------------------------- |
| UI                   | Jetpack Compose + Material 3                      |
| Architecture         | MVVM, unidirectional state (`StateFlow`)          |
| Dependency injection | Hilt                                              |
| Persistence          | Room (expenses) + DataStore (currency preference) |
| Navigation           | Navigation-Compose                                |
| Async                | Kotlin Coroutines + Flow                          |

### Architecture notes

The codebase keeps the layers cleanly separated so the logic stays testable:

- The domain `Expense` model is decoupled from the Room `ExpenseEntity`, so the UI layer never depends on Room.
- ViewModels depend only on repository **interfaces** (`ExpenseRepository`, `SettingsRepository`) and carry no `android.*` dependencies, which is what makes them unit-testable on the plain JVM with in-memory fakes.
- All screen state is **derived** from a single Room `Flow`, so the list, history, and insights views can never drift out of sync with the underlying data.

```
app/src/main/java/com/example/expense_tracker/
├── data/            # Room DAO/entity/db, DataStore settings, repository impls
├── di/              # Hilt modules
├── model/           # Domain models (Expense, Currency, summaries, chart data)
├── ui/
│   ├── add/         # Add / edit expense form
│   ├── list/        # Current-month list + ViewModel
│   ├── history/     # Past-month summaries
│   ├── insights/    # Donut + trend charts
│   └── theme/       # Colors, gradient, typography
└── util/            # Month bucketing helpers
```

## Getting started

**Requirements:** Android Studio (recent stable), JDK 11+, Android SDK 35 (`minSdk` 24).

```bash
git clone https://github.com/Ameerkhankhan/expense_tracker.git
cd expense_tracker
./gradlew assembleDebug      # build the debug APK
./gradlew testDebugUnitTest  # run the unit tests
```

Or open the project in Android Studio and run the `app` configuration on an emulator or device.

## Tests

ViewModel logic is covered by JVM unit tests under `app/src/test/`, using fake
repositories (no Room, no Android, no mocking framework):

- `ExpenseViewModelTest` — add/edit/delete and current-month totals
- `HistoryViewModelTest` — past-month grouping and totals
- `InsightsViewModelTest` — category breakdown, fractions, and the 6-month trend window
