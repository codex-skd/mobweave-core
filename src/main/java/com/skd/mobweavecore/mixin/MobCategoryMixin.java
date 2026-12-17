// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.3).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.MobCategory;

/**
 * Fabric has no enum-extension system (NeoForge declared these four values in
 * {@code META-INF/enumextensions.json}), so we append them to {@code MobCategory} ourselves.
 * The new constants are created with the private enum constructor and added to the synthetic
 * {@code $VALUES} array at the tail of the static initializer, which is what {@code values()}
 * returns. Note that {@code MobCategory.CODEC} is built earlier in that same initializer from a
 * snapshot of the original values, so it does not know the extra categories; the mod never
 * serializes them by id and classifies spawn limits through {@code MWConfig.MWCreatureTypeKey}.
 */
@Mixin(MobCategory.class)
public abstract class MobCategoryMixin {

    @Shadow
    @Final
    @Mutable
    private static MobCategory[] $VALUES;

    // 26.2 added a debug abbreviation parameter to the MobCategory constructor.
    @Invoker("<init>")
    private static MobCategory invokeConstructor(String enumName, int ordinal, String name, String debugAbbreviation, int max,
            boolean isFriendly, boolean isPersistent, int despawnDistance) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addMobweaveCategories(CallbackInfo ci) {
        MobCategory[] original = $VALUES;
        MobCategory[] extended = new MobCategory[original.length + 4];
        System.arraycopy(original, 0, extended, 0, original.length);

        int ordinal = original.length;
        extended[ordinal] = invokeConstructor("MOBWEAVE_CORE_MULTIMOB_MONSTER", ordinal,
                "mobweave_core:multimob_monster", "MWM", 35, false, false, 128);
        extended[ordinal + 1] = invokeConstructor("MOBWEAVE_CORE_MULTIMOB_PASSIVE", ordinal + 1,
                "mobweave_core:multimob_passive", "MWP", 10, false, false, 128);
        extended[ordinal + 2] = invokeConstructor("MOBWEAVE_CORE_MULTIMOB_WATER", ordinal + 2,
                "mobweave_core:multimob_water", "MWW", 10, false, false, 128);
        extended[ordinal + 3] = invokeConstructor("MOBWEAVE_CORE_MULTIMOB_LAVA", ordinal + 3,
                "mobweave_core:multimob_lava", "MWL", 5, false, false, 128);

        $VALUES = extended;
    }
}
