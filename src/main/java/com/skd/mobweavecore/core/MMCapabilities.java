// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.core;

import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Extension point kept from the original mod. Capability registration happens through
 * {@link RegisterCapabilitiesEvent} on the mod bus, and the providers are attached to every
 * entity from {@link AttachCapabilitiesEvent} on the Forge bus.
 */
public final class MMCapabilities {

    public static final net.minecraft.resources.ResourceLocation TAMEABLE_ID =
            CapabilityTameableEntity.capabilityID;
    public static final net.minecraft.resources.ResourceLocation VARIANT_ID =
            CapabilityVariantEntity.capabilityID;

    private MMCapabilities() {}

    public static void preInit() {
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, MMCapabilities::onAttachCapabilities);
        MinecraftForge.EVENT_BUS.addListener(MMCapabilities::onPlayerClone);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(TameableEntityHandler.class);
        event.register(VariantEntityHandler.class);
    }

    private static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        CapabilityTameableEntity.Provider tameable = new CapabilityTameableEntity.Provider();
        CapabilityVariantEntity.Provider variant = new CapabilityVariantEntity.Provider();
        event.addCapability(TAMEABLE_ID, tameable);
        event.addCapability(VARIANT_ID, variant);
        event.addListener(tameable::invalidate);
        event.addListener(variant::invalidate);
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        // The NeoForge attachments used copyOnDeath(), so data survives both respawns and end returns.
        Player original = event.getOriginal();
        original.reviveCaps();

        original.getCapability(CapabilityTameableEntity.CAPABILITY).ifPresent(source -> {
            event.getEntity().getCapability(CapabilityTameableEntity.CAPABILITY).ifPresent(target -> {
                target.setOwner(source.getOwnerId());
                target.setTamed(source.isTamed());
                target.setFollowState(source.getFollowState());
            });
        });
        original.getCapability(CapabilityVariantEntity.CAPABILITY).ifPresent(source -> {
            event.getEntity().getCapability(CapabilityVariantEntity.CAPABILITY).ifPresent(target ->
                    target.setVariant(source.getVariant()));
        });

        original.invalidateCaps();
    }
}
