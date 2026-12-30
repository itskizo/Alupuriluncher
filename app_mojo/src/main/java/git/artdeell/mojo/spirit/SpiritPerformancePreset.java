package git.artdeell.mojo.spirit;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Step 6: Curated Modrinth 1.21.1 Fabric performance preset descriptor.
 * Note: MobileGlues is intentionally excluded pending explicit owner approval.
 * Podium is listed only as a conditional fallback if Sodium's launcher check crashes.
 */
public final class SpiritPerformancePreset {
    public static final String TARGET_MC_VERSION = "1.21.1";
    public static final String TARGET_LOADER = "fabric";

    public static final List<String> MODRINTH_PERF_SLUGS = Collections.unmodifiableList(Arrays.asList(
            "fabric-api",
            "sodium",
            "lithium",
            "ferrite-core",
            "immediatelyfast",
            "entityculling",
            "iris"
    ));

    /** Only install if Sodium's launcher check crashes on Android. */
    public static final String SODIUM_FALLBACK_SLUG = "podium";

    /** Recommended light shaders for mid-range / Mali-G57 testing (optional). */
    public static final List<String> RECOMMENDED_LIGHT_SHADER_SLUGS = Collections.unmodifiableList(Arrays.asList(
            "makeup-ultra-fast-shaders",
            "miniature-shader"
    ));

    private SpiritPerformancePreset() {}
}
