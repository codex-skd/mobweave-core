// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.core;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Custom creature types of the library. NeoForge provided them as enum extensions declared in
 * {@code META-INF/enumextensions.json}; Fabric has no such system, so the mixin
 * {@code MobCategoryMixin} appends the four constants to {@link MobCategory} at startup. Their
 * names are prefixed with the mod id, as in the original mod.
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
    public static final SpawnPlacementType IN_LAVA = new SpawnPlacementType() {
        @Override
        public boolean isSpawnPositionOk(LevelReader level, BlockPos pos, EntityType<?> type) {
            if (!level.getWorldBorder().isWithinBounds(pos)) {
                return false;
            }

            BlockState state = level.getBlockState(pos);
            BlockState below = level.getBlockState(pos.below());
            BlockState above = level.getBlockState(pos.above());

            return state.getFluidState().is(FluidTags.LAVA)
                    && below.getFluidState().is(FluidTags.LAVA)
                    && !above.isRedstoneConductor(level, pos.above());
        }
    };

    /** Convenience alias of the vanilla ground spawn placement. */
    public static final SpawnPlacementType ON_GROUND = SpawnPlacementTypes.ON_GROUND;

    /** Convenience alias of the vanilla water spawn placement. */
    public static final SpawnPlacementType IN_WATER = SpawnPlacementTypes.IN_WATER;

    private MWCreatureTypes() {}
}
