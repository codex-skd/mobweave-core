// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MMVariantEntries;
import com.skd.mobweavecore.variant.MMVariantEntityEntry;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;

/**
 * Renders the variant texture of an entity on top of its main model. Ported from
 * {@code LayerVariantOverlay} to the 1.21 {@link RenderLayer} API.
 */
public class LayerVariantOverlay<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    /**
     * The 26.1.2 render layer receives a render state instead of the entity. The entity is stored
     * on the state by a render state modifier so the variant data can still be read here.
     */
    public static final ContextKey<LivingEntity> VARIANT_ENTITY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "variant_overlay_entity"));

    public LayerVariantOverlay(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
        LivingEntity entity = state.getRenderData(VARIANT_ENTITY);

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
        // The overlay colour is now passed as the tint argument; the helper computes the
        // overlay coordinates itself from the render state, just as before.
        renderColoredCutoutModel(getParentModel(), texture, poseStack, collector, packedLight, state,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F), 1);
        poseStack.popPose();
    }
}
