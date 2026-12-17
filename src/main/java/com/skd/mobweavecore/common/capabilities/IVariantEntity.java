// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.common.capabilities;

/**
 * Variant API implemented by entities that support data driven variants.
 *
 * @author Daveyx0
 */
public interface IVariantEntity {

    void setVariant(int id);

    int getVariant();
}
