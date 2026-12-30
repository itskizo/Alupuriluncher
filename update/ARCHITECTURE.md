# Spirit Launcher Architecture

Base: `anshu5mobile/spirit-launcher-v2` (branch `spirit-ui-144`, forked from `MojoLauncher/MojoLauncher`, LGPL-3.0).  
Package ID: `com.avstudios.spiritlauncher` (`minSdk 21`, `targetSdk 36`, `compileSdk 36`, NDK `29.0.14206865`).

## Core Design Principles
1. **Upstream-merge friendly**: Keep Spirit-specific code, UI resources, and workflows isolated; record every upstream file edit in `SPIRIT_CHANGES.md`.
2. **Unsigned build + isolated final signing**: Gradle compiles unsigned `arm64-v8a` release APKs (`:app_mojo:assembleFullRelease -PspiritAbi=arm64-v8a`). Signing keys exist only as GitHub Secrets and are decoded in `$RUNNER_TEMP` during the final `zipalign` + `apksigner` step, then wiped on exit.
3. **Zero silent renderer drops**: Pinned OpenLTW (`b8503f8`, run `49023392262`, mirrored to release `ltw-b8503f8`) is verified by SHA-256; private `mesa-unified2` is never silently skipped via `continue-on-error`.
4. **No main-thread blocking**: All disk, network, and binder work stays off the Android UI thread.
5. **Planned modular separation (upcoming steps)**:
   - Spirit UI package & resources (Step 7)
   - Device Auto Profile (GPU/RAM detection, renderer/scale/distance/heap + manual override) (Step 5)
   - Crash-safe recovery & "Share log" flow (Step 5)
   - Performance presets & modpack compatibility (Step 6)
   - Supply-chain hardening (SHA-pinned Actions, Gradle verification, attestation) (Step 2)
