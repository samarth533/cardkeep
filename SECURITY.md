# Security policy

CardKeep stores sensitive card details, so security reports are taken seriously.

## Reporting a vulnerability

Please **do not open a public issue**. Use GitHub's private
[**Report a vulnerability**](https://github.com/samarth533/cardkeep/security/advisories/new) form instead,
with steps to reproduce and the affected version. You'll get a response as soon as possible, and credit in
the release notes if you'd like it.

## How CardKeep protects data

- Card data is stored only on the device, encrypted with AES-256-GCM using a non-exportable key generated in the Android Keystore.
- Files live in `noBackupFilesDir`; Android cloud and device-to-device backups are disabled for the app.
- Full card number, CVV and PIN are shown only after a `BiometricPrompt` check (strong biometric or device credential).
- `FLAG_SECURE` blocks screenshots, screen recording and the recents preview; copied values are marked sensitive and cleared after 45 seconds.
- Backup files are encrypted with a key derived from your password (PBKDF2-HMAC-SHA256, 210,000 iterations, AES-256-GCM).
- No analytics, no third-party servers. The only network use is the optional Google Sheet sync you configure.

## Known limitations

- The Keystore key is not yet bound to biometric authentication, so the fingerprint check protects what the UI shows rather than the key itself. Code running as the app could decrypt the files.
- Google Sheet sync relies on a secret key in the Apps Script URL; anyone with both the URL and the secret can read that sheet, and the sheet itself is stored in plain text in your Google account.
- Release APKs are signed with the project's own key, not distributed through Google Play.

## Supported versions

Only the latest release receives fixes.
