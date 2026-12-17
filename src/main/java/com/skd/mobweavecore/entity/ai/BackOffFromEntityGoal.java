// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Makes the creature step back from its current target while still facing it.
 * Ported from {@code EntityAIBackOffFromEntity}.
 */
public class BackOffFromEntityGoal extends Goal {
    private final PathfinderMob creature;
    private LivingEntity target;
    private final double maxDistance;
    private final boolean defensiveAttack;

    public BackOffFromEntityGoal(PathfinderMob creature, double maxDistance, boolean defensiveAttack) {
        this.creature = creature;
        this.maxDistance = maxDistance;
        this.defensiveAttack = defensiveAttack;
    }

    @Override
    public boolean canUse() {
        this.target = this.creature.getTarget();

        if (this.target == null) {
            return false;
        } else if (!this.target.isAlive()) {
            return false;
        } else {
            return this.creature.distanceTo(this.target) <= this.maxDistance
                    && this.creature.hasLineOfSight(this.target);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }

        Vec3 motion = this.creature.getDeltaMovement();
        double motionX = this.target.getX() - this.creature.getX();
        double motionZ = this.target.getZ() - this.creature.getZ();
        double d = -0.69999999999999996D / (motionX * motionX + motionZ * motionZ + 0.0625D) * 1.5D;
        motionX *= d;
        motionZ *= d;

        this.creature.setDeltaMovement(motionX, motion.y, motionZ);

        if (this.creature.horizontalCollision) {
            this.creature.getJumpControl().jump();
        }

        if (this.defensiveAttack && this.creature instanceof Creeper && !this.creature.level().isClientSide()
                && this.creature.getHealth() < (this.creature.getMaxHealth() / 2.0F)
                && this.creature.getRandom().nextInt(20) == 0) {
            BlockPos pos = this.creature.blockPosition();
            BlockState state = this.creature.level().getBlockState(pos);

            if (state.canBeReplaced() || state.isAir()) {
                this.creature.level().setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
            }
        }
    }
}
