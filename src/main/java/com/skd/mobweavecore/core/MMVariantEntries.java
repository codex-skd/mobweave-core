// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.skd.mobweavecore.variant.MMVariantEntityEntry;

import net.minecraft.world.entity.Entity;

/**
 * Registry of the data driven variants per entity class.
 */
public final class MMVariantEntries {

    public static final Map<Class<? extends Entity>, List<MMVariantEntityEntry>> variantEntries = new HashMap<>();

    private MMVariantEntries() {}

    public static void registerVariants() {
        // addVariant(EntityZombie.class, 1, "zombie_grey");
    }

    public static void addVariant(Class<? extends Entity> entityClass, int variantID, String variantName) {
        MMVariantEntityEntry entry = new MMVariantEntityEntry(variantID, variantName);
        List<MMVariantEntityEntry> variantList = new ArrayList<>();

        if (variantEntries.containsKey(entityClass)) {
            variantList = variantEntries.get(entityClass);
        }

        variantList.add(entry);
        variantEntries.put(entityClass, variantList);
    }

    @Nullable
    public static MMVariantEntityEntry getVariantEntry(Class<? extends Entity> entityClass, int id) {
        List<MMVariantEntityEntry> variants = variantEntries.get(entityClass);

        if (variants != null && !variants.isEmpty()) {
            for (MMVariantEntityEntry variant : variants) {
                if (variant.getVariantIndex() == id) {
                    return variant;
                }
            }
        }

        return null;
    }
}
