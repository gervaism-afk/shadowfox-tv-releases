# ShadowFoxTV Movies & Series 0.3.43

[Signed APK](ShadowFoxTV-Movies-Series-0.3.43.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.43-source.zip) · [Updater](update.json) · [Verification](verification-0.3.43.json)

Download movies, complete series, seasons or individual episodes from their detail pages. Open **Downloads** in the main navigation to see progress, play completed videos offline, share a video, or choose **Save copy / USB** to save it through Android's file picker. **Open video file** plays a copied video from another location.

Downloads use Wi-Fi or Ethernet and an in-app foreground transfer queue using the same network client as playback. One video downloads at a time. Interrupted transfers restart safely from byte zero, and unknown-size video files are supported. Queued work persists and resumes when the app is reopened after a restart. Wait until the selection has been added before closing the Downloads screen. Download only videos your provider permits saving. Direct, unprotected video files are supported; HLS/DASH manifests and DRM offline licences are not supported. Export keeps the original video format, so the destination device must support its codecs. USB export requires a working file picker and writable storage. Keep the copy screen open until copying finishes. App downloads are removed when uninstalling; exported copies are kept.

Auto Volume from the live 0.3.41 release is retained, optional and off by default. Original logo, themes, saved-account storage, database schema and updater verification are preserved. The original signing certificate is retained, allowing an in-place update.

All 343 automated tests passed, with zero failures, errors or skipped tests. Release lint has zero errors. Tests cover queue persistence, profile separation, duplicate prevention, unsupported sources, pending-download handling, local playback routing and a complete multi-buffer document copy. Phone and wide-layout renders were inspected. Real provider downloads, USB hardware and playback on another device have not been tested on a physical device for this release.

Package ca.shadowfoxtv.movieseries, versionCode 55, Android API 25+. Source excludes signing keys and local configuration; original licences and FFmpeg source are retained.

## Corrections in this release

The TV lazy list could skip an individual episode's Download button. Episode controls now form one focus group with explicit Down/Right routes from Play to Download and Up/Left routes back to Play. Scrolling through ten consecutive episodes and selecting each download is covered by an actual Compose remote-input regression test. Phone download taps remain separate from playback/resume taps.

The Android system downloader has been replaced for new transfers. The app now uses the existing player's OkHttp client in a persistent foreground service, one video at a time across the queue. It follows redirects, accepts streamed responses without Content-Length, and restarts interrupted downloads from zero without requiring Range or ETag support. Partial files are discarded and a video becomes playable only after the complete transfer is committed. A low-storage check stops a transfer before filling the device. A read-only content provider supplies completed videos to playback, sharing and USB export.

Failed entries have a **Retry download** action. Retrying an old system-download failure migrates the saved title and video address to the new app queue without needing to reselect the movie. Existing completed system downloads remain usable. The screen shows free device storage and specific failure codes for storage, network interruptions, provider refusals and connection limits. Provider restrictions and DRM remain respected.

The original customer failure code was hidden by the old generic message and the device was not available for remote diagnostics. The replacement transfer path was verified using real local HTTP responses, including redirects, chunked/unknown sizes, truncated connections and fresh retry, server refusals, cancellation, limited storage, and a three-video foreground-service queue with a maximum of one simultaneous connection. Complete file bytes were compared with the source and read through the playback/export content URI. Auto Volume and the rest of 0.3.42 are retained. No physical customer-device or USB-hardware test is claimed.
