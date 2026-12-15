## What and why

<!-- What does this change do, and why? Link any issue. -->

## How it was verified

<!-- Paste the commands you ran and their results. Say plainly what was NOT verified (for example "not tested on a device"). -->

- [ ] `./gradlew assembleDebug testDebugUnitTest lintDebug` passes
- [ ] `./gradlew assembleRelease` passes (if build files, manifest or ProGuard changed)

## Checklist

- [ ] Focused change; no unrelated edits or deleted tests
- [ ] Local audio only: no streaming, downloader, scraper or other unauthorized audio source
- [ ] No `INTERNET` permission, analytics or ads added; guest / local mode still works
- [ ] New interactive UI has a spoken label and a 48 dp touch target
- [ ] No secrets, keystores or personal data committed
- [ ] Docs or the privacy policy updated if behaviour or stored data changed
