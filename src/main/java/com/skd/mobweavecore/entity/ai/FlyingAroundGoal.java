// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;

import com.skd.mobweavecore.entity.MMFlyingCreature;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * Makes a flying creature wander to a random nearby position.
 * Ported from {@code EntityAIFlyingAround}.
 */
public class FlyingAroundGoal extends Goal {
    private final MMFlyingCreature flyingEntity;
    private double xPosition;
    private double yPosition;
    private double zPosition;

    public FlyingAroundGoal(MMFlyingCreature entity) {
        this.flyingEntity = entity;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.flyingEntity.isInWater()) {
            return false;
        }

        // TODO(verify): the original used RandomPositionGenerator.findRandomTarget (ground based targets).
        Vec3 vec3d = LandRandomPos.getPos(this.flyingEntity, 6, 4);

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
        return !this.flyingEntity.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.xPosition != 0.0D && this.yPosition != 0.0D && this.zPosition != 0.0D) {
            this.flyingEntity.getNavigation().moveTo(this.xPosition, this.yPosition, this.zPosition, 1.0D);
        }
    }
}
