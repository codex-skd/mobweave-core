// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.mobweavecore.client.renderer.entity.layer.LayerVariantOverlay;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fabric API 0.155.3 provides render-state data keys but no public event to fill them during
 * extraction, so this mixin stores the entity on the state using the API's {@link FabricRenderState}
 * extension. The variant overlay layer then reads it back in {@code submit}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void mobweaveCore$storeVariantEntity(LivingEntity entity, LivingEntityRenderState state, float partialTick,
            CallbackInfo ci) {
        ((FabricRenderState) state).setData(LayerVariantOverlay.VARIANT_ENTITY, entity);
    }
}
