// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MMVariantEntries;
import com.skd.mobweavecore.variant.MMVariantEntityEntry;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Renders the variant texture of an entity on top of its main model. Ported from
 * {@code LayerVariantOverlay} to the 1.21 {@link RenderLayer} API.
 */
@OnlyIn(Dist.CLIENT)
public class LayerVariantOverlay<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    public LayerVariantOverlay(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
            float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!CapabilityVariantEntity.hasVariant(entity)) {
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

        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID,
                "textures/entity/variants/" + entry.getVariantName() + ".png");

        poseStack.pushPose();
        poseStack.scale(1.025F, 1.025F, 1.025F);
        renderColoredCutoutModel(getParentModel(), texture, poseStack, buffer, packedLight, entity,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
        poseStack.popPose();
    }
}
