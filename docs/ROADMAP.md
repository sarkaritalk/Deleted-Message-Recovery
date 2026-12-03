# Product roadmap

## Stage 1 — Foundation and preview
- [x] Repository structure and product documentation
- [x] Responsive website concept and interactive navigation
- [x] Curved bottom navigation with raised Backup action
- [x] Native Android Compose UI foundation
- [ ] Build and test on physical devices

## Stage 2 — Android permission-led capture
- [x] Notification Access onboarding and explanation
- [x] Notification listener for WhatsApp, WhatsApp Business, Telegram, Instagram, and Messenger package IDs
- [x] Encrypt captured notification title/body with Android Keystore AES-GCM before local SQLite storage
- [x] Recovery screen with permission status, refresh, and recent captured records
- [ ] Device test across Android versions and supported app notification formats
- [ ] Add deduplication, deletion controls, retention settings, and robust database migrations
- [ ] Validate redacted notifications, grouped notifications, and app-specific privacy behavior

## Stage 3 — Backup and private vault
- [ ] User-selected backup/export format
- [ ] Restore from validated user-provided backup
- [ ] PIN / biometric lock using platform security APIs
- [ ] Backup integrity checks and progress/error handling
- [ ] Call log / SMS implementation only where permissions and policy allow

## Stage 4 — Website, account and payments
- [ ] Finalize product name, logo, privacy policy, terms, and support
- [ ] Secure subscription entitlement service
- [ ] Payment integration after merchant setup and compliance review
- [ ] Play Store billing / eligible India alternative billing review
- [ ] APK signing, update strategy, release QA

## Stage 5 — iOS feasibility
- [ ] Limit scope to iOS APIs and App Store rules
- [ ] No cross-app notification, SMS, call-log, or private-chat recovery claims

> Implementation note: notification capture stores only notification title/body exposed by Android for the supported package IDs, after the user explicitly enables Notification Access. It does not read private app databases or recover notifications/messages from before access was enabled.
