# Recoverly — Deleted Message Recovery

A privacy-first Android app foundation for notification-based message capture, encrypted local storage, backup, and a private vault.

> **Development status:** This repository is being promoted to `main` as a version-controlled production baseline for continued development and testing. This is **not** a public production release and is **not** ready for Google Play submission. Features must be described according to their verified status below.

## Implemented Android foundation
- Optional Notification Access capture for eligible visible notifications from WhatsApp, WhatsApp Business, Telegram, Instagram, and Messenger.
- Locally encrypted notification title/body fields using Android Keystore AES-GCM.
- Duplicate notification-update suppression and a bounded local history.
- Password-encrypted Recoverly notification-history backup export/restore (AES-GCM + PBKDF2), with automated unit tests.
- Private file vault using Android Keystore AES-GCM, PIN verification, and biometric/device-credential unlock prompt.
- Hindi/English interface and dark/light appearance settings.
- Screen transitions and background processing for backup/file operations.
- Separate debug application ID suffix so test APK installs alongside the older preview app.

## Known limitations and verification still required
- Notification capture starts only after the user grants Notification Access. Hidden previews, notifications without message text, older messages, disappearing messages, and media are not guaranteed.
- Recoverly does not read private WhatsApp or Instagram databases and cannot directly fetch deleted chats from those services.
- WhatsApp chat restoration must be performed inside WhatsApp from an eligible backup.
- WhatsApp private call history, phone call-log backup, and SMS backup/restore are not implemented. Android permission and Google Play eligibility requirements must be reviewed before implementing these sensitive features.
- Backup currently includes captured notification history only. Vault files must be exported separately from the unlocked vault; portable encrypted vault backup is not implemented.
- Real-device regression testing is still required for notification formats, backup/restore, PIN, biometrics, vault file handling, key-loss behavior, accessibility, localization, and small-screen layouts.
- A successful CI build does not replace physical-device testing.

## Build and test
- Android project directory: `android/`
- JDK: 17; Android SDK: 35.
- GitHub Actions runs unit tests, assembles a debug APK, and uploads a temporary debug APK artifact.
- The debug test package uses `com.recoverly.app.preview.test`; the intended release application ID is `com.recoverly.app`.

## Production baseline versus public release
- Merging to `main` establishes the production **source-code baseline** for continued work and regression tracking.
- It does not mean every planned feature is complete, does not create a signed release build, and does not authorize public distribution.
- Before any Google Play release: complete physical-device QA, permission-flow checks, accessibility and localization review, privacy policy/terms/support details, data-safety declarations, release signing/update strategy, and Google Play policy/target API review.
- Do not submit to Google Play or advertise unimplemented capabilities as available.
