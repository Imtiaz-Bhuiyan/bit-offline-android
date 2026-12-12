# Bit Offline — Android 1.1

Private tablet and phone desk companion. The app runs entirely on-device, with bundled UI assets, no INTERNET permission, blocked WebView networking, and Android backup disabled.

Features: animated emotional reactions, touch gaze tracking, petting, shake reactions, optional hunt and peek modes, focus timers, local tasks, XP, reaction game, breathing, night mode, water check-ins, 20-20-20 eye breaks, weekly care statistics, low battery warnings and foreground screen awake.

## Build
GitHub Actions builds a debug APK with JDK 17, Gradle 8.9 and Android SDK 35. Download the artifact from a successful Actions run, extract it, and install app-debug.apk. For local builds use Android Studio or Gradle 8.9 with SDK 35: gradle :app:assembleDebug.

## Limitations
Bit is a full-screen companion, not an overlay or cross-app monitor. Its focus timer can pause when the app is backgrounded; it does not identify other apps. Emotions are scripted rather than conversational AI. Active sessions are not restored after process termination. The native APK and device behavior need testing. Runner-generated debug signing keys can differ between builds; use a stable private signing key for future updates to preserve local data. Never commit signing keys or personal app data.
