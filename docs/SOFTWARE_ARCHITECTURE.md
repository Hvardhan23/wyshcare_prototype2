# Software Architecture

## Overview

WyshCare Mobile uses **Clean Architecture** with **MVVM** in the presentation layer, split into Gradle modules. Dependencies point inward: UI → domain ← data. The domain layer knows nothing about Android, Room or Bluetooth.

```
┌──────────────────────────────────────────────────────────────┐
│ Presentation (app, later feature/*)                          │
│   Compose screens  ◀── UiState (StateFlow) ──  ViewModels    │
│                    ── UI events ──▶                          │
└──────────────────────────────┬───────────────────────────────┘
                               │ calls use cases
┌──────────────────────────────▼───────────────────────────────┐
│ Domain (core:domain, core:model) – pure Kotlin               │
│   Use cases · repository interfaces · models                 │
└──────────────────────────────▲───────────────────────────────┘
                               │ implements interfaces
┌──────────────────────────────┴───────────────────────────────┐
│ Data (core:data)                                             │
│   Repository implementations, mapping, caching policy        │
│        │                       │                     │       │
│  core:database (Room)   DataStore (prefs)    core:ble (GATT) │
└──────────────────────────────────────────────────────────────┘
```

## Modules

| Module | Type | Responsibility | May depend on |
|---|---|---|---|
| `app` | Android application | `Application`, `MainActivity`, navigation host, Hilt entry point | all `core:*` (and later `feature:*`) |
| `core:model` | Kotlin/JVM | Domain models (for example `ReadingSource`) | nothing |
| `core:domain` | Kotlin/JVM | Use cases, repository interfaces | `core:model` |
| `core:data` | Android library | Repository implementations, DataStore | `core:domain`, `core:database`, `core:ble` |
| `core:database` | Android library | Room database, entities, DAOs, migrations | `core:model` |
| `core:ble` | Android library | Scanning, connection state machine, GATT queue, device profiles | `core:model` |
| `core:designsystem` | Android library | Compose theme and shared components | Compose only |

Rules:

- `core:model` and `core:domain` are plain Kotlin modules, so nothing in them can import Android.
- Feature modules (added from Phase 1) depend on `core:domain`, `core:model` and `core:designsystem`, never on `core:database` or `core:ble` directly.
- Feature modules never depend on each other. `app` wires navigation between them.
- A module is added only when real code needs it.

## Presentation: MVVM

- Each screen has one `ViewModel` that exposes a single immutable `UiState` through `StateFlow`.
- Composables are stateless where possible. They receive state and send events (`onX` lambdas).
- One-off effects (navigation, snackbars) are modelled as state, not as fire-and-forget streams.
- Composables collect state with `collectAsStateWithLifecycle()`.
- Any UI showing a reading must check `ReadingSource.isSimulated` and visibly label simulated values.

## Domain

- Use cases are small classes with a single `operator fun invoke(...)`.
- Repository interfaces expose `Flow` for observed data and `suspend` functions for one-off operations.
- Errors that can be expected are returned as typed results (a sealed `Result`/error hierarchy), not thrown across layers.

## Data

- Room stores health readings, devices and alerts. Schemas are exported and every migration is tested.
- DataStore (Preferences) stores user settings.
- Repositories map between persistence/BLE models and domain models. Room entities never leave `core:database`.
- No network or cloud layer exists. Adding one needs an approved design.

## BLE

See [BLE_INTEGRATION_PLAN.md](BLE_INTEGRATION_PLAN.md). In short: native Android GATT APIs behind a `BleClient` interface, a single-operation GATT queue, a connection state machine, and `DeviceProfile` adapters that hold device-specific decoding. Device profiles are written only from verified specifications.

## Dependency injection

- Hilt, with KSP for annotation processing.
- `@HiltAndroidApp` on `WyshCareApplication`, `@AndroidEntryPoint` on activities.
- Each module provides its own bindings in a `di` package (`@Module @InstallIn(SingletonComponent::class)`).
- Coroutine dispatchers are injected (with qualifiers), never hardcoded, so tests can replace them.

## Concurrency

- Kotlin Coroutines and Flow throughout.
- BLE callbacks are turned into Flows and suspend functions inside `core:ble`. No other module sees Android BLE callbacks.
- Long-running monitoring runs in a foreground service (type `connectedDevice`) from Phase 3.

## Privacy and security

- All data stays on the device.
- `android:allowBackup="false"` and `data_extraction_rules.xml` exclude app data from cloud backup and device-to-device transfer.
- Health values are never written to logs in release builds. Timber logging is enabled only in debug builds.
- Database encryption is to be decided in Phase 7.

## Build configuration

| Item | Value |
|---|---|
| Build system | Gradle 9.9.3 (wrapper), Kotlin DSL |
| Android Gradle Plugin | 9.5.3 (built-in Kotlin support, so no `kotlin-android` plugin) |
| Kotlin | 2.4.21, Compose compiler plugin (2.5.0 not yet supported by Hilt; see the development plan) |
| minSdk / compileSdk / targetSdk | 26 / 37.2 / 37 |
| Java / JVM target | 17 |
| Build JDK | Android Studio bundled JetBrains Runtime (25.0.4) |

Versions live in `gradle/libs.versions.toml`. SDK levels are in the catalog's `[versions]` table, so every module uses the same values. Once there are enough modules that the repeated build settings become a maintenance cost, they will move into convention plugins in `build-logic/`.

## Naming conventions

- Package root: `com.wyshcare.mobile`, with modules at `com.wyshcare.mobile.core.<module>` and features at `com.wyshcare.mobile.feature.<name>`.
- Suffixes: `…Screen` (composable), `…ViewModel`, `…UiState`, `…UseCase`, `…Repository` (interface) / `…RepositoryImpl` or `Offline…Repository`, `…Entity`, `…Dao`.
