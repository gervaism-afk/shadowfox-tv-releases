# ShadowFoxTV Movies & Series 0.3.46

[Signed APK](ShadowFoxTV-Movies-Series-0.3.46.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.46-source.zip) · [Updater](update.json) · [Verification](verification-0.3.46.json)

Movie and series information pages now use compact headers that grow with their content instead of reserving a large hero area. Titles, metadata, section spacing and secondary action labels are smaller. Poster fallbacks occupy less of the page, and Play/Resume stays prominent. Back has its own reserved toolbar area so scrolling content does not pass underneath it.

Descriptions show a readable three-line preview. Selecting the description opens a bounded full-text reader with credits, remote Up/Down scrolling and a fixed Close action. Closing returns remote focus to the description. The description can also be opened and closed with phone touch.

Episodes use slim rows with the episode number, title, concise metadata and progress. Each row has a separate Download button alongside it; phones use a compact download icon with an episode-specific accessibility label. Play/Download focus routes and independent touch actions are retained. The nested episode list adapts to the screen height and is capped at 280dp instead of 380dp; short seasons shrink to their content. Season selection, Download season and My downloads share one compact TV toolbar and wrap on phones.

All 357 tests passed with zero failures, errors or skips; release lint has zero errors. Tests cover compact description/header bounds, full-reader scrolling and focus, phone touch, episode row bounds, lazy-list remote traversal, and existing browsing/player/download regressions. TV and phone renders were inspected. No physical-device install or USB-hardware test is claimed.

The existing Downloads screen and transfer engine, player, Auto Volume, browsing navigation, saved account storage, database, resources and updater verification are preserved by source-archive audit. The original signing certificate is retained for an in-place update. Package ca.shadowfoxtv.movieseries, versionCode 58, Android API 25+. Source excludes keys and local configuration, retaining the original licences.
