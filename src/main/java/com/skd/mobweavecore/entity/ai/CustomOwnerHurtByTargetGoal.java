// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;

import com.skd.mobweavecore.common.capabilities.ITameableEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Makes a tamed creature attack whoever hurt its owner.
 * Ported from {@code EntityAICustomOwnerHurtByTarget}.
 */
public class CustomOwnerHurtByTargetGoal extends CustomTargetGoal {
    private final Mob tameable;
    private LivingEntity attacker;
    private int timestamp;

    public CustomOwnerHurtByTargetGoal(Mob defendingTameableIn) {
        super(defendingTameableIn, false);
        this.tameable = defendingTameableIn;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        ITameableEntity tameableEntity = this.getTameable();

        if (tameableEntity == null || !tameableEntity.isTamed()) {
            return false;
        }

        LivingEntity owner = tameableEntity.getOwner(this.tameable);

        if (owner == null) {
            return false;
        }

        this.attacker = owner.getLastHurtByMob();
        int i = owner.getLastHurtByMobTimestamp();
        return i != this.timestamp && this.isSuitableTarget(this.attacker, false)
                && this.shouldAttackEntity(this.attacker, owner);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attacker);
        ITameableEntity tameableEntity = this.getTameable();
        LivingEntity owner = tameableEntity != null ? tameableEntity.getOwner(this.tameable) : null;

        if (owner != null) {
            this.timestamp = owner.getLastHurtByMobTimestamp();
        }

        super.start();
    }

    private ITameableEntity getTameable() {
        return this.tameable instanceof ITameableEntity tameableEntity ? tameableEntity : null;
    }
}
