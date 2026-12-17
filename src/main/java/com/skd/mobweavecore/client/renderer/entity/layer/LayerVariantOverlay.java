// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MMVariantEntries;
import com.skd.mobweavecore.variant.MMVariantEntityEntry;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * Renders the variant texture of an entity on top of its main model. Ported from
 * {@code LayerVariantOverlay} to the 1.21 {@link RenderLayer} API.
 */
public class LayerVariantOverlay<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    /**
     * The 26.1.2 render layer receives a render state instead of the entity. Fabric API 0.155.3
     * exposes {@link FabricRenderState} data keys, so a render-state modifier mixin stores the
     * entity on the state during {@code extractRenderState}; no per-frame entity scan is needed.
     */
    public static final RenderStateDataKey<LivingEntity> VARIANT_ENTITY = RenderStateDataKey.create(
            () -> MobweaveCore.MODID + ":variant_overlay_entity");

    public LayerVariantOverlay(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
        LivingEntity entity = ((FabricRenderState) state).getData(VARIANT_ENTITY);

        if (entity == null || !CapabilityVariantEntity.hasVariant(entity)) {
            return;
        }

        VariantEntityHandler variant = CapabilityVariantEntity.getCapability(entity);

        if (variant == null || variant.getVariant() == 0) {
            return;
        }

        MMVariantEntityEntry entry = MMVariantEntries.getVariantEntry(entity.getClass(), variant.getVariant());

        if (entry == null) {
            return;
        }

        Identifier texture = Identifier.fromNamespaceAndPath(MobweaveCore.MODID,
                "textures/entity/variants/" + entry.getVariantName() + ".png");

        poseStack.pushPose();
        poseStack.scale(1.025F, 1.025F, 1.025F);
        // The helper computes overlay coordinates from the state itself; -1 is the neutral tint
        // and 1 is the render order, matching vanilla's own overlay layers.
        renderColoredCutoutModel(getParentModel(), texture, poseStack, collector, packedLight, state, -1, 1);
        poseStack.popPose();
    }
}
