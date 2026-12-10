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
| `app` | Android application | `Application`, `MainActivity`, adaptive navigation, theme selection, Hilt entry point | all `core:*` and `feature:*` |
| `feature:dashboard` | Android library | Home: connection status, latest reading per vital type | `core:domain`, `core:model`, `core:ui`, `core:designsystem` |
| `feature:devices` | Android library | Paired watches, forget device | same as above |
| `feature:history` | Android library | Stored readings by day, filter by type | same as above |
| `feature:profile` | Android library | Name, theme, units, privacy and disclaimer | same as above |
| `core:model` | Kotlin/JVM | Domain models (`VitalType`, `VitalReading`, `ReadingSource`, `Device`, …) | nothing |
| `core:domain` | Kotlin/JVM | Use cases, repository interfaces | `core:model` |
| `core:data` | Android library | Repository implementations, DataStore, Hilt bindings | `core:domain`, `core:database` (`core:ble` from Phase 2) |
| `core:database` | Android library | Room database, entities, DAOs, migrations | Room only |
| `core:ble` | Android library | Scanning, connection state machine, GATT queue, device profiles (Phase 2) | `core:model` |
| `core:ui` | Android library | Health-aware shared UI: vital labels, formatting, metric/reading/connection components | `core:designsystem`, `core:model` |
| `core:designsystem` | Android library | Theme tokens and generic components | Compose only |
| `core:testing` | Kotlin/JVM | Fake repositories, `MainDispatcherRule` (test-only) | `core:domain` |

Rules:

- `core:model` and `core:domain` are plain Kotlin modules, so nothing in them can import Android.
- Feature modules depend on `core:domain`, `core:model`, `core:ui` and `core:designsystem` (enforced by the `wyshcare.android.feature` convention plugin), never on `core:data`, `core:database` or `core:ble`.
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
- Repositories map between persistence/BLE models and domain models. Room entities are used only by `core:database` and `core:data` and never reach the domain or UI.
- Rows that cannot be trusted (unknown type or source, sensor row without a device, impossible value) are skipped when mapping, not shown.
- No network or cloud layer exists. Adding one needs an approved design.

## BLE

See [BLE_INTEGRATION_PLAN.md](BLE_INTEGRATION_PLAN.md). In short: native Android GATT APIs behind a `BleClient` interface, a single-operation GATT queue, a connection state machine, and `DeviceProfile` adapters that hold device-specific decoding. Device profiles are written only from verified specifications.

## Dependency injection

- Hilt, with KSP for annotation processing.
- `@HiltAndroidApp` on `WyshCareApplication`, `@AndroidEntryPoint` on activities.
- Each module provides its own bindings in a `di` package (`@Module @InstallIn(SingletonComponent::class)`).
- Room and DataStore already do their I/O off the main thread, so no dispatchers are injected yet. Code that does its own blocking work (the BLE layer, from Phase 2) gets dispatchers injected with qualifiers, so tests can replace them.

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

Versions live in `gradle/libs.versions.toml`, including the SDK levels. Shared module configuration lives in convention plugins in `build-logic/` (`wyshcare.android.application`, `.library`, `.library.compose`, `.feature`, `.hilt`, `wyshcare.jvm.library`), so each module's build file only declares its namespace and its own dependencies.

## Naming conventions

- Package root: `com.wyshcare.mobile`, with modules at `com.wyshcare.mobile.core.<module>` and features at `com.wyshcare.mobile.feature.<name>`.
- Suffixes: `…Screen` (composable), `…ViewModel`, `…UiState`, `…UseCase`, `…Repository` (interface) / `…RepositoryImpl` or `Offline…Repository`, `…Entity`, `…Dao`.
