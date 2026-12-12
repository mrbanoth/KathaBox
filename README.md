# KathaBox — Audiobooks & Readable Books (INR ₹99)

KathaBox is a modern Jetpack Compose Android application combining **Audiobooks** (powered by on-device Android `TextToSpeech` narration) and **Readable E-Books** (with Light, Sepia, and Dark reading themes and adjustable serif typography), priced in **INR (₹)** starting at **₹79–₹99**.

## Features

- **Home & Discovery**: Greeting header with Coil-loaded profile avatar, hero banner, horizontal Authors spotlight (`See All` directory), category filter tabs (`All`, `Fiction`, `Self-Help`, `Business`, `Sci-Fi`), live search, and notifications sheet.
- **Book Details & Chapter Locking**: Media preview player card with scrubber and playback controls, `Chapters` / `Descriptions` segmented pill tabs, free preview chapters, and locked premium chapters.
- **₹99 INR Checkout Flow**: Unlock full audiobooks & e-books using **KathaBox Wallet (₹ INR)**, **UPI**, or **Card** with instant chapter unlocking persisted in DataStore.
- **Audio Player**: Fullscreen audiobook player with real `TextToSpeech` narration, chapter skipping, shuffle, seek bar, and variable playback speeds (`1.0x`, `1.25x`, `1.5x`, `2.0x`), plus a persistent mini-player bar.
- **Readable Book Mode**: Distraction-free chapter reader using bundled `Lora` serif font, customizable text size (`14sp`–`26sp`), and `Light` / `Sepia` / `Dark` reading themes.
- **Saved, Library & Profile**: Bookmarks shelf, owned books library with chapter completion tracking, profile image loading & avatar switcher, wallet ₹500 top-up, and dark mode toggle.

## Mock Data Structure

All catalog content, authors, chapters, notifications, and initial user profile data live in:

- `app/src/main/assets/mock_data/kathabox_catalog.json`
- `app/src/main/assets/mock_data/images/` (cover art, hero banner artwork, user profile avatar, and author portraits)

Images are loaded asynchronously via **Coil** (`file:///android_asset/mock_data/images/...`) with animated shimmer loading skeletons.

---

## How to Build & Download the `.apk` File

### Option 1: Download `.apk` Directly from AI Studio
1. Open the **Settings / Export** menu in Google AI Studio.
2. Select **Build / Generate APK** (choose `.apk` instead of `.aab`).
3. Wait for the cloud Gradle build to finish and click **Download `.apk`** to save it directly to your device.

### Option 2: Build `.apk` Locally via Command Line (Gradle)

Ensure you have **JDK 17** and **Android SDK** configured, then run:

#### 1. Build Debug APK (Ready to Install on Any Android Phone)
```bash
./gradlew assembleDebug
```
**Output `.apk` location:**
```text
app/build/outputs/apk/debug/app-debug.apk
```

#### 2. Build Release APK
Set your keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
```bash
./gradlew assembleRelease
```
**Output `.apk` location:**
```text
app/build/outputs/apk/release/app-release.apk
```

### Installing the `.apk` on an Android Device
- Transfer `app-debug.apk` to your Android phone, tap the file, and allow **Install from unknown sources** when prompted; or
- Connect via USB debugging and run:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
