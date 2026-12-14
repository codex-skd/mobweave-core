// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.core;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Thin compatibility helpers mirroring the original {@code MMEntityRegistry}. Every entity is
 * registered through {@link MWRegistries#registerEntity(String, EntityType.EntityFactory, MobCategory,
 * float, float, int, int, int[])}, which also takes care of the spawn egg item when egg colours are
 * supplied.
 *
 * @author Daveyx0
 */
public final class MMEntityRegistry {

    private static final int DEFAULT_TRACKING_RANGE = 80;
    private static final int DEFAULT_UPDATE_INTERVAL = 3;

    private MMEntityRegistry() {}

    /** Registers an entity type together with a spawn egg using the given background/foreground colours. */
    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> addEntities(
            String name, EntityType.EntityFactory<T> factory, MobCategory category,
            float width, float height, int backgroundEggColor, int foregroundEggColor) {
        return MWRegistries.registerEntity(name, factory, category, width, height,
                DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_INTERVAL, new int[] {backgroundEggColor, foregroundEggColor});
    }

    /** Registers an entity type without a spawn egg. */
    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> addEntitiesWithoutEgg(
            String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
        return MWRegistries.registerEntity(name, factory, category, width, height,
                DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_INTERVAL, null);
    }

    /** Registers an entity type without a spawn egg, with custom tracking parameters. */
    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> addCustomEntities(
            String name, EntityType.EntityFactory<T> factory, MobCategory category,
            float width, float height, int trackingRange, int updateInterval, boolean sendsVelocityUpdates) {
        return MWRegistries.registerEntity(name, factory, category, width, height,
                trackingRange, updateInterval, null);
    }
}
