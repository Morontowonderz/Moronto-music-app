# Contributing

Thanks for helping with Mornica. It is an offline-first Android music player; please keep changes small and focused.

## Workflow

1. Branch from `main` with a short prefix: `feat/`, `fix/`, `chore/` or `docs/`.
2. Make a focused change with tests where the logic can be tested on the JVM.
3. Run the checks locally (JDK 21):

   ```bash
   ./gradlew assembleDebug testDebugUnitTest lintDebug assembleRelease
   ```

4. Open a pull request against `main` using the template. CI must be green before merge.
5. Never force-push shared branches, and never commit directly to `main`.

## Rules for this repository

- **Local audio only.** Playback uses files the user picked on their own device. Do not add streaming, downloaders, scrapers or other unauthorized audio sources, and do not add or ship audio you do not have rights to.
- **No network in the release app.** Do not add the `INTERNET` permission or network libraries; CI fails the build if the release manifest requests it.
- **Guest / local mode must keep working** with no account.
- **Privacy.** Do not add analytics, ads or tracking. Update `app/src/main/assets/privacy_policy.md` if what the app stores changes.
- **Secrets.** Never commit keystores (`*.jks`, `*.keystore`), `local.properties`, API keys or tokens.
- **Accessibility.** Every interactive control needs a spoken label and a touch target of at least 48 dp.
- **Honest claims.** In code, docs and pull requests, do not claim device behaviour, release readiness or audio quality that you have not verified.

## Style

Kotlin with Jetpack Compose. Follow the surrounding code. Keep user-facing strings out of logic where practical, and keep logs free of file names and personal data.
