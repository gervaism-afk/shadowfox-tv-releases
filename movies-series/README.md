# ShadowFoxTV Movies & Series 0.3.40

[Signed APK](ShadowFoxTV-Movies-Series-0.3.40.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.40-source.zip) · [Updater](update.json) · [Verification](verification-0.3.40.json)

Home shelves previously relied on geometric focus search, which could jump to View all instead of the next shelf. Returning from Details also scrolled a visible card to the start of its row.

- Up/Down follows the same card position across Home shelves, clamping to shorter rows. The last shelf stops Down.
- Play/View episodes, Details and New picks share a predictable route down to the first available shelf, including when Continue Watching is empty.
- Back from Home content returns to the Home button. Back from the header keeps the existing app exit behavior.
- Details return retains the exact selected card and shelf viewport; data updates do not replay focus requests.
- View all remains available at the right edge of eligible shelves, with a direct route back to the cards.
- Smaller portrait cards, readable two-line titles, media type/year labels, wider gaps and a refined hero gradient preserve the existing Apple TV style.
- The 0.3.39 Search keyboard/focus repair is retained.

Original signing certificate retained. Normal in-place updates preserve saved app data. Original logo/resources, themes, account storage, database, player, orientation and updater verification are unchanged. No Profiles section.

318 automated tests passed with zero failures; release lint has zero errors. Actual Home UI tests cover remote shelf paths, View all, Back-to-Home, exact tile/viewport return, late data updates and phone touch/layout. TV previews in both existing themes were visually inspected. Physical-device check status and practical limits are recorded in the verification report.

Package ca.shadowfoxtv.movieseries, versionCode 52, Android 7.1/API 25+, ARMv7 supported. Source excludes signing keys/local configuration and retains original licences.
