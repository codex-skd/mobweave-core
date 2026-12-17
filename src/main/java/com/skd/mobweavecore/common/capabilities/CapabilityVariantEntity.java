// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.core.MMVariantEntries;
import com.skd.mobweavecore.core.MWRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

/**
 * Access point for the variant data attachment. Replaces the Forge capability registration of
 * the original mod.
 *
 * @author Daveyx0
 */
public final class CapabilityVariantEntity {

    public static final ResourceLocation capabilityID = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "variant");

    /** Attachment type backing the variant system, exposed for compatibility with the original API. */
    public static final Supplier<AttachmentType<VariantEntityHandler>> VARIANT_ENTITY_CAPABILITY = () -> MWRegistries.VARIANT;

    private CapabilityVariantEntity() {}

    /** Kept for API compatibility; attachments are registered by {@link MWRegistries}. */
    public static void register() {
    }

    /** @return the variant data of the entity, attaching a default instance if needed */
    public static VariantEntityHandler getCapability(Entity entity) {
        return entity.getAttached(MWRegistries.VARIANT);
    }

    /** @return the variant data of the entity, or null when the entity is not a variant entity */
    @Nullable
    public static VariantEntityHandler getCapabilityOrNull(Entity entity) {
        if (!hasVariant(entity)) {
            return null;
        }

        return getCapability(entity);
    }

    /** @return true when the entity takes part in the variant system (registry entry or interface) */
    public static boolean hasVariant(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }

        return entity instanceof IVariantEntity || MMVariantEntries.variantEntries.containsKey(entity.getClass());
    }
}
