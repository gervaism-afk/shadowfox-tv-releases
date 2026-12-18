# Ultra Cleaner Beta 2 pilot publication

The current live catalogue remains unchanged until this procedure completes with the **original Platinum Setup signing directory**. Beta 2 is signed by the same Cleaner certificate but uses a different Android package. The existing Cleaner card will point to Beta 2 (the installed stable Cleaner remains untouched, and the production Cleaner updater is not changed). The other seven catalogue entries and the Setup APK/Downloader code are unchanged. The beta APK is stored at a versioned path on the Setup branch, not a production Cleaner release.

On the original local signing machine, in its dedicated Setup worktree:

```
git pull --ff-only origin setup-installer
python setup-installer/publish-cleaner-beta2.py
```

Alternatively pass a path to the exact downloaded Beta 2 APK as the sole argument. The publisher verifies the expected artifact hash, size, package, version, APK signing certificate and original catalogue signing identity. It advances the live catalogue revision, runs the existing tests, and commits the signed list and APK together. The ongoing sync leaves the explicitly pinned beta alone; updates to the other apps continue as before. Do not replace the signing key or upload it to GitHub.

Once published, use **Refresh app list** in Platinum Setup (Downloader code 7517046). No Setup APK rebuild is required.
