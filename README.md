# Recoverly — Deleted Message Recovery

A privacy-first Android app preview for notification-based message capture, encrypted local storage, backup, and a private vault.

> **Development status:** Android preview implementation. The latest preview branch includes notification capture for supported apps, encrypted local records, password-protected export/restore of captured notification history, and an encrypted private vault. CI builds a debug APK, but real-device QA and release checks are still required. This is not a production recovery release.

## Current Android capabilities
- Optional Notification Access capture for eligible visible notifications from WhatsApp, WhatsApp Business, Telegram, Instagram, and Messenger.
- Locally encrypted notification title/body fields using Android Keystore AES-GCM.
- Duplicate notification-update suppression and a bounded local history.
- Password-encrypted Recoverly notification-history backup export/restore (AES-GCM + PBKDF2).
- Private file vault using Android Keystore AES-GCM, PIN verification, and biometric/device-credential unlock prompt.
- Hindi/English interface and dark/light appearance settings.
- Smooth screen transitions; backup encryption and file processing are moved off the main UI thread.

## Important limitations
- Notification capture starts only after the user grants Notification Access. Hidden previews, notifications without message text, older messages, disappearing messages, and media are not guaranteed.
- Recoverly does not read private WhatsApp or Instagram databases and cannot directly fetch deleted chats from those services.
- WhatsApp chat restoration must be performed inside WhatsApp from an eligible backup.
- WhatsApp private call history, phone call-log backup, and SMS backup/restore are not implemented in this preview. Android permission and Google Play eligibility requirements must be reviewed before implementing these sensitive features.
- Recoverly backup currently includes captured notification history only. Vault files must be exported separately from the unlocked vault.

## Build and test
- Android project directory: android/
- JDK: 17; Android SDK: 35.
- GitHub Actions runs unit tests, assembles a debug APK, and uploads a temporary debug APK artifact.
- A successful CI build does not replace physical-device testing.

## Release gate
Do not merge to main or publish a production APK until real-device QA, permission-flow checks, accessibility and localization review, privacy policy review, release signing, and Play policy review are complete. All current changes remain on preview/premium-app-foundation.
