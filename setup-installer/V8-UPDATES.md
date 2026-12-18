# Cleaner V8 release publishing

Cleaner V8 checks its own signed feed at launch and from Settings. Stable Cleaner uses a different package and is not replaced.

After the `ultra-cleaner-v8` workflow passes, download its signed APK artifact. In a clean `setup-installer` checkout on the original development PC, set `SETUP_SIGNING_DIR` to the existing Platinum Setup signing directory and run:

```
python setup-installer/publish-cleaner-v8.py path/to/ShadowFox-Ultra-Cleaner-8.0.0-beta.N.apk
```

The publisher verifies the original Cleaner signer, beta package, forward version and embedded update key. It publishes an immutable APK, increments and signs the Setup catalogue, and signs the V8 update envelope in one commit. Other catalogue apps remain unchanged. Never create a replacement signing key or overwrite a published APK.

The app verifies the envelope with its pinned Setup public key, then checks the APK hash, size, package, exact version and original Cleaner certificate before installing in place. Rooted supported devices can complete the update directly. Other devices use Android's install confirmation and unknown-source permission screen. Pending installs are reverified after permission returns.
