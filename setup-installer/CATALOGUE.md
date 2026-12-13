# Adding or updating apps

Setup 1.1.0 and later load the signed catalogue from the `setup-installer` branch:

- `setup-installer/catalogue.json`
- `setup-installer/catalogue.sig`

The bundle includes a verified fallback list and the public certificate of the existing installer key. The private key and password remain outside source control in the private signing directory. Only someone holding that key can publish an accepted catalogue. Fetches use HTTPS; no installed-app inventory or account data is sent.

To add an app, provide its final signed APK and approved name. Verify its package ID, Android version code/name, minimum SDK, byte size, SHA-256, and signing certificate. Publish the final APK at a stable HTTPS download URL, then add an entry using the same fields as the existing apps. Each app must have a unique `id` and `packageName`. Optional Fire TV variants use `fireTvUrl`, `fireTvSha256`, and `fireTvSize`, independent of the app's position in the list.

Increment `catalogueVersion` for every content change. Keep `schemaVersion: 1` and `minInstallerCode: 3` while using this schema. Run `python sign-catalogue.py` with the private installer signing key available, then run `python test.py`. This updates the bundled source fallback and creates a detached RSA/SHA-256 signature. Commit `catalogue.json` and `catalogue.sig` together to the existing branch; include the source fallback if desired. No public APK rebuild is needed for users already running Setup 1.1.0 or later. The installer checks on launch and through Refresh app list.

The publisher signs exact JSON bytes, so do not reformat or edit the JSON after signing. A revision may not be reused for different content. Runtime validation rejects unsigned/tampered payloads, rollback revisions, duplicate IDs/packages, invalid release metadata, non-HTTPS URLs, unsupported schemas and catalogues requiring newer Setup versions. Lists support up to 60 apps. Offline or failed verification retains the last good list. The installer checks each APK's byte size, hash, package, version and signer before Android asks for confirmation.

The list is held fixed during an install sequence; verified updates are applied afterward. An interrupted install is tracked by package identity rather than row number. Package visibility covers launchable apps so future ordinary apps can be discovered without adding a package name to the APK manifest. Android still controls installation and VPN authorization.

The fifth entry is the branded VPN release (SHA-256 `72f9e69bae49babb206c5a99fd66cc620a7babce09c0991798a7ea5ff18e9177`), not the experimental login-branding build. Existing VPN logins are preserved when its installed signing certificate matches. Vendor-signed copies are blocked from replacement; Setup never uninstalls them or clears their data.

## Keeping published versions current

`python sync-catalogue.py` audits the approved entries against their official published releases. Launcher and Movies use their canonical updater feeds; Player, Cleaner and the branded VPN use matching stable release assets. Drafts, prereleases and unrelated apps are excluded. Run with `--apply` to download and verify newer APKs, advance the revision and sign locally. Run with `--publish` in a clean checkout to fast-forward the catalogue branch, perform the same checks, run policy tests, commit and push only the signed list and bundled fallback.

Use the original private Setup key through `SETUP_SIGNING_DIR`; `GH_EXE`, `ANDROID_HOME` and `JAVA_HOME` may configure local tools. The private key is never uploaded. Every changed APK must match the approved package and certificate pin and advance its Android version code. Feed hashes are checked, and both Launcher variants must agree on identity/version. Existing entries are never downgraded; same-version hash changes stop the run. A failed check is not published.

An hourly local Codex maintenance check runs the publisher from the dedicated Setup worktree. It runs when the computer and Codex scheduling are available; this is not a server-side real-time guarantee. Existing Setup users receive the signed catalogue at launch or through **Refresh app list**, without reinstalling Setup or changing other apps' settings. No automatic APK installation occurs.

## Rainman's App Armoury

Downloader code **4133425** resolves to the maintainer-hosted `RainmanAppArmory.apk` URL pinned in the signed catalogue. App identity is `ca.rainman.store`. Setup retains its byte-size, hash and signing-certificate checks, including for this third-party entry. The hourly synchroniser checks that exact source and only accepts a higher Android version code with the pinned signer; a changed APK reusing the same version code is blocked for review. This does not rebuild or re-sign Rainman's APK. Setup users receive the new entry through Refresh app list; existing bundled cards work without an installer rebuild.

## Projectivy Icon Pack 1.1.9

The requested icon pack is linked directly to the developer's GitHub release: `https://github.com/SicMundus86/ProjectivyIconPack/releases/download/1.1.9/Projectivy_Icon_Pack_1.1.9.apk`. Package `dev.projectivy.blueprint.app`, Android version code 119, minimum Android API 21. Its published SHA-256, downloaded size and APK signature were verified before signing the catalogue entry. The APK is not re-hosted or re-signed. Future stable icon-pack APKs are checked from the same developer repository. It is the icon-pack app, not the Projectivy launcher, and installation does not change the default Home app or automatically switch ShadowFox's selected icon style.

## ShadowFox Mail — Android APK only

The requested Mail entry links only to `ShadowFox-Mail-Android-26.0-beta6.apk` from its published `shadowfox-mail-android-26.0-beta6` release. The card is explicitly labelled **Android Beta** (26.0-shadowfox-beta.6, code 39053), matching the canonical `main/mail/mail-update.json` feed at addition. Package `ca.shadowfoxtv.mail`, minimum Android API 24, with ARM32/ARM64/x86/x86_64 binaries. APK size/hash/package/version/signature were verified before signing this catalogue revision. No Windows/desktop Mail installer is included. Mail now follows the publisher-selected canonical Android Mail feed, including its currently published beta channel. Its card title remains ShadowFox Mail; actual APK version metadata is retained for accurate upgrade checks.

## Complete latest-release coverage and pre-install refresh

All nine catalogue IDs have explicit latest-version sources. Launcher, Movies and Mail follow their canonical publisher update feeds. Player, Cleaner and VPN use their official stable GitHub assets; Projectivy uses SicMundus86/ProjectivyIconPack stable APK releases; Ultimate File Manager uses Kilowatch/ultimate-file-manager-pro's stable **tv-foss-release.apk**, excluding desktop/mobile companion downloads; Armoury uses its pinned maintainer-hosted APK. Package and certificate pins, forward version codes and hashes remain required. Unknown/missing app IDs stop publication instead of silently omitting maintenance.

The local hourly maintenance task checks all nine sources and signs/publishes catalogue updates when newer APKs pass verification. This is the latest verified catalogue at the last successful run, not a promise of immediate detection while this computer is offline. Setup 1.2.2 refreshes that signed catalogue before starting an individual or batch installation. A chosen app is tracked by package ID across reordered lists; removed entries stop safely. If the refresh fails, Retry/Use saved list/Cancel makes any offline use of an older list explicit. A batch remains fixed once it starts.

## Mail Elite rename — staged product identity

The Setup card title is now **ShadowFox Mail Elite**, as requested. Package `ca.shadowfoxtv.mail`, the `shadowfox-mail` catalogue ID, existing APK signer pin and updater feed path are retained. The published Android binary is currently the original Beta 6 build and its installed-app label has not yet been changed: original Android source/signing material was not available in this local workspace at the time of this catalogue revision. A compatible renamed Android build must use that original key and a higher version code; do not replace it with a newly signed edition or claim the app-wide rename complete from this catalogue-only change.
