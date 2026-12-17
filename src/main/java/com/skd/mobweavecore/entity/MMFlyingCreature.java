// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.2).
package com.skd.mobweavecore.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Base flying creature entity of the library, ported from EntityMMFlyingCreature.
 */
public class MMFlyingCreature extends PathfinderMob {
    public MMFlyingCreature(EntityType<? extends MMFlyingCreature> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2F)
                .add(Attributes.ATTACK_DAMAGE, 2.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.fallDistance = 0.0F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(net.minecraft.world.entity.Entity entity) {
    }

    @Override
    public boolean canTrample(net.minecraft.server.level.ServerLevel level, BlockState state, BlockPos pos, double fallDistance) {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    // 26.2 removed the FlyingAnimal interface; isFlying() is now a plain method (as in Parrot).
    public boolean isFlying() {
        return !this.onGround();
    }

    /** Ported from EntityMMFlyingCreature.FlyingMoveHelper. */
    public static class FlyingMoveControl extends MoveControl {
        private final MMFlyingCreature flyingEntity;

        public FlyingMoveControl(MMFlyingCreature entity) {
            super(entity);
            this.flyingEntity = entity;
        }

        @Override
        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
                double d0 = this.wantedX + 0.5D - this.flyingEntity.getX();
                if (!this.flyingEntity.level().isEmptyBlock(BlockPos.containing(this.wantedX, this.wantedY - 1.0D, this.wantedZ))) {
                    this.wantedY += 1.0D;
                }
                double d1 = this.wantedY + 1.0D - this.flyingEntity.getY();
                double d2 = this.wantedZ + 0.5D - this.flyingEntity.getZ();
                double d3 = d0 * d0 + d2 * d2;
                Vec3 motion = this.flyingEntity.getDeltaMovement();
                float f = (float) (Mth.atan2(motion.z, motion.x) * (180D / Math.PI)) - 90.0F;
                float f1 = Mth.wrapDegrees(f - this.flyingEntity.getYRot());

                if (d3 > 1.0D) {
                    this.flyingEntity.setDeltaMovement(
                            motion.x + (Math.signum(d0) * 0.25D - motion.x) * 0.10000000149011612D,
                            motion.y,
                            motion.z + (Math.signum(d2) * 0.25D - motion.z) * 0.10000000149011612D);
                    this.flyingEntity.setYRot(this.flyingEntity.getYRot() + f1);
                    this.flyingEntity.setZza(0.5F);
                }

                float speed = (float) (this.speedModifier * this.flyingEntity.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.6D);
                this.flyingEntity.setSpeed(speed);
                Vec3 current = this.flyingEntity.getDeltaMovement();
                this.flyingEntity.setDeltaMovement(current.x, current.y + speed * d1 * 0.1D, current.z);
            } else {
                this.flyingEntity.setSpeed(0.0F);
                this.flyingEntity.setDeltaMovement(0.0D, 0.0D, 0.0D);
            }
        }
    }
}
