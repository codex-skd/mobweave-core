// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.core.MMTameableEntries;
import com.skd.mobweavecore.core.MWRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

/**
 * Access point for the tameable data attachment. Replaces the Forge capability registration of
 * the original mod: the data itself lives in {@link TameableEntityHandler}, the attachment type
 * is created in {@link MWRegistries} and the game logic is driven by the event handlers.
 *
 * @author Daveyx0
 */
public final class CapabilityTameableEntity {

    public static final ResourceLocation capabilityID = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "tameable");

    /** Attachment type backing the tameable system, exposed for compatibility with the original API. */
    public static final Supplier<AttachmentType<TameableEntityHandler>> TAMEABLE_ENTITY_CAPABILITY = () -> MWRegistries.TAMEABLE;

    private CapabilityTameableEntity() {}

    /** Kept for API compatibility; attachments are registered by {@link MWRegistries}. */
    public static void register() {
    }

    /** @return the tameable data of the entity, attaching a default instance if needed */
    public static TameableEntityHandler getCapability(Entity entity) {
        return entity.getAttached(MWRegistries.TAMEABLE);
    }

    /** @return the tameable data of the entity, or null when the entity is not tameable */
    @Nullable
    public static TameableEntityHandler getCapabilityOrNull(Entity entity) {
        if (!isTameableEntity(entity)) {
            return null;
        }

        return getCapability(entity);
    }

    /** @return true when the entity takes part in the tameable system (registry entry or interface) */
    public static boolean isTameableEntity(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }

        return entity instanceof ITameableEntity || MMTameableEntries.tameableEntries.containsKey(entity.getClass());
    }
}
