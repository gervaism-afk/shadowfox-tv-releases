# Platinum Setup 1.2.5

Automatic setup can switch its local customer association with confirmation, keeping installed application accounts and other Setup preferences. The next customer signs into the panel Setup account and reviews the assigned app plan. Existing Movies installations offer Refresh client login: the original signed Movies app requires confirmation, verifies its assigned VOD account before replacing only the primary login, preserving additional providers, and reloads the library. Invalid or expired account checks keep the saved login. Cancellation and a saved-login/failed-library-refresh result are reported separately.

The login-refresh button retains remote focus through catalogue refresh and is disabled during installation. Installation, cancellation/retry, compatibility checks, permission return recovery and original signing identity are retained. The signed eight-app list excludes Mail and includes Movies & Series 0.3.55. Player and VPN require manual sign-in. The previous server-side device association is managed in the panel; switching Setup does not revoke it automatically.

TV tests use synthetic panel/VOD accounts on the disposable emulator. No live customer account or physical Tanix was operated on. Clearing the local Setup association requires the explicit switch confirmation.

Current checks are recorded in verification-1.2.5.json. Earlier installer evidence follows for context.

# Platinum Setup 1.2.5

Automatic setup can switch its local customer association with confirmation, keeping installed application accounts and other Setup preferences. The next customer signs into the panel Setup account and reviews the assigned app plan. Existing Movies installations offer Refresh client login: the original signed Movies app requires confirmation, verifies its assigned VOD account before saving it, and reloads the library. Invalid or expired account checks keep the saved login. Cancellation and a saved-login/failed-library-refresh result are reported separately.

The login-refresh button retains remote focus through catalogue refresh and is disabled during installation. Installation, cancellation/retry, compatibility checks, permission return recovery and original signing identity are retained. The signed eight-app list excludes Mail and includes Movies & Series 0.3.53. Player and VPN require manual sign-in. The previous server-side device association is managed in the panel; switching Setup does not revoke it automatically.

TV tests use synthetic panel/VOD accounts on the disposable emulator. No live customer account or physical Tanix was operated on. Clearing the local Setup association requires the explicit switch confirmation.

Current checks are recorded in verification-1.2.5.json. Earlier installer evidence follows for context.

# 1.2.4 verification — 2026-12-15

# ShadowFox Platinum Setup 1.2.4

Install remaining, download status and Cancel now appear above the app cards. The batch button shows how many compatible apps remain. Manual batches skip apps requiring a newer Android version; explicit assigned plans reject unsupported apps before installing anything. Returning from Android installation or permission screens now recovers when the device omits its normal callback, using installed-package verification to distinguish completion from cancellation. Existing accounts, settings and installed compatible apps are preserved.

The signed catalogue is revision 31 and includes Movies & Series 0.3.52. All nine approved sources were checked. The separate buyer-login handoff preview is excluded.

Verification: 38 JVM policy/signature assertions; native Android catalogue (13), signer (8), Setup-update identity (26) and install-flow (10) assertions passed. A fresh Android TV emulator preserved synthetic Setup preferences across the 1.2.3 upgrade, fetched the live signed catalogue, retained the selected app through pre-install refresh, recovered from the real denied-permission screen, downloaded/verified/installed Movies & Series, stopped when Cleaner installation was cancelled, skipped the ready Movies app on retry, and completed Cleaner. Finish setup opened the installed Movies app. Final layout and recovery checks passed after moving batch controls above the cards; one D-pad Down reaches the visible batch action.

Package com.shadowfox.setup, code 10, Android API 24+. Original certificate SHA-256: 8e07a86501b08c7539a575377162184cb54b63db38c108c2ab74943f4e624859. Android still asks the user to confirm each installation. Only the disposable emulator was used; no Tanix or buyer account was changed. Physical Fire TV behavior was not verified in this run.


# Verification — 2026-11-29

## Signer compatibility — 1.1.1

