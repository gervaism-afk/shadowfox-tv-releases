# ShadowFoxTV Movies & Series 0.3.38

[Signed APK](ShadowFoxTV-Movies-Series-0.3.38.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.38-source.zip) · [Updater](update.json) · [Verification](verification-0.3.38.json)

- Static poster placeholders cover initial catalogue loads; existing pages remain visible during refreshes.
- Refined cinematic Home spacing, consistent posters, direct remote access to Continue Watching and remembered shelf positions during the session.
- Separate browsing positions for Movies, Series, My List and Search within the current session, plus a clearer remote focus outline.
- Fixed Settings section headings, shorter help text and independently scrolling options. No Profiles section.
- Skip Intro no longer overlaps the timer or takes focus from open player panels. The track panel scrolls, with readable language and stereo/surround labels.
- Unified movie/series search with All/Movies/Series scopes and media-type labels. Genre/category selection, release-year filter and provider/recently-added/title sorting.
- NEW episode labels only for supplied air dates within 14 days, excluding future dates and already-started/watched episodes. Series details summarize recent episodes.

Year filtering uses the year supplied in catalogue titles, not guessed metadata. Genre filters use provider category labels. Recently added is when a title first entered this local library, preserved across refreshes. Recent air dates do not imply an episode was newly uploaded by the provider.

311 automated tests passed, release lint has zero errors. Database query tests cover mixed types, live/adult exclusion, year/genre intersections, literal wildcard searches, sorting and counts. TV and portrait UI interactions were exercised; device checks are documented in the verification report with limits. Audio listening and long-duration stability are not certified by these short remote checks.

Package ca.shadowfoxtv.movieseries, versionCode 50, Android 7.1/API 25+, ARMv7 supported, release APK not debuggable. Original signing certificate retained. In-place updates preserve app data. Older Fire OS installs still showing the false certificate error need one normal manual in-place APK installation without uninstalling. Original logo/resources, saved account storage/schema, themes, About credit, orientation/touch paths and the Fire OS signing-lookup repair remain intact. Source excludes private signing keys and local configuration, with original licences/attribution retained.
