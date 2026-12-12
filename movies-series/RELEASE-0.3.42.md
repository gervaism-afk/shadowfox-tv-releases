# ShadowFoxTV Movies & Series 0.3.42

[Signed APK](ShadowFoxTV-Movies-Series-0.3.42.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.42-source.zip) · [Updater](update.json) · [Verification](verification-0.3.42.json)

Download movies, complete series, seasons or individual episodes from their detail pages. Open **Downloads** in the main navigation to see progress, play completed videos offline, share a video, or choose **Save copy / USB** to save it through Android's file picker. **Open video file** plays a copied video from another location.

Downloads use Wi-Fi or Ethernet and Android Download Manager. Wait until the selection has been added before closing the Downloads screen. Download only videos your provider permits saving. Direct, unprotected video files are supported; HLS/DASH manifests and DRM offline licences are not supported. Export keeps the original video format, so the destination device must support its codecs. USB export requires a working file picker and writable storage. Keep the copy screen open until copying finishes. App downloads are removed when uninstalling; exported copies are kept.

Auto Volume from the live 0.3.41 release is retained, optional and off by default. Original logo, themes, saved-account storage, database schema and updater verification are preserved. The original signing certificate is retained, allowing an in-place update.

All 330 automated tests passed, with zero failures, errors or skipped tests. Release lint has zero errors. Tests cover queue persistence, profile separation, duplicate prevention, unsupported sources, pending-download handling, local playback routing and a complete multi-buffer document copy. Phone and wide-layout renders were inspected. Real provider downloads, USB hardware and playback on another device have not been tested on a physical device for this release.

Package ca.shadowfoxtv.movieseries, versionCode 54, Android API 25+. Source excludes signing keys and local configuration; original licences and FFmpeg source are retained.
