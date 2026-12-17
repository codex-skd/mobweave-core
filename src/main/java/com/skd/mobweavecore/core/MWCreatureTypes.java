// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.3).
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
 * Custom creature types of the library, provided as Minecraft Forge enum extensions of
 * {@link MobCategory}, plus the {@code IN_LAVA} spawn placement type that the original
 * mod declared through {@code EnumHelper}.
 *
 * <p>Forge patches {@link MobCategory} with {@code IExtensibleEnum}, so the values are created
 * here with {@code MobCategory.create(...)} instead of an {@code enumextensions.json} file.
 * The enum names are prefixed with the mod id, as required by the enum extension system.
 */
public final class MWCreatureTypes {
    public static final MobCategory MULTIMOB_MONSTER = MobCategory.create("MOBWEAVE_CORE_MULTIMOB_MONSTER", "mobweave_core:multimob_monster", "MWM", 35, false, false, 128);
    public static final MobCategory MULTIMOB_PASSIVE = MobCategory.create("MOBWEAVE_CORE_MULTIMOB_PASSIVE", "mobweave_core:multimob_passive", "MWP", 10, false, false, 128);
    public static final MobCategory MULTIMOB_WATER = MobCategory.create("MOBWEAVE_CORE_MULTIMOB_WATER", "mobweave_core:multimob_water", "MWW", 10, false, false, 128);
    public static final MobCategory MULTIMOB_LAVA = MobCategory.create("MOBWEAVE_CORE_MULTIMOB_LAVA", "mobweave_core:multimob_lava", "MWL", 5, false, false, 128);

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
