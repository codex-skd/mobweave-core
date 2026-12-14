// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.client.renderer;

import com.skd.mobweavecore.client.renderer.entity.layer.LayerVariantOverlay;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Adds the variant overlay to every living renderer, replacing the reflection based
 * {@code MMRenderManager} of the original mod.
 */
@OnlyIn(Dist.CLIENT)
public final class MMRenderManager {

    private MMRenderManager() {}

    public static void addVariantOverlayLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            addLayer(event.getRenderer((EntityType) type));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLayer(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer livingRenderer) {
            livingRenderer.addLayer(new LayerVariantOverlay(livingRenderer));
        }
    }
}
