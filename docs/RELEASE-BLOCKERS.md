# Release blockers

Current scope: offline-first local playback (SAF import, Media3, crossfade, EQ, sleep timer, guest mode).

This list records what is still open before a public Play Store release. It makes no claim that
any item is done beyond what is shown here, and it sets no dates. Tick an item only with evidence
(commit, Play Console record, or device log).

Build identity in this branch: `applicationId` `com.shadowspark.morontomornica`, `versionCode` **3**,
`versionName` `1.0.2`. Play Console already has versionCode 1 (1.0.0-oct19) and 2 (1.0.1-oct19);
**the owner must confirm 3 is above the last upload before building the bundle.**

## Public-release blockers

- [ ] **Release signing (owner action).** The Gradle signing config is in the repo and reads secrets
      from outside it. Play App Signing is already active for this app, so an original **upload key**
      already exists (it signed versionCodes 1 and 2).
      - Put that existing upload key's details in a gitignored `keystore.properties` at the repo
        root (keys: `storeFile`, `storePassword`, `keyAlias`, `keyPassword`), or set
        `MORNICA_KEYSTORE_PATH`, `MORNICA_KEYSTORE_PASSWORD`, `MORNICA_KEY_ALIAS`,
        `MORNICA_KEY_PASSWORD`. With neither present, release builds stay unsigned (CI is unaffected).
      - **Back up the upload keystore and its passwords offline** (password manager plus a second copy).
        If the upload key is lost, a reset needs a request to Play support.
      - Then build `./gradlew bundleRelease` and verify the `.aab` signer with `keytool -printcert -jarfile`
        against the upload certificate fingerprint shown in Play Console (Setup > App signing).
      - A *spare* keystore (`~/.mornica-signing/mornica-upload.jks`) was generated on the owner's laptop
        during this work before the existing key was known. It is **not** the Play upload key and must
        not be used for releases. Delete it, or keep it only as a spare; do not register it with Play.
- [ ] **Hosted privacy policy URL.** Policy text is final and matches the app (checked against the manifest,
      backup rules and source). It is published from `site/` by `.github/workflows/pages.yml` (only `site/`
      is public; the older `docs/` files are not). Expected URL:
      <https://morontowonderz.github.io/Moronto-music-app/privacy-policy.html>
      After this PR is merged, enable Pages once, then run the workflow:
      ```
      gh api -X POST repos/Morontowonderz/Moronto-music-app/pages -f build_type=workflow
      gh workflow run pages.yml --repo Morontowonderz/Moronto-music-app
      curl -sI https://morontowonderz.github.io/Moronto-music-app/privacy-policy.html | head -1   # expect 200
      ```
      Paste that URL into Play Console (App content > Privacy policy). Not live until those commands run.
- [ ] **Firebase web API key restriction (P1-7, owner action).** The Android app does **not** use Firebase:
      nothing under `app/src` or in the Gradle files references Firebase, Firestore or Google services.
      The key in `firebase-applet-config.json` is used only by the web prototype (`src/firebase.ts`).
      This key was not touched or printed. Owner steps, in Google Cloud Console (APIs & Services > Credentials):
      1. Open the browser API key for the Firebase project used by the web prototype.
      2. If the web prototype is not deployed anywhere, **delete the key** (and the Firebase web app) and remove
         `firebase-applet-config.json` from the repo in a later change.
      3. If it is deployed: set *Application restrictions* to **Websites (HTTP referrers)** listing only the real
         production origins, and *API restrictions* to only the APIs the web app calls (for example Identity Toolkit,
         Token Service, Cloud Firestore). Save, then test sign-in on the site.
      4. Check the key's usage and billing metrics for anything unexpected, and rotate it if in doubt.
- [x] **Provenance / licence of `onboarding_bg.jpg`.** Provenance could not be established: git history shows one
      commit (`453996c`, 2026-12-14, "swipeable onboarding with background"), the file has no EXIF or licence
      metadata, and no document mentions its source. It looked like generated or stock imagery of unknown origin,
      so it was **removed** and replaced by original vector art drawn in code
      (`scripts/gen-onboarding-bg.py` writes `res/drawable/onboarding_bg.xml`). Release APK before 2,327,499 bytes,
      after 2,191,291 bytes (unsigned). Marked done when this PR is merged.

## Secondary owner items

- [ ] **Support email confirmed.** `support@morontomusic.app` is used in the policy and listing drafts but has not
      been confirmed. Confirm the mailbox exists and is monitored, or change it (policy in both copies, then the listing).
- [ ] IARC content rating questionnaire (guidance in `docs/store/content-rating-notes.md`).
- [ ] Store graphics: 512x512 icon and 1024x500 feature graphic are generated in `docs/store/graphics/`;
      **phone screenshots are still needed**.
- [ ] Foreground service (media playback) declaration video (text in `docs/store/fgs-declaration.md`).
- [ ] Target audience declaration (recommendation in `docs/store/target-audience.md`; owner decides).
- [ ] Data safety form (draft in `docs/store/data-safety.md`; re-check against the signed bundle).
- [ ] Store listing copy review (`docs/store/listing.md`). Drafts only; nothing was submitted.

## In-app wording to review before release

- The in-app waitlist / "notify me" forms save an email locally and show "Waitlist confirmed", but nothing is
  sent anywhere. That can mislead users. Consider removing them or stating clearly that nothing is sent.
- Some bundled blog and Pro copy still talks about a "Global Catalog Streaming" launch (see
  `model/MusicoletModels.kt` and `MornicaApp.kt`). That is outside the current scope and could draw a
  store-policy question about advertising features that are not in the app. Not changed in this PR.

## Manual device tests not yet run

- [ ] TalkBack pass over the main screens.
- [ ] Bluetooth / Google Assistant media controls.
- [ ] Audio focus loss (call, other app) and resume.
- [ ] "Needs re-import" flow when a SAF grant is lost.
- [ ] Persisted-URI grant-cap warning.
- [ ] Smoke test on a build signed with the real upload key.
