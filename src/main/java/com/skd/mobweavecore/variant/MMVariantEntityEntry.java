// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.variant;

/**
 * A single named variant of an entity type.
 *
 * @author Daveyx0
 */
public class MMVariantEntityEntry {

    int variantIndex;
    String variantName;

    public MMVariantEntityEntry(int variantId, String name) {
        this.variantIndex = variantId;
        this.variantName = name;
    }

    public int getVariantIndex() {
        return this.variantIndex;
    }

    public String getVariantName() {
        return this.variantName;
    }
}
