# Product roadmap

## Stage 1 — Android foundation and preview
- [x] Native Android Compose UI foundation and navigation
- [x] Hindi / English setting
- [x] Dark / light appearance setting
- [x] Launcher icon and app branding foundation
- [x] Smooth animated screen transitions
- [ ] Physical-device layout, accessibility, and performance QA

## Stage 2 — Notification-based message capture
- [x] Notification Access onboarding and explanation
- [x] Listener for WhatsApp, WhatsApp Business, Telegram, Instagram, and Messenger
- [x] Capture only visible notification title/body text after explicit permission
- [x] Encrypt captured title/body with Android Keystore AES-GCM before local SQLite storage
- [x] Recovery screen with permission status, refresh, and recent captures
- [x] Refresh permission/capture state when returning to the app
- [x] Suppress repeated updates for the same notification
- [x] Bound local history to the latest 10,000 records
- [ ] Test real notification formats and privacy settings across supported Android versions
- [ ] Add user-controlled retention and per-record delete controls

## Stage 3 — Backup and private vault
- [x] Password-encrypted notification-history export/restore
- [x] AES-GCM authentication, bounded archive size, strict archive parsing, and duplicate-safe import
- [x] Unit tests for round-trip, wrong password, tampering, trailing bytes, and passphrase clearing
- [x] Private file vault with Android Keystore AES-GCM encryption
- [x] PIN hashing with PBKDF2, failed-attempt cooldown, and biometric/device-credential unlock prompt
- [ ] Physical-device tests for PIN, biometric, file import/export, and key-loss behavior
- [ ] Portable encrypted vault backup format
- [ ] Call-log and SMS features only if a compliant permission/role model and eligible Play distribution path are established

## Stage 4 — Release readiness
- [ ] Full Hindi/English screen audit
- [ ] Dark/light contrast and small-screen layout audit
- [ ] TalkBack and accessibility review
- [ ] Privacy policy, terms, support contact, and data-safety declarations
- [ ] APK signing and update strategy
- [ ] Google Play policy and target API review
- [ ] Final physical-device regression testing

## Platform limits
Recoverly must never promise recovery that Android or the source app does not provide. Notification Access captures only eligible visible notification text after permission is enabled. It cannot read private app databases, bypass encryption, or recover older messages from service servers. WhatsApp chat restoration must use WhatsApp own supported backup/restore process. Call-log and SMS access is subject to Android role/permission rules and Google Play policy.
