# SpendWise Architecture

SpendWise is organized around a small Android architecture that can grow from seeded demo data into a real offline-first finance app.

## Layers

```text
Compose UI -> ViewModel -> Repository -> Domain engines -> Local storage
```

## UI

`SpendWiseApp.kt` contains the primary Compose surfaces:

- overview dashboard
- transaction ledger
- budget health
- recurring bills
- insights
- CSV import preview action

The UI observes a single `SpendWiseState` from `SpendWiseViewModel`, which keeps rendering predictable and easy to test.

## Domain

`Models.kt` defines the finance vocabulary:

- transactions
- budgets
- recurring bills
- category spend
- insights
- money values in cents

`LedgerEngine.kt` owns the finance logic:

- CSV parsing
- merchant classification
- transfer matching
- safe-to-spend forecasting

This keeps financial correctness out of the UI layer.

## Data

`FinanceRepository.kt` currently provides seeded data and the interactive import preview. The repository is intentionally shaped so it can be swapped to Room-backed persistence without changing the UI.

`data/local` contains the Room-ready schema:

- `TransactionEntity`
- `BudgetEntity`
- `RecurringBillEntity`
- `ImportBatchEntity`
- `SpendWiseDao`
- `SpendWiseDatabase`

`data/settings` contains a DataStore-backed preferences repository for savings target and privacy settings.

## Background Work

`WeeklyReviewWorker.kt` is the WorkManager entry point for future weekly spending-review reminders.

## Next Engineering Milestones

1. Wire Room as the live transaction source.
2. Add Android file picker import for real CSV files.
3. Persist import batches and duplicate-detection metadata.
4. Add manual transaction creation and category editing.
5. Add Compose UI tests for dashboard and import states.
