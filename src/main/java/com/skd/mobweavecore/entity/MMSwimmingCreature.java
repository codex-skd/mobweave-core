// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * Base swimming creature entity of the library, ported from EntityMMSwimmingCreature.
 */
public class MMSwimmingCreature extends PathfinderMob {
    public MMSwimmingCreature(EntityType<? extends MMSwimmingCreature> type, Level level) {
        super(type, level);
        this.moveControl = new SwimmingMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2F)
                .add(Attributes.ATTACK_DAMAGE, 2.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    // TODO(verify): the original inspected BlockLiquid.getBlockLiquidHeight; the 1.20.1 equivalent is the fluid state height.
    public boolean isInFlowingWater() {
        BlockPos pos = this.blockPosition();
        FluidState fluid = this.level().getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.getOwnHeight() < 0.8F;
    }

    /** Ported from EntityMMSwimmingCreature.SwimmingMoveHelper. */
    public static class SwimmingMoveControl extends MoveControl {
        private final MMSwimmingCreature swimmingEntity;

        public SwimmingMoveControl(MMSwimmingCreature entity) {
            super(entity);
            this.swimmingEntity = entity;
        }

        @Override
        public void tick() {
            if (!this.swimmingEntity.isInWater() || this.swimmingEntity.isInFlowingWater()) {
                this.speedModifier = 0.0F;
            }

            if (this.operation == MoveControl.Operation.MOVE_TO && !this.swimmingEntity.getNavigation().isDone()) {
                double d0 = this.wantedX - this.swimmingEntity.getX();
                double d1 = this.wantedY - this.swimmingEntity.getY() + 0.15D;
                double d2 = this.wantedZ - this.swimmingEntity.getZ();
                double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                d1 /= d3;
                float f = (float) (Mth.atan2(d2, d0) * 180.0D / Math.PI) - 90.0F;
                this.swimmingEntity.setYRot(this.rotlerp(this.swimmingEntity.getYRot(), f, 30.0F));
                this.swimmingEntity.setSpeed((float) (this.speedModifier * this.swimmingEntity.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                Vec3 motion = this.swimmingEntity.getDeltaMovement();
                this.swimmingEntity.setDeltaMovement(motion.x, motion.y + this.swimmingEntity.getSpeed() * d1 * 0.1D, motion.z);
            } else {
                this.swimmingEntity.setSpeed(0.0F);
            }
        }
    }
}
