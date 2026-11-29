# Releasing (maintainer)

Releases are built, signed and published by CI from a tag.

1. Bump `android:versionCode` (+1) and `android:versionName` in `AndroidManifest.xml`.
2. Move the *Unreleased* entries in `CHANGELOG.md` to a new `## [X.Y] - YYYY-MM-DD` section
   and update the compare links at the bottom.
3. Commit, tag and push:
   ```bash
   git commit -am "Release vX.Y" && git tag -a vX.Y -m "vX.Y" && git push --follow-tags
   ```
4. CI (`.github/workflows/build.yml`) checks that the tag equals `versionName` and that the
   changelog has the section, signs with the release key from the repository secrets
   (`RELEASE_KEYSTORE_B64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`), verifies the
   certificate against `release-cert.sha256`, and creates the GitHub release with
   `eko.repclock-vX.Y.apk` and the changelog section as notes.

Release tags (`v*`) cannot be moved or deleted, and `main` cannot be force-pushed (repository
rulesets).

## Signing key

The release keystore lives outside the repository, on the maintainer's machine
(`~/.config/eko.repclock/`, read automatically by `build.sh`), with an offline backup.
**Losing it means no more updates** for existing installs: Android only updates an app signed
with the same key, so a new key would need a new application id and a fresh install.
