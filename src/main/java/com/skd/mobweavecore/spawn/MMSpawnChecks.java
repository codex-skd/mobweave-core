// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.spawn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.core.MWCreatureTypes;
import com.skd.mobweavecore.spawn.MWSpawnEntry.WeatherCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * All spawn conditions of the original mod, ported to the 1.21 level, biome and block APIs.
 * Biomes are dynamic registry entries here, so biome names are compared through
 * {@link net.minecraft.core.Holder#unwrapKey()} and biome types through {@link net.minecraft.tags.TagKey}.
 *
 * @author Daveyx0
 */
public class MMSpawnChecks {

    private static final int DISTANCE_CHECK = 10;
    private static boolean enableDebug = false;

    private MMSpawnChecks() {}

    public static boolean performSpawnChecks(ServerLevel level, BlockPos pos, MWSpawnEntry entry) {
        if (!entry.getIsAllowedToSpawn()) {
            debug(entry, 0, pos, enableDebug);
            return false;
        }
        if (!isWithinWorldBorder(level, pos)) {
            debug(entry, 1, pos, enableDebug);
            return false;
        }
        if (!entry.getIsAllowedOnPeaceful() && level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            debug(entry, 2, pos, enableDebug);
            return false;
        }
        if (!isLuckyEnoughToSpawn(level, entry.getAdditionalRarity())) {
            debug(entry, 3, pos, enableDebug);
            return false;
        }
        if (!isDimensionSuitable(level, entry.getDimensions())) {
            debug(entry, 4, pos, enableDebug);
            return false;
        }
        if (!isWeatherConditionSuitable(level, pos, entry.getWeatherCondition())) {
            debug(entry, 19, pos, enableDebug);
            return false;
        }
        if (!isInsideSuitableStructure(level, pos, entry.getStructures())) {
            debug(entry, 7, pos, enableDebug);
            return false;
        }
        if (entry.getNeedsToSeeSky() && !canPositionSeeSky(level, pos)) {
            debug(entry, 18, pos, enableDebug);
            return false;
        }
        if (!isHeightLevelSuitable(pos, entry.getHeightLevelRange()[0], entry.getHeightLevelRange()[1])) {
            debug(entry, 9, pos, enableDebug);
            return false;
        }
        if (!isLightLevelSuitable(level, pos, entry.getLightLevelRange()[0], entry.getLightLevelRange()[1])) {
            debug(entry, 10, pos, enableDebug);
            return false;
        }
        if (entry.getNeedsMoreSpace() && !hasLoadsOfSpaceAbove(level, pos)) {
            debug(entry, 11, pos, enableDebug);
            return false;
        }
        if (!isNearEntity(level, pos, entry.getEntitiesNearList(), DISTANCE_CHECK)) {
            debug(entry, 12, pos, enableDebug);
            return false;
        }
        if (!isNearBlock(level, pos, entry.getBlocksNearList(), DISTANCE_CHECK)) {
            debug(entry, 13, pos, enableDebug);
            return false;
        }

        return true;
    }

    public static boolean canEntitySpawnHere(Entity entity, MWSpawnEntry entry) {
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity entityLiving)) {
            return false;
        }

        BlockPos pos = entity.blockPosition();

        if (!entityLiving.isAlive()) {
            debug(entry, 14, pos, enableDebug);
            return false;
        }
        if (!entry.getOverrideCanGetSpawnHere()) {
            return entityLiving instanceof Mob mob && mob.checkSpawnRules(mob.level(), net.minecraft.world.entity.EntitySpawnReason.NATURAL);
        }

        if (!canSpawnOnBlock(entity, entry.getSpawnBlocksList())) {
            debug(entry, 15, pos, enableDebug);
            return false;
        }
        if (!checkCanEntitySpawnOnBlockState(entity)) {
            debug(entry, 16, pos, enableDebug);
            return false;
        }
        if (entity instanceof PathfinderMob creature && !checkBlockPathWeight(creature)) {
            debug(entry, 17, pos, enableDebug);
            return false;
        }

        return true;
    }

    public static boolean isInsideSuitableStructure(ServerLevel level, BlockPos pos, List<String> structures) {
        if (structures == null || structures.isEmpty()) {
            return true;
        }

        Map<Structure, it.unimi.dsi.fastutil.longs.LongSet> atPosition = level.structureManager().getAllStructuresAt(pos);

        if (atPosition.isEmpty()) {
            return false;
        }

        for (String entry : structures) {
            Identifier id = Identifier.tryParse(entry);

            if (id == null) {
                continue;
            }

            Structure structure = level.registryAccess().lookup(Registries.STRUCTURE).orElseThrow().getValue(id);

            if (structure != null && atPosition.containsKey(structure)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isWeatherConditionSuitable(Level level, BlockPos pos, WeatherCondition condition) {
        if (condition == WeatherCondition.NONE) {
            return true;
        }
        if (condition == WeatherCondition.GENERAL_DOWNFALL) {
            return level.isRaining();
        } else if (condition == WeatherCondition.THUNDERSTORM) {
            return level.isThundering();
        } else if (condition == WeatherCondition.RAIN || condition == WeatherCondition.SNOW) {
            return isDownfallAtPosition(level, pos, condition);
        }

        return false;
    }

    public static boolean isWithinWorldBorder(Level level, BlockPos pos) {
        return level.getWorldBorder().isWithinBounds(pos);
    }

    public static boolean isHeightLevelSuitable(BlockPos pos, int min, int max) {
        if (min == -1 && max == -1) {
            return true;
        } else if (min == -1) {
            return pos.getY() <= max;
        } else if (max == -1) {
            return pos.getY() >= min;
        } else {
            return pos.getY() >= min && pos.getY() <= max;
        }
    }

    public static boolean isLightLevelSuitable(Level level, BlockPos pos, int min, int max) {
        int light = level.getMaxLocalRawBrightness(pos);

        if (min == -1 && max == -1) {
            return true;
        } else if (min == -2 && max == -2) {
            return isValidMobLightLevel(level, pos);
        } else if (min == -1) {
            return light <= max;
        } else if (max == -1) {
            return light >= min;
        } else {
            return light >= min && light <= max;
        }
    }

    public static boolean isNearEntity(ServerLevel level, BlockPos pos, List<net.minecraft.world.entity.EntityType<?>> entities, double distance) {
        if (entities == null || entities.isEmpty() || distance == -1) {
            return true;
        }

        List<net.minecraft.world.entity.EntityType<?>> pending = new ArrayList<>(entities);

        for (Entity entity : level.getAllEntities()) {
            if (entity != null && pending.contains(entity.getType())) {
                double d0 = entity.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);

                if (d0 >= 0 && d0 < distance * distance) {
                    pending.remove(entity.getType());
                }
            }
        }

        return pending.isEmpty();
    }

    public static boolean isNearBlock(Level level, BlockPos pos, List<BlockState> blockstates, int searchLength) {
        if (blockstates == null || blockstates.isEmpty() || searchLength == -1) {
            return true;
        }

        List<BlockState> pending = new ArrayList<>(blockstates);
        int distance = searchLength;

        for (int k = 0; k <= 1; k = k > 0 ? -k : 1 - k) {
            for (int l = 0; l < distance; ++l) {
                for (int i1 = 0; i1 <= l; i1 = i1 > 0 ? -i1 : 1 - i1) {
                    for (int j1 = i1 < l && i1 > -l ? l : 0; j1 <= l; j1 = j1 > 0 ? -j1 : 1 - j1) {
                        BlockPos queryPos = pos.offset(i1, k, j1);
                        BlockState state = level.getBlockState(queryPos);

                        if (pending.contains(state)) {
                            pending.remove(state);
                        }
                    }
                }
            }
        }

        return pending.isEmpty();
    }

    public static boolean isLuckyEnoughToSpawn(Level level, int chance) {
        if (chance == -1) {
            return true;
        }

        return level.getRandom().nextInt(chance) == 0;
    }

    public static boolean isBiomeSuitable(Level level, BlockPos pos, List<Identifier> biomes) {
        if (biomes == null || biomes.isEmpty()) {
            return true;
        }

        return level.getBiome(pos).unwrapKey()
                .map(key -> biomes.contains(key.identifier()))
                .orElse(false);
    }

    public static boolean isBiomeTypeSuitable(Level level, BlockPos pos, List<Identifier> types) {
        if (types == null || types.isEmpty()) {
            return true;
        }

        var biomeHolder = level.getBiome(pos);

        for (Identifier type : types) {
            if (!biomeHolder.is(MWConfigSpawnEntry.biomeTag(type))) {
                return false;
            }
        }

        return true;
    }

    public static boolean isDimensionSuitable(Level level, List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return dimensionId(level) == 0;
        }

        return ids.contains(dimensionId(level));
    }

    /**
     * Legacy integer dimension id of a level, matching the original config values
     * (0 overworld, -1 nether, 1 end). Modded dimensions never match.
     */
    public static int dimensionId(Level level) {
        if (level.dimension() == Level.OVERWORLD) {
            return 0;
        }
        if (level.dimension() == Level.NETHER) {
            return -1;
        }
        if (level.dimension() == Level.END) {
            return 1;
        }

        // TODO(verify): original modded dimensions had integer ids; only vanilla dimensions map here.
        return Integer.MIN_VALUE;
    }

    public static boolean isAllowedToSpawnOnPeaceful(Level level, boolean check) {
        return check || level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL;
    }

    public static boolean canCreatureTypeSpawnHere(ServerLevel level, BlockPos pos, SpawnPlacementType spawnType) {
        BlockState state = level.getBlockState(pos);

        if (spawnType == MWCreatureTypes.IN_LAVA) {
            return state.getFluidState().is(FluidTags.LAVA)
                    && level.getBlockState(pos.below()).getFluidState().is(FluidTags.LAVA)
                    && !isConductor(level, pos.above());
        } else if (spawnType == SpawnPlacementTypes.IN_WATER) {
            return state.getFluidState().is(FluidTags.WATER)
                    && level.getBlockState(pos.below()).getFluidState().is(FluidTags.WATER)
                    && !isConductor(level, pos.above());
        } else {
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);

            if (!belowState.isFaceSturdy(level, below, Direction.UP)) {
                return false;
            }

            boolean flag = !belowState.is(Blocks.BEDROCK) && !belowState.is(Blocks.BARRIER);
            return flag && isValidEmptySpawnBlock(level, pos, state)
                    && isValidEmptySpawnBlock(level, pos.above(), level.getBlockState(pos.above()));
        }
    }

    private static boolean isConductor(Level level, BlockPos pos) {
        return level.getBlockState(pos).isRedstoneConductor(level, pos);
    }

    public static boolean hasLoadsOfSpaceAbove(Level level, BlockPos pos) {
        return check3x3IsAirBlock(level, pos.above()) && check3x3IsAirBlock(level, pos.above(2));
    }

    public static boolean check3x3IsAirBlock(Level level, BlockPos pos) {
        return level.isEmptyBlock(pos) && level.isEmptyBlock(pos.west()) && level.isEmptyBlock(pos.west().north())
                && level.isEmptyBlock(pos.west().south()) && level.isEmptyBlock(pos.east()) && level.isEmptyBlock(pos.east().north())
                && level.isEmptyBlock(pos.east().south()) && level.isEmptyBlock(pos.north()) && level.isEmptyBlock(pos.south());
    }

    protected static boolean isValidMobLightLevel(Level level, BlockPos pos) {
        if (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) > level.getRandom().nextInt(32)) {
            return false;
        }

        int light = level.getMaxLocalRawBrightness(pos);

        // TODO(verify): the original darkened the sky during a thunderstorm before the second
        // check; the 1.21 level does not expose a settable sky darken value.
        return light <= level.getRandom().nextInt(8);
    }

    public static boolean canPositionSeeSky(Level level, BlockPos pos) {
        return level.canSeeSky(pos);
    }

    public static boolean checkCanEntitySpawnOnBlockState(Entity entity) {
        BlockPos below = entity.blockPosition().below();
        BlockState state = entity.level().getBlockState(below);

        // TODO(verify): 1.21 removed IBlockState#canEntitySpawn; a sturdy top face is the closest check.
        return state.isFaceSturdy(entity.level(), below, Direction.UP);
    }

    public static boolean checkBlockPathWeight(PathfinderMob creature) {
        BlockPos pos = new BlockPos(creature.getBlockX(), Mth.floor(creature.getBoundingBox().minY), creature.getBlockZ());
        return creature.getWalkTargetValue(pos) >= 0.0F;
    }

    public static boolean canSpawnOnBlock(Entity entity, List<BlockState> blockstates) {
        if (blockstates == null || blockstates.isEmpty()) {
            return true;
        }

        BlockPos pos = entity.blockPosition();
        return blockstates.contains(entity.level().getBlockState(pos.below()));
    }

    public static boolean isDownfallAtPosition(Level level, BlockPos position, WeatherCondition condition) {
        if (!level.isRaining()) {
            return false;
        } else if (!level.canSeeSky(position)) {
            return false;
        } else if (level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, position).getY() > position.getY()) {
            return false;
        } else {
            Biome biome = level.getBiome(position).value();

            if (condition == WeatherCondition.RAIN) {
                return biome.getPrecipitationAt(position, level.getSeaLevel()) == Biome.Precipitation.RAIN;
            } else if (condition == WeatherCondition.SNOW) {
                return biome.getPrecipitationAt(position, level.getSeaLevel()) == Biome.Precipitation.SNOW;
            } else {
                return true;
            }
        }
    }

    public static boolean isValidEmptySpawnBlock(Level level, BlockPos pos, BlockState state) {
        if (state.isRedstoneConductor(level, pos)) {
            return false;
        } else if (state.isSignalSource()) {
            return false;
        } else if (!state.getFluidState().isEmpty()) {
            return false;
        } else {
            return !(state.getBlock() instanceof BaseRailBlock);
        }
    }

    private static void debug(MWSpawnEntry entry, int context, BlockPos pos, boolean allow) {
        if (!allow) {
            return;
        }

        String message = entry.getEntryName() + " failed to spawn at " + pos + " due to ";

        message += switch (context) {
            case 0 -> "the entry not being allowed to spawn.";
            case 1 -> "the position being outside of the world border.";
            case 2 -> "the entry not being allowed to spawn on Peaceful.";
            case 3 -> "the entry not being lucky enough to spawn.";
            case 4 -> "the dimension not being suitable.";
            case 7 -> "the structure not being at position or suitable.";
            case 9 -> "the height position not being suitable.";
            case 10 -> "the light level at position not being suitable.";
            case 11 -> "there not being enough available space.";
            case 12 -> "the appropriate entity not being nearby.";
            case 13 -> "the appropriate block not being nearby.";
            case 14 -> "the entity not being alive.";
            case 15 -> "the entity not being on the correct block.";
            case 16 -> "the blockstate below not allowing entities to spawn.";
            case 17 -> "the block path weight being too low.";
            case 18 -> "the position could not see the sky.";
            case 19 -> "the position does not have a suitable weather condition.";
            default -> "an unknown reason.";
        };

        MobweaveCore.LOGGER.info(message);
    }
}
