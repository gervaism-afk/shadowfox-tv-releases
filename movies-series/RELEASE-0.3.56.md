# Movies & Series 0.3.56

Combines the saved providers in one movie and series library. Refreshes each provider independently, keeping saved titles when one is unavailable and allowing the other providers to update. Reduces peak import memory by saving one provider at a time. Prevents stale movie rows from appearing under Series during refresh. Preserves provider-owned IDs, filters, profiles, downloads, favourites, progress and verified Setup handoff.

381 regression tests pass, including five-provider ID, outage, category, progress, primary-handoff and stale-type coverage. Existing saved-provider configuration is preserved.
