package net.kdt.pojavlaunch.utils;

import android.content.Context;
import android.util.Log;

import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Manages the bundled lightweight mobile shaderpack (SpiritMobileShader.zip)
 * and synchronizes Iris / OptiFine shader settings with launcher preferences.
 */
public final class SpiritShaderManager {
    private static final String TAG = "SpiritShaderManager";
    public static final String SHADER_ASSET_PATH = "shaders/SpiritMobileShader.zip";
    public static final String SHADER_PACK_NAME = "SpiritMobileShader.zip";

    public static final String PRESET_LOW = "low";
    public static final String PRESET_MEDIUM = "medium";
    public static final String PRESET_HIGH = "high";

    private SpiritShaderManager() {}

    /**
     * Returns the recommended render scale percentage for each shader preset
     * to keep mobile frame times under 20 ms (50+ FPS target).
     */
    public static int getRecommendedScalePercent(String preset) {
        if (PRESET_HIGH.equals(preset)) return 65;
        if (PRESET_MEDIUM.equals(preset)) return 70;
        return 75; // Low preset default
    }

    /**
     * Deploys the lightweight mobile shaderpack into the game directory and
     * writes Iris & OptiFine config files according to LauncherPreferences.
     */
    public static void applyShaderConfig(Context context, File gameDir) {
        if (context == null || gameDir == null) return;
        try {
            File shaderPacksDir = new File(gameDir, "shaderpacks");
            if (!shaderPacksDir.exists() && !shaderPacksDir.mkdirs()) {
                Log.w(TAG, "Could not create shaderpacks directory: " + shaderPacksDir);
                return;
            }

            File targetShaderZip = new File(shaderPacksDir, SHADER_PACK_NAME);
            if (!targetShaderZip.exists() || targetShaderZip.length() == 0) {
                copyAssetToFile(context, SHADER_ASSET_PATH, targetShaderZip);
            }

            boolean enabled = LauncherPreferences.PREF_SHADERS_ENABLED;
            String preset = LauncherPreferences.PREF_SHADER_PRESET;
            if (preset == null) preset = PRESET_LOW;

            writeShaderPresetOptions(new File(shaderPacksDir, SHADER_PACK_NAME + ".txt"), preset);
            writeIrisProperties(new File(gameDir, "config"), enabled, preset);
            writeOptiFineOptions(new File(gameDir, "optionsshaders.txt"), enabled);

            Log.i(TAG, "Applied Spirit mobile shader config: enabled=" + enabled + ", preset=" + preset);
        } catch (IOException e) {
            Log.e(TAG, "Failed to apply mobile shader config", e);
        }
    }

    private static void writeShaderPresetOptions(File presetFile, String preset) throws IOException {
        int presetLevel = 0;
        boolean waterWaves = false;
        if (PRESET_MEDIUM.equals(preset)) {
            presetLevel = 1;
            waterWaves = true;
        } else if (PRESET_HIGH.equals(preset)) {
            presetLevel = 2;
            waterWaves = true;
        }
        String content = "# Spirit Mobile Shader Preset (" + preset + ")\n"
                + "SHADER_PRESET=" + presetLevel + "\n"
                + "WATER_WAVES=" + (waterWaves ? "1" : "0") + "\n"
                + "TORCH_GLOW=1\n"
                + "FOG_SOFT=1\n";
        writeString(presetFile, content);
    }

    private static void writeIrisProperties(File configDir, boolean enabled, String preset) throws IOException {
        if (!configDir.exists() && !configDir.mkdirs()) return;
        File irisFile = new File(configDir, "iris.properties");
        int shadowDist = PRESET_HIGH.equals(preset) ? 4 : (PRESET_MEDIUM.equals(preset) ? 2 : 0);
        String content = "# Managed by Spirit Launcher Mobile Shader Settings\n"
                + "shaderPack=" + (enabled ? SHADER_PACK_NAME : "(off)") + "\n"
                + "enableShaders=" + enabled + "\n"
                + "maxShadowRenderDistance=" + shadowDist + "\n"
                + "disableUpdateMessage=true\n";
        writeString(irisFile, content);
    }

    private static void writeOptiFineOptions(File optifineFile, boolean enabled) throws IOException {
        String content = "shaderPack=" + (enabled ? SHADER_PACK_NAME : "OFF") + "\n"
                + "antialiasingLevel=0\n"
                + "normalMapEnabled=false\n"
                + "specularMapEnabled=false\n"
                + "renderResMul=1.0\n"
                + "shadowResMul=0.5\n"
                + "oldHandLight=default\n"
                + "oldLighting=default\n";
        writeString(optifineFile, content);
    }

    private static void copyAssetToFile(Context context, String assetPath, File outFile) throws IOException {
        try (InputStream in = context.getAssets().open(assetPath);
             FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
    }

    private static void writeString(File file, String content) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }
}
