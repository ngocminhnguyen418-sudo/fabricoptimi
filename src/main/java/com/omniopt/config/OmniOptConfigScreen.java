package com.omniopt.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class OmniOptConfigScreen extends Screen {
    private final Screen parent;

    public OmniOptConfigScreen(Screen parent) {
        super(Text.literal("OmniOpt 1.21.11 - Low-End Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OmniOptConfig cfg = OmniOptConfig.get();
        int centerX = this.width / 2;
        int y = 44;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Unfocused FPS Limit: " + (cfg.throttleUnfocusedFps ? "ON (" + cfg.unfocusedMaxFps + ")" : "OFF")),
                btn -> {
                    cfg.throttleUnfocusedFps = !cfg.throttleUnfocusedFps;
                    btn.setMessage(Text.literal("Unfocused FPS Limit: " + (cfg.throttleUnfocusedFps ? "ON (" + cfg.unfocusedMaxFps + ")" : "OFF")));
                }).dimensions(centerX - 115, y, 230, 20).build());

        y += 24;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Entity Culling: " + (cfg.cullDistantEntities ? "ON (" + (int) cfg.maxEntityRenderDistance + "m)" : "OFF")),
                btn -> {
                    if (cfg.cullDistantEntities) {
                        cfg.maxEntityRenderDistance = cfg.maxEntityRenderDistance <= 16 ? 48 : cfg.maxEntityRenderDistance - 8;
                    } else {
                        cfg.cullDistantEntities = true;
                    }
                    btn.setMessage(Text.literal("Entity Culling: ON (" + (int) cfg.maxEntityRenderDistance + "m)"));
                }).dimensions(centerX - 115, y, 230, 20).build());

        y += 24;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Particle Culling: " + (cfg.cullDistantParticles ? "ON (" + (int) cfg.maxParticleRenderDistance + "m)" : "OFF")),
                btn -> {
                    if (cfg.cullDistantParticles) {
                        cfg.maxParticleRenderDistance = cfg.maxParticleRenderDistance <= 8 ? 32 : cfg.maxParticleRenderDistance - 8;
                    } else {
                        cfg.cullDistantParticles = true;
                    }
                    btn.setMessage(Text.literal("Particle Culling: ON (" + (int) cfg.maxParticleRenderDistance + "m)"));
                }).dimensions(centerX - 115, y, 230, 20).build());

        y += 24;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Auto GC Cleanup: " + (cfg.autoGcCleanup ? "ON (>" + cfg.gcMemoryThresholdPercent + "%)" : "OFF")),
                btn -> {
                    cfg.autoGcCleanup = !cfg.autoGcCleanup;
                    btn.setMessage(Text.literal("Auto GC Cleanup: " + (cfg.autoGcCleanup ? "ON (>" + cfg.gcMemoryThresholdPercent + "%)" : "OFF")));
                }).dimensions(centerX - 115, y, 230, 20).build());

        y += 28;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Run Memory Cleanup Now"),
                btn -> {
                    System.gc();
                    btn.setMessage(Text.literal("Cleanup Requested!"));
                }).dimensions(centerX - 115, y, 230, 20).build());

        int bottomY = this.height - 32;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> {
                    cfg.save();
                    if (this.client != null) this.client.setScreen(this.parent);
                }).dimensions(centerX - 155, bottomY, 85, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Aggressive Low-End Preset"),
                btn -> {
                    cfg.applyAggressiveLowEndPreset(this.client);
                    this.clearAndInit();
                }).dimensions(centerX - 60, bottomY, 215, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFFFFF);
    }

    @Override
    public void close() {
        OmniOptConfig.get().save();
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
