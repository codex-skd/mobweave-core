// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.core.MMVariantEntries;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Access point for the variant data capability. Replaces the Forge capability registration of
 * the original mod.
 *
 * @author Daveyx0
 */
public final class CapabilityVariantEntity {

    public static final ResourceLocation capabilityID = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "variant");

    /** Capability backing the variant system, exposed for compatibility with the original API. */
    public static final Capability<VariantEntityHandler> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    /** Kept as an alias of {@link #CAPABILITY} for compatibility with the original API. */
    public static final Capability<VariantEntityHandler> VARIANT_ENTITY_CAPABILITY = CAPABILITY;

    private CapabilityVariantEntity() {}

    /** Kept for API compatibility; capabilities are registered by {@code MMCapabilities}. */
    public static void register() {
    }

    /** @return the variant data of the entity, attaching a default instance if needed */
    public static VariantEntityHandler getCapability(Entity entity) {
        return entity.getCapability(CAPABILITY).orElseGet(VariantEntityHandler::new);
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

    /** Serializes and deserializes the variant data through its codec, used by the capability provider. */
    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final VariantEntityHandler handler = new VariantEntityHandler();
        private final LazyOptional<VariantEntityHandler> optional = LazyOptional.of(() -> handler);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registries) {
            return (CompoundTag) VariantEntityHandler.CODEC.encodeStart(NbtOps.INSTANCE, handler)
                    .result().orElseGet(CompoundTag::new);
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
            VariantEntityHandler loaded = VariantEntityHandler.CODEC.parse(NbtOps.INSTANCE, tag)
                    .result().orElse(null);

            if (loaded != null) {
                handler.setVariant(loaded.getVariant());
            }
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
