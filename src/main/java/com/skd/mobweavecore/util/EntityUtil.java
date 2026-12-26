// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Entity helpers of the library, ported from {@code net.daveyx0.multimob.util.EntityUtil}.
 */
public final class EntityUtil {
    /** A box covering every loadable position of a level, used to enumerate loaded entities on both sides. */
    private static final AABB WORLD_BOX = new AABB(-3.0E7D, -2048.0D, -3.0E7D, 3.0E7D, 2048.0D, 3.0E7D);

    private EntityUtil() {}

    public static java.util.function.Predicate<Entity> isNotPlayer() {
        return entity -> !(entity instanceof net.minecraft.world.entity.player.Player);
    }

    /** @return the display name of the item behind the given block state */
    public static String getBlockStateName(BlockState state) {
        return new ItemStack(state.getBlock()).getHoverName().getString();
    }

    /** @return the loaded living entity with the given id, or null */
    @Nullable
    public static LivingEntity getLoadedEntityByUUID(UUID uuid, Level level) {
        return getLoadedEntityByUUID(uuid, level, LivingEntity.class);
    }

    /** @return the loaded entity of the given type with the given id, or null */
    @Nullable
    public static <T extends LivingEntity> T getLoadedEntityByUUID(UUID uuid, Level level, Class<T> type) {
        if (level == null) {
            return null;
        }

        for (Entity entity : level.getEntitiesOfClass(Entity.class, WORLD_BOX)) {
            if (uuid.equals(entity.getUUID()) && type.isInstance(entity)) {
                return type.cast(entity);
            }
        }

        return null;
    }

    /**
     * Get a single loot item for spawn usage, such as for the Filch Lizard and Treasure Slime.
     * Make sure there is only one pool as this only needs to result in one item stack.
     */
    @Nullable
    public static ItemStack getCustomLootItem(LivingEntity entity, ResourceLocation lootTable, ItemStack defaultItem) {
        if (lootTable == null) {
            return defaultItem;
        }

        LootTable table = getLootTable(entity, lootTable);

        if (table == null) {
            return defaultItem;
        }

        List<ItemStack> stacks = table.getRandomItems(createLootParams(entity));

        return stacks.isEmpty() ? defaultItem : stacks.getFirst();
    }

    /**
     * Get loot items from all pools for specific usage, such as for the Filch Lizard.
     * Make sure every pool results in something.
     */
    @Nullable
    public static ItemStack[] getCustomLootItems(LivingEntity entity, ResourceLocation lootTable, ItemStack defaultItem) {
        if (lootTable == null) {
            return new ItemStack[] {defaultItem};
        }

        LootTable table = getLootTable(entity, lootTable);

        if (table == null) {
            return new ItemStack[] {defaultItem};
        }

        List<ItemStack> generated = table.getRandomItems(createLootParams(entity));

        if (generated.isEmpty()) {
            return new ItemStack[] {defaultItem};
        }

        return generated.toArray(ItemStack[]::new);
    }

    @Nullable
    private static LootTable getLootTable(LivingEntity entity, ResourceLocation lootTable) {
        MinecraftServer server = entity.level().getServer();

        if (server == null) {
            return null;
        }

        return server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTable));
    }

    private static LootParams createLootParams(LivingEntity entity) {
        return new LootParams.Builder((ServerLevel) entity.level())
                .withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(LootContextParams.DAMAGE_SOURCE, entity.damageSources().generic())
                .create(LootContextParamSets.ENTITY);
    }

    /**
     * Checks to make sure the light is not too bright where the mob is spawning.
     */
    public static boolean isValidMobLightLevel(LivingEntity entity) {
        BlockPos blockpos = entity.blockPosition();

        if (entity.level().getBrightness(LightLayer.SKY, blockpos) > entity.getRandom().nextInt(32)) {
            return false;
        }

        int light = entity.level().getMaxLocalRawBrightness(blockpos);

        if (entity.level().isThundering()) {
            int skyDarken = entity.level().getSkyDarken();
            entity.level().setSkyFlashTime(10);
            light = entity.level().getMaxLocalRawBrightness(blockpos);
            entity.level().setSkyFlashTime(skyDarken);
        }

        return light <= entity.getRandom().nextInt(8);
    }

    public static float distanceToSurface(LivingEntity entity) {
        Level level = entity.level();
        BlockPos pos = new BlockPos(entity.getBlockX(), Mth.floor(entity.getBoundingBox().minY), entity.getBlockZ());

        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            for (int y = 1; y < 64; y++) {
                BlockPos above = pos.above(y);

                if (level.getBlockState(above).isAir() || !level.getFluidState(above).is(FluidTags.WATER)) {
                    return y;
                }
            }
        }

        return -1.0F;
    }

    /**
     * Finds the first log/leaves combination inside the given radius of an entity, useful for
     * entities that live in trees. @return log block state, leaves block state and the position
     * of the leaves, or null when nothing was found.
     */
    @Nullable
    public static Object[] searchTree(Entity entity, double distance) {
        Object[] states = new Object[3];
        Level level = entity.level();
        BlockPos origin = entity.blockPosition();
        int radius = Mth.ceil(distance);

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos test = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(test);

                    if (state.isAir()) {
                        continue;
                    }

                    boolean isLog = state.is(BlockTags.LOGS)
                            && level.getBlockState(test.above()).isAir();

                    if (isLog) {
                        states[0] = state;

                        for (int up = 1; up < 64; up++) {
                            if (level.getBlockState(test.above(up)).is(BlockTags.LEAVES)) {
                                states[1] = level.getBlockState(test.above(up));
                                states[2] = test.above(up);
                                return states;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    /** @return all loaded entities of the given type inside the level */
    public static <T extends Entity> List<T> getLoadedEntities(Level level, Class<T> type) {
        List<T> result = new ArrayList<>();

        for (Entity entity : level.getEntitiesOfClass(Entity.class, WORLD_BOX)) {
            if (type.isInstance(entity)) {
                result.add(type.cast(entity));
            }
        }

        return result;
    }

    /** @return true when the block state is a solid, full cube that can hold up entities */
    public static boolean isSolidTop(BlockState state, Level level, BlockPos pos) {
        return Block.isFaceFull(state.getCollisionShape(level, pos), Direction.UP);
    }

    /** Logs a resource of any mod, useful while investigating resource paths. */
    public static void dumpResource(String domain, String path) {
        MobweaveCore.LOGGER.info("{}/{}", domain, path);
    }
}
