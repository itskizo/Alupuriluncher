# SPIRIT_CHANGES.md

Tracks all Spirit Launcher edits to upstream MojoLauncher files on base branch `spirit-ui-144` (`015f2ab`).

## Modified Upstream Files
- `app_mojo/build.gradle`
  - Removed committed-keystore signing configs (`customDebug`, `googlePlayBuild`, `publicBuild`) and upstream buildTypes (`gplay`, `pubRelease`).
  - Kept `applicationId "com.avstudios.spiritlauncher"`, `minSdkVersion 21`, `targetSdkVersion 36`, `spiritUpload`, and `spiritPlay`.
  - Added optional `-PspiritAbi=<arm64-v8a|armeabi-v7a|all>` Gradle property (`ndk.abiFilters`).
  - Kept `release` buildType unsigned (signing happens only in the final CI step).
  - Trimmed `CURSEFORGE_API_KEY` env/file values cleanly (`"DUMMY"` when unset, cleanly handled by `CurseWorlds.isAvailable()`).
- `.github/workflows/android.yml`
  - Pinned all GitHub Actions to verified commit SHAs (`actions/checkout`, `dawidd6/action-download-artifact`, `gradle/actions/setup-gradle`, `actions/setup-java`, `actions/upload-artifact`, `actions/attest-build-provenance`).
  - Added `workflow_dispatch` ABI selector (`arm64-v8a`, `armeabi-v7a`, `all`).
  - Added committed-keystore guard.
  - Removed silent `continue-on-error` on LTW and Mesa; preserved pinned OpenLTW (`run_id: 49023392262`, commit `b8503f8`) with automatic preference for permanent repo mirror `ltw-b8503f8` + SHA-256 verification.
  - Added `tools/verify_native_alignment.py` 16 KB page-alignment check.
  - Separated unsigned Gradle release build from final `zipalign` (`-P 16` when supported) + `apksigner` signing step.
  - Added GitHub Build Provenance Attestation (`actions/attest-build-provenance`), APK SHA-256, and certificate fingerprint output.
- `.gitignore`
  - Removed upstream `.jks` exceptions; blocked `*.jks`, `*.keystore`, `*.p12`, `*.pk8`.
- `app_mojo/src/main/java/git/artdeell/mojo/MojoApplication.java`
  - Wired `SpiritDeviceProfiler.applyIfAutoEnabled()` on `sExecutorService` (off the UI thread).
  - Redacted crash stack traces written to `latestcrash.txt` via `SpiritCrashGuard.sanitizeLog()` and marked crash state.
  - Updated fatal-error guard check from removed `gplay` to `spiritPlay`.
- `app_mojo/src/main/java/git/artdeell/mojo/FatalErrorActivity.java`
  - Wired `SpiritCrashGuard`: marks crash state, activates safe-mode defaults on Restart, redacts auth tokens before copy/share, and opens Android Share Sheet for one-tap redacted crash log sharing.

## Added Spirit Files
- `.github/workflows/mirror-ltw.yml` — One-click permanent mirror of pinned OpenLTW (`49023392262`) with SHA-256 into GitHub Release `ltw-b8503f8`.
- `.github/workflows/gradle-verification.yml` — One-click generator for real `gradle/verification-metadata.xml` SHA-256 checksums.
- `app_mojo/src/main/java/git/artdeell/mojo/spirit/SpiritDeviceProfiler.java` — GPU + RAM auto-profile engine (Mali/Adreno/PowerVR/Xclipse, 3–8+ GB RAM) with manual override and Safe Mode guard.
- `app_mojo/src/main/java/git/artdeell/mojo/spirit/SpiritCrashGuard.java` — Crash-safe mode defaults + token/JWT log redaction + share sheet helper.
- `app_mojo/src/main/java/git/artdeell/mojo/spirit/SpiritPerformancePreset.java` — 1.21.1 Fabric Modrinth performance stack + light shader descriptor.
- `SPIRIT_CHANGES.md` — This file.
- `ARCHITECTURE.md` — Spirit Launcher architecture map.
- `docs/PHASE_CHECKLIST.md` — Steps 1–9 execution & device-test verification checklist.

## Deleted Files
- `app_mojo/debug.keystore`
- `app_mojo/mojo_release_next.jks`
- `app_mojo/mojo_upload_next.jks`
