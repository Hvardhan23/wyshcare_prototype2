# WyshCare Mobile

An Android companion app for the WyshCare smartwatch. It pairs with the watch over Bluetooth Low Energy (BLE), shows live vital signs, stores health history on the device, and raises alerts.

> **Status: Phase 1 (application foundation).** The app has Home, Devices, History and Profile screens, a dark-first design system, local storage (Room and DataStore) and dependency injection. It does **not** connect to a watch yet, because BLE arrives in Phase 2. It never shows invented values: with no watch connected, every metric reads "No reading yet".

## Planned capabilities

| Capability | Status | Notes |
|---|---|---|
| Smartwatch pairing and BLE communication | Planned (Phase 2) | Needs the watch's verified GATT specification. |
| Live heart rate | Planned (Phase 3) | Depends on the watch's sensor and firmware. |
| SpO₂ | Planned (Phase 3) | Depends on the watch's sensor and firmware. |
| Temperature | Planned, **hardware to be confirmed** | Needs a body-temperature sensor. A sensor's internal die-temperature reading is not body temperature. |
| Activity | Planned, **hardware to be confirmed** | Needs a motion sensor (accelerometer/IMU) on the watch. |
| Blood pressure | **Not supported** | Only possible with validated blood-pressure measurement hardware. The MAX30102 does not measure blood pressure. |
| Health history and analytics | Planned (Phase 4) | Stored on the device only. |
| Notifications and alerts | Planned (Phase 5) | Thresholds must come from a documented clinical source. |
| Device and user management | Planned (Phase 6) | |

No cloud infrastructure is used. All data stays on the phone, and Android backup and device transfer are disabled for app data.

## Technology

- Kotlin 2.4.21, Jetpack Compose (Material 3)
- Clean Architecture + MVVM, multi-module Gradle build (Kotlin DSL, version catalog)
- Hilt (dependency injection) with KSP
- Room (health data) and DataStore (preferences)
- Native Android BLE GATT APIs, with no third-party BLE library
- Coroutines and Flow

| SDK setting | Value |
|---|---|
| minSdk | 26 (Android 8.0) |
| compileSdk | 37.2 (37 with minor API level 2, required by Compose 1.13) |
| targetSdk | 37 |
| Java / Kotlin JVM target | 17 |

All versions are listed in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Module layout

```
app/                  Application entry point, adaptive navigation, theme, DI wiring
feature/dashboard/    Home: connection status and latest readings
feature/devices/      Paired watches
feature/history/      Stored readings by day
feature/profile/      Name, theme, units, privacy and disclaimer
core/model/           Pure Kotlin domain models (no Android)
core/domain/          Pure Kotlin use cases and repository interfaces
core/data/            Repository implementations (Room + DataStore)
core/database/        Room database, entities, DAOs, exported schemas
core/ble/             BLE layer (Phase 2)
core/ui/              Shared health UI (metric card, reading row, formatting)
core/designsystem/    Theme tokens and generic components
core/testing/         Test fakes and rules
build-logic/          Gradle convention plugins
docs/                 Project documentation
```

See [docs/SOFTWARE_ARCHITECTURE.md](docs/SOFTWARE_ARCHITECTURE.md).

## Getting started

### Requirements

- Android Studio 2026.2.3 or newer. Its bundled JDK (JetBrains Runtime) is used for builds.
- Android SDK Platform 37.2, Build-Tools 36.0.0 or newer, and Platform-Tools. If the 37.2 platform is missing, Gradle downloads it, as long as the SDK licences are accepted.
- A physical Android phone with Bluetooth for BLE work. The emulator cannot test real BLE.

### Build

Open the project folder in Android Studio, or build from a terminal:

```powershell
# Windows: use Android Studio's bundled JDK for this shell session only
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

| Task | Command |
|---|---|
| Debug build | `gradlew assembleDebug` |
| Unit tests | `gradlew test` |
| Android Lint | `gradlew lint` |
| Full check | `gradlew build` |

Gradle finds the SDK through `ANDROID_HOME` or a git-ignored `local.properties` file (`sdk.dir=...`).

## Documentation

- [Development plan](docs/DEVELOPMENT_PLAN.md): phases, scope and open items
- [Software architecture](docs/SOFTWARE_ARCHITECTURE.md): layers, modules and conventions
- [BLE integration plan](docs/BLE_INTEGRATION_PLAN.md): approach and the device specification it needs
- [Testing strategy](docs/TESTING_STRATEGY.md): test levels, tools and BLE testing

## Engineering rules

1. Keep UI, domain, data and BLE separate. `core:model` and `core:domain` must never depend on Android.
2. Don't invent sensor capabilities, BLE UUIDs, characteristics or data formats. Use only what a verified device specification documents.
3. Label simulated readings clearly. Every reading carries a `ReadingSource`, and the UI must mark simulated values.
4. Don't implement health measurement algorithms until where they run (firmware or app) and how they are validated have been agreed.
5. No cloud infrastructure until it has been designed and approved.

## Disclaimer

WyshCare Mobile is under development and is not a medical device. Its readings must not be used for diagnosis or treatment.
