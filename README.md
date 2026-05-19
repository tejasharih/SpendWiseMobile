# SpendWise Mobile

SpendWise Mobile is a native Android personal finance app designed as a production-style portfolio project. The app turns messy real-world transaction data into a clean mobile financial cockpit: cash flow, budget health, recurring bills, transfer-aware ledgers, and intelligent spending insights.

This project is intentionally Android-first. It is built to show Kotlin, Jetpack Compose, app architecture, reactive UI state, financial domain modeling, and a roadmap toward offline-first persistence.

## Why This Project Exists

Most student finance projects stop at charts over hardcoded data. SpendWise is scoped like a real mobile product:

- unify checking, credit card, and peer-to-peer transaction streams
- avoid double-counting transfers and credit card payments
- surface budget risk before the end of the month
- model recurring bills separately from one-off spending
- keep the UI glanceable and useful on a phone
- provide a clean architecture that can grow into Room, DataStore, WorkManager, and sync

## Current Build

The first version includes:

- Native Kotlin Android app
- Jetpack Compose Material 3 UI
- ViewModel-driven state
- Repository layer with seeded financial data
- Domain models for transactions, budgets, recurring bills, money, categories, and insights
- Transfer-aware transaction treatment
- Budget progress and risk ranking
- Cash-flow and savings-rate calculations
- Recurring bill dashboard
- Functional bottom navigation across overview, ledger, budgets, and insights
- CSV transaction parser that handles quoted merchant names
- Merchant classifier, transfer matcher, and safe-to-spend forecast engine
- Interactive Discover import preview that updates the in-memory ledger
- Safe-to-spend guardrail after upcoming bills and savings targets
- Room-ready entities, DAO, database contract, and domain mappers
- DataStore preferences repository for savings targets and privacy settings
- WorkManager weekly review worker scaffold
- Unit tests for import parsing and transfer matching

## Planned Production Features

The next milestones are designed to make the project deeper and more resume-worthy:

1. Offline-first persistence
   - Room entities and DAOs for transactions, budgets, accounts, import batches, and merchant rules
   - database migrations
   - repository tests around ledger correctness

2. Import and normalization pipeline
   - CSV import for bank, credit card, and Venmo-like exports
   - merchant cleanup rules
   - duplicate detection
   - transfer matching between accounts

3. Budget intelligence
   - month-to-date pacing
   - recurring expense forecasting
   - category anomaly detection
   - "safe to spend" calculation

4. Android platform depth
   - DataStore settings
   - WorkManager reminders for recurring bills and weekly reviews
   - notification permission flow
   - optional home-screen widget for cash flow and budget risk

5. Testing and quality
   - unit tests for money math, transfer matching, and forecasting
   - ViewModel tests with fake repositories
   - Compose UI tests for dashboard states
   - CI workflow for lint and unit tests

## Architecture

```text
app/
  data/
    FinanceRepository.kt       seeded repository, later Room-backed
    local/                     Room entities, DAO, database, mappers
    settings/                  DataStore-backed user preferences
  domain/
    Models.kt                  finance domain types and UI state
    LedgerEngine.kt            CSV parsing, merchant rules, transfer matching
  ui/
    SpendWiseApp.kt            Compose dashboard surfaces
    SpendWiseViewModel.kt      reactive state holder
    theme/
      Theme.kt                 Material 3 color system
  worker/
    WeeklyReviewWorker.kt      WorkManager review reminder scaffold
```

The target architecture is:

```text
CSV/API imports -> Normalizers -> Transfer matcher -> Room database -> Repository -> ViewModel -> Compose UI
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for a fuller breakdown of the app layers and next engineering milestones.

## CI

The repository includes a GitHub Actions workflow that runs unit tests and builds the debug APK on pushes and pull requests to `main`.

## Resume Bullets

Possible resume version:

- Built SpendWise Mobile, a native Android personal finance app in Kotlin and Jetpack Compose with ViewModel-driven state, interactive CSV import preview, transfer-aware ledgers, budget risk ranking, recurring bills, and safe-to-spend forecasting.
- Added Room-ready persistence models, DataStore settings, WorkManager review scheduling, merchant classification, transfer matching, and unit-tested financial logic to demonstrate production Android engineering depth.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Android Architecture Components
- Coroutines / Flow
- Room
- DataStore
- WorkManager
- JUnit
- Planned: fully wired Room database runtime, Android file picker import, Compose UI tests

## Status

This repo is in active development. The first milestone focuses on product shape, app architecture, and a polished Android UI. The next milestone will replace seeded data with Room-backed persistence and importable transaction data.
