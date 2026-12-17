// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.spawn;

import java.util.Map;

import com.skd.mobweavecore.config.MWConfig;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Event wiring of the spawn system. Replaces the Forge subscriber of the original mod:
 * the world tick drives {@link MWWorldSpawner} and the position check performs the custom
 * {@link MMSpawnChecks}. The NeoForge-only spawn/despawn/cluster events have no Fabric equivalent,
 * so their behaviour is folded into {@link MWWorldSpawner} and {@code MobDespawnMixin}.
 *
 * @author Daveyx0
 */
public class MWSpawnerEventHandler {

    private static final MWWorldSpawner worldSpawner = new MWWorldSpawner();

    private MWSpawnerEventHandler() {}

    public static void register() {
        // Touch the entries early so filler entries exist before the config reload builds the list.
        MWSpawnRegistry.registerFillerSpawns();

        ServerTickEvents.END_WORLD_TICK.register(MWSpawnerEventHandler::onLevelTick);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> onServerStarted());

        // SpawnPlacements.register is public on Fabric, so no @Invoker accessor mixin is needed.
        registerSpawnPlacements();
    }

    private static void onLevelTick(ServerLevel serverLevel) {
        if (!MWConfig.getUseAdditionalSpawning()) {
            return;
        }

        int delay = MWConfig.getSpawnTickDelay();

        if (delay > 0 && serverLevel.getGameTime() % delay == 0) {
            worldSpawner.findChunksForSpawning(serverLevel,
                    serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING), true, true);
        }
    }

    private static void onServerStarted() {
        // Registries are complete here, so entries referring to modded entity types resolve now.
        MWSpawnRegistry.loadSpawns();
        registerSpawnPlacements();
    }

    private static void registerSpawnPlacements() {
        for (Map.Entry<EntityType<?>, SpawnPlacementType> override : MWSpawnRegistry.getPlacementOverrides().entrySet()) {
            registerPlacement(override.getKey(), override.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Mob> void registerPlacement(EntityType<?> entityType, SpawnPlacementType placementType) {
        // TODO(verify): the NeoForge event used REPLACE with a permissive predicate. Fabric's
        // SpawnPlacements.register always overwrites the entry for the entity type, which matches
        // that behaviour; the predicate is kept permissive so nothing else is filtered out.
        SpawnPlacements.register((EntityType<T>) entityType, placementType, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> true);
    }
}
