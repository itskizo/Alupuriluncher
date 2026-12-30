# Spirit Launcher Architecture

Base: `anshu5mobile/spirit-launcher-v2` (branch `spirit-ui-144`, forked from `MojoLauncher/MojoLauncher`, LGPL-3.0).  
Package ID: `com.avstudios.spiritlauncher` (`minSdk 21`, `targetSdk 36`, `compileSdk 36`, NDK `29.0.14206865`).

## Module Boundaries
1. **Build & Supply-Chain Trust (`.github/workflows/`, `app_mojo/build.gradle`)**
   - Unsigned Gradle release build (`:app_mojo:assembleFullRelease -PspiritAbi=<abi>`); signing key is decoded only in `$RUNNER_TEMP` during the final `zipalign` + `apksigner` step and wiped via `trap`.
   - All GitHub Actions pinned to commit SHAs; build provenance attested via `actions/attest-build-provenance`.
   - Pinned OpenLTW (`b8503f8`, run `49023392262`) verified via SHA-256 and mirrored permanently via `mirror-ltw.yml`.
   - Zero ad/telemetry SDKs (verified in `SECURITY_AUDIT.md` O11).
   - `gradle/verification-metadata.xml` generated cleanly via `gradle-verification.yml`.
2. **Device Auto Profile (`git.artdeell.mojo.spirit.SpiritDeviceProfiler`)**
   - Classifies GPU (`MALI`, `ADRENO_MODERN`, `ADRENO_LEGACY`, `POWERVR`, `XCLIPSE`, `UNKNOWN`) via `GpuUtils.getGlInfo()` and RAM via `Tools.getTotalDeviceMemory(ctx)`.
   - Selects renderer (`opengles3_ltw` vs `opengles2`), render scale (70%–100%), chunk distance (6–12), and JVM heap (768–3072 MB) for 3–8+ GB devices, with `PREF_MANUAL_OVERRIDE` protection.
3. **Crash-Safe Mode & Redacted Log Sharing (`git.artdeell.mojo.spirit.SpiritCrashGuard`, `FatalErrorActivity`)**
   - Detects crashes, applies conservative safe-mode defaults on restart, scrubs JWTs / `--accessToken` / Bearer / JSON tokens, and opens Android's Share Sheet.
4. **Performance Preset (`git.artdeell.mojo.spirit.SpiritPerformancePreset`)**
   - Defines the Modrinth 1.21.1 Fabric performance stack (`fabric-api`, `sodium`, `lithium`, `ferrite-core`, `immediatelyfast`, `entityculling`, `iris`), conditional `podium` fallback, and light shaders (`makeup-ultra-fast-shaders`, `miniature-shader`).
5. **CurseForge Gating (`BrowseFragment`, `CurseWorlds`)**
   - When `CURSEFORGE_API_KEY` secret is absent (`"DUMMY"`), `CurseWorlds.isAvailable()` disables CurseForge cleanly without errors.
6. **Threading Rule**
   - No disk, network, EGL probe, or binder I/O on the Android main/UI thread.
