# ShadowFoxTV Movies & Series 0.3.39

[Signed APK](ShadowFoxTV-Movies-Series-0.3.39.apk) · [Source](ShadowFoxTV-Movies-Series-0.3.39-source.zip) · [Updater](update.json) · [Verification](verification-0.3.39.json)

TV search previously left the remote in a text editor or jumped past the scope/history controls after completing a query. Down could return to the top menu and reopen the keyboard.

- The TV search row is now a browsing control. Press OK to open its editor; arrow navigation alone does not open the keyboard.
- Confirming a search returns focus to the selected All, Movies or Series scope.
- Down follows search row → selected scope → first recent search, when present → filters → results. Up follows the controls back. Left/Right select scopes and recent searches.
- Recalling a recent search keeps the scope controls accessible. Cancelling an edit keeps the previous query and returns focus to the search row.
- Phone inline editing and touch behavior remain in place.

Original signing certificate retained; normal in-place updates preserve saved app data. The original logo/resources, themes, account storage, database, player, orientation and updater verification remain unchanged from 0.3.38. No Profiles section.

314 automated tests passed with zero failures; release lint has zero errors. Remote regression tests exercise actual search controls, confirmation/cancellation, scope/history/filter navigation and the empty-history path. Native checks and their limits are recorded in the verification report.

Package ca.shadowfoxtv.movieseries, versionCode 51, Android 7.1/API 25+, ARMv7 supported. Older Fire OS installs still showing the previous false certificate error need one manual in-place installation without uninstalling. Source excludes signing keys and local configuration and retains original licences.