The user reported “Cannot verify app signer” for Movies & Series. Setup previously requested only modern signing metadata on API 28+, and its temporary archive used a `.part` extension. 1.1.1 requests modern and legacy metadata, retries the legacy-only query when both signer fields are absent, and uses a private `.apk` temporary filename before archive verification. An available modern multi-signer identity is rejected rather than silently falling back to a different single legacy signer.

Ten new JVM checks cover missing/empty modern metadata, populated legacy fallback, modern precedence, and rejection of missing, empty, null or multiple certificates. Native tests read the real signed Movies & Series 0.3.37 fixture, compare modern and legacy fingerprints to the pinned certificate, simulate legacy-only metadata and empty SigningInfo, verify the installed Setup certificate, and reject a package with no signer. The fixture is loaded only into the separate test APK; it is not bundled with the installer.

## VPN and extensible catalogue — 2026-11-30

Setup 1.1.0 / code 3 adds the final branded ShadowFoxTV Ultimate VPN 1.2.15 APK as app five. Its package, code 33, 41,879,663-byte size, checksum and independent ShadowFoxTV VPN signing certificate were verified with Android SDK tools. The four original app pins and approved orange logo remain intact. The login-branding prototype is not included.

The live app catalogue is authenticated with RSA/SHA-256 using the existing installer public certificate. Eleven JVM assertions cover authentic payloads, tampering, truncation, invalid signatures, wrong keys, bounded payload size, rollback rejection and equal-version content changes. The original 13 installation-policy assertions still pass. Catalogue checks also verify the five required entries and local APK hashes. Android schema tests exercise a sixth future entry plus malformed, duplicate, missing and unsupported metadata. The release notes record final emulator and live-feed outcomes.

## Branding correction — 2026-11-30

1.0.1 / version code 2 replaces the Player artwork with the approved orange fox ShadowFox TV original selected by the user. The logo is proportionally fitted to a square 192px icon and 320x180 TV banner with transparency. No artwork was redesigned. The app icon and in-app header share the corrected resource; the manifest TV banner points to the matching export. Packaged PNG bytes are checked against the source exports during the build. `branding.json` records the original and export hashes.

The original installer signing certificate is retained. Four-app versions, package IDs, release URLs, checksums, settings behavior, and Phantom Guard exclusion are unchanged. The policy/catalogue suite passes again. APK checksum and size below are superseded by the current `build-verification.json`.

- Built from the new source using the existing installed JDK and Android SDK 35/build-tools 35.0.0. No Gradle or third-party Android dependencies.
- 13 JVM assertions cover Fire TV detection, Android/phone classification, equal/newer installed-version preservation, untrusted installed signers, and rejected package/version/certificate mismatches.
- Catalogue checks cover the four-app order, HTTPS URLs, hashes, certificate pins, sizes, and Phantom Guard exclusion. Independently downloaded all five release APK variants; verified package/version and signing certificates with Android SDK tools. The three originally supplied hashes match. Missing Cleaner and Fire TV pins were filled from those verified downloads.
- Signed APK passes Android apksigner v2/v3 verification, ZIP integrity, and bundled-manifest parity. Exact artifact hash/size are in build-verification.json. Dedicated installer certificate SHA-256: `8e07a86501b08c7539a575377162184cb54b63db38c108c2ab74943f4e624859`.
- Android TV emulator, Android 16: installed and opened signed Setup; exercised the real unknown-source permission screen; streamed and verified real GitHub downloads; cancelled the launcher installation and retried; confirmed launcher fresh installation, Player update, Movies & Series update, and Cleaner fresh installation. Setup verified all four installed packages and displayed All four apps ready. The sequence continued automatically after each Android confirmation.
- A pre-existing Cleaner test fixture had a different signing certificate. Setup blocked it without replacing/uninstalling the app. Only that disposable emulator fixture was then removed to test the published Cleaner's fresh install. No physical device apps or data were changed.
- Android TV D-pad Down focused the first Open button with visible cyan focus. Phone emulator, Android 17: signed Setup installed and opened in portrait; system-bar spacing corrected and final build checked. Additional screenshots are retained locally under qa/.

