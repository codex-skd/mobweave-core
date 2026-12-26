// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.core.MMTameableEntries;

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
 * Access point for the tameable data capability. Replaces the Forge capability registration of
 * the original mod: the data itself lives in {@link TameableEntityHandler}, the capability is
 * created here and the game logic is driven by the event handlers.
 *
 * @author Daveyx0
 */
public final class CapabilityTameableEntity {

    public static final ResourceLocation capabilityID = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "tameable");

    /** Capability backing the tameable system, exposed for compatibility with the original API. */
    public static final Capability<TameableEntityHandler> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    /** Kept as an alias of {@link #CAPABILITY} for compatibility with the original API. */
    public static final Capability<TameableEntityHandler> TAMEABLE_ENTITY_CAPABILITY = CAPABILITY;

    private CapabilityTameableEntity() {}

    /** Kept for API compatibility; capabilities are registered by {@code MMCapabilities}. */
    public static void register() {
    }

    /** @return the tameable data of the entity, attaching a default instance if needed */
    public static TameableEntityHandler getCapability(Entity entity) {
        return entity.getCapability(CAPABILITY).orElseGet(TameableEntityHandler::new);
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

    /** Serializes and deserializes the tameable data through its codec, used by the capability provider. */
    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final TameableEntityHandler handler = new TameableEntityHandler();
        private final LazyOptional<TameableEntityHandler> optional = LazyOptional.of(() -> handler);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registries) {
            return (CompoundTag) TameableEntityHandler.CODEC.encodeStart(NbtOps.INSTANCE, handler)
                    .result().orElseGet(CompoundTag::new);
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
            TameableEntityHandler loaded = TameableEntityHandler.CODEC.parse(NbtOps.INSTANCE, tag)
                    .result().orElse(null);

            if (loaded != null) {
                handler.setOwner(loaded.getOwnerId());
                handler.setTamed(loaded.isTamed());
                handler.setFollowState(loaded.getFollowState());
            }
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
