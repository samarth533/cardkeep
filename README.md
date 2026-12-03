<p align="center">
  <img src="docs/hero.png" alt="CardKeep — smarter credit card management, with a built-in card vault" width="100%">
</p>

<h1 align="center">CardKeep</h1>

<p align="center">
  <b>Smarter credit card management, to plan your expenses.</b><br>
  CardKeep follows every card's billing cycle — when each bill generates, when it's due, and which card to use next.<br>
  Plus a built-in vault: card details encrypted on your phone, revealed only with your fingerprint.
</p>

<p align="center">
  <a href="https://github.com/samarth533/cardkeep/releases/latest"><img alt="Download APK" src="https://img.shields.io/github/v/release/samarth533/cardkeep?label=Download%20APK&logo=android&color=3DDC84"></a>
  <a href="https://github.com/samarth533/cardkeep/actions/workflows/android.yml"><img alt="Build" src="https://github.com/samarth533/cardkeep/actions/workflows/android.yml/badge.svg"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/License-MIT-blue.svg"></a>
</p>

<p align="center">
  <img src="docs/demo.gif" alt="CardKeep demo: schedule of due dates, revealing a card, Unlock all" width="300">
</p>

<p align="center">⭐ <b>If CardKeep is useful to you, star the repo</b> — it helps others find it.</p>

---

## Why

With more than one credit card, each has its own **billing cycle** — a different bill date and a different due date. Planning a big purchase means knowing which card's bill is about to generate and which one has just started a new cycle, and nobody keeps that in their head. The card details themselves usually end up scattered across notes apps and screenshots.

## What CardKeep does

**Plan your spending around billing cycles**
- 📅 **Schedule** — every card's bill and payment dates in one place, sorted by what's due next and colour-coded: red within 3 days, yellow within 7, green after.
- ⚠️ **Which card to use next** — a card is flagged **Don't use** in the week before its bill generates, so you put that next expense on another card.
- 🔔 **Reminders** — notifications before each bill generates and before each payment is due, at a time you choose.

**Plus: a secure card vault**
- 🔐 **Card details, encrypted** — number, CVV, PIN and expiry are sealed with AES-256-GCM using a key held in the Android Keystore.
- 👆 **Fingerprint to reveal** — details stay masked until you confirm it's you; **Unlock all** opens every card for 60 seconds.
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

<sub>Screenshots and demo use fake sample cards (standard test numbers) from the `demo` build variant.</sub>

## Download

Grab the latest **`CardKeep-vX.Y.Z.apk`** from [Releases](https://github.com/samarth533/cardkeep/releases/latest) and open it on your phone (allow *Install unknown apps* for your browser or file manager when asked). Requires Android 8.0 or newer. Prefer to verify? Each release lists the APK's SHA-256, or you can [build it yourself](#build-from-source).

## Features

| | |
|---|---|
| **Due dates first** | Bill and payment days per card, the next payment at the top, and a countdown that changes colour as it gets close. |
| **Reminders** | Pick how many days before (on the day, 1, 2, 3, 5 or 7) for payments and for bill generation, and the time of day. Survives reboots. |
| **Cards on the card** | Each card is drawn like the real thing — network, type, colour and an EMV chip. Tap to reveal number, CVV and PIN in place; tap a value to copy it. |
| **Two ways to add cards** | Type them into CardKeep (default), or keep them in your own **Google Sheet** synced through a small Apps Script ([`sheet/Code.gs`](sheet/Code.gs), sample sheet in [`sheet/`](sheet)). |
| **Backups** | Password-protected backup files (PBKDF2 + AES-GCM) saved anywhere via the system picker — including Google Drive — and restored the same way. |
| **Polish** | Light/dark themes, frosted-glass navigation, snap-scrolling card carousel, haptic feedback, first-launch walkthrough. |

## Security model

Card details are treated as secrets at every layer. Nothing is sent anywhere unless you choose Google Sheet sync or export a backup.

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

**Known limitations** (honest list — see [SECURITY.md](SECURITY.md)): the fingerprint check protects what the UI shows; the Keystore key itself is not yet bound to biometric authentication ([#1](https://github.com/samarth533/cardkeep/issues/1)). With Google Sheet sync, anyone with your script URL *and* secret key can read that sheet. Banks generally advise against storing PINs — that field is optional.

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
docs/                    Screenshots, demo and banner
```

## Build from source

Requirements: JDK 17 and the Android SDK (or Android Studio).

```sh
git clone https://github.com/samarth533/cardkeep.git
cd cardkeep
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Without a `keystore.properties` file, release builds are signed with your local debug key. `./gradlew assembleDemo` builds a separate `com.samarth.cardkeep.demo` app pre-filled with sample cards and with screenshots allowed — useful for trying the UI. Never put real data in it.

## Optional: sync from a Google Sheet

1. Upload [`sheet/CardKeep-Template.xlsx`](sheet/CardKeep-Template.xlsx) to Google Drive and save it as a Google Sheet. Keep the whole sheet formatted as **Plain text**.
2. In the sheet: **Extensions → Apps Script**, paste [`sheet/Code.gs`](sheet/Code.gs) and replace `CHANGE-ME` with a long random secret (the app's **Generate** button creates one).
3. **Deploy → New deployment → Web app** · *Execute as: Me* · *Who has access: Anyone*.
4. In CardKeep: **Settings → Sync from a Google Sheet**, paste the `/exec` URL and the secret, then **Save & sync**.

The in-app **Setup guide** walks through the same steps.

## Roadmap

- [ ] Bind the Keystore key to biometric authentication ([#1](https://github.com/samarth533/cardkeep/issues/1))
- [ ] Home-screen widget for the next payment due ([#2](https://github.com/samarth533/cardkeep/issues/2))
- [ ] Add due dates to the phone's calendar ([#3](https://github.com/samarth533/cardkeep/issues/3))
- [ ] Automatic encrypted backup to Google Drive ([#6](https://github.com/samarth533/cardkeep/issues/6))
- [ ] Translations ([#5](https://github.com/samarth533/cardkeep/issues/5))
- [ ] Google Play / F-Droid listing

Ideas and votes welcome in [Issues](https://github.com/samarth533/cardkeep/issues).

## Contributing

Contributions are welcome — start with an issue labelled [`good first issue`](https://github.com/samarth533/cardkeep/labels/good%20first%20issue) and read [CONTRIBUTING.md](CONTRIBUTING.md). Found a security problem? Please report it privately as described in [SECURITY.md](SECURITY.md).

## Disclaimer

CardKeep is a personal project, not affiliated with any bank or card network. Store your PIN at your own discretion. Provided as-is under the [MIT License](LICENSE).
