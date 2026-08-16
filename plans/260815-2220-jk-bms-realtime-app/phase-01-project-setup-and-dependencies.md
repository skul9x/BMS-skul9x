# Phase 01: Project Setup, Dependencies & Permissions

**Status:** ✅ Completed  
**Dependencies:** None

---

## 1. Objective
Configure the Android project build configuration with Kotlin Jetpack Compose compiler, Material 3, AndroidX Lifecycle, Coroutines, StateFlow, and Android 12+ Bluetooth runtime permissions in `AndroidManifest.xml`.

---

## 2. Requirements

### Functional Requirements
- Upgrade `libs.versions.toml` to include Compose BOM, Material 3, ViewModel Compose, Navigation Compose, Coroutines Android, and testing dependencies (JUnit 4, MockK, Coroutines-Test, Truth).
- Configure `app/build.gradle.kts` with `buildFeatures { compose = true }` and appropriate JVM toolchain.
- **Kotlin 2.x Compose Compiler Plugin:**
  - Use `org.jetbrains.kotlin.plugin.compose` plugin (bundled with Kotlin 2.x repository — no longer a separate artifact).
  - **Do NOT** set `composeOptions { kotlinCompilerExtensionVersion = ... }` — this is now handled automatically by the plugin.
  - In root `build.gradle.kts`: `alias(libs.plugins.compose.compiler) apply false`.
  - In app `build.gradle.kts`: `alias(libs.plugins.compose.compiler)`.
  - Use Compose BOM (`androidx.compose:compose-bom:2026.xx.xx`) to manage all Compose library versions.
- Update `AndroidManifest.xml` with complete Bluetooth Low Energy and Location permissions:
  - `android.permission.BLUETOOTH` (maxSdkVersion=30)
  - `android.permission.BLUETOOTH_ADMIN` (maxSdkVersion=30)
  - `android.permission.ACCESS_FINE_LOCATION` (maxSdkVersion=30)
  - `android.permission.ACCESS_COARSE_LOCATION` (maxSdkVersion=30)
  - `android.permission.BLUETOOTH_SCAN` (usesPermissionFlags="neverForLocation")
  - `android.permission.BLUETOOTH_CONNECT`
  - `android.hardware.bluetooth_le` (required=true)
- **Runtime Permission Handler:** Create a reusable Compose permission launcher that conditionally requests `BLUETOOTH_SCAN` + `BLUETOOTH_CONNECT` on Android 12+ (API 31+) or `ACCESS_FINE_LOCATION` on Android 11 and below.

### Non-Functional Requirements
- Fast build times and clean version catalog management.
- Zero deprecation warnings on Android 12 - 15 target SDKs.
- minSdk = 24, targetSdk = 36.

---

## 3. Implementation Steps
1. Update `gradle/libs.versions.toml` with Compose BOM, Material 3, Lifecycle Compose, and testing artifacts.
2. Update `app/build.gradle.kts` to enable Compose compiler plugin, packaging options, and dependencies.
3. Update `app/src/main/AndroidManifest.xml` with BLE permission declarations and feature flags.
4. Create base Application class `BmsApplication.kt` if needed for DI / singleton lifecycle.

---

## 4. Files to Create / Modify
- `gradle/libs.versions.toml` - Add Compose, Coroutines, Material 3 & Test libraries.
- `app/build.gradle.kts` - Enable Compose, apply dependencies.
- `app/src/main/AndroidManifest.xml` - Declare BLE permissions & hardware features.
- `app/src/main/java/com/example/bms_skul9x/BmsApplication.kt` - App initialization.

---

## 5. File-Based Test Verification

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/ManifestPermissionTest.kt`
  - Verify all required BLE permissions are present in manifest XML.
  - Verify `neverForLocation` flag and Bluetooth LE hardware requirement.

### Verification Commands:
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.ManifestPermissionTest
./gradlew assembleDebug
```

---
Next Phase: [Phase 02: JK-BMS Protocol Engine & Parser](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-02-protocol-parser-and-data-models.md)
