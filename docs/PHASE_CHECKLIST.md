# Spirit Launcher — Steps 1–9 Status & Device Verification Checklist

## Step 1 (BUILD) — Shipped in `update/`
- Unsigned `arm64-v8a` release APK + separate final `zipalign`/`apksigner` step in `android.yml`.
- One-click permanent LTW archive workflow (`mirror-ltw.yml`) for pinned run `49023392262` (`b8503f8`, expires `2027-03-12`).
- Explicit Mesa check (no silent `continue-on-error`; `MojoLauncher/mesa-unified2` is private).

## Step 2 (TRUST) — Shipped in `update/`
- Delete list removes `app_mojo/debug.keystore`, `app_mojo/mojo_release_next.jks`, `app_mojo/mojo_upload_next.jks`; CI fails if any keystore is committed.
- All GitHub Actions pinned to real commit SHAs.
- APK SHA-256, certificate SHA-256 fingerprint, and GitHub Build Provenance Attestation published per build.
- Run **Actions → Generate Gradle Dependency Verification** once and commit the uploaded `gradle/verification-metadata.xml`.
- Zero ads/telemetry confirmed (`SECURITY_AUDIT.md` O11).

## Step 3 (BASELINE — Device Test Required)
Run on **realme 12x 5G (Dimensity 6100+, Mali-G57 MC2, 6 GB RAM, Android 16)** with **1.21.1 Fabric, LTW, 2048 MB heap**, same world & exact coordinates:
1. Vanilla 1.21.1 → record avg FPS, 1% low, RAM, temp.
2. + Step 6 Modrinth performance mods (shaders OFF) → target: measure toward 50+ FPS.
3. + MakeUp Ultra Fast or Miniature shader → record FPS & stability.

## Step 4 (BUGS — B-03, B-04, B-06)
- No `B-03`, `B-04`, or `B-06` tracker exists inside `spirit-ui-144` yet. Share the bug list / reproduction steps so each bug is fixed in its own commit and marked `reproduced` or `from code reading`.

## Step 5 (AUTO PROFILE & CRASH-SAFE MODE) — Shipped in `update/`
- `SpiritDeviceProfiler.java` + `SpiritCrashGuard.java` + `FatalErrorActivity.java` (token-redacted copy/share + safe-mode restart).

## Step 6 (PERFORMANCE) — Preset Shipped in `update/`
- `SpiritPerformancePreset.java` lists Modrinth slugs for 1.21.1 Fabric (`fabric-api`, `sodium`, `lithium`, `ferrite-core`, `immediatelyfast`, `entityculling`, `iris`; `podium` only if Sodium launcher check crashes; light shaders `makeup-ultra-fast-shaders`, `miniature-shader`). MobileGlues excluded pending explicit approval.

## Step 7 (UI) — Already Present on `spirit-ui-144`
- `spirit-ui-144` already includes Spirit branding, `com.avstudios.spiritlauncher`, icons, dark theme, home/browse/wardrobe/news/about screens. Verify on device if any specific item from `spirit_patch.zip` is still missing.

## Step 8 (CURSEFORGE)
- Without `CURSEFORGE_API_KEY` secret, `build.gradle` sets `"DUMMY"` and `CurseWorlds.isAvailable()` disables CurseForge cleanly.
- To enable: add `CURSEFORGE_API_KEY` in GitHub **Settings → Secrets and variables → Actions**.

## Step 9 (COMPATIBILITY)
- `minSdk 21`, `targetSdk 36`, 16 KB page-alignment verified in CI (`tools/verify_native_alignment.py` + `zipalign -P 16`).
- `armeabi-v7a` supported via `Actions → Android CI → Run workflow → abi: armeabi-v7a`.
- Run 15-minute thermal test on realme 12x 5G and check FPS drop / throttling.
