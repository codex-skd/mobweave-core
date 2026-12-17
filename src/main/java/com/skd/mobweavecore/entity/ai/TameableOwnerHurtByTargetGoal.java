// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;

import com.skd.mobweavecore.common.capabilities.ITameableEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Makes a tameable creature attack whoever hurt its owner, using the tameable API.
 * Ported from {@code EntityAITameableOwnerHurtByTarget}.
 */
public class TameableOwnerHurtByTargetGoal extends CustomTargetGoal {
    private final Mob tamed;
    private LivingEntity attacker;
    private int timestamp;

    public TameableOwnerHurtByTargetGoal(Mob tameableEntity) {
        super(tameableEntity, false);
        this.tamed = tameableEntity;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!(this.tamed instanceof ITameableEntity tameable)) {
            return false;
        }

        LivingEntity owner = tameable.getOwner(this.tamed);

        if (owner == null) {
            return false;
        }

        this.attacker = owner.getLastHurtByMob();
        int i = owner.getLastHurtByMobTimestamp();
        return i != this.timestamp && this.isSuitableTarget(this.attacker, false);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attacker);
        ITameableEntity tameable = this.tamed instanceof ITameableEntity t ? t : null;
        LivingEntity owner = tameable != null ? tameable.getOwner(this.tamed) : null;

        if (owner != null) {
            this.timestamp = owner.getLastHurtByMobTimestamp();
        }

        super.start();
    }
}
