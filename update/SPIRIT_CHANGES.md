# SPIRIT_CHANGES.md

Tracks all Spirit Launcher modifications to upstream MojoLauncher files on base branch `spirit-ui-144` (`015f2ab`).

## Step 1 — Build & Signing Separation

### Modified Upstream Files
- `app_mojo/build.gradle`
  - Removed committed-keystore signing configs: `customDebug` (`debug.keystore`), `googlePlayBuild` (`mojo_upload_next.jks`), `publicBuild` (`mojo_release_next.jks`).
  - Removed upstream release buildTypes `gplay` and `pubRelease`.
  - Kept `applicationId "com.avstudios.spiritlauncher"`, `spiritUpload` (env-var based), and `spiritPlay` buildType intact.
  - Added optional `-PspiritAbi=<abi>` Gradle property (`ndk.abiFilters`) so CI builds slim `arm64-v8a` release APKs without altering multi-ABI Play builds.
  - Kept `release` buildType explicitly unsigned so Gradle never touches release signing keys.
- `.github/workflows/android.yml`
  - Replaced debug-only + upstream MojoLauncher signing/Play steps with unsigned `arm64-v8a` release build (`gradle :app_mojo:assembleFullRelease -PspiritAbi=arm64-v8a`) followed by a separate final `zipalign` + `apksigner` step using GitHub Secrets (`SPIRIT_KEYSTORE_BASE64`, `SPIRIT_KEYSTORE_PASSWORD`, `SPIRIT_KEY_ALIAS`, `SPIRIT_KEY_PASSWORD`).
  - Added committed-keystore guard (fails build if any `*.keystore`, `*.jks`, or `*.p12` is present).
  - Removed silent `continue-on-error: true` from LTW and Mesa steps.
  - Preserved pinned OpenLTW (`MojoLauncher/LTW` run `49023392262`, commit `b8503f8`) with automatic preference for permanent repo mirror release `ltw-b8503f8` + SHA-256 verification.
  - Made Mesa absence explicit (warning when private `MESA_ACTIONS` secret is not set; fails loudly if set and download fails).
- `.gitignore`
  - Removed `!/app_mojo/mojo_release_next.jks` and `!/app_mojo/mojo_upload_next.jks` exceptions; blocked `*.keystore`, `*.jks`, `*.p12`, `*.pk8`.

### Added Spirit Files
- `.github/workflows/mirror-ltw.yml` — Manual one-click workflow to archive pinned OpenLTW (`run_id: 49023392262`) with SHA-256 into permanent GitHub Release `ltw-b8503f8`.
- `SPIRIT_CHANGES.md` — Upstream diff ledger (this file).
- `ARCHITECTURE.md` — Spirit Launcher architecture overview.

### Deleted Files
- `app_mojo/debug.keystore`
- `app_mojo/mojo_release_next.jks`
- `app_mojo/mojo_upload_next.jks`
