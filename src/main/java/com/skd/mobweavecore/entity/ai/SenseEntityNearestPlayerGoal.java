// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.entity.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;

/**
 * Makes an entity target the nearest suitable player inside its sense range.
 * Ported from {@code EntityAISenseEntityNearestPlayer}.
 */
public class SenseEntityNearestPlayerGoal extends TargetGoal {
    private final Mob entityLiving;
    private final int maxRange;
    private LivingEntity entityTarget;

    public SenseEntityNearestPlayerGoal(Mob entityLivingIn, int range) {
        super(entityLivingIn, false);
        this.entityLiving = entityLivingIn;
        this.maxRange = range;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    protected double maxTargetRange() {
        return this.maxRange;
    }

    /** Mirrors the original predicate: a player close enough to be sensed, adjusted by sneaking/invisibility. */
    private boolean isValidTarget(Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }

        double d0 = this.maxTargetRange();

        if (player.isShiftKeyDown()) {
            d0 *= 0.800000011920929D;
        }

        if (player.isInvisible()) {
            float f = player.getArmorCoverPercentage();

            if (f < 0.1F) {
                f = 0.1F;
            }

            d0 *= 0.7F * f;
        }

        return player.distanceTo(this.entityLiving) <= d0
                && CustomTargetGoal.isSuitableTarget(this.entityLiving, player, false, false);
    }

    @Override
    public boolean canUse() {
        double d0 = this.maxTargetRange();
        List<Player> list = this.entityLiving.level().getEntitiesOfClass(Player.class,
                this.entityLiving.getBoundingBox().inflate(d0, 4.0D, d0), this::isValidTarget);
        list.sort(Comparator.comparingDouble(player -> player.distanceToSqr(this.entityLiving)));

        if (list.isEmpty()) {
            return false;
        }

        this.entityTarget = list.get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.entityLiving.getTarget();

        if (target == null) {
            return false;
        } else if (!target.isAlive()) {
            return false;
        } else if (target instanceof Player player && player.isCreative()) {
            return false;
        } else if (this.entityLiving.isAlliedTo(target)) {
            return false;
        }

        double d0 = this.maxTargetRange();
        return !(this.entityLiving.distanceToSqr(target) > d0 * d0);
    }

    @Override
    public void start() {
        this.entityLiving.setTarget(this.entityTarget);
        super.start();
    }

    @Override
    public void stop() {
        this.entityLiving.setTarget(null);
        this.entityTarget = null;
        super.stop();
    }
}
