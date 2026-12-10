# Testing Strategy

## Goals

- Catch regressions in data handling, BLE parsing and alert logic before they reach users.
- Keep most tests fast and on the JVM. Use device tests only where Android or real hardware is needed.
- Make sure simulated readings can never be shown or stored as real ones.

## Test levels

| Level | Where | Tools | What it covers |
|---|---|---|---|
| Unit (pure Kotlin) | `core:model`, `core:domain` `src/test` | JUnit 4, kotlinx-coroutines-test, Turbine, fakes from `core:testing` | Models, use cases, validation rules |
| Unit (Android libraries) | `core:data`, `core:ble`, `core:database` `src/test` | JUnit 4, Robolectric, Turbine | Repositories, BLE parsers, state machine, GATT queue |
| ViewModel | feature modules `src/test` | JUnit 4, coroutines-test, Turbine, fakes | `UiState` changes for each event |
| Database | `core:database` | Room in-memory DB (Robolectric or instrumented), `room-testing` | DAOs, queries, **every migration** |
| Compose UI | `app` / features `src/androidTest` | Compose UI test (`ui-test-junit4`) | Screen behaviour, accessibility labels, the simulated-value badge |
| Instrumented | `src/androidTest` | AndroidX Test runner, Espresso | Permissions flow, foreground service |
| Manual / hardware | Physical phones + watch | Test checklist | Real BLE, battery, reconnects, long sessions |

## Conventions

- Test names describe behaviour, using backtick names such as `` `sensor source rejects blank device id` ``.
- Use **fakes**, not mocks: in-memory repository fakes live in `core:testing` (`FakeVitalReadingRepository`, `FakeDeviceRepository`, …) and can be made to fail on demand to test error states. No mocking library is used. Add one only if a fake would be excessive.
- Inject coroutine dispatchers so tests can use `StandardTestDispatcher` / `runTest`.
- No test depends on real time, real Bluetooth or network.
- Every bug fix comes with a test that reproduces the bug.

## Required tests by area

### BLE (`core:ble`)

- Parsers: every example payload in the verified specification is a test case (hex input → expected value), including flags, edge values and "no reading" values.
- Connection state machine: every valid transition, plus rejection of invalid ones.
- GATT queue: only one operation runs at a time, operations run in order, timeouts are handled, and the queue is cleared on disconnect.
- Reconnect backoff timing (with virtual time).

### Data integrity

- Every stored reading keeps its `ReadingSource`, and simulated readings are never stored or shown as sensor readings.
- Room migrations: each schema version migrates to the next one without data loss (`MigrationTestHelper`).

### Alerts (Phase 5)

- Threshold evaluation at, just below and just above each boundary, using the approved clinical thresholds.

## Physical device test matrix (Phase 2 onwards)

| Dimension | Coverage |
|---|---|
| Android versions | At least one device on API 26–30 (legacy permissions) and one on API 31+ |
| Manufacturers | At least two OEMs (BLE stacks differ between manufacturers) |
| Scenarios | First pairing, reconnect after going out of range, Bluetooth toggled off/on, app in background, 8-hour session, phone reboot, permission denied/revoked |

## Running tests

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat test                 # all JVM unit tests
.\gradlew.bat lint                 # Android Lint
.\gradlew.bat build                # compile + unit tests + lint
.\gradlew.bat connectedAndroidTest # instrumented tests (device/emulator required)
```

## Quality gates

| Phase | Gate |
|---|---|
| Phase 0 | `gradlew build` passes |
| Phase 1 | `gradlew build` passes, including Robolectric Compose UI tests and lint with 0 errors. ktlint/detekt are deferred; decide before Phase 2. |
| Phase 2 onwards | Parser and state-machine tests required for every BLE change |
| Later | Coverage reporting (Kover/JaCoCo). Target set per module, with domain and BLE parsing held to the highest bar |
