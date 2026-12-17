// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.entity;

import org.jetbrains.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * Base jumping animal entity of the library, ported from EntityMMJumper.
 */
public class MMJumper extends Animal {
    public int maxJumpDuration = 10;
    private int jumpTicks;
    private int jumpDuration;
    private boolean wasOnGround;
    private int currentMoveTypeDuration;
    public float jumpMultiplier = 1.0F;

    public MMJumper(EntityType<? extends MMJumper> type, Level level) {
        super(type, level);
        this.jumpControl = new JumperJumpControl(this);
        this.moveControl = new JumperMoveControl(this);
        this.setSpeedModifier(0.0D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    protected float getJumpPower() {
        if (!this.horizontalCollision && (!this.moveControl.hasWanted() || this.moveControl.getWantedY() <= this.getY() + 0.5D)) {
            Path path = this.navigation.getPath();

            if (path != null && !path.isDone()) {
                Vec3 vec3 = path.getNextEntityPos(this);

                if (vec3.y > this.getY() + 0.5D) {
                    return 0.5F * this.jumpMultiplier;
                }
            }

            return this.moveControl.getSpeedModifier() <= 0.6D ? 0.2F * this.jumpMultiplier : 0.3F * this.jumpMultiplier;
        } else {
            return 0.5F;
        }
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        double d0 = this.moveControl.getSpeedModifier();

        if (d0 > 0.0D) {
            double d1 = this.getDeltaMovement().horizontalDistanceSqr();

            if (d1 < 0.010000000000000002D) {
                this.moveRelative(0.1F, new Vec3(0.0D, 0.0D, 1.0D));
            }
        }

        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 1);
        }
    }

    public float setJumpCompletion(float partialTicks) {
        return this.jumpDuration == 0 ? 0.0F : ((float) this.jumpTicks + partialTicks) / (float) this.jumpDuration;
    }

    public void setSpeedModifier(double newSpeed) {
        this.getNavigation().setSpeedModifier(newSpeed);
        this.moveControl.setWantedPosition(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ(), newSpeed);
    }

    @Override
    public void setJumping(boolean jumping) {
        super.setJumping(jumping);

        if (jumping) {
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        }
    }

    public void startJumping() {
        this.setJumping(true);
        this.jumpDuration = this.maxJumpDuration;
        this.jumpTicks = 0;
    }

    @Override
    public void customServerAiStep(ServerLevel level) {
        if (this.currentMoveTypeDuration > 0) {
            --this.currentMoveTypeDuration;
        }

        if (this.onGround() && !this.isInWater()) {
            if (!this.wasOnGround) {
                this.setJumping(false);
                this.checkLandingDelay();
            }

            JumperJumpControl jumpcontrol = (JumperJumpControl) this.jumpControl;

            if (!jumpcontrol.wantJump()) {
                if (this.moveControl.hasWanted() && this.currentMoveTypeDuration == 0) {
                    Path path = this.navigation.getPath();
                    Vec3 vec3 = new Vec3(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ());

                    if (path != null && !path.isDone()) {
                        vec3 = path.getNextEntityPos(this);
                    }

                    this.facePoint(vec3.x, vec3.z);
                    this.startJumping();
                }
            } else if (!jumpcontrol.canJump()) {
                this.enableJumpControl();
            }
        }

        this.wasOnGround = this.onGround();
    }

    @Override
    public boolean canSpawnSprintParticle() {
        return false;
    }

    private void facePoint(double x, double z) {
        this.setYRot((float) (Mth.atan2(z - this.getZ(), x - this.getX()) * 180.0D / Math.PI) - 90.0F);
    }

    private void enableJumpControl() {
        ((JumperJumpControl) this.jumpControl).setCanJump(true);
    }

    private void disableJumpControl() {
        ((JumperJumpControl) this.jumpControl).setCanJump(false);
    }

    private void updateMoveTypeDuration() {
        if (this.moveControl.getSpeedModifier() < 2.2D) {
            this.currentMoveTypeDuration = 10;
        } else {
            this.currentMoveTypeDuration = 1;
        }
    }

    private void checkLandingDelay() {
        this.updateMoveTypeDuration();
        this.disableJumpControl();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.jumpTicks != this.jumpDuration) {
            ++this.jumpTicks;
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            this.setJumping(false);
        }
    }

    protected SoundEvent getJumpSound() {
        return SoundEvents.RABBIT_JUMP;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 1) {
            this.spawnSprintParticle();
            this.jumpDuration = this.maxJumpDuration;
            this.jumpTicks = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) {
        return null;
    }

    /** Ported from EntityMMJumper.JumperJumpHelper. */
    public static class JumperJumpControl extends JumpControl {
        private final MMJumper jumper;
        private boolean canJump;

        public JumperJumpControl(MMJumper jumper) {
            super(jumper);
            this.jumper = jumper;
        }

        public boolean wantJump() {
            return this.jump;
        }

        public boolean canJump() {
            return this.canJump;
        }

        public void setCanJump(boolean canJump) {
            this.canJump = canJump;
        }

        @Override
        public void tick() {
            if (this.jump) {
                this.jumper.startJumping();
                this.jump = false;
            }
        }
    }

    /** Ported from EntityMMJumper.JumperMoveHelper. */
    public static class JumperMoveControl extends MoveControl {
        private final MMJumper jumper;
        protected double nextJumpSpeed;

        public JumperMoveControl(MMJumper jumper) {
            super(jumper);
            this.jumper = jumper;
        }

        @Override
        public void tick() {
            if (this.jumper.onGround() && !this.jumper.jumping && !((JumperJumpControl) this.jumper.jumpControl).wantJump()) {
                this.jumper.setSpeedModifier(0.0D);
            } else if (this.hasWanted()) {
                this.jumper.setSpeedModifier(this.nextJumpSpeed);
            }

            super.tick();
        }

        @Override
        public void setWantedPosition(double x, double y, double z, double speed) {
            if (this.jumper.isInWater()) {
                speed = 1.5D;
            }

            super.setWantedPosition(x, y, z, speed);

            if (speed > 0.0D) {
                this.nextJumpSpeed = speed;
            }
        }
    }

    /** Ported from EntityMMJumper.AIPanic. */
    public static class AIPanic extends PanicGoal {
        private final MMJumper jumper;

        public AIPanic(MMJumper jumper, double speed) {
            super(jumper, speed);
            this.jumper = jumper;
        }

        @Override
        public void tick() {
            super.tick();
            this.jumper.setSpeedModifier(this.speedModifier);
        }
    }
}
