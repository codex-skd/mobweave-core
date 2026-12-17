// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.entity.ai;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Makes a creature steal an item matching one of the given item stacks from the nearest player.
 * Ported from {@code EntityAIStealFromPlayer}.
 */
public class StealFromPlayerGoal extends Goal {
    private final PathfinderMob temptedEntity;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;
    private Player temptingPlayer;
    private boolean isRunning;
    private final Set<ItemStack> temptItem;
    private final boolean canGetScared;
    private int stealDelay = 0;

    public StealFromPlayerGoal(PathfinderMob temptedEntityIn, double speedIn, Set<ItemStack> temptItemIn, boolean canGetScared) {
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

        this.temptingPlayer = this.temptedEntity.level().getNearestPlayer(this.temptedEntity, 10.0D);

        if (this.stealDelay > 0) {
            --this.stealDelay;

            if (this.stealDelay == 0) {
                this.temptedEntity.setLastHurtByMob(null);
            }

            return false;
        }

        if (this.temptingPlayer != null) {
            for (int i = 0; i < this.temptingPlayer.getInventory().getContainerSize(); i++) {
                ItemStack item = this.temptingPlayer.getInventory().getItem(i);

                if (!item.isEmpty() && this.isTempting(item)) {
                    return true;
                }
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
        this.targetX = this.temptingPlayer.getX();
        this.targetY = this.temptingPlayer.getY();
        this.targetZ = this.temptingPlayer.getZ();
        this.isRunning = true;
    }

    @Override
    public void stop() {
        this.temptingPlayer = null;
        this.temptedEntity.getNavigation().stop();
        this.isRunning = false;

        if (this.canGetScared) {
            this.stealDelay = 100;
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.temptedEntity.getLookControl().setLookAt(this.temptingPlayer,
                (float) (this.temptedEntity.getMaxHeadYRot() + 20), (float) this.temptedEntity.getMaxHeadXRot());

        if (this.temptedEntity.distanceToSqr(this.temptingPlayer) < 3.25D) {
            this.temptedEntity.getNavigation().stop();

            for (int i = 0; i < this.temptingPlayer.getInventory().getContainerSize(); i++) {
                ItemStack item = this.temptingPlayer.getInventory().getItem(i);

                if (item.isEmpty()) {
                    continue;
                }

                for (ItemStack itemstack : this.temptItem) {
                    if (itemstack != null && !itemstack.isEmpty() && itemstack.is(item.getItem())) {
                        this.temptingPlayer.playSound(SoundEvents.CHICKEN_EGG, 1.0F,
                                (this.temptingPlayer.getRandom().nextFloat() - this.temptingPlayer.getRandom().nextFloat()) * 0.2F + 1.0F);

                        ItemStack loot = item.split(1);
                        this.temptedEntity.setItemSlot(EquipmentSlot.MAINHAND, loot);

                        if (!this.temptingPlayer.isCreative()) {
                            item.shrink(1);
                        }

                        return;
                    }
                }
            }
        } else {
            this.temptedEntity.getNavigation().moveTo(this.temptingPlayer, this.speed);
        }
    }

    public boolean isRunning() {
        return this.isRunning;
    }
}
