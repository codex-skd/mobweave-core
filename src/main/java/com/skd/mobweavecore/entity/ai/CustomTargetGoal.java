// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.entity.ai;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Creeper;

/**
 * Base class for the custom target goals. The heavy lifting (canContinueToUse, reach
 * caching, follow distance and unseen ticks) is provided by the vanilla {@link TargetGoal};
 * this class keeps the original library's suitable-target checks.
 * Ported from {@code EntityAICustomTarget}.
 */
public abstract class CustomTargetGoal extends TargetGoal {

    public CustomTargetGoal(Mob mob, boolean checkSight) {
        super(mob, checkSight);
    }

    public CustomTargetGoal(Mob mob, boolean checkSight, boolean onlyNearby) {
        super(mob, checkSight, onlyNearby);
    }

    protected boolean isSuitableTarget(@Nullable LivingEntity target, boolean includeInvincibles) {
        return isSuitableTarget(this.mob, target, includeInvincibles, this.mustSee);
    }

    /** A static method used to see if an entity is a suitable target through a number of checks. */
    public static boolean isSuitableTarget(Mob attacker, @Nullable LivingEntity target, boolean includeInvincibles, boolean checkSight) {
        if (target == null) {
            return false;
        } else if (target == attacker) {
            return false;
        } else if (!target.isAlive()) {
            return false;
        } else if (!attacker.canAttack(target)) {
            return false;
        } else if (attacker.isAlliedTo(target)) {
            return false;
        } else if (target instanceof Player player && !includeInvincibles && player.isCreative()) {
            return false;
        } else {
            return !checkSight || attacker.getSensing().hasLineOfSight(target);
        }
    }

    /**
     * Whether a tamed pet owned by the given owner is allowed to attack the given target.
     * Ported from the vanilla tamed-animal check.
     */
    protected boolean shouldAttackEntity(LivingEntity target, LivingEntity owner) {
        if (target == null) {
            return false;
        } else if (target instanceof Creeper) {
            return false;
        } else if (target instanceof OwnableEntity ownable && (ownable.getOwner() == owner || ownable.getOwner() instanceof Player)) {
            return false;
        }

        return true;
    }
}
