// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.client.renderer;

import com.skd.mobweavecore.client.renderer.entity.layer.LayerVariantOverlay;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;

/**
 * Adds the variant overlay to every living renderer, replacing the reflection based
 * {@code MMRenderManager} of the original mod. Fabric's registration callback is invoked once per
 * living entity renderer instead of exposing the whole renderer map at once.
 */
public final class MMRenderManager {

    private MMRenderManager() {}

    public static void addVariantOverlayLayers() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) ->
                addLayer(renderer, helper));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLayer(LivingEntityRenderer<?, ?> renderer,
            LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper) {
        helper.register(new LayerVariantOverlay((LivingEntityRenderer) renderer));
    }
}
