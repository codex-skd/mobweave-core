// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.core.MMVariantEntries;
import com.skd.mobweavecore.variant.MMVariantEntityEntry;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Renders the variant texture of an entity on top of its main model. Ported from
 * {@code LayerVariantOverlay} to the 1.21 {@link RenderLayer} API.
 */
@OnlyIn(Dist.CLIENT)
public class LayerVariantOverlay<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    public LayerVariantOverlay(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
        // Forge 26.1.2 has no render-state modifier hook (the NeoForge equivalent does not exist
        // here), so recover the entity from the state's exact lerped position and tick count.
        LivingEntity entity = entityFor(state);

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
        // The helper computes overlay coordinates from the state itself; -1 is the neutral tint.
        renderColoredCutoutModel(getParentModel(), texture, poseStack, collector, packedLight, state, -1, 1);
        poseStack.popPose();
    }

    /** Entities with an active variant, collected once per frame (usually few or none). */
    private static final List<LivingEntity> VARIANT_CANDIDATES = new ArrayList<>();
    private static long candidatesTime = Long.MIN_VALUE;
    private static float candidatesPartialTick = Float.NaN;

    private static LivingEntity entityFor(LivingEntityRenderState state) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) {
            return null;
        }

        refreshCandidates(level, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));

        for (LivingEntity living : VARIANT_CANDIDATES) {
            if (living.getType() != state.entityType) {
                continue;
            }

            float partialTick = state.ageInTicks - living.tickCount;

            if (partialTick < 0.0F || partialTick > 1.0F) {
                continue;
            }

            if (Mth.lerp(partialTick, living.xOld, living.getX()) == state.x
                    && Mth.lerp(partialTick, living.yOld, living.getY()) == state.y
                    && Mth.lerp(partialTick, living.zOld, living.getZ()) == state.z) {
                return living;
            }
        }

        return null;
    }

    /**
     * Rebuilds the candidate list when a new frame starts, so the lookup above only scans the
     * entities that actually carry a variant instead of every loaded entity for every rendered mob.
     */
    private static void refreshCandidates(ClientLevel level, float partialTick) {
        long time = level.getGameTime();

        if (time == candidatesTime && partialTick == candidatesPartialTick) {
            return;
        }

        candidatesTime = time;
        candidatesPartialTick = partialTick;
        VARIANT_CANDIDATES.clear();

        for (Entity candidate : level.entitiesForRendering()) {
            if (candidate instanceof LivingEntity living && CapabilityVariantEntity.hasVariant(living)) {
                VariantEntityHandler variant = CapabilityVariantEntity.getCapability(living);

                if (variant != null && variant.getVariant() != 0) {
                    VARIANT_CANDIDATES.add(living);
                }
            }
        }
    }
}
