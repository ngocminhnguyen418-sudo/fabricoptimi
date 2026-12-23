package com.omniopt.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class OmniOptConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "omniopt.json");

    public boolean enabled = true;
    public boolean throttleUnfocusedFps = true;
    public int unfocusedMaxFps = 10;
    public boolean cullDistantEntities = true;
    public double maxEntityRenderDistance = 32.0;
    public boolean cullDistantParticles = true;
    public double maxParticleRenderDistance = 24.0;
    public boolean autoGcCleanup = false;
    public int gcMemoryThresholdPercent = 85;

    private static OmniOptConfig INSTANCE;

    public static OmniOptConfig get() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public void applyAggressiveLowEndPreset(MinecraftClient client) {
        this.enabled = true;
        this.throttleUnfocusedFps = true;
        this.unfocusedMaxFps = 10;
        this.cullDistantEntities = true;
        this.maxEntityRenderDistance = 24.0;
        this.cullDistantParticles = true;
        this.maxParticleRenderDistance = 16.0;
        this.autoGcCleanup = true;
        this.gcMemoryThresholdPercent = 80;
        save();

        if (client != null && client.options != null) {
            client.options.getViewDistance().setValue(Math.min(client.options.getViewDistance().getValue(), 6));
            client.options.getSimulationDistance().setValue(Math.min(client.options.getSimulationDistance().getValue(), 5));
            client.options.getEntityDistanceScaling().setValue(0.5);
            client.options.write();
        }
    }

    public static OmniOptConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                OmniOptConfig cfg = GSON.fromJson(reader, OmniOptConfig.class);
                if (cfg != null) return cfg;
            } catch (IOException ignored) {}
        }
        OmniOptConfig cfg = new OmniOptConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException ignored) {}
    }
}
