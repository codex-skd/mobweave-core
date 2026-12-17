// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.skd.mobweavecore.item.MMItem;
import com.skd.mobweavecore.item.MMItemFood;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Thin compatibility registry for the base items of the library. It mirrors the original
 * {@code MMItemRegistry} collection of items while routing every registration through
 * {@link MWRegistries#registerItem(String, java.util.function.Supplier)}.
 *
 * @author Daveyx0
 */
public final class MMItemRegistry {

    /** Every item registered through this class, keyed by its registry name. */
    public static final Map<String, DeferredItem<? extends Item>> ITEMS = new LinkedHashMap<>();

    private MMItemRegistry() {}

    /** Registers an item on the library item registry and tracks the resulting holder. */
    public static DeferredItem<Item> registerItem(String name, Supplier<? extends Item> supplier) {
        DeferredItem<Item> holder = MWRegistries.registerItem(name, supplier);
        ITEMS.put(name, holder);

        return holder;
    }

    /** Registers an item from properties that already carry its id (required since 1.21.2). */
    public static DeferredItem<Item> registerItem(String name, java.util.function.Function<Item.Properties, ? extends Item> factory) {
        DeferredItem<Item> holder = MWRegistries.registerItem(name, factory);
        ITEMS.put(name, holder);

        return holder;
    }

    /** Convenience helper registering a plain {@link MMItem}. */
    public static DeferredItem<Item> registerMMItem(String name) {
        return registerItem(name, MMItem::new);
    }

    /** Convenience helper registering an {@link MMItemFood}. */
    public static DeferredItem<Item> registerFood(String name, int amount, float saturation, boolean isWolfFood) {
        return registerItem(name, properties -> new MMItemFood(properties, amount, saturation, isWolfFood));
    }

    /** @return an unmodifiable view of the tracked item holders */
    public static Map<String, DeferredItem<? extends Item>> getItems() {
        return Collections.unmodifiableMap(ITEMS);
    }
}
