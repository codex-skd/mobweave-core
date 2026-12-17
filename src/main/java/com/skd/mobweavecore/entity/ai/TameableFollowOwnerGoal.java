// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;

import com.skd.mobweavecore.common.capabilities.ITameableEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

/**
 * Makes a tameable creature follow its owner using the tameable capability.
 * Ported from {@code EntityAITameableFollowOwner}.
 */
public class TameableFollowOwnerGoal extends Goal {
    private final Mob tameable;
    private LivingEntity owner;
    private final Level level;
    private final double followSpeed;
    private final PathNavigation petPathfinder;
    private int timeToRecalcPath;
    private final float maxDist;
    private final float minDist;
    private float oldWaterCost;

    public TameableFollowOwnerGoal(Mob tameableEntity, double followSpeedIn, float minDistIn, float maxDistIn) {
        this.tameable = tameableEntity;
        this.level = tameableEntity.level();
        this.followSpeed = followSpeedIn;
        this.petPathfinder = tameableEntity.getNavigation();
        this.minDist = minDistIn;
        this.maxDist = maxDistIn;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));

        if (!(tameableEntity.getNavigation() instanceof GroundPathNavigation) && !(tameableEntity.getNavigation() instanceof FlyingPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    @Override
    public boolean canUse() {
        if (!(this.tameable instanceof ITameableEntity tameableEntity)) {
            return false;
        }

        LivingEntity owner = tameableEntity.getOwner(this.tameable);

        if (owner == null) {
            return false;
        } else if (owner instanceof Player player && player.isSpectator()) {
            return false;
        } else if (this.tameable.distanceToSqr(owner) < (double) (this.minDist * this.minDist)) {
            return false;
        } else {
            this.owner = owner;
            return true;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !this.petPathfinder.isDone() && this.tameable.distanceToSqr(this.owner) > (double) (this.maxDist * this.maxDist);
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = this.tameable.getPathfindingMalus(PathType.WATER);
        this.tameable.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.petPathfinder.stop();
        this.tameable.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.tameable.getLookControl().setLookAt(this.owner, 10.0F, (float) this.tameable.getMaxHeadXRot());

        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = 10;

            if (!this.petPathfinder.moveTo(this.owner, this.followSpeed)) {
                if (!this.tameable.isLeashed() && !this.tameable.isPassenger() && this.tameable.getTarget() == null) {
                    if (this.tameable.distanceToSqr(this.owner) >= 144.0D) {
                        int i = Mth.floor(this.owner.getX()) - 2;
                        int j = Mth.floor(this.owner.getZ()) - 2;
                        int k = Mth.floor(this.owner.getBoundingBox().minY);

                        for (int l = 0; l <= 4; ++l) {
                            for (int i1 = 0; i1 <= 4; ++i1) {
                                if ((l < 1 || i1 < 1 || l > 3 || i1 > 3) && this.isTeleportFriendlyBlock(i, j, k, l, i1)) {
                                    // Entity#moveTo was replaced by snapTo, which also updates the old position/rotation.
                                    this.tameable.snapTo((double) ((float) (i + l) + 0.5F), (double) k,
                                            (double) ((float) (j + i1) + 0.5F), this.tameable.getYRot(), this.tameable.getXRot());
                                    this.petPathfinder.stop();
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean isTeleportFriendlyBlock(int x, int z, int y, int offsetX, int offsetZ) {
        BlockPos blockpos = new BlockPos(x + offsetX, y - 1, z + offsetZ);
        BlockState state = this.level.getBlockState(blockpos);
        return state.isFaceSturdy(this.level, blockpos, Direction.UP)
                && this.level.isEmptyBlock(blockpos.above())
                && this.level.isEmptyBlock(blockpos.above(2));
    }
}
