# ShadowFox TV Platinum Setup 1.1.1

1.1.1 adds legacy signing-metadata compatibility for older Android/Fire OS package managers and verifies downloaded archives using an `.apk` filename. Missing or ambiguous signers still block installation, and checksum/package/version/certificate pins remain required.

Downloader code: **7517046**. The approved orange fox ShadowFox TV logo and original installer signing key are retained. Installs over 1.0.0 or 1.0.1.

Standalone, dependency-free Android installer for Launcher Pro 2.5.29, Platinum Player 1.2.109, Movies & Series 0.3.37, Ultra Cleaner 7.2.8, and the branded ShadowFoxTV Ultimate VPN 1.2.15 release. Phantom Guard is excluded.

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

`app/assets/apps.json` is the bundled pinned release catalogue, including both launcher variants. Pre-exported approved artwork is included in `app/res/drawable-nodpi`; its provenance and hashes are recorded in `branding.json`. Live app releases and updater feeds are not modified.

## Verification

See `VERIFICATION.md` for emulator checks and limitations, and `build-verification.json` for the exact published APK hash and size.
