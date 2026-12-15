# Release blockers

Current scope: offline-first local playback (SAF import, Media3, crossfade, EQ, sleep timer, guest mode).

This list records what is still open before a public Play Store release. It makes no claim that
any item is done, and it sets no dates. Tick an item only with evidence (commit, Play Console
record, or device log).

## Public-release blockers

- [ ] **Release signing keystore.** A release keystore and signing config are not in the repo and
      must be created and stored securely by the owner. No signed release build has been verified.
- [ ] **Hosted privacy policy URL.** `docs/PRIVACY_POLICY.md` exists in the repo, but Play needs a
      publicly hosted URL.
- [ ] **Firebase web API key restriction (P1-7).** The key in `firebase-applet-config.json`
      (web prototype) must be restricted or rotated in the Google Cloud console by the owner.
- [ ] **Provenance / licence of `onboarding_bg.jpg`.** Confirm the source and licence of the
      onboarding background image, or replace it with an asset of known origin.

## Secondary owner items

- [ ] Support email confirmed for the store listing.
- [ ] IARC content rating questionnaire.
- [ ] Store graphics (icon, feature graphic, screenshots).
- [ ] Foreground service (media playback) declaration video.
- [ ] Target audience declaration.
- [ ] Data safety form (draft answers in `docs/PLAY_STORE_DECLARATIONS.md`; re-check them against
      the signed release build).

## Manual device tests not yet run

- [ ] TalkBack pass over the main screens.
- [ ] Bluetooth / Google Assistant media controls.
- [ ] Audio focus loss (call, other app) and resume.
- [ ] "Needs re-import" flow when a SAF grant is lost.
- [ ] Persisted-URI grant-cap warning.
- [ ] Smoke test on a signed release build.
