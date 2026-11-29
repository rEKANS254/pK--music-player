# Automatic release setup

The workflow is in `.github/workflows/release.yml`. It runs only on pushed tags matching `v*`.

## One-time GitHub Secrets setup

In GitHub, open the repository, then go to **Settings → Secrets and variables → Actions → New repository secret**.

Create these four repository secrets:

| Secret name | Exact purpose | Consumed by |
| --- | --- | --- |
| `PK_SIGNING_KEYSTORE_BASE64` | Base64 text of the **existing** release keystore. The workflow decodes it to `$RUNNER_TEMP/pk-signing/pk-release.jks` and points `keystore.properties` at that file. It must be the original key, not a replacement. | `keystore.properties` `storeFile`; `keytool -keystore` |
| `PK_SIGNING_STORE_PASSWORD` | Password that unlocks the keystore container. It is written to `keystore.properties` as `storePassword` and passed to `keytool -storepass`. | Gradle `storePassword`; `keytool -storepass` |
| `PK_SIGNING_KEY_ALIAS` | Alias of the release private-key entry inside that keystore. It is written to `keystore.properties` as `keyAlias` and passed to `keytool -alias`. | Gradle `keyAlias`; `keytool -alias` |
| `PK_SIGNING_KEY_PASSWORD` | Password for the private-key entry itself. It is written to `keystore.properties` as `keyPassword`. | Gradle `keyPassword` |

`GITHUB_TOKEN` is provided automatically by Actions; do not create it manually.

Repository secret status at the last audit: **zero Actions secrets are configured**. The repository owner must create the four secrets out of band; no values are stored in this repository, and no values were invented.

### Trusted signer gate

After `apksigner verify`, the workflow enforces the public trusted signer digest:

```text
3d79c5954abe85f68488dcf4b9fa5f6e3b2bf8a8e29a7311c08f8ddecb69982d
```

The gate requires v1 and v2 signing to verify, parses every certificate SHA-256 digest printed by `apksigner`, and fails the job if any digest differs from the trusted value. This prevents a release built from a different keystore from being published even if the four secrets are set incorrectly. The digest is not a secret.

On Termux, the keystore secret can be prepared locally without printing it:

```sh
base64 -w0 app/pk-release.jks
```

On macOS, use:

```sh
base64 -i app/pk-release.jks -o - | tr -d '\n'
```

Never commit `keystore.properties`, `*.jks`, or any password to Git.

## Publishing a release

1. Make sure the final changes are committed and pushed to `main`.
2. Make sure `versionCode` and `versionName` in `app/build.gradle` are increased.
3. Create and push a clean version tag, for example:

   ```sh
   git tag v2.0.1
   git push origin v2.0.1
   ```

4. The workflow first verifies that the tag is exactly `v<versionName>` and that `versionCode` is present and numeric. It then builds a signed APK, verifies it, creates `<APK>.sha256`, and publishes both files to the GitHub Release for that tag.

The existing release `v1.0.0,` has a malformed tag and no APK assets. Use clean tags such as `v2.0.1` from now on.

## In-app update flow

The app checks the GitHub Releases API in the background, at most about once every 6 hours. A failed check no longer consumes that window and can be retried sooner. Opening **App Update** from the menu can force a check, but repeated taps within 30 seconds reuse the cached result; a cached result cannot bypass that throttle either.

A background discovery posts a low-priority notification instead of interrupting playback with a modal dialog. Tapping the notification opens the update prompt. Choosing **Later** remembers that version so background checks do not nag again, while an explicit menu check can still show it.

When a newer release is found, the app shows the new version and release notes. The APK asset is selected by device ABI and version, and its SHA-256 is paired by exact asset name rather than taking the first `.sha256` file in the release. Downloading is user-initiated. The app downloads to a unique `.part` file that survives rotation, verifies the checksum, then opens Android's package installer. The user must confirm installation. No silent install is performed.

## Important installation notes

- Do not uninstall the currently installed debug APK as part of this setup. It is left untouched.
- A release-signed APK cannot install over a debug-signed APK because the signing certificates differ. To test automatic updates, use a separate device or a fresh install of the release-signed baseline when you are ready.
- Android may require **Settings → Apps → PK Music Player → Install unknown apps → Allow** before the user-confirmed package installer can run. This permission is requested only when the user chooses to install an update.
