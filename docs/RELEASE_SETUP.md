# Recoverly release setup (private testing)

This repository does not store signing keys or passwords. Keep the upload keystore in a safe offline backup and never commit it to Git.

## 1. Create the upload key on your own Windows computer

Install Android Studio (or a JDK that includes `keytool`). Open PowerShell in a private folder and run:

```powershell
keytool -genkeypair -v -keystore recoverly-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias recoverly-upload
```

Choose a strong keystore password and key password when prompted. Save them in a password manager. Do not send them in chat or put them in source files.

Convert the keystore to a one-line Base64 value:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\recoverly-upload.jks")) | Set-Clipboard
```

## 2. Add four GitHub Actions secrets

Open repository Settings → Secrets and variables → Actions → New repository secret. Add:

- `ANDROID_UPLOAD_KEYSTORE_BASE64` — paste the Base64 value copied above.
- `ANDROID_UPLOAD_STORE_PASSWORD` — keystore password.
- `ANDROID_UPLOAD_KEY_ALIAS` — `recoverly-upload`
- `ANDROID_UPLOAD_KEY_PASSWORD` — key password.

Never add these values to a commit, issue, pull request, or chat. Keep a second secure backup of the JKS file.

## 3. Build the signed test bundle

After all four secrets are saved, open Actions → Android release bundle → Run workflow on `preview/premium-app-foundation`. A successful run creates the signed AAB and APK artifact `recoverly-signed-release`.

The AAB is intended for Google Play Console's Internal testing track. The APK is for controlled local QA only; because this app uses notification access, Play Protect may block internet-sideloaded copies. Do not turn off Play Protect to install it.

## 4. Google Play Console

Create the app in the owner's Play Console account, accept Play App Signing, upload the AAB under Testing → Internal testing, add your tester Google account, and publish the internal test. Google Play's own signing/distribution is the preferred way to test this notification-access app.

Internal testing supports up to 100 testers. The test link may take some time to become available.

## Important current scope

This is an early Android foundation, not a feature-complete recovery product. At this stage, notification text capture is implemented for eligible visible notifications after the user enables access. Backup/restore, SMS/call-log features, PIN/biometric vault, billing, and iOS are not implemented. Do not market or submit those as working features yet.
