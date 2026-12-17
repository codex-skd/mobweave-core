// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;

import com.skd.mobweavecore.entity.MMSwimmingCreature;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * Makes a swimming creature wander to a random nearby position while underwater.
 * Ported from {@code EntityAISwimmingUnderwater}.
 */
public class SwimmingUnderwaterGoal extends Goal {
    private final MMSwimmingCreature swimmingEntity;
    private double xPosition;
    private double yPosition;
    private double zPosition;

    public SwimmingUnderwaterGoal(MMSwimmingCreature entity) {
        this.swimmingEntity = entity;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!this.swimmingEntity.isInWater() || this.swimmingEntity.isInFlowingWater()) {
            return false;
        }

        // TODO(verify): the original checked EntityLilyLurker.isCamouflaged (a Primitive Mobs class not
        // available in this library); that special case is omitted.

        // TODO(verify): the original used RandomPositionGenerator.findRandomTarget (ground based targets).
        Vec3 vec3d = LandRandomPos.getPos(this.swimmingEntity, 6, 2);

        if (vec3d == null) {
            return false;
        }

        this.xPosition = vec3d.x;
        this.yPosition = vec3d.y;
        this.zPosition = vec3d.z;
        return true;
    }

    @Override
    public void stop() {
        this.xPosition = 0.0D;
        this.yPosition = 0.0D;
        this.zPosition = 0.0D;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.swimmingEntity.isInWater() || this.swimmingEntity.isInFlowingWater()) {
            return false;
        }

        return !this.swimmingEntity.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.xPosition != 0.0D && this.yPosition != 0.0D && this.zPosition != 0.0D) {
            this.swimmingEntity.getNavigation().moveTo(this.xPosition, this.yPosition, this.zPosition, 1.0D);
        }
    }
}
