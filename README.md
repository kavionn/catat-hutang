<div align="center">
  <img src="docs/assets/logo.svg" alt="Logo Catat Hutang Piutang" width="96" height="96" />
  <h1>Catat Hutang Piutang</h1>
  <p>Aplikasi Android untuk mencatat hutang dan piutang pribadi secara offline, praktis, aman, dan tanpa iklan.</p>

  <p><strong>Bahasa Indonesia</strong> · <a href="README.en.md">English</a></p>

  <p>
    <a href="https://github.com/kavionn/catat-hutang/releases/latest">
      <img src="https://img.shields.io/github/v/release/kavionn/catat-hutang?label=Rilis&style=flat" alt="Rilis Terbaru" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android 7.0+" />
    <a href="https://github.com/kavionn/catat-hutang/actions/workflows/ci.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/kavionn/catat-hutang/ci.yml?branch=main&label=CI&style=flat" alt="Status CI" />
    </a>
  </p>
</div>

## Tampilan Aplikasi

| Beranda | Daftar Catatan | Detail Catatan | Catat Pembayaran |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-beranda.png" alt="Beranda" width="200" /> | <img src="docs/screenshots/02-daftar-hutang.png" alt="Daftar Catatan" width="200" /> | <img src="docs/screenshots/03-detail-catatan.png" alt="Detail Catatan" width="200" /> | <img src="docs/screenshots/04-catat-pembayaran.png" alt="Catat Pembayaran" width="200" /> |

## Fitur Utama

- **Ringkasan Beranda:** pantau total hutang aktif, total piutang aktif, posisi bersih aktif, daftar jatuh tempo terdekat, dan catatan terbaru dalam satu layar, lengkap dengan pintasan filter langsung dari kartu ringkasan.
- **Tampilan Per Orang & Transaksi:** kelola semua hutang dan piutang dalam mode **Per Orang** (rekap saldo dan riwayat lengkap per kontak) atau mode **Transaksi** satuan. Dilengkapi pencarian instan, filter jenis (*Semua*, *Hutang*, *Piutang*) & status (*Semua*, *Aktif*, *Lunas*, *Terlambat*), urutan (*Terbaru*, *Sisa Terbesar*, *Nominal Terbesar*, *Jatuh Tempo Terdekat*, *Nama A–Z*), saran kontak otomatis saat mencatat, serta tombol panggilan cepat ke nomor kontak.
- **Cicilan, Bukti & Berbagi Ringkasan:** catat pembayaran bertahap maupun pelunasan otomatis, pilih metode pembayaran (*Tunai*, *Transfer*, *E-Wallet*, *QRIS*, atau label akun khusus), lampirkan foto bukti pada catatan maupun setiap cicilan, dan bagikan ringkasan catatan ke aplikasi lain.
- **Pengingat Jatuh Tempo:** notifikasi otomatis sesuai tanggal jatuh tempo dan jam pengingat pilihan Anda, tetap terjadwal ulang meski perangkat baru dinyalakan ulang.
- **Keamanan Aplikasi:** lindungi catatan dengan PIN 4 digit serta dukungan kunci sidik jari / biometrik perangkat.
- **Multi-Bahasa, Tema & Mata Uang:** mendukung 7 bahasa (**Bahasa Indonesia**, **English**, **Bahasa Melayu**, **简体中文**, **Français**, **Deutsch**, **Português Brasil**) atau ikuti bahasa perangkat; pilihan tema terang, gelap, atau sistem; mata uang `IDR`, `MYR`, `SGD`, `USD`, dan `EUR`; opsi selesai otomatis saat cicilan lunas; dukungan tata letak responsif (ponsel & layar lebar); serta tur panduan interaktif yang bisa diputar ulang dari Pengaturan.
- **Backup & Ekspor Data:** cadangkan dan pulihkan seluruh catatan beserta cicilan menggunakan file JSON, atau ekspor laporan ke format CSV untuk Excel dan Google Sheets.

## Cara Unduh & Pasang

