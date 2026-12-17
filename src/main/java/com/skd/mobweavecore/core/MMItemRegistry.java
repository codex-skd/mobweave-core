// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.skd.mobweavecore.item.MMItem;
import com.skd.mobweavecore.item.MMItemFood;

import net.minecraft.world.item.Item;


/**
 * Thin compatibility registry for the base items of the library. It mirrors the original
 * {@code MMItemRegistry} collection of items while routing every registration through
 * {@link MWRegistries#registerItem(String, java.util.function.Supplier)}.
 *
 * @author Daveyx0
 */
public final class MMItemRegistry {

    /** Every item registered through this class, keyed by its registry name. */
    public static final Map<String, RegistryHolder<? extends Item>> ITEMS = new LinkedHashMap<>();

    private MMItemRegistry() {}

    /** Registers an item on the library item registry and tracks the resulting holder. */
    public static RegistryHolder<Item> registerItem(String name, Supplier<? extends Item> supplier) {
        RegistryHolder<Item> holder = MWRegistries.registerItem(name, supplier);
        ITEMS.put(name, holder);

        return holder;
    }

    /** Convenience helper registering a plain {@link MMItem}. */
    public static RegistryHolder<Item> registerMMItem(String name) {
        return registerItem(name, () -> new MMItem(new Item.Properties()));
    }

    /** Convenience helper registering an {@link MMItemFood}. */
    public static RegistryHolder<Item> registerFood(String name, int amount, float saturation, boolean isWolfFood) {
        return registerItem(name, () -> new MMItemFood(new Item.Properties(), amount, saturation, isWolfFood));
    }

    /** @return an unmodifiable view of the tracked item holders */
    public static Map<String, RegistryHolder<? extends Item>> getItems() {
        return Collections.unmodifiableMap(ITEMS);
    }
}
