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

            tickCounter++;
            if (tickCounter >= 100) {
                tickCounter = 0;
                OmniOptConfig cfg = OmniOptConfig.get();
                if (cfg.enabled && cfg.autoGcCleanup) {
                    Runtime rt = Runtime.getRuntime();
                    long used = rt.totalMemory() - rt.freeMemory();
                    long max = rt.maxMemory();
                    if (max > 0 && (used * 100L / max) >= cfg.gcMemoryThresholdPercent) {
                        System.gc();
                    }
                }
            }
        });
    }
}
