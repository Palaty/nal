package dev.nal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nal.NalMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;

/**
 * Loads and saves mod settings to:
 * .minecraft/config/nal.json
 */
public class NalConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("nal.json");

    /** Whether the audio buffer patch is active */
    public boolean enabled = true;

    /**
     * Buffer size in bytes.
     * 256  → ~1.5ms  (very low, may cause crackling)
     * 512  → ~3ms    (low)
     * 1024 → ~6ms    (recommended)
     * 2048 → ~12ms   (safe)
     * 4096 → ~23ms   (Minecraft default, no effect)
     */
    public int bufferSize = 1024;

    /** Whether to show a chat message on world join */
    public boolean showStartupMessage = true;

    public static NalConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                NalConfig cfg = GSON.fromJson(reader, NalConfig.class);
                if (cfg != null) return cfg;
            } catch (IOException e) {
                NalMod.LOGGER.error("[NAL] Failed to load config: {}", e.getMessage());
            }
        }
        NalConfig defaults = new NalConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            NalMod.LOGGER.error("[NAL] Failed to save config: {}", e.getMessage());
        }
    }

    /** Buffer latency in ms. Assumes 44100 Hz, stereo, 16-bit (176400 bytes/sec) */
    public double calculateLatencyMs() {
        return (bufferSize / 176400.0) * 1000.0;
    }

    /** Total estimated latency including Windows Audio Stack (~36ms fixed overhead) */
    public double estimateTotalLatencyMs() {
        return calculateLatencyMs() + 36.0;
    }
}
