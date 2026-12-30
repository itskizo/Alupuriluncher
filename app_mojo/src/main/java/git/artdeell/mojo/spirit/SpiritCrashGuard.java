package git.artdeell.mojo.spirit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.regex.Pattern;

import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.GpuUtils;

/**
 * Step 5: Crash-Safe Mode & Redacted Log Sharing.
 * Detects previous crashes, provides conservative safe-mode settings,
 * and scrubs auth tokens/JWTs before sharing or copying crash logs.
 */
public final class SpiritCrashGuard {
    private static final String PREF_CRASH_PENDING = "spirit_crash_pending";
    private static final String PREF_SAFE_MODE_ACTIVE = "spirit_safe_mode_active";

    private static final Pattern JWT_PATTERN =
            Pattern.compile("eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}");
    private static final Pattern ACCESS_TOKEN_ARG =
            Pattern.compile("(--accessToken\\s+)(\\S+)");
    private static final Pattern BEARER_PATTERN =
            Pattern.compile("(Bearer\\s+)([A-Za-z0-9._~+/=-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern JSON_SECRET_PATTERN =
            Pattern.compile("(\"(?:access_token|refresh_token|xsts_token|xbl_token|token|client_secret)\"\\s*:\\s*\")([^\"]+)(\")", Pattern.CASE_INSENSITIVE);

    private SpiritCrashGuard() {}

    public static void markCrashDetected(Context ctx) {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        if (prefs != null) {
            prefs.edit().putBoolean(PREF_CRASH_PENDING, true).apply();
        }
    }

    public static boolean isCrashPending() {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        return prefs != null && prefs.getBoolean(PREF_CRASH_PENDING, false);
    }

    public static boolean isSafeModeActive() {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        return prefs != null && prefs.getBoolean(PREF_SAFE_MODE_ACTIVE, false);
    }

    /**
     * Applies conservative safe-mode settings after a crash (capped heap, 70% scale, safe renderer).
     */
    public static void enableSafeMode(Context ctx) {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        if (prefs == null) return;
        GpuUtils.GLInfo gl = GpuUtils.getGlInfo();
        String safeRenderer = (gl != null && gl.glesMajorVersion >= 3)
                ? Renderers.LTW_RENDERER
                : Renderers.GL4ES_RENDERER;
        int currentHeap = prefs.getInt("allocation", 1024);
        int safeHeap = Math.max(512, Math.min(currentHeap, 1024));

        prefs.edit()
                .putString("renderer", safeRenderer)
                .putInt("allocation", safeHeap)
                .putInt("resolutionRatio", 70)
                .putBoolean(PREF_SAFE_MODE_ACTIVE, true)
                .putBoolean(PREF_CRASH_PENDING, false)
                .apply();

        LauncherPreferences.PREF_RENDERER = safeRenderer;
        LauncherPreferences.PREF_RAM_ALLOCATION = safeHeap;
        LauncherPreferences.PREF_SCALE_FACTOR = 0.70f;
    }

    public static void clearSafeMode() {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        if (prefs != null) {
            prefs.edit()
                    .putBoolean(PREF_SAFE_MODE_ACTIVE, false)
                    .putBoolean(PREF_CRASH_PENDING, false)
                    .apply();
        }
    }

    /**
     * Strips JWTs, --accessToken values, Bearer tokens, and JSON token fields before sharing.
     */
    public static String sanitizeLog(String raw) {
        if (raw == null) return "";
        String out = JWT_PATTERN.matcher(raw).replaceAll("[REDACTED_JWT]");
        out = ACCESS_TOKEN_ARG.matcher(out).replaceAll("$1[REDACTED_TOKEN]");
        out = BEARER_PATTERN.matcher(out).replaceAll("$1[REDACTED_TOKEN]");
        out = JSON_SECRET_PATTERN.matcher(out).replaceAll("$1[REDACTED_TOKEN]$3");
        return out;
    }

    /**
     * Opens the Android share sheet with a token-redacted crash report.
     */
    public static void shareSanitizedLog(Context ctx, String header, String rawTrace) {
        String safeBody = (header != null ? header + "\n\n" : "") + sanitizeLog(rawTrace);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Spirit Launcher Crash Log (Redacted)");
        send.putExtra(Intent.EXTRA_TEXT, safeBody);
        ctx.startActivity(Intent.createChooser(send, "Share crash log"));
    }
}
