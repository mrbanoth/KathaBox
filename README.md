# KathaBox — Audiobooks & Readable Books (INR ₹99)

**Pre-built Android APK:** [`apk/KathaBox-debug.apk`](apk/KathaBox-debug.apk)

KathaBox is a Jetpack Compose Android app featuring **real-time HTTPS images**, **real-time MP3 audio streaming + TextToSpeech narration**, **readable serif e-books**, **INR (₹) pricing starting at ₹79–₹99**, and **Dual Roles (`Reader / Listener` & `Author / Publisher`)** with a live **Mock Data JSON Viewer & Add Book Studio**.

---

## Pre-Built `.apk` Download

The installable `.apk` binary is already generated and saved in this project:

- **Direct APK in Repo:** [`apk/KathaBox-debug.apk`](apk/KathaBox-debug.apk)
- **Gradle Output Path:** `app/build/outputs/apk/debug/app-debug.apk`

You can also export/download `.apk` directly from Google AI Studio via **Settings / Export → Generate APK**, or install `apk/KathaBox-debug.apk` directly onto any Android device (Android 7.0+).

---

## Key Features Implemented

### 1. Real-Time Images & Real-Time Audio
- **Real-Time Images:** Book covers, author portraits, and profile avatars load from live HTTPS URLs via **Coil** with animated shimmer loading skeletons and automatic offline fallback to bundled assets in `app/src/main/assets/mock_data/images/`.
- **Real-Time Audio (`MediaPlayer` + `TextToSpeech`):**
  - **Studio MP3 Stream Mode:** Streams real-time MP3 audio tracks via `MediaPlayer` with buffering state, seek slider, chapter skipping, shuffle, and `1.0x`–`2.0x` speed control.
  - **Voice Narration (TTS) Mode:** Speaks the full chapter text aloud via Android `TextToSpeech`, and automatically falls back if offline.
- **Readable Book Mode:** Distraction-free chapter reader using bundled `Lora` serif typography with `Light`, `Sepia`, and `Dark` themes and adjustable text size (`14sp`–`26sp`).

### 2. Both Roles (`Reader / Listener` & `Author / Publisher`)
Switch seamlessly between roles in **Profile & Roles** or inside the **Studio** tab:
- **Reader / Listener Role:** Browse categories, unlock full books for **₹99 INR** (via KathaBox Wallet, UPI, or Card), bookmark favorites, listen to audio, and read chapters.
- **Author / Publisher Role (Studio Tab):**
  - **Add Book to Mock Data:** Publish new audiobooks & readable books with custom Title, Author, Category, INR price, real-time Cover Image URL, real-time MP3 Audio URL, and Chapter text—then immediately open, listen, read, or purchase your added book!
  - **Live Mock JSON Viewer:** Inspect the active JSON catalog (`assets/mock_data/kathabox_catalog.json` merged with newly added books) directly inside the app.
  - **Permissions Panel:** Shows `INTERNET`, `ACCESS_NETWORK_STATE`, and interactive Android 13+ runtime `POST_NOTIFICATIONS` permission request.

---

## Mock Data Folder
- `app/src/main/assets/mock_data/kathabox_catalog.json` — Complete JSON catalog with user profile, INR pricing, authors, books, chapters, real-time image/audio URLs, and notifications.
- `app/src/main/assets/mock_data/images/` — Local fallback artwork and hero illustrations.

---

## Build `.apk` Manually via Gradle

```bash
# Build Debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Copy to root apk folder
cp app/build/outputs/apk/debug/app-debug.apk apk/KathaBox-debug.apk

# Install onto a connected Android phone
adb install -r apk/KathaBox-debug.apk
```
