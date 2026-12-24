package com.omniopt.mixin;

import com.omniopt.config.OmniOptConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class MixinParticleManager {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void omniopt$filterAndCullParticles(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        OmniOptConfig cfg = OmniOptConfig.get();
        if (!cfg.enabled || !cfg.cullDistantParticles) return;

        // Completely skip heavy decorative particles on low-end GPUs
        var type = parameters.getType();
        if (type == ParticleTypes.CAMPFIRE_COSY_SMOKE
                || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
                || type == ParticleTypes.LARGE_SMOKE
                || type == ParticleTypes.DRIPPING_WATER
                || type == ParticleTypes.DRIPPING_LAVA
                || type == ParticleTypes.FALLING_WATER
                || type == ParticleTypes.PORTAL
                || type == ParticleTypes.BUBBLE_COLUMN_UP) {
            cir.setReturnValue(null);
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        double maxDist = cfg.maxParticleRenderDistance;
        if (client.player.squaredDistanceTo(x, y, z) > maxDist * maxDist) {
            cir.setReturnValue(null);
        }
    }
}
