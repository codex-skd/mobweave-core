// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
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
 * Custom creature types of the library, provided as NeoForge enum extensions of
 * {@link MobCategory}, plus the {@code IN_LAVA} spawn placement type that the original
 * mod declared through {@code EnumHelper}.
 *
 * <p>The enum constants are declared in {@code META-INF/enumextensions.json} and referenced
 * from {@code neoforge.mods.toml}. Their names are prefixed with the mod id, as required by
 * the NeoForge enum extension system.
 */
public final class MWCreatureTypes {
    public static final MobCategory MULTIMOB_MONSTER = MobCategory.valueOf("mobweave_core_multimob_monster");
    public static final MobCategory MULTIMOB_PASSIVE = MobCategory.valueOf("mobweave_core_multimob_passive");
    public static final MobCategory MULTIMOB_WATER = MobCategory.valueOf("mobweave_core_multimob_water");
    public static final MobCategory MULTIMOB_LAVA = MobCategory.valueOf("mobweave_core_multimob_lava");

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
