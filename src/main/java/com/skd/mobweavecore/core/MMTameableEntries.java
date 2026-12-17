// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.core;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.skd.mobweavecore.common.capabilities.TameableEntityEntry;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

/**
 * Registry of the entities that can be tamed, keyed by entity class, exactly like the original.
 */
public final class MMTameableEntries {

    public static final Map<Class<? extends Entity>, TameableEntityEntry> tameableEntries = new HashMap<>();

    private MMTameableEntries() {}

    public static void registerTameables() {
    }

    public static void addTameable(Class<? extends Entity> entityClass, Item[] tameItems, Item[] healItems, float newHealth,
            int tameChance, boolean conventionalTaming) {
        TameableEntityEntry entry = new TameableEntityEntry(tameItems, healItems, newHealth, tameChance, conventionalTaming);
        tameableEntries.put(entityClass, entry);
    }

    @Nullable
    public static TameableEntityEntry getEntry(Class<? extends Entity> entityClass) {
        return tameableEntries.get(entityClass);
    }
}
