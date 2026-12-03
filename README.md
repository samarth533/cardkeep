<p align="center">
  <img src="docs/hero.png" alt="CardKeep — your cards, encrypted on your phone" width="100%">
</p>

<h1 align="center">CardKeep</h1>

<p align="center">
  A private, offline-first Android wallet for your credit cards — encrypted on the device,<br>
  revealed only with your fingerprint, and built to make sure you never miss a bill or payment date.
</p>

<p align="center">
  <a href="https://github.com/samarth533/cardkeep/releases/latest"><img alt="Download APK" src="https://img.shields.io/github/v/release/samarth533/cardkeep?label=Download%20APK&logo=android&color=3DDC84"></a>
  <a href="https://github.com/samarth533/cardkeep/actions/workflows/android.yml"><img alt="Build" src="https://github.com/samarth533/cardkeep/actions/workflows/android.yml/badge.svg"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/License-MIT-blue.svg"></a>
</p>

---

## Why CardKeep

Card numbers, CVVs, PINs and due dates usually end up in notes apps, screenshots or spreadsheets. CardKeep keeps them in one place that is **encrypted with a hardware-backed key**, **never leaves your phone** unless you export an encrypted backup, and **tells you when to pay — and when not to swipe**.

- 🔐 **Encrypted at rest** — AES-256-GCM with a key generated and held inside the Android Keystore.
- 👆 **Fingerprint to reveal** — numbers, CVV and PIN stay hidden until you confirm it's you.
- 📅 **Schedule & reminders** — payments sorted by due date, notifications before bills and payments.
- ⚠️ **"Don't use" warning** — flags a card in the week before its statement generates.
- 📴 **Offline-first, no tracking** — no account, no servers, no analytics.

## Screenshots

| Schedule | Details | Revealed |
|:---:|:---:|:---:|
| <img src="docs/screenshots/schedule.png" width="240"> | <img src="docs/screenshots/details.png" width="240"> | <img src="docs/screenshots/details-revealed.png" width="240"> |
| **Unlock all (60 s timer)** | **Add a card** | **Settings** |
| <img src="docs/screenshots/unlock-all.png" width="240"> | <img src="docs/screenshots/add-card.png" width="240"> | <img src="docs/screenshots/settings.png" width="240"> |

<details>
<summary><b>First-launch walkthrough</b></summary>
<br>

| | | | |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/intro-1.png" width="180"> | <img src="docs/screenshots/intro-2.png" width="180"> | <img src="docs/screenshots/intro-3.png" width="180"> | <img src="docs/screenshots/intro-4.png" width="180"> |

</details>

<sub>Screenshots use fake sample cards (standard test numbers) from the `demo` build variant.</sub>

## Download