Limits: no physical Fire TV or ARM device installation, playback, provider login, measured performance, or Home-button remapping was tested. Fire TV classification has JVM coverage and the Fire TV APK's hash/package/version/certificate were inspected. Default app settings come from the existing pinned applications; no shared configuration import API or configuration files were present on the saved setup-installer branch. Setup provides app-launch and system-home shortcuts without claiming to silently overwrite other apps' private settings.

Physical Fire TV .89: Setup upgraded to 1.1.0/code 3 with its original signer. All 13 Android schema/future-app assertions passed, including a sixth catalogue row rendered through the production UI. Tests restored the actual five-app list afterward. The VPN app itself was not replaced, signed out, or connected. Catalogue signing uses canonical UTF-8/LF bytes to preserve verification across Windows and GitHub/Linux; catalogue revision 2 supersedes the initial staging revision.

# Setup 1.2.0 verification — 2026-12-04

- Built with Android SDK 35 and the original Setup release signing certificate.
- Existing JVM checks: 13 installation policy, 11 catalogue signature/revision and 10 signer fallback assertions passed; bundled signed catalogue matches the current release catalogue.
- On H96 MAX RK3518TS / Android 14: 26 Setup-update policy, 13 catalogue and 8 native APK/signer instrumentation assertions passed.
- Actual in-app upgrade from a same-key code-5 preview to public 1.2.0 / code 6 completed. Setup verified the signed public release feed, offered the new version, downloaded the release APK and opened Android's package installer. Package manager confirmed code 6 afterward. Reopening displayed “Platinum Setup updated successfully” and “Platinum Setup 1.2.0 is up to date.”
- Existing installed collection apps remained present at their installed versions. Verified the updated header, collection-card artwork and update section on the H96 display. No firmware, bootloader, launcher defaults or other-app settings were changed by this app update.
- GitHub CI passed for source and signed-feed commits. Phone/tablet and Fire TV execution were not repeated for 1.2.0; corresponding artwork is included and the SDK build validates its resources.


# Setup 1.2.1 verification — 2026-12-13

- Original Setup certificate retained; version code 7. Existing install/catalogue/signer policy checks passed (34 assertions); synchroniser selection tests passed (5 tests).
- In an isolated Android TV emulator, the original-signed 1.2.0 upgraded normally in place to 1.2.1 and retained a saved preference marker. Native view inspection confirmed all eight app cards have non-null artwork and matching app descriptions, including Armoury, File Manager and Projectivy. Screenshot inspected.
- Original third-party artwork copied without redrawing/re-signing their APKs: Armoury and Projectivy from verified APK resources, File Manager from its developer's v2.3.1 TV icon resource. Provenance and asset hashes recorded in branding.json. Hyphenated catalogue IDs map to underscore resource names.
- Emulator package verification initially stalled in the pre-existing 1.2.0 installation; the disposable emulator's ADB verification settings were disabled for these local tests. This does not verify Play Protect acceptance on every physical device. No physical devices or other app settings were changed. Installer authorization, APK hash/package/version/signature checks in production Setup are unchanged.

# Setup 1.2.2 verification — 2026-12-13

- Same original installer signer, version code 8. Install/catalogue/signer policy assertions passed (34), synchroniser source/selection/security tests passed (8). Live synchroniser audit checked all nine configured app sources and reported their current releases.
- Native isolated emulator checks passed (8): clean Mail title; Install waits for signed-list refresh; duplicate actions disabled; Back cancellation cannot be revived by a late response; reordered lists retain package selection; removed apps cannot redirect to another app; failed refresh remains idle; Retry queues verification again; saved-list installation requires explicit user choice (some assertions share a single test result).
- An early test-harness selector matched the Retry text inside the dialog message instead of its button; corrected to choose the clickable action. Production code was unchanged during that test repair.
- APK build and original signature verification passed. No physical devices, installed collection apps or private account data were changed. Emulator ADB package verification was disabled only in its disposable test instance, as recorded for 1.2.1; Play Protect acceptance on physical devices is not established by these checks.
