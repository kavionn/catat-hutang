<div align="center">
  <img src="docs/assets/logo.svg" alt="Catat Hutang Piutang Logo" width="96" height="96" />
  <h1>Catat Hutang Piutang</h1>
  <p>An offline-first, ad-free Android app to track personal debts and receivables cleanly and securely.</p>

  <p><a href="README.md">Bahasa Indonesia</a> · <strong>English</strong></p>

  <p>
    <a href="https://github.com/kavionn/catat-hutang/releases/latest">
      <img src="https://img.shields.io/github/v/release/kavionn/catat-hutang?label=Release&style=flat" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android 7.0+" />
    <a href="https://github.com/kavionn/catat-hutang/actions/workflows/ci.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/kavionn/catat-hutang/ci.yml?branch=main&label=CI&style=flat" alt="CI Status" />
    </a>
  </p>
</div>

## Screenshots

| Home | Ledger List | Record Detail | Log Payment |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-beranda.png" alt="Home" width="200" /> | <img src="docs/screenshots/02-daftar-hutang.png" alt="Ledger List" width="200" /> | <img src="docs/screenshots/03-detail-catatan.png" alt="Record Detail" width="200" /> | <img src="docs/screenshots/04-catat-pembayaran.png" alt="Log Payment" width="200" /> |

## Key Features

- **Home Summary:** view active debts, active receivables, net active balance, upcoming due dates, and recent records on one screen, with one-tap shortcuts straight into filtered lists.
- **By-Person & Transaction Views:** manage records grouped **By Person** (with per-contact balance breakdowns and full history) or switch to individual **Transactions**. Includes instant search, type filters (*All*, *Debt*, *Receivable*), status filters (*All*, *Active*, *Settled*, *Overdue*), sorting (*Newest*, *Highest Remaining*, *Highest Amount*, *Due Soonest*, *Name A–Z*), previous-contact suggestions when adding records, and quick-dial buttons for saved phone numbers.
- **Installments, Proof Photos & Sharing:** record partial installments or automatic full settlements, choose payment methods (*Cash*, *Transfer*, *E-Wallet*, *QRIS*, or custom account labels), attach proof photos to records and individual payments, and share a text summary of any record.
- **Due Date Reminders:** scheduled notifications based on each record's due date and your preferred reminder time, automatically restored after device reboot.
- **App Security:** protect your ledger with a 4-digit PIN and optional device fingerprint / biometric unlock.
- **Multi-Language, Themes & Currencies:** built-in support for 7 languages (**Bahasa Indonesia**, **English**, **Bahasa Melayu**, **简体中文**, **Français**, **Deutsch**, **Português Brasil**) or follow system language; Light, Dark, or System theme; `IDR`, `MYR`, `SGD`, `USD`, and `EUR` currencies; auto-complete toggle when installments reach the full amount; responsive layout for phones and larger screens; and an interactive onboarding tour you can replay anytime from Settings.
- **Backup & Export:** back up and restore all records and payments as JSON, or export reports to CSV for Excel and Google Sheets.

## Download & Install

1. Open the [**Releases**](https://github.com/kavionn/catat-hutang/releases/latest) page and download the latest `.apk` file.
2. Open the downloaded APK on your Android device (requires **Android 7.0** or higher).
3. If prompted, allow installing from unknown sources (*Install unknown apps*), then complete the installation.

## Data Privacy

All records, preferences, and proof photos are stored **100% locally on your device** — no ads, no tracking, and no data sent to external servers.

---

<details>
<summary><strong>For Developers: Tech Stack, Project Structure &amp; Local Build</strong></summary>

### Tech Stack

| Component | Technology / Version |
|---|---|
| Language | Kotlin `2.0.21` |
| UI | Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose `2.8.4` |
| Localization | Built-in multi-language support (`ID`, `EN`, `MS`, `ZH_CN`, `FR`, `DE`, `PT_BR` + `SYSTEM`) |
| Local Database | Room `2.6.1` + KSP `2.0.21-1.0.27` (with schema export) |
| Preferences | DataStore Preferences `1.1.1` |
| Media & Serialization | Coil `2.7.0`, Kotlinx Serialization JSON `1.7.3`, Coroutines `1.9.0` |
| Reminders | `AlarmManager` + `BroadcastReceiver` (`BootReceiver`) |
| Security | AndroidX Biometric `1.1.0`, SHA-256 salted PIN hash |
| Android Target | `minSdk 24` (Android 7.0) · `compileSdk 35` · `targetSdk 35` · JVM `17` |
| Application ID | `id.catat.hutang` (`id.catat.hutang.debug` for debug builds) |

### Project Structure

```text
.
├── .github/workflows/          # CI & automated APK release workflows
├── docs/                       # Documentation logo & screenshots
├── app/
│   ├── schemas/                # KSP-exported Room database schemas
│   ├── src/main/java/id/catat/hutang/
│   │   ├── data/               # Room database, DAO, entities, repository, DataStore, JSON/CSV backup
│   │   ├── reminder/           # Alarm scheduling & due-date notification receivers
│   │   ├── ui/                 # ViewModel, theme, shared components, app tour, i18n, and Compose screens
│   │   └── util/               # Currency/date formatting, biometrics, and proof photo storage
│   ├── src/test/java/id/catat/hutang/
│   │                           # Unit test suite for domain logic, backup, formatting, theme, layout, i18n, tour, and PIN
│   ├── build.gradle.kts        # Build configuration, app version, R8, and signing
│   └── proguard-rules.pro      # R8/ProGuard rules for backup serialization
└── gradle/libs.versions.toml   # Dependency version catalog
```

### Local Build & Testing

Make sure **JDK 17** and **Android SDK (API 35)** are installed.

#### Windows (PowerShell)

```powershell
# Run all unit tests
.\gradlew.bat :app:testDebugUnitTest

# Build debug APK
.\gradlew.bat :app:assembleDebug

# Build release APK (R8 minify & shrinkResources enabled)
.\gradlew.bat :app:assembleRelease

# Build a single-ABI release APK (e.g., arm64-v8a)
.\gradlew.bat :app:assembleRelease -PonlyAbi=arm64-v8a
```

#### Linux / macOS

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

The release APK is written to `app/build/outputs/apk/release/app-release.apk`. To sign local release builds with a custom keystore, set the `RELEASE_KEYSTORE_PATH`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` environment variables before running `:app:assembleRelease`.

</details>
