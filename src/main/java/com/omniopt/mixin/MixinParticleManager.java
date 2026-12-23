package com.omniopt.mixin;

import com.omniopt.config.OmniOptConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class MixinParticleManager {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void omniopt$cullDistantParticles(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        OmniOptConfig cfg = OmniOptConfig.get();
        if (!cfg.enabled || !cfg.cullDistantParticles) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        double maxDist = cfg.maxParticleRenderDistance;
        if (client.player.squaredDistanceTo(x, y, z) > maxDist * maxDist) {
            cir.setReturnValue(null);
        }
    }
}
