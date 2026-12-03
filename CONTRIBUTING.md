# Contributing to CardKeep

Thanks for helping out! CardKeep is a small Kotlin + Jetpack Compose app, so most changes are approachable.

## Getting started

1. Fork and clone the repo, then open it in Android Studio (or use the command line).
2. Build and install:
   ```sh
   ./gradlew assembleDemo
   adb install -r app/build/outputs/apk/demo/app-demo.apk
   ```
   The **demo** variant installs as a separate app (`com.samarth.cardkeep.demo`), comes with fake sample cards and allows screenshots — use it for development so your real data is never involved.
3. Pick an issue — [`good first issue`](https://github.com/samarth533/cardkeep/labels/good%20first%20issue) ones are a good start. Comment on it so others know you're working on it.

## Making a change

- Keep pull requests focused on one thing, with a clear description and screenshots for UI changes.
- Match the existing style: Compose, `LocalPalette` colours, Material Symbols icons, and the app's spacing.
- Anything touching storage, encryption, the fingerprint gate or backups needs a short note on the security impact.
- Never commit real card data, secrets, keystores or `keystore.properties`.
- Run `./gradlew assembleRelease` before opening the PR; CI runs the same build.

## Reporting bugs and ideas

Use the issue templates. For security problems, **don't open a public issue** — see [SECURITY.md](SECURITY.md).
