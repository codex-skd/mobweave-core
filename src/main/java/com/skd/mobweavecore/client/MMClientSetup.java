// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.client;

import com.skd.mobweavecore.client.particle.MMParticles;
import com.skd.mobweavecore.client.renderer.MMRenderManager;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

/**
 * Client-only setup. Only loaded when {@code FMLEnvironment.dist == Dist.CLIENT}, so the client
 * classes it references never reach a dedicated server.
 *
 * <p>The original {@code MMItemModelManager} is obsolete in 1.21 (item models are declared through
 * JSON model files and the item model definition registry) and is intentionally not ported.
 */
@OnlyIn(Dist.CLIENT)
public final class MMClientSetup {

    private MMClientSetup() {}

    public static void init(BusGroup modBusGroup) {
        // Forge has no built-in generated config GUI. The lang keys stay for a future custom screen.
        // EventBus 7: these client setup events live on the default (Forge) bus.
        RegisterParticleProvidersEvent.BUS.addListener(MMClientSetup::onRegisterParticleProviders);
        EntityRenderersEvent.AddLayers.BUS.addListener(MMClientSetup::onAddLayers);
    }

    private static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        MMParticles.registerProviders(event);
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        MMRenderManager.addVariantOverlayLayers(event);
    }
}
