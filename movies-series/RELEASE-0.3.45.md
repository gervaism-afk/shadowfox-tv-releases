# ShadowFoxTV Movies & Series 0.3.45

[Signed APK](ShadowFoxTV-Movies-Series-0.3.45.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.45-source.zip) · [Updater](update.json) · [Verification](verification-0.3.45.json)

The section tabs now have explicit left/right routes through Home, Movies, Series, My List, Search, Downloads and Settings, with predictable boundaries. On TV, Back from library content returns to the current section tab; another Back leaves the library. Phone Back behavior is retained. Filter & sort, Genres and Refresh form a consistent horizontal row, and closing a library dialog returns focus to its opener.

Re-entering a fully visible title keeps the existing grid viewport instead of unnecessarily scrolling it to the top. The final grid row stops Down navigation from escaping to unrelated controls. When more titles fail to load, Down reaches Retry and Up returns to the selected title. Empty results offer Clear search & filters, empty My List offers Browse movies, and empty libraries offer Refresh library.

Movie Play/Resume is the first action. Movie and series detail action rows can scroll horizontally on TV as well as phone, keeping actions reachable when they exceed the screen width. Focus padding leaves room for the highlight.

All 354 tests passed with zero failures, errors or skips. Release lint has zero errors. Automated remote-input tests cover tab navigation, library Back and grid reentry, toolbar focus during refresh, incomplete grid rows and overflowing detail actions. Existing home, episode, download, player and document-copy checks also pass. No physical-device performance measurement, install or USB-hardware test is claimed.

The 0.3.44 Downloads interface and transfer engine, player, Auto Volume, account storage, database, resources and updater verification are preserved by a source-archive audit. The original signing certificate is retained for an in-place update. Package ca.shadowfoxtv.movieseries, versionCode 57, Android API 25+. Source excludes keys and local configuration, and retains original licences.
