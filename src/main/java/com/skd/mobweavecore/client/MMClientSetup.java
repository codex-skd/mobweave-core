// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.client;

import com.google.common.reflect.TypeToken;
import com.skd.mobweavecore.client.particle.MMParticles;
import com.skd.mobweavecore.client.renderer.MMRenderManager;
import com.skd.mobweavecore.client.renderer.entity.layer.LayerVariantOverlay;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/**
 * Client-only setup. Only loaded when {@code FMLEnvironment.dist == Dist.CLIENT}, so the client
 * classes it references never reach a dedicated server.
 *
 * <p>The original {@code MMItemModelManager} is obsolete in 1.21 (item models are declared through
 * JSON model files and the item model definition registry) and is intentionally not ported.
 */
public final class MMClientSetup {

    private MMClientSetup() {}

    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        // NeoForge's generated config screen (Mods list > Config), so the translated option labels are visible.
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(MMClientSetup::onRegisterParticleProviders);
        modEventBus.addListener(MMClientSetup::onAddLayers);
        modEventBus.addListener(MMClientSetup::onRegisterRenderStateModifiers);
    }

    private static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        MMParticles.registerProviders(event);
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        MMRenderManager.addVariantOverlayLayers(event);
    }

    /** Makes the entity available to the state-based variant overlay render layer. */
    private static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> state.setRenderData(LayerVariantOverlay.VARIANT_ENTITY, entity));
    }
}
