package com.omniopt;

import com.omniopt.config.OmniOptConfig;
import com.omniopt.config.OmniOptConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class OmniOptClient implements ClientModInitializer {
    private static KeyBinding openConfigKey;
    private int tickCounter = 0;
    private Integer savedMaxFps = null;

    @Override
    public void onInitializeClient() {
        OmniOptConfig.load();
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.omniopt.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new OmniOptConfigScreen(null));
                }
            }

            OmniOptConfig cfg = OmniOptConfig.get();
            if (!cfg.enabled) return;

            // Safe unfocused / AFK FPS throttling (no Mixin required)
            if (cfg.throttleUnfocusedFps) {
                boolean focused = client.isWindowFocused();
                if (!focused) {
                    if (savedMaxFps == null) {
                        savedMaxFps = client.options.getMaxFps().getValue();
                    }
                    int target = Math.max(10, Math.min(cfg.unfocusedMaxFps, 60));
                    if (client.options.getMaxFps().getValue() != target) {
                        client.options.getMaxFps().setValue(target);
                    }
                } else if (savedMaxFps != null) {
                    client.options.getMaxFps().setValue(savedMaxFps);
                    savedMaxFps = null;
                }
            }

            // Only trigger GC if memory is critically high (>= 90%) to avoid micro-stutter
            tickCounter++;
            if (tickCounter >= 200) {
                tickCounter = 0;
                if (cfg.autoGcCleanup) {
                    Runtime rt = Runtime.getRuntime();
                    long used = rt.totalMemory() - rt.freeMemory();
                    long max = rt.maxMemory();
                    if (max > 0 && (used * 100L / max) >= Math.max(85, cfg.gcMemoryThresholdPercent)) {
                        System.gc();
                    }
                }
            }
        });
    }
}
