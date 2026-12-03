# CardKeep

A personal Android app for keeping credit-card details safe and never missing a bill or payment date.

- **Cards in the app (default)** — add and edit cards on the phone; stored encrypted with an AES-256-GCM key held in the Android Keystore.
- **Or sync from a Google Sheet** — an Apps Script web app (`sheet/Code.gs`) serves your sheet's rows to the app, guarded by a secret key. A sample sheet is in `sheet/CardKeep-Template.xlsx`.
- **Fingerprint to reveal** — full number, CVV and PIN stay hidden until a biometric / device-PIN check; "Unlock all" opens everything for 60 seconds.
- **Schedule & reminders** — next payments sorted by due date, notifications before bill and payment dates, and a "Don't use" warning in the week before a statement.
- **Backups** — password-protected files (PBKDF2 + AES-GCM) saved anywhere via the system picker, including Google Drive.
- No screenshots (`FLAG_SECURE`), no cloud backup of app data, clipboard auto-clears after 45 s.

## Build

Kotlin + Jetpack Compose, minSdk 26, targetSdk 34, JDK 17.

```sh
./gradlew assembleRelease          # R8-shrunk, signed with the debug key
adb install -r app/build/outputs/apk/release/app-release.apk
```

Source is in `app/src/main/java/com/samarth/cardkeep/`.
