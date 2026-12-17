// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Mutable variant data attached to entities through the {@code mobweave_core:variant}
 * data attachment. Replaces the Forge capability of the original mod.
 *
 * @author Daveyx0
 */
public class VariantEntityHandler implements IVariantEntity {

    public static final MapCodec<VariantEntityHandler> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("VariantID", 0).forGetter(VariantEntityHandler::getVariant)
    ).apply(instance, VariantEntityHandler::new));

    protected int variantId;

    public VariantEntityHandler() {
        this.variantId = 0;
    }

    public VariantEntityHandler(int id) {
        this.variantId = id;
    }

    @Override
    public int getVariant() {
        return this.variantId;
    }

    @Override
    public void setVariant(int id) {
        this.variantId = id;
    }
}