1. Buka halaman [**Releases**](https://github.com/kavionn/catat-hutang/releases/latest) dan unduh file `.apk` versi terbaru.
2. Buka file APK yang sudah diunduh di ponsel Android Anda (minimal **Android 7.0**).
3. Jika diminta, izinkan pemasangan aplikasi dari sumber tidak dikenal (*Install unknown apps*), lalu lanjutkan proses instalasi.

## Privasi Data

Seluruh catatan transaksi, preferensi, dan foto bukti tersimpan **100% secara lokal di perangkat Anda** tanpa iklan, tanpa pelacakan, dan tanpa pengiriman data ke server mana pun.

---

<details>
<summary><strong>Untuk Pengembang: Spesifikasi Teknis, Struktur Proyek &amp; Build Lokal</strong></summary>

### Spesifikasi Teknis

| Komponen | Teknologi / Versi |
|---|---|
| Bahasa | Kotlin `2.0.21` |
| UI | Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose `2.8.4` |
| Lokalisasi | Multi-bahasa bawaan (`ID`, `EN`, `MS`, `ZH_CN`, `FR`, `DE`, `PT_BR` + `SYSTEM`) |
| Database Lokal | Room `2.6.1` + KSP `2.0.21-1.0.27` (dengan ekspor skema) |
| Preferensi | DataStore Preferences `1.1.1` |
| Media & Serialisasi | Coil `2.7.0`, Kotlinx Serialization JSON `1.7.3`, Coroutines `1.9.0` |
| Pengingat | `AlarmManager` + `BroadcastReceiver` (`BootReceiver`) |
| Keamanan | AndroidX Biometric `1.1.0`, SHA-256 salted PIN hash |
| Target Android | `minSdk 24` (Android 7.0) · `compileSdk 35` · `targetSdk 35` · JVM `17` |
| Application ID | `id.catat.hutang` (`id.catat.hutang.debug` untuk build debug) |

### Struktur Proyek

```text
.
├── .github/workflows/          # Workflow CI & rilis APK otomatis
├── docs/                       # Aset logo & tangkapan layar dokumentasi
├── app/
│   ├── schemas/                # Skema database Room yang diekspor KSP
│   ├── src/main/java/id/catat/hutang/
│   │   ├── data/               # Room database, DAO, entitas, repository, DataStore, backup JSON/CSV
│   │   ├── reminder/           # Penjadwalan alarm & receiver notifikasi jatuh tempo
│   │   ├── ui/                 # ViewModel, tema, komponen bersama, tur panduan, i18n, dan layar Compose
│   │   └── util/               # Format mata uang/tanggal, biometrik, dan penyimpanan foto bukti
│   ├── src/test/java/id/catat/hutang/
│   │                           # Suite unit test domain, backup, format, tema, layout, lokalisasi, tur, dan PIN
│   ├── build.gradle.kts        # Konfigurasi build, versi aplikasi, R8, dan signing
│   └── proguard-rules.pro      # Aturan R8/ProGuard untuk serialisasi backup
└── gradle/libs.versions.toml   # Katalog versi dependensi
```

### Build & Pengujian Lokal

Pastikan **JDK 17** dan **Android SDK (API 35)** sudah terpasang.

#### Windows (PowerShell)

```powershell
# Jalankan seluruh unit test
.\gradlew.bat :app:testDebugUnitTest

# Build APK debug
.\gradlew.bat :app:assembleDebug

# Build APK release (R8 minify & shrinkResources aktif)
.\gradlew.bat :app:assembleRelease

# Build APK release khusus satu ABI (misalnya arm64-v8a)
.\gradlew.bat :app:assembleRelease -PonlyAbi=arm64-v8a
```

#### Linux / macOS

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Hasil APK release tersimpan di `app/build/outputs/apk/release/app-release.apk`. Untuk signing rilis lokal dengan keystore kustom, atur environment variable `RELEASE_KEYSTORE_PATH`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, dan `RELEASE_KEY_PASSWORD` sebelum menjalankan `:app:assembleRelease`.

</details>
