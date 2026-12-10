# BLE Integration Plan

## Scope and rules

The app talks to the WyshCare smartwatch using the **native Android BLE GATT APIs** (`BluetoothLeScanner`, `BluetoothGatt`), with no third-party BLE library.

**Rules:**

1. No service UUIDs, characteristic UUIDs, byte layouts, units or sampling rates go into the code until they are documented in a **verified device specification** provided by WyshCare (see the checklist below).
2. Standard Bluetooth SIG services are used only after confirming that the watch firmware actually exposes them. Being listed below doesn't make a service supported.
3. The app shows only the capabilities a connected device reports. It never assumes a sensor exists.
4. Simulated devices and readings exist only in debug builds and are always labelled as simulated (`ReadingSource.Simulated`).

## Status

| Item | Status |
|---|---|
| Watch GATT specification | **Not yet provided** |
| Confirmed sensor list | **Not yet provided** |
| Where HR/SpO₂ are computed (firmware or app) | **To be decided** |
| BLE code | None yet. `core:ble` is a placeholder until Phase 2. |

## Architecture inside `core:ble`

```
BleClient (interface)                 ← used by core:data
 └─ AndroidBleClient                  ← framework GATT implementation
     ├─ BluetoothStateMonitor         adapter on/off, location services (API ≤ 30)
     ├─ BleScanner                    scan with filters → Flow<ScanResult>
     ├─ ConnectionStateMachine        Disconnected → Connecting → DiscoveringServices
     │                                → Ready → Disconnecting / Failed(reason)
     ├─ GattOperationQueue            runs exactly one GATT operation at a time, with timeouts
     └─ DeviceProfile (interface)     device-specific: which services to use + how to decode
         ├─ <VerifiedWatchProfile>    written only once the spec is verified
         └─ SimulatedDeviceProfile    debug builds only, labelled as simulated
```

### Why one GATT operation at a time

On Android, starting a GATT read, write or descriptor write while another is still pending fails silently. Every operation goes through a queue that waits for the matching callback, or a timeout, before starting the next one.

### Connection handling

- Connect with `autoConnect = false` for the first connection (faster), and use a background reconnect strategy with exponential backoff.
- Request a larger MTU after connecting if the specification needs bigger packets.
- Close the `BluetoothGatt` object after every disconnect, so connections don't leak.
- Handle known GATT error codes (for example status 133) with a limited number of retries.
- All callbacks are converted to `Flow`s or `suspend` functions. Android callback types never leave `core:ble`.

### Device profile abstraction

A `DeviceProfile` declares:

- the scan filter used to recognise the device (from the specification),
- the services and characteristics it uses,
- which capabilities it supports (for example heart rate, SpO₂), so the UI can show only those,
- parsers that turn raw bytes into domain readings, each tagged with `ReadingSource.Sensor(deviceId)`.

Parsers are pure Kotlin functions with unit tests built from example payloads in the specification.

## Permissions (minSdk 26)

| Android version | Permissions | Notes |
|---|---|---|
| 12+ (API 31+) | `BLUETOOTH_SCAN` (with `neverForLocation` if the device isn't used to derive location), `BLUETOOTH_CONNECT` | Runtime permissions |
| 8.0–11 (API 26–30) | `BLUETOOTH`, `BLUETOOTH_ADMIN` (`maxSdkVersion="30"`), `ACCESS_FINE_LOCATION` | Location services must also be switched on for scan results |
| 13+ (API 33+) | `POST_NOTIFICATIONS` | For alerts and the monitoring notification |
| Monitoring service | `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE` | Phase 3 |

The manifest declares `<uses-feature android:name="android.hardware.bluetooth_le" android:required="true"/>`. Permissions are added in Phase 2, not before.

## Standard Bluetooth SIG services: candidates only

These services are defined by the Bluetooth SIG. They are listed so the team can **check whether the watch firmware implements them**. They are not assumed to be supported.

| Service (SIG name) | Possible use |
|---|---|
| Heart Rate | Live heart rate |
| Pulse Oximeter | SpO₂ and pulse rate |
| Health Thermometer | Body temperature, only with a validated body-temperature sensor |
| Battery | Watch battery level |
| Device Information | Manufacturer, model, firmware version |

The UUIDs and data formats for these services come from the official Bluetooth SIG Assigned Numbers and service specifications, cited in code at the point of use. If the watch uses custom (vendor) services instead, the WyshCare specification is the only source.

Blood Pressure is **not** in scope. The MAX30102 doesn't measure blood pressure, and BP support needs validated measurement hardware.

## Device specification checklist (needed from WyshCare)

For each service the watch exposes:

- [ ] Service UUID, and whether it's a SIG-standard or custom service
- [ ] Each characteristic: UUID, properties (read / write / notify / indicate), permissions
- [ ] Byte layout: field order, byte order, data types, scaling factors, units, flags
- [ ] Valid ranges, and the values that mean "no reading" or "sensor not in contact"
- [ ] Sampling or notification rate
- [ ] Whether values are already computed on the watch (for example bpm, %SpO₂) or raw sensor samples
- [ ] Commands the app can send (start/stop measurement, time sync, and so on) and their responses
- [ ] Advertising data used to identify the watch (name pattern, service UUIDs, manufacturer data)
- [ ] Pairing/bonding requirements and security level
- [ ] Firmware versions covered by the spec, and how the app can read the firmware version
- [ ] Example payloads (hex) with their expected decoded values, which become parser test cases

## Testing

- **Unit tests:** parsers (from spec example payloads), state machine transitions, GATT queue ordering and timeouts. A fake `BleClient` is used for repository and ViewModel tests.
- **Simulated device:** debug-only, so UI work can proceed without hardware. Its values are always labelled as simulated.
- **Physical device tests:** required for real BLE behaviour (the emulator has no real BLE). Use several phone manufacturers and Android versions (API 26–30 and API 31+), and test long sessions, out-of-range and reconnect cases.

See [TESTING_STRATEGY.md](TESTING_STRATEGY.md).
