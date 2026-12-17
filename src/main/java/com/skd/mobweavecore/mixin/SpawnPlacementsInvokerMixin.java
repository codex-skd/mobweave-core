// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * {@code SpawnPlacements.register} is private in 1.20.1 (it is public in 1.21), so the spawn system
 * reaches it through this invoker. Fabric API does not widen it, unlike some other vanilla helpers.
 */
@Mixin(SpawnPlacements.class)
public interface SpawnPlacementsInvokerMixin {

    @Invoker("register")
    static <T extends Mob> void mobweaveCore$register(EntityType<T> entityType, SpawnPlacements.Type placementType,
            Heightmap.Types heightmapType, SpawnPlacements.SpawnPredicate<T> predicate) {
        throw new AssertionError();
    }
}
