package com.omniopt.mixin;

import com.omniopt.config.OmniOptConfig;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MixinMinecraftClient {
    @Shadow
    public abstract boolean isWindowFocused();

    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void omniopt$throttleUnfocused(CallbackInfoReturnable<Integer> cir) {
        OmniOptConfig cfg = OmniOptConfig.get();
        if (cfg.enabled && cfg.throttleUnfocusedFps && !this.isWindowFocused()) {
            cir.setReturnValue(cfg.unfocusedMaxFps);
        }
    }
}
