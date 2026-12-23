package com.omniopt.mixin;

import com.omniopt.config.OmniOptConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity> {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void omniopt$distanceCull(T entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        OmniOptConfig cfg = OmniOptConfig.get();
        if (!cfg.enabled || !cfg.cullDistantEntities) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (entity == client.player || entity == client.getCameraEntity()) return;

        double maxDist = cfg.maxEntityRenderDistance;
        if (entity.squaredDistanceTo(x, y, z) > maxDist * maxDist) {
            cir.setReturnValue(false);
        }
    }
}
