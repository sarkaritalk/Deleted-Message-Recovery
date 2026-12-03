# Recoverly — Deleted Message Recovery

A privacy-first Android recovery and backup app foundation, with a companion product website preview.

> **Development status:** early Android implementation. Notification-based capture and encrypted local storage have been added to the preview branch, but they still require a successful CI build and real-device testing. This is not a production recovery release.

## Project structure
- `android/` — native Android app (Kotlin + Jetpack Compose).
- `docs/` — responsive website and interactive product preview (GitHub Pages-ready).
- `docs/PRIVACY_AND_PLATFORM_LIMITS.md` — honest platform capabilities and limitations.
- `docs/ROADMAP.md` — staged implementation plan.

## Android build
Open the `android` folder in Android Studio (Giraffe or newer) and allow Gradle sync. Use JDK 17 and Android SDK 35. A GitHub Actions workflow builds a debug APK on pushes to the preview branch and pull requests to `main`; a successful run uploads a temporary debug APK artifact.

## Website preview
The `docs/` folder is a static website. To publish a preview, enable GitHub Pages for this repository with source **Deploy from a branch**, branch **preview/premium-app-foundation**, folder **/docs**. This only publishes the preview site; it does not affect any Sarkari Talk production website.

## Notification capture
After the user explicitly enables Android Notification Access, the preview app listens for notifications from WhatsApp, WhatsApp Business, Telegram, Instagram, and Messenger. It stores only the title/body text Android exposes, encrypting those fields with AES-GCM using an Android Keystore key before local SQLite storage. It cannot read private app databases, recover messages from before access was enabled, or reconstruct hidden notification previews. Device testing is still required.

## Privacy & safety
Message, call-log, and SMS content must remain on-device by default. Never commit signing keys, API secrets, user records, or private backups. Call-log/SMS features, backup export/restore, biometric lock, billing, account entitlements, release signing, and iOS support are not complete.

## Preview status
All work is on `preview/premium-app-foundation` and is proposed through a draft pull request. Do not merge to `main` or publish a production APK until build checks, privacy review, permission-flow testing, and device QA are complete.
