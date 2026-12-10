# Development Plan

This plan sets out the phases for building WyshCare Mobile. Each phase ends with a review, and the next phase starts only after approval.

## Guiding constraints

- Modular, but only as many modules as the current phase needs.
- No health measurement algorithms until it's agreed where they run (watch firmware or app) and how they are validated.
- No invented BLE UUIDs, characteristics, data formats or sensor capabilities.
- Simulated readings are always labelled as simulated.
- No cloud infrastructure.

## Phases

### Phase 0: Project foundation ✅

- Toolchain installed (Android Studio, SDK, bundled JDK).
- Gradle multi-module skeleton: `app`, `core:model`, `core:domain`, `core:data`, `core:database`, `core:ble`, `core:designsystem`.
- Version catalog with the latest stable versions at setup time.
- Hilt + KSP wired into `app`. Room + KSP wired into `core:database`.
- Privacy defaults: Android backup and device transfer disabled.
- `ReadingSource` model that separates sensor readings from simulated ones.
- Documentation, Git repository, `.gitignore` / `.gitattributes` / `.editorconfig`.
- **Exit criteria:** `gradlew build` passes (compile, unit tests, lint), and the initial commit is made.

**Version decisions made during Phase 0 (2026-12-10):**

| Decision | Reason | Revisit when |
|---|---|---|
| Kotlin **2.4.21** instead of 2.5.0 | Hilt 2.61 fails with Kotlin 2.5 metadata ("maximum supported version is 2.4.0") | A Hilt release supports Kotlin 2.5 |
| compileSdk **37.2** (targetSdk stays 37) | Compose BOM 2026.12.00 (Compose 1.13.1) requires compileSdk 37.1 or newer | Each Compose BOM upgrade |
| Room **2.8.5** instead of Room 3.0.3 | Room 3 is a new major version (package `androidx.room3`). 2.8.x is the mature stable line. | Phase 1 schema design |
| ktlint/detekt deferred | Keep Phase 0 minimal. Android Lint runs as part of `gradlew build`. | Phase 1 |
| No launcher icon | Brand assets not yet provided (lint warning `MissingApplicationIcon`) | Brand assets arrive |

### Phase 1: Application foundation ✅ (awaiting review)

Delivered:

- `build-logic` convention plugins. New modules: `core:ui`, `core:testing`, `feature:dashboard`, `feature:devices`, `feature:history`, `feature:profile`.
- Design system (`core:designsystem`): dark-first Material 3 theme with a light theme, colour, typography, spacing and shape tokens, icons, cards, `SimulatedBadge`, status pill, and loading, empty and error states.
- Shared health UI (`core:ui`): vital labels, icons and units, locale-aware formatting, `MetricCard`, `ReadingListItem`, `ConnectionStatusCard`.
- Domain: `VitalType` (heart rate, SpO₂, body temperature, steps; **no blood pressure**), `VitalReading` with `ReadingSource`, `Device`, `ConnectionState`, `UserPreferences`, repository interfaces and use cases.
- Data: Room schema v1 (exported to `core/database/schemas`), DataStore preferences, Hilt bindings, and a placeholder connection repository that always reports *Disconnected* (no BLE yet).
- Screens: Home dashboard, Devices, History, Profile/Settings. Adaptive navigation shows a bottom bar on phones and a navigation rail on wide screens.
- 69 JVM tests, including Robolectric Compose UI tests.

Not done in Phase 1:

| Item | Reason | When |
|---|---|---|
| ktlint/detekt | Not in the approved Phase 1 scope, and avoids extra dependencies. Android Lint runs in `gradlew build`. | Decide before Phase 2 |
| Migration tests | Only schema v1 exists, so there is nothing to migrate. | With the first schema change |
| Instrumented (on-device) tests | All UI tests run on the JVM with Robolectric, so no device is needed. | Phase 2 (permissions, BLE) |
| Writing readings | Nothing writes readings yet. BLE arrives in Phase 2 and a debug-only simulated source with it. | Phase 2 |

### Phase 2: BLE core (blocked on the device specification for real-device work)

- Runtime permission flow for API 26–30 and API 31+.
- Bluetooth state monitoring (adapter on/off, location services on API ≤ 30).
- Scanning with filters, connecting, a connection state machine, a queue that runs one GATT operation at a time, MTU negotiation, reconnect with backoff.
- `DeviceProfile` abstraction. A profile is implemented only for a specification that has been verified.
- Simulated device (debug builds only, labelled as simulated) so UI work can continue without hardware.
- **Exit criteria:** connect, disconnect and reconnect reliably on a physical phone, with unit tests for the state machine and parsers.

### Phase 3: Live monitoring

- Dashboard showing live values only for capabilities the connected device reports.
- Foreground service (`connectedDevice` type) for continuous monitoring.
- Readings persisted with their source and timestamps.

### Phase 4: Health history and analytics

- History views, aggregations (min/max/average per period) and charts.
- Data retention policy (WorkManager).

### Phase 5: Notifications and alerts

- Notification channels, a threshold engine, and alert history.
- Thresholds must come from a documented clinical source approved by WyshCare. No defaults are invented.

### Phase 6: Device and user management

- Multiple paired devices, rename and forget a device, user profile, settings.

### Phase 7: Hardening and release readiness

- Testing on real devices across Android versions and manufacturers.
- Battery, long-session and reconnect testing. Accessibility review.
- Release build, R8 verification, signing setup (keys never committed).
- Decide whether to encrypt the database (for example SQLCipher).

## Open items (needed from WyshCare)

| # | Item | Blocks |
|---|---|---|
| 1 | Verified BLE GATT specification for the watch: services, characteristics, properties, byte layouts, units, sampling rates, pairing/bonding method | Phase 2 work against the real device |
| 2 | Confirmed sensor list for the watch hardware (for example, is a body-temperature sensor or an accelerometer present?) | Phases 2–3 |
| 3 | Where heart-rate and SpO₂ values are computed: watch firmware or app | Phases 2–3 |
| 4 | Alert thresholds and their clinical source | Phase 5 |
| 5 | Regulatory position (wellness product or medical device) | Wording of readings and alerts, validation effort |
| 6 | Final application ID (currently `com.wyshcare.mobile`) and brand assets | Release |

## Hardware notes

- The **MAX30102** is an optical pulse-oximetry and heart-rate sensor module. It provides raw optical (PPG) samples. Heart rate and SpO₂ have to be calculated from them by an algorithm, which needs calibration and validation.
- The MAX30102 **does not measure blood pressure**. Blood pressure stays unsupported unless validated BP measurement hardware is added.
- The MAX30102's on-chip temperature sensor measures the **chip's own temperature**, not body temperature. Showing body temperature needs a dedicated, validated sensor.
- Check all of the above against the manufacturer's datasheet and the actual watch hardware before relying on it.
