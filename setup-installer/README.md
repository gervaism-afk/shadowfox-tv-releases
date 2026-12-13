# ShadowFox TV Platinum Setup 1.2.2

1.2.2 checks the latest signed app list before beginning downloads and keeps the selected package across list changes. Failed refreshes offer Retry, explicit saved-list use or Cancel. The Mail card title is ShadowFox Mail. The catalogue synchroniser covers all nine approved apps, including the official Mail feed and third-party TV/icon-pack releases.

1.2.1 adds bundled original app icons for Rainman's App Armoury, Projectivy Icon Pack and Ultimate File Manager Pro. Hyphenated catalogue IDs now resolve their corresponding icon resources. The installer continues to use the signed live app list, and existing settings/download verification are retained.

1.2.0 extends the metallic ShadowFox collection artwork to Setup's legacy/adaptive/themed icons, Android TV banner, Fire TV tile, and app cards. Setup now checks its own signed update feed at launch and offers **Check for Setup updates** and **Update Setup**. Downloads are verified against the signed release's size, hash, package, version, and the currently installed Setup signing certificate before opening Android's installer. Updating Setup preserves its settings and the other apps. The existing app catalogue refresh remains independent.

1.1.1 adds legacy signing-metadata compatibility for older Android/Fire OS package managers and verifies downloaded archives using an `.apk` filename. Missing or ambiguous signers still block installation, and checksum/package/version/certificate pins remain required.

Downloader code: **7517046**. The original installer signing key is retained. Install 1.2.0 once over older Setup versions to get the new self-updater; older versions only update the app list.

Standalone, dependency-free Android installer for the approved stable Launcher Pro, Platinum Player, Movies & Series, Ultra Cleaner and branded ShadowFoxTV Ultimate VPN releases, plus Rainman's App Armoury (Downloader 4133425). The signed catalogue supplies their current versions. Phantom Guard is excluded.

The app list checks for signed updates on launch and with Refresh app list. Future apps and release revisions can be published to the catalogue without rebuilding Setup. The bundled list and last verified saved list work offline. A list update cannot change an installation sequence in progress. See `CATALOGUE.md` for the maintenance workflow and validation rules.

Automatic Fire TV detection selects the Fire TV launcher APK. Android / Google TV, phone, and tablet use the Android edition. Device options allow an explicit launcher-edition override. Minimum installer Android version is 7.0; Movies & Series requires 7.1. All controls support touch and D-pad focus.

Install remaining downloads one release at a time, verifies its exact size, SHA-256, package name, version code, and signing certificate, then opens Android's confirmation screen. Choose Done to return to Setup and continue. Individual installation is also available. Cancellation or failure stops the sequence and allows retry. Only the current verified APK is exposed through a read-only, non-exported content provider with temporary grants. Downloads are streamed on a worker thread over HTTPS with bounded size, timeouts, redirect limits, free-space checks, and cancellation.

Existing signed apps at or above the pinned version are kept. A mismatched installed signer blocks replacement without uninstalling or deleting data. Fresh installs use the published apps' existing defaults; accounts, activation, launcher categories, appearance, and settings stay inside their respective apps. Open collection links to each app for first-run setup and sign-in. Choose home app opens the Android system chooser. Fire TV explains its Home-button limitation rather than claiming to replace Amazon Home. Setup does not write other apps' private settings or silently grant permissions.

## Build

Use JDK 17 or later, Python 3, Android SDK platform 35 and build-tools 35.0.0. Set `JAVA_HOME` and `ANDROID_HOME`, then run:

```
python test.py
python build.py
```

`build.py` creates a dedicated release signing key on its first local run. Back up the private `signing/` directory securely; future updates require this key. Never commit it. Set `SETUP_SIGNING_DIR` to restore/use another private signing directory. CI runs the same policy tests and unsigned SDK build; it does not generate or publish release keys.

`app/assets/apps.json` is the bundled pinned release catalogue, including both launcher variants. Pre-rendered artwork and its hashes are recorded in `branding.json`; the original metallic fox and optional vector-based generator are under `tools/`. Regenerating artwork requires Pillow, fontTools, resvg-py, and the existing Bahnschrift font. Android SDK builds use the checked-in PNGs and require none of these graphics packages.

## Releasing Setup updates

Build with the original private signing directory, then run `python release-setup.py`. Upload the resulting versioned APK to its `setup-vVERSION` release before publishing `setup-update.json` and `setup-update.sig` on this branch. Keep signed JSON and signatures as UTF-8/LF; `.gitattributes` enforces this on Windows. Each release needs a higher manifest version code. Copy the verified APK to the tracked `ShadowFox-TV-Platinum-Setup.apk` alias and update the original Downloader release asset so existing download links stay current. Do not change another app's updater feed to publish Setup.

Setup's own release feed is separate from `catalogue.json`. No background installation is performed: the user chooses to download the update and confirms Android's package installer. Offline or invalid checks leave the installed Setup and saved app list usable.

## Verification

See `VERIFICATION.md` for emulator checks and limitations, and `build-verification.json` for the exact published APK hash and size.
