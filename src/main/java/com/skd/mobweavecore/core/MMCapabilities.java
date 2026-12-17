// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.core;

import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Extension point kept from the original mod. Capabilities are registered automatically through
 * {@code @AutoRegisterCapability} on the data holder classes, and the providers are attached to
 * every entity from {@link AttachCapabilitiesEvent.Entities}.
 */
public final class MMCapabilities {

    public static final net.minecraft.resources.Identifier TAMEABLE_ID =
            CapabilityTameableEntity.capabilityID;
    public static final net.minecraft.resources.Identifier VARIANT_ID =
            CapabilityVariantEntity.capabilityID;

    private MMCapabilities() {}

    public static void preInit() {
        // EventBus 7: game events expose their own static BUS; there is no generic listener API any more.
        AttachCapabilitiesEvent.Entities.BUS.addListener(MMCapabilities::onAttachCapabilities);
        PlayerEvent.Clone.BUS.addListener(MMCapabilities::onPlayerClone);
    }

    private static void onAttachCapabilities(AttachCapabilitiesEvent.Entities event) {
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
