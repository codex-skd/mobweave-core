// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Makes a creature pick up a dropped item matching one of the given item stacks and hold it.
 * Ported from {@code EntityAIGrabItemFromFloor}.
 */
public class GrabItemFromFloorGoal extends Goal {
    private final PathfinderMob temptedEntity;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;
    private ItemEntity temptingItem;
    private boolean isRunning;
    private final Set<ItemStack> temptItem;
    private final boolean canGetScared;
    private int stealDelay = 0;

    public GrabItemFromFloorGoal(PathfinderMob temptedEntityIn, double speedIn, Set<ItemStack> temptItemIn, boolean canGetScared) {
        this.temptedEntity = temptedEntityIn;
        this.speed = speedIn;
        this.temptItem = temptItemIn;
        this.canGetScared = canGetScared;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));

        if (!(temptedEntityIn.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for TemptGoal");
        }
    }

    @Override
    public boolean canUse() {
        if (this.temptedEntity.getLastHurtByMob() != null && this.canGetScared && this.stealDelay <= 0) {
            this.stop();
            return false;
        }

        if (!this.temptedEntity.getMainHandItem().isEmpty()) {
            return false;
        }

        if (this.stealDelay > 0) {
            --this.stealDelay;

            if (this.stealDelay == 0) {
                this.temptedEntity.setLastHurtByMob(null);
            }

            return false;
        }

        for (ItemEntity item : this.temptedEntity.level().getEntitiesOfClass(ItemEntity.class,
                this.temptedEntity.getBoundingBox().inflate(10.0D, 10.0D, 10.0D))) {
            ItemStack stack = item.getItem();

            if (!stack.isEmpty() && this.isTempting(stack)) {
                this.temptingItem = item;
                return true;
            }
        }

        return false;
    }

    protected boolean isTempting(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        for (ItemStack item : this.temptItem) {
            // TODO(verify): metadata/item damage is gone in 1.20.1; matching is by item only.
            if (item != null && item.is(stack.getItem())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.targetX = this.temptingItem.getX();
        this.targetY = this.temptingItem.getY();
        this.targetZ = this.temptingItem.getZ();
        this.isRunning = true;
    }

    @Override
    public void stop() {
        this.temptingItem = null;
        this.temptedEntity.getNavigation().stop();
        this.isRunning = false;

        if (this.canGetScared) {
            this.stealDelay = 50;
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.temptedEntity.getLookControl().setLookAt(this.temptingItem,
                (float) (this.temptedEntity.getMaxHeadYRot() + 20), (float) this.temptedEntity.getMaxHeadXRot());

        if (this.temptedEntity.distanceToSqr(this.temptingItem) < 1.0D) {
            this.temptedEntity.getNavigation().stop();

            ItemStack loot = this.temptingItem.getItem().copy();
            this.temptingItem.discard();
            this.temptedEntity.setItemSlot(EquipmentSlot.MAINHAND, loot);
        } else {
            this.temptedEntity.getNavigation().moveTo(this.temptingItem, this.speed);
        }
    }

    public boolean isRunning() {
        return this.isRunning;
    }
}
