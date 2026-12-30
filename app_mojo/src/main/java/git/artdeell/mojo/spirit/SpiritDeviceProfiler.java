package git.artdeell.mojo.spirit;

import android.content.Context;
import android.content.SharedPreferences;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.GpuUtils;

/**
 * Step 5: Device Auto Profile.
 * Chooses renderer, render scale, chunk distance, and JVM heap from GPU + RAM,
 * while strictly respecting any manual user override or active Crash-Safe Mode.
 * Call applyIfAutoEnabled() from a background thread (never blocks UI thread with EGL/disk I/O).
 */
public final class SpiritDeviceProfiler {
    public static final String PREF_AUTO_PROFILE_ENABLED = "spirit_auto_profile_enabled";
    public static final String PREF_MANUAL_OVERRIDE = "spirit_manual_profile_override";
    public static final String PREF_RECOMMENDED_DISTANCE = "spirit_recommended_render_distance";

    public enum GpuFamily {
        MALI,
        ADRENO_MODERN,
        ADRENO_LEGACY,
        POWERVR,
        XCLIPSE,
        UNKNOWN
    }

    public static final class ProfileRecommendation {
        public final GpuFamily gpuFamily;
        public final String gpuRenderer;
        public final int totalRamMb;
        public final String rendererId;
        public final int renderScalePercent;
        public final int renderDistanceChunks;
        public final int heapMb;

        public ProfileRecommendation(
                GpuFamily gpuFamily,
                String gpuRenderer,
                int totalRamMb,
                String rendererId,
                int renderScalePercent,
                int renderDistanceChunks,
                int heapMb) {
            this.gpuFamily = gpuFamily;
            this.gpuRenderer = gpuRenderer;
            this.totalRamMb = totalRamMb;
            this.rendererId = rendererId;
            this.renderScalePercent = renderScalePercent;
            this.renderDistanceChunks = renderDistanceChunks;
            this.heapMb = heapMb;
        }
    }

    private SpiritDeviceProfiler() {}

    public static GpuFamily classifyGpu(GpuUtils.GLInfo gl) {
        if (gl == null) return GpuFamily.UNKNOWN;
        String r = gl.renderer != null ? gl.renderer : "";
        String v = gl.vendor != null ? gl.vendor : "";
        String rl = r.toLowerCase();
        String vl = v.toLowerCase();

        if (gl.isArm() || rl.contains("mali") || rl.contains("immortalis")) {
            return GpuFamily.MALI;
        }
        if (gl.isAdreno() || rl.contains("adreno")) {
            return gl.isAdreno500Lower() ? GpuFamily.ADRENO_LEGACY : GpuFamily.ADRENO_MODERN;
        }
        if (rl.contains("powervr") || vl.contains("imagination")) {
            return GpuFamily.POWERVR;
        }
        if (rl.contains("xclipse") || vl.contains("samsung")) {
            return GpuFamily.XCLIPSE;
        }
        return GpuFamily.UNKNOWN;
    }

    public static ProfileRecommendation compute(Context ctx) {
        GpuUtils.GLInfo gl = GpuUtils.getGlInfo();
        GpuFamily family = classifyGpu(gl);
        int totalRamMb = Tools.getTotalDeviceMemory(ctx);
        int glesMajor = gl != null ? gl.glesMajorVersion : 2;

        // Renderer choice: LTW requires GLES 3+; legacy Adreno/GLES2 devices fall back to Holy GL4ES.
        String rendererId;
        if (glesMajor >= 3 && family != GpuFamily.ADRENO_LEGACY) {
            rendererId = Renderers.LTW_RENDERER;
        } else {
            rendererId = Renderers.GL4ES_RENDERER;
        }

        // Heap, scale, and chunk distance tiers for 3 GB to 8+ GB devices.
        int heapMb;
        int scalePercent;
        int distanceChunks;
        if (totalRamMb <= 3500) {
            heapMb = 768;
            scalePercent = 70;
            distanceChunks = 6;
        } else if (totalRamMb <= 5120) {
            heapMb = 1280;
            scalePercent = 80;
            distanceChunks = 8;
        } else if (totalRamMb <= 7168) {
            // 6 GB class (e.g. realme 12x 5G, Mali-G57 MC2)
            heapMb = 2048;
            scalePercent = 85;
            distanceChunks = 10;
        } else {
            heapMb = 3072;
            scalePercent = 100;
            distanceChunks = 12;
        }

        // Be slightly more conservative on PowerVR / legacy GLES2 GPUs.
        if (family == GpuFamily.POWERVR || family == GpuFamily.ADRENO_LEGACY) {
            scalePercent = Math.min(scalePercent, 75);
            distanceChunks = Math.min(distanceChunks, 8);
        }

        String gpuName = (gl != null && gl.renderer != null) ? gl.renderer : "<Unknown>";
        return new ProfileRecommendation(family, gpuName, totalRamMb, rendererId, scalePercent, distanceChunks, heapMb);
    }

    /**
     * Applies the auto profile ONLY when auto-profile is enabled, Safe Mode is NOT active,
     * and the user has NOT set a manual override.
     */
    public static ProfileRecommendation applyIfAutoEnabled(Context ctx) {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        if (prefs == null) return null;
        if (!prefs.getBoolean(PREF_AUTO_PROFILE_ENABLED, true)) return null;
        if (prefs.getBoolean(PREF_MANUAL_OVERRIDE, false)) return null;
        if (SpiritCrashGuard.isSafeModeActive()) return null;

        ProfileRecommendation rec = compute(ctx);
        prefs.edit()
                .putString("renderer", rec.rendererId)
                .putInt("allocation", rec.heapMb)
                .putInt("resolutionRatio", rec.renderScalePercent)
                .putInt(PREF_RECOMMENDED_DISTANCE, rec.renderDistanceChunks)
                .apply();
        LauncherPreferences.PREF_RENDERER = rec.rendererId;
        LauncherPreferences.PREF_RAM_ALLOCATION = rec.heapMb;
        LauncherPreferences.PREF_SCALE_FACTOR = rec.renderScalePercent / 100f;
        return rec;
    }

    public static void setManualOverride(boolean manual) {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        if (prefs != null) {
            prefs.edit().putBoolean(PREF_MANUAL_OVERRIDE, manual).apply();
        }
    }
}
