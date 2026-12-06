# Security hardening

Based on upstream commit `3e46f6433a9d591a03760e27506a2fe33273b2f1` (1.12.0).
The existing vehicle controls, regional protocols, widgets, OBD and Auto features
remain; no climate-only redesign is included.

## Changes

- All widget providers are non-exported. Android's system widget lifecycle and
  the existing explicit, immutable app-created PendingIntents can still reach
  them; another application cannot send commands directly to the receivers.
- Removed HTTP logging interceptors and the logging dependency in all build
  variants. Authentication errors and automation logs no longer include raw
  server messages or VINs. User-visible error handling is unchanged.
- Preferences are serialized under AES-256/GCM with a separate Android Keystore
  key, including access/refresh tokens, PIN, username, settings and cached data.
  Each write has a fresh IV and authenticates the format header. Corruption and
  wrong keys never trigger plaintext fallback or silent credential replacement.
- A DataStore migration copies the old plaintext preferences to the encrypted
  file before deleting the old file. A persisted migration marker prevents a
  stale legacy file from restoring tokens after logout. Deleting a file does
  not guarantee physical erasure of old flash blocks or external historic backups.
- Android Auto template hosts use the AndroidX certificate allowlist and host
  validation. The media-browser fallback validates caller UID/package using
  AndroidX media trust checks. Untrusted test hosts may now be rejected.
- Cookie handling respects cookie path/secure/domain matching as well as expiry.
- The Gradle distribution SHA256 is pinned to the official Gradle checksum.

## Boundaries

Keystore encryption protects stored data, not an already compromised app process
or an authorized debugger. The key intentionally does not require a biometric
prompt for each use because existing widgets and background work need access.
The existing biometric UI and one-tap widget semantics remain unchanged.
Debug APKs remain debuggable. Use a separately reviewed release build for routine
account use, and review device/debug access accordingly.

European initial sign-in still requires an existing 48-character refresh token;
normal myHyundai password login and external token helpers were not added or
audited. Regional API behavior and real-car compatibility require separate
validation. No credentials or real vehicle commands are needed for these tests.

## Validation

Local validation on 6 December 2026: `assembleDebug testDebugUnitTest` passed
with 34 tests, zero failures, errors or skips. APK v2 signature verified.
The merged manifest confirms all widget receivers are non-exported, backup is
disabled, and FileProvider is non-exported. Packaged DEX files contain no
HttpLoggingInterceptor class. No app was installed or run on a device.

`testDebugUnitTest` covers encrypted round trips, IV freshness, tamper/wrong-key/
plaintext rejection, actual DataStore legacy migration, and prevention of stale
token restoration after logout. Existing upstream unit tests are also run.

`assembleDebug` builds the full original app with these security changes. The
merged manifest must retain non-exported widget receivers and non-exported
FileProvider. Device checks for widget lifecycle, trusted Auto discovery and
Android Keystore behavior remain necessary; JVM tests use synthetic keys/data.

## References

- [AndroidX HostValidator](https://developer.android.com/reference/androidx/car/app/validation/HostValidator)
- [AndroidX MediaSessionManager](https://developer.android.com/reference/androidx/media/MediaSessionManager)
- [Android DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [Official Gradle distribution checksum](https://services.gradle.org/distributions/gradle-9.4.1-bin.zip.sha256)
