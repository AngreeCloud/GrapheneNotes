# GrapheneNotes — architecture

How the current build actually works. The product brief and early sketches live in the repository history; this document tracks the implemented system.

## Name

The name is a nod to GrapheneOS and its duress password feature — a second password that wipes the real data. GrapheneNotes is not affiliated with the GrapheneOS project.

## Stack

- Kotlin, Jetpack Compose, Material 3
- AGP 9.5.3, Gradle 9.9.3, Kotlin 2.4.21, Compose BOM 2026.09.00
- minSdk 26, compileSdk/targetSdk 37
- `androidx.biometric` + Android Keystore
- `android.permission.INTERNET` (optional update checks only)
- Argon2Kt (Argon2id) + AES-256-GCM
- `richeditor-compose` for rich text
- JUnit 4 for unit tests

## Layout

```
app/src/main/java/com/angreecloud/theclosedscroll/
  MainActivity.kt
  data/
    Crypto.kt
    SecureDelete.kt
    VaultRepository.kt
    BiometricVault.kt
    SettingsRepository.kt
  model/Models.kt
  ui/
    TheClosedScrollApp.kt
    HomeScreen.kt
    FoldersScreen.kt
    NoteEditorScreen.kt
    TableEditorScreen.kt
    SettingsScreen.kt
    VaultScreens.kt
    DuressPasswordDialog.kt
    theme/
```

## Vault files

- `files/vault.json` — version, salt, Argon2 parameters, one wrapped master key.
- `files/duress_vault.json` — the same master key, wrapped by the duress PIN.
- `files/notes/<id>.enc` — `{ v, key, data }`; `key` is the note key wrapped by the master key, `data` is the note JSON encrypted with that note key.
- `files/biometric.json` — IV + master key encrypted by the Keystore key.
- `shared_prefs/tcs_settings.xml` — theme, font, layout, auto-lock, telemetry, biometric flag.

## Crypto

- Argon2id: 64 MiB memory, 3 iterations, parallelism 1, 32-byte output.
- AES-256-GCM, 12-byte random nonce, 128-bit tag.
- A random 32-byte master key is wrapped by the password-derived key; changing the PIN only re-wraps that key, using a fresh salt.
- Each note gets its own random key, wrapped by the master key. The content is encrypted with the note key.
- Secure delete destroys the per-note key along with the file, so a deleted note is a crypto-shred.
- Biometric unlock uses an Android Keystore AES key with `setUserAuthenticationRequired(true)` and `setInvalidatedByBiometricEnrollment(true)`. It wraps the master key; the PIN remains the fallback.

## Unlock and duress

- The normal PIN unlocks `vault.json` and uses `notes/`.
- The duress PIN is checked against `duress_vault.json`. On a match it shreds every file in `notes/`, then unlocks the same vault with the same master key. Notes written afterwards are readable with the real PIN.
- `vault.json` and the biometric envelope are left intact, so the real PIN still works and fingerprint unlock keeps working. Only the note content is erased.
- `hasVault()` is true when `vault.json` exists, so the app never falls back to setup after a duress unlock.
- The duress PIN must differ from the real PIN. Setting it again replaces the previous duress PIN; Customise does not reveal whether one is configured.
- The note erase is irreversible; the real PIN is not.
- Changing the real PIN requires the current PIN and re-wraps the same master key with a new salt. Notes, the duress PIN, and biometrics are unaffected. The new PIN must also differ from the duress PIN.
- New PINs are 4–16 digits. The unlock screen accepts legacy text passwords from earlier builds behind a fallback link.
- Duress PINs created by 1.1.0 and earlier used a separate key and must be set again after this update.

## Updates

- Update checks are off by default in Customise.
- When enabled, `UpdateChecker` calls the GitHub Releases API: `/releases/latest` for stable releases, or `/releases` when pre-releases are allowed.
- The check runs once the vault is unlocked, and again whenever the app returns to the foreground, at most once every five minutes (`UpdateCheckSchedule`). It never runs while the vault is locked.
- No note content or identifiers are sent; GitHub receives standard request metadata.
- If a release is newer than the installed version, Customise shows an **App Update** card that links to the release.
- The `INTERNET` permission exists only for this opt-in feature.

## Features

- PIN unlock with Argon2id; optional fingerprint unlock.
- Auto-lock after the app has been in the background.
- Real folder counts derived from saved notes; custom empty folders are in-memory only.
- Search across title, plain body, and table cells.
- Note deletion: three-pass random overwrite, `fsync`, then unlink.
- Tables are a separate block screen and are stored in the note JSON.
- Themes: Dark, Light, Parchment, Slate, Graphite & Amber.
- Typefaces: Parchment Serif, Clean Sans, Typewriter, Comic.
- Layout: two-column grid or list.
- No telemetry; network access is limited to the optional update check.

## Repository rules

`main` is protected by a GitHub ruleset. Changes land through pull requests; direct pushes, force pushes, and deletion of `main` are blocked. Bug and idea issue forms are required (blank issues are disabled), and `CONTRIBUTING.md` documents the workflow.

## Testing

- `SecureDeleteTest` covers overwrite length/content, shred deletion, missing files, and zero-pass behaviour (4 tests).
- Emulator flows exercised: vault setup, PIN unlock, biometric unlock, duress wipe, table persistence, search, deletion, auto-lock, settings persistence, and theme switching.
- CI runs the unit tests and a debug build on every pull request and on `main`. When a pull request only changes documentation (`*.md`, `docs/`, `screenshots/`, `LICENSE`, or issue templates), it still reports a green `test` check but skips the Gradle steps.

## Build

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Release builds use `:app:assembleRelease` and are signed with the keystore
described by `keystore.properties` (both are git-ignored and must be backed up
separately). Without that file the release variant stays unsigned, which is fine
for CI but not for publishing.

`local.properties` points at the local SDK and is not committed.

## Known limits

- No sync, cloud, or attachments.
- Tables are a separate block, not inline with the rich text.
- Custom empty folders are not persisted.
- The Android applicationId remains `com.angreecloud.theclosedscroll` to keep existing vault data valid.
- Panic wipe cannot be undone.
