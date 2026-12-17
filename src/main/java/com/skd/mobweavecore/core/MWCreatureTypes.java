// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.core;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Custom creature types of the library. NeoForge provided them as enum extensions declared in
 * {@code META-INF/enumextensions.json}; Fabric has no such system, so the mixin
 * {@code MobCategoryMixin} appends the four constants to {@link MobCategory} at startup. Their
 * names are prefixed with the mod id, as in the original mod.
 *
 * <p>1.20.1 has no {@code SpawnPlacementType} interface; placement is described by the
 * {@link SpawnPlacements.Type} enum, which already contains {@code IN_LAVA}. The library keeps its
 * stricter lava rule (the spawning position and the block below must both be lava) through
 * {@link #isSpawnPositionOk}.
 */
public final class MWCreatureTypes {
    public static final MobCategory MULTIMOB_MONSTER = MobCategory.valueOf("MOBWEAVE_CORE_MULTIMOB_MONSTER");
    public static final MobCategory MULTIMOB_PASSIVE = MobCategory.valueOf("MOBWEAVE_CORE_MULTIMOB_PASSIVE");
    public static final MobCategory MULTIMOB_WATER = MobCategory.valueOf("MOBWEAVE_CORE_MULTIMOB_WATER");
    public static final MobCategory MULTIMOB_LAVA = MobCategory.valueOf("MOBWEAVE_CORE_MULTIMOB_LAVA");

    /**
     * Spawn placement that requires the spawning block and the block below it to be lava,
     * and the block above to be non solid. Mirrors the original {@code MultiMob.IN_LAVA}.
     */
    public static final SpawnPlacements.Type IN_LAVA = SpawnPlacements.Type.IN_LAVA;

    /** Convenience alias of the vanilla ground spawn placement. */
    public static final SpawnPlacements.Type ON_GROUND = SpawnPlacements.Type.ON_GROUND;

    /** Convenience alias of the vanilla water spawn placement. */
    public static final SpawnPlacements.Type IN_WATER = SpawnPlacements.Type.IN_WATER;

    private MWCreatureTypes() {}

    /**
     * Position check matching the original custom placements. For lava it enforces that both the
     * spawning block and the block below are lava; every other placement delegates to the vanilla
     * 1.20.1 check.
     */
    public static boolean isSpawnPositionOk(SpawnPlacements.Type type, LevelReader level, BlockPos pos, EntityType<?> entityType) {
        if (type == IN_LAVA) {
            if (!level.getWorldBorder().isWithinBounds(pos)) {
                return false;
            }

            BlockState above = level.getBlockState(pos.above());

            return level.getFluidState(pos).is(FluidTags.LAVA)
                    && level.getFluidState(pos.below()).is(FluidTags.LAVA)
                    && !above.isRedstoneConductor(level, pos.above());
        }

        return NaturalSpawner.isSpawnPositionOk(type, level, pos, entityType);
    }
}
