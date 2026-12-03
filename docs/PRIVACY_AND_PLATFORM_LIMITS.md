# Privacy & platform limits

This product must never promise recovery that the operating system or source backup cannot provide.

## Android messages
- User must explicitly enable Notification Access.
- Only content delivered in notifications after permission is granted can be captured.
- Hidden previews, redacted notifications, or generic “new message” alerts do not reveal message bodies.
- This does not read private app databases, bypass encryption, or retrieve messages from app servers.
- Media, disappearing messages, and older notifications are not guaranteed.

## Call history and SMS
- A phone number or OTP alone cannot restore deleted call logs or SMS.
- Restore requires a user-provided backup or permitted device backup source.
- Future call/SMS backup is subject to Android permissions, default app roles, and Google Play policy eligibility.
- Carrier records are separate from device records and generally do not include SMS body text.

## iOS
iOS does not provide a general third-party API to read other apps' notifications, SMS, call history, or private messaging databases. An iOS edition must be scoped to APIs and features Apple permits; it cannot promise Android-equivalent recovery.

## Data handling requirements
- Message, call, and SMS content remains local by default.
- Optional account service should handle account and billing entitlements only, never private records.
- Use Android Keystore / iOS Keychain, encrypted local storage, explicit export controls, and secure deletion.
- Never commit secrets, signing keys, personal records, or backup files.
- Complete security and privacy-policy reviews before public release.