Grab the latest **`CardKeep-vX.Y.Z.apk`** from [Releases](https://github.com/samarth533/cardkeep/releases/latest) and open it on your phone (allow *Install unknown apps* for your browser or file manager when asked). Requires Android 8.0 or newer.

> The APK is signed with a development key rather than a Play Store key, so Google Play Protect may ask you to confirm the install. You can also [build it yourself](#build-from-source).

## Features

| | |
|---|---|
| **Cards on the card** | Each card is drawn like the real thing — network, type, colour and a drawn EMV chip. Tap to reveal number, CVV and PIN in place; tap any value to copy it. |
| **Two ways to add cards** | Type them into CardKeep (default), or keep them in your own **Google Sheet** synced through a small Apps Script ([`sheet/Code.gs`](sheet/Code.gs), sample sheet in [`sheet/`](sheet)). |
| **Unlock all** | One fingerprint reveals every card for 60 seconds, with a countdown ring around the button; locks again automatically. |
| **Schedule** | Upcoming payments sorted by due date — red within 3 days, yellow within 7, green otherwise. |
| **Reminders** | Configurable notifications before payment due dates and bill generation dates, at a time you choose. |
| **Backups** | Password-protected backup files (PBKDF2 + AES-GCM) saved anywhere via the system picker — including Google Drive — and restored the same way. |
| **Polish** | Light/dark themes, frosted-glass navigation, snap-scrolling card carousel, haptic feedback, first-launch walkthrough. |

## Security model

```mermaid
flowchart TB
    subgraph L1["Screen & system"]
        direction TB
        A["FLAG_SECURE: no screenshots, recordings or recents preview<br/>Clipboard marked sensitive, wiped after 45 s<br/>App data excluded from cloud and device backups"]
        subgraph L2["Fingerprint gate"]
            B["BiometricPrompt: strong biometric or device PIN<br/>per-reveal check · Unlock all for 60 s · locks when the app leaves the screen"]
            subgraph L3["Encryption at rest"]
                C["Every file sealed with AES-256-GCM in noBackupFilesDir"]
                K[("Android Keystore key<br/>generated in secure hardware, non-exportable")]
            end
        end
    end
```

| If someone… | Result |
|---|---|
| Picks up your unlocked phone | Sees masked cards — full details need your fingerprint |
| Takes a screenshot / screen recording | Gets a black frame |
| Reads your clipboard later | It was wiped 45 s after the last copy |
| Restores your Google device backup | Finds no card data |
| Copies the app's files | Gets ciphertext only — the key never leaves the Keystore |
| Finds your backup file | Can't open it without your password |

**Known limitations.** The fingerprint check protects what the UI shows; the Keystore key itself is not bound to biometric authentication. If you use Google Sheet sync, anyone with your script URL *and* secret key can read that sheet.

## How it works

```mermaid
flowchart LR
    subgraph Sources
        U[You, in the app]
        S[Google Sheet<br/>via Apps Script]
        R[Backup file]
    end
    subgraph Core
        VM[VaultViewModel<br/>UiState]
        ST[Store]
    end
    subgraph Device["On the phone, encrypted"]
        F1[(local.bin)]
        F2[(cards.bin)]
        F3[(config.bin)]
        KS{{Android Keystore}}
    end
    subgraph Out
        UI[Schedule & Details]
        N[Reminders]
        B[Backup file]
    end
    U --> VM
    S -->|HTTPS JSON, daily or on pull| VM
    R -->|password| VM
    VM <--> ST
    ST <--> F1 & F2 & F3
    KS -. AES-256-GCM .- F1 & F2 & F3
    VM --> UI
    ST --> N
    VM -->|PBKDF2 + AES-GCM| B
```

Reminders run on a daily `AlarmManager` alarm handled by a `BroadcastReceiver`, which re-arms itself after reboots, app updates and time-zone changes.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 1.9 |
| UI | Jetpack Compose, Material 3, [Haze](https://github.com/chrisbanes/haze) (backdrop blur), Material Symbols |
| Architecture | Single activity · `ViewModel` + immutable `UiState` · coroutines |
| Security | Android Keystore (AES-256-GCM) · `androidx.biometric` · PBKDF2-HMAC-SHA256 backups |
| Background | `AlarmManager` + `BroadcastReceiver` · notification channels |
| Build | Gradle 8.9 · AGP 8.5 · R8 + resource shrinking · min SDK 26 · target SDK 34 |
| CI | GitHub Actions builds the release APK on every push |

## Project structure

```
app/src/main/java/com/samarth/cardkeep/
├── MainActivity.kt      App entry, fingerprint gate (BiometricPrompt)
├── VaultViewModel.kt    App state & actions (sources, sync, add/edit, backup/restore)
├── Data.kt              Card model, Keystore encryption, storage, sheet sync, backup crypto
├── Ui.kt                Schedule, Details carousel, Settings, glass navigation
├── CardEditor.kt        Add / edit card with live preview
├── Onboarding.kt        First-launch walkthrough
├── Reminders.kt         Daily alarm, notifications
├── PullToSync.kt        Custom pull-to-refresh
└── Haptics.kt           Vibration primitives
sheet/                   Apps Script + sample Google Sheet
docs/                    Screenshots and banner
```

## Build from source

Requirements: JDK 17 and the Android SDK (or Android Studio).

```sh
git clone https://github.com/samarth533/cardkeep.git
cd cardkeep
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

`./gradlew assembleDemo` builds a separate `com.samarth.cardkeep.demo` app pre-filled with sample cards and with screenshots allowed — useful for trying the UI. Never put real data in it.

## Optional: sync from a Google Sheet

1. Upload [`sheet/CardKeep-Template.xlsx`](sheet/CardKeep-Template.xlsx) to Google Drive and save it as a Google Sheet. Keep the whole sheet formatted as **Plain text**.
2. In the sheet: **Extensions → Apps Script**, paste [`sheet/Code.gs`](sheet/Code.gs) and replace `CHANGE-ME` with a long random secret (the app's **Generate** button creates one).
3. **Deploy → New deployment → Web app** · *Execute as: Me* · *Who has access: Anyone*.
4. In CardKeep: **Settings → Sync from a Google Sheet**, paste the `/exec` URL and the secret, then **Save & sync**.

The in-app **Setup guide** walks through the same steps.

## Disclaimer

CardKeep is a personal project, not affiliated with any bank or card network. Banks generally advise against writing down your PIN — store it at your own discretion. Provided as-is under the [MIT License](LICENSE).
