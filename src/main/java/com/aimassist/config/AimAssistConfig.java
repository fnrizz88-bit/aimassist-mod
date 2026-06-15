package com.aimassist.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Path;

/**
 * Holds all configurable values for the Aim Assist mod.
 * Saved to/loaded from config/aimassist.json via Gson.
 */
public class AimAssistConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("aimassist");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("aimassist.json");

    public static AimAssistConfig INSTANCE = new AimAssistConfig();

    // ── Settings ──────────────────────────────────────────────────────────

    /** Whether aim assist is active. */
    public boolean enabled = true;

    /**
     * How aggressively the camera pulls toward targets.
     * Range: 0–100. Maps to a 0–15% per-tick correction factor.
     */
    public float assistStrength = 50f;

    /**
     * Detection radius around the player in blocks.
     * Only players within this sphere are considered.
     */
    public float detectionRange = 16f;

    /**
     * Half-angle of the crosshair cone (total FOV = this × 2).
     * Targets outside this cone are ignored.
     * Range: 5–60 degrees.
     */
    public float fovDegrees = 30f;

    // ── Persistence ───────────────────────────────────────────────────────

    public static void load() {
        File file = CONFIG_FILE.toFile();
        if (!file.exists()) {
            INSTANCE = new AimAssistConfig();
            save();
            return;
        }
        try (Reader reader = new FileReader(file)) {
            AimAssistConfig loaded = GSON.fromJson(reader, AimAssistConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (Exception e) {
            LOGGER.error("Failed to load AimAssist config, using defaults.", e);
            INSTANCE = new AimAssistConfig();
        }
    }

    public static void save() {
        try (Writer writer = new FileWriter(CONFIG_FILE.toFile())) {
            GSON.toJson(INSTANCE, writer);
        } catch (Exception e) {
            LOGGER.error("Failed to save AimAssist config.", e);
        }
    }
}
