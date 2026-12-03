# Recoverly — Deleted Message Recovery

A privacy-first Android recovery and backup app foundation, with a companion product website preview.

> **Development status:** foundation and UI prototype. This is not yet a production recovery engine. Real device recovery requires Android permission flows, storage/database implementation, device testing, security review, and policy review.

## Project structure
- `android/` — native Android app (Kotlin + Jetpack Compose).
- `docs/` — responsive website and interactive product preview (GitHub Pages-ready).
- `docs/PRIVACY_AND_PLATFORM_LIMITS.md` — honest platform capabilities and limitations.
- `docs/ROADMAP.md` — staged implementation plan.

## Android build
Open the `android` folder in Android Studio (Giraffe or newer) and allow Gradle sync. Use JDK 17 and Android SDK 35.

## Website preview
The `docs/` folder is a static website. To publish a preview, enable GitHub Pages for this repository with source **Deploy from a branch**, branch **preview/premium-app-foundation**, folder **/docs**. This only publishes the preview site; it does not affect any Sarkari Talk production website.

## Privacy & safety
Message, call-log, and SMS content must remain on-device by default. Never commit signing keys, API secrets, user records, or private backups. Deleted message content can only be displayed if it was captured earlier from an accessible notification or restored from a user-provided backup. See the platform limitations document.

## Current scope
This initial foundation includes a polished dashboard prototype, custom curved bottom navigation with a raised Backup action, responsive website preview, Android Compose screen structure, and a clear implementation roadmap. Real recovery, backup/restore persistence, billing, account entitlements, and release signing are not claimed as complete.
