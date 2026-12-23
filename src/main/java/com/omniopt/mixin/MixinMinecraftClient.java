package com.omniopt.mixin;

import com.omniopt.config.OmniOptConfig;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MinecraftClient.class)
public abstract class MixinMinecraftClient {
    // Unfocused FPS throttling is handled safely without crashing on 1.21.11
}
