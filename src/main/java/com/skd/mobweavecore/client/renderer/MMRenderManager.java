// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.client.renderer;

import com.skd.mobweavecore.client.renderer.entity.layer.LayerVariantOverlay;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Adds the variant overlay to every living renderer, replacing the reflection based
 * {@code MMRenderManager} of the original mod.
 */
@OnlyIn(Dist.CLIENT)
public final class MMRenderManager {

    private MMRenderManager() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void addVariantOverlayLayers(EntityRenderersEvent.AddLayers event) {
        // 1.20.1 has no entity type accessor on AddLayers; iterate the registry and look up each renderer.
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            addLayer(event.getEntityRenderer((EntityType) type));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLayer(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer livingRenderer) {
            livingRenderer.addLayer(new LayerVariantOverlay(livingRenderer));
        }
    }
}
