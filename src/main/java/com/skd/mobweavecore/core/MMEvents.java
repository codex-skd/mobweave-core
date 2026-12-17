// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.core;

import java.util.UUID;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.ITameableEntity;
import com.skd.mobweavecore.common.capabilities.IVariantEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityEntry;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.entity.ai.TameableFollowOwnerGoal;
import com.skd.mobweavecore.entity.ai.TameableOwnerHurtByTargetGoal;
import com.skd.mobweavecore.entity.ai.TameableOwnerHurtTargetGoal;
import com.skd.mobweavecore.message.MMMessageRegistry;
import com.skd.mobweavecore.mixin.MobAccessorMixin;

import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Game event handlers of the tameable and variant systems. Replaces the inner {@code EventHandler}
 * classes of {@code CapabilityTameableEntity} and {@code CapabilityVariantEntity} of the original
 * mod, plus the {@code AttachCapabilitiesEvent} handling that is unnecessary with data attachments.
 *
 * <p>Every NeoForge event below has a Fabric counterpart except despawn, which is handled by
 * {@code MobDespawnMixin}.
 *
 * @author Daveyx0
 */
public final class MMEvents {

    private MMEvents() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> onLivingDeath(entity));
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> onEntityJoinLevel(entity, level));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !shouldCancelDamage(entity, source));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
                onEntityInteract(player, hand, entity, player.getItemInHand(hand)));

        // Fabric's EntityTickEvent equivalent only fires per world at the end of the tick, so we
        // iterate the loaded entities ourselves. The original listened to every entity tick.
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            for (Entity entity : level.getAllEntities()) {
                onEntityTick(entity);
            }
        });

        // Fabric's counterpart of NeoForge's PlayerEvent.StartTracking.
        EntityTrackingEvents.START_TRACKING.register(MMEvents::onStartTracking);

        // MobDespawnEvent has no Fabric equivalent; MobDespawnMixin cancels checkDespawn instead.
    }

    private static void onLivingDeath(LivingEntity entity) {
        if (!CapabilityTameableEntity.isTameableEntity(entity)) {
            return;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapability(entity);

        if (entity.level() instanceof ServerLevel level && level.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)
                && tameable.getOwner(entity) instanceof ServerPlayer owner) {
            owner.sendSystemMessage(entity.getCombatTracker().getDeathMessage());
        }
    }

    private static void onEntityJoinLevel(Entity entity, ServerLevel level) {
        if (level.isClientSide() || !(entity instanceof Mob mob)) {
            return;
        }

        if (!CapabilityTameableEntity.isTameableEntity(mob)) {
            return;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapability(mob);

        if (!tameable.isTamed()) {
            return;
        }

        if (tameable.getFollowState() == 0) {
            resetEntityTargetAI(mob);
        } else {
            updateEntityTargetAI(mob);
        }

        ((MobAccessorMixin) mob).getGoalSelector().removeAllGoals(goal -> goal instanceof TameableFollowOwnerGoal);

        if (tameable.getFollowState() == 2) {
            addFollowOwnerGoal(mob);
        }

        TameableEntityEntry entry = MMTameableEntries.getEntry(mob.getClass());

        if (entry != null) {
            var attribute = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);

            if (attribute != null) {
                attribute.setBaseValue(entry.getTamedHealth());
            }
        }
    }

    private static void onEntityTick(Entity entity) {
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        tickTameable(livingEntity);
        tickVariant(livingEntity);
    }

    private static void tickTameable(LivingEntity entity) {
        if (!CapabilityTameableEntity.isTameableEntity(entity)) {
            return;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapability(entity);

        if (!tameable.isTamed()) {
            return;
        }

        if (tameable.getFollowState() == 0 && entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }

        if (!entity.level().isClientSide() && entity.getRandom().nextInt(200) == 0
                && entity.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(),
                    1, 0.5D, 0.5D, 0.5D, 0.0D);
        }
    }

    private static void tickVariant(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel) || !CapabilityVariantEntity.hasVariant(entity)
                || entity.tickCount % 10 != 0) {
            return;
        }

        int variant = entity instanceof IVariantEntity variantEntity
                ? variantEntity.getVariant()
                : CapabilityVariantEntity.getCapability(entity).getVariant();

        if (variant != 0) {
            MMMessageRegistry.sendVariantTracking(entity, variant);
        }
    }

    private static boolean shouldCancelDamage(LivingEntity entity, DamageSource source) {
        if (!CapabilityTameableEntity.isTameableEntity(entity)) {
            return false;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapability(entity);

        if (!tameable.isTamed()) {
            return false;
        }

        return source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL);
    }

    /** Sends the tamed data of an entity to a player who starts tracking it. */
    private static void onStartTracking(Entity target, ServerPlayer player) {
        if (!CapabilityTameableEntity.isTameableEntity(target)) {
            return;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapabilityOrNull(target);
        UUID ownerId = tameable == null ? null : tameable.getOwnerId();

        if (ownerId != null) {
            MMMessageRegistry.sendTameableToPlayer(player, target, ownerId, tameable.getFollowState());
        }
    }

    private static InteractionResult onEntityInteract(Player player, InteractionHand hand, Entity target, ItemStack stack) {
        if (hand != InteractionHand.MAIN_HAND || !(target instanceof Mob entity)
                || !CapabilityTameableEntity.isTameableEntity(entity)) {
            return InteractionResult.PASS;
        }

        TameableEntityHandler tameable = CapabilityTameableEntity.getCapability(entity);

        if (tameable.isTamed() && tameable.getOwner(entity) == player) {
            if (stack.isEmpty()) {
                if (player.isShiftKeyDown()) {
                    cycleFollowState(entity, tameable);
                    return InteractionResult.SUCCESS;
                }
                // TODO(verify): the original also started riding when entity.canBeSteered();
                // there is no equivalent flag in 1.21, so mindless riding is not ported.
            } else {
                healWithEntry(entity, player, stack);
            }
        } else if (!tameable.isTamed()) {
            TameableEntityEntry entry = MMTameableEntries.getEntry(entity.getClass());

            if (entry != null && entry.getCanBeTamedWithItem() && entry.getTameItems() != null
                    && entry.getTameItems().length > 0) {
                for (Item item : entry.getTameItems()) {
                    if (stack.is(item)) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }

                        setUpTameable(entity, tameable, player);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }

        return InteractionResult.PASS;
    }

    private static void cycleFollowState(Mob entity, TameableEntityHandler tameable) {
        int state = tameable.getFollowState() + 1;
        state = state > 2 ? 0 : state;
        tameable.setFollowState(state);

        if (!entity.level().isClientSide() && tameable.getOwnerId() != null) {
            MMMessageRegistry.sendTameableAround(entity, tameable.getOwnerId(), state);
        }

        if (state == 2) {
            addFollowOwnerGoal(entity);
        } else {
            ((MobAccessorMixin) entity).getGoalSelector().removeAllGoals(goal -> goal instanceof TameableFollowOwnerGoal);
        }

        if (state == 0) {
            resetEntityTargetAI(entity);
        } else {
            updateEntityTargetAI(entity);
        }

        if (!entity.level().isClientSide()) {
            var particle = switch (state) {
                case 0 -> ParticleTypes.HAPPY_VILLAGER;
                case 1 -> ParticleTypes.NOTE;
                default -> ParticleTypes.HEART;
            };

            MMMessageRegistry.sendParticleAround(entity, particle, 15);

            String messageKey = switch (state) {
                case 0 -> "mobweave_core.message.sitting";
                case 1 -> "mobweave_core.message.wandering";
                default -> "mobweave_core.message.following";
            };

            entity.level().getEntitiesOfClass(Player.class, entity.getBoundingBox().inflate(8.0D))
                    .forEach(p -> {
                        // Player#displayClientMessage was replaced by ServerPlayer#sendSystemMessage(message, overlay).
                        if (p instanceof ServerPlayer serverPlayer) {
                            serverPlayer.sendSystemMessage(Component.translatable(messageKey, entity.getDisplayName()), false);
                        }
                    });
        }
    }

    private static void healWithEntry(Mob entity, Player player, ItemStack stack) {
        TameableEntityEntry entry = MMTameableEntries.getEntry(entity.getClass());

        if (entry == null || entry.getHealItems() == null || entry.getHealItems().length == 0) {
            return;
        }

        for (Item item : entry.getHealItems()) {
            if (stack.is(item)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                entity.heal(10f);
                playHealEffect(entity);
                break;
            }
        }
    }

    public static void setUpTameable(Mob entity, TameableEntityHandler tameable, LivingEntity owner) {
        tameable.setOwner(owner.getUUID());
        tameable.setTamed(true);
        tameable.setFollowState(2);

        if (entity instanceof ITameableEntity interfaceEntity) {
            interfaceEntity.setOwner(owner.getUUID());
            interfaceEntity.setTamed(true);
            interfaceEntity.setFollowState(2);
        }

        if (!entity.level().isClientSide()) {
            MMMessageRegistry.sendTameableAround(entity, owner.getUUID(), 2);
        }

        updateEntityTargetAI(entity);
        addFollowOwnerGoal(entity);
        playHealEffect(entity);
    }

    private static void addFollowOwnerGoal(Mob entity) {
        ((MobAccessorMixin) entity).getGoalSelector().removeAllGoals(goal -> goal instanceof TameableFollowOwnerGoal);

        try {
            ((MobAccessorMixin) entity).getGoalSelector().addGoal(3, new TameableFollowOwnerGoal(entity, 1.2D, 8.0f, 2.0f));
        } catch (IllegalArgumentException exception) {
            MobweaveCore.LOGGER.debug("Could not add follow owner goal to {}", entity, exception);
        }
    }

    public static void updateEntityTargetAI(Mob base) {
        ((MobAccessorMixin) base).getTargetSelector().removeAllGoals(goal -> true);
        ((MobAccessorMixin) base).getTargetSelector().addGoal(0, new TameableOwnerHurtByTargetGoal(base));
        ((MobAccessorMixin) base).getTargetSelector().addGoal(1, new TameableOwnerHurtTargetGoal(base));
    }

    public static void resetEntityTargetAI(Mob base) {
        ((MobAccessorMixin) base).getTargetSelector().removeAllGoals(goal -> true);
    }

    protected static void playHealEffect(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D,
                    entity.getZ(), 7, entity.getBbWidth() * 0.5D, entity.getBbHeight() * 0.5D, entity.getBbWidth() * 0.5D,
                    0.02D);
        }
    }
}
