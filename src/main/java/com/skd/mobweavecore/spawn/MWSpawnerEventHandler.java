// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.spawn;

import java.util.Map;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.config.MWConfig;
import com.skd.mobweavecore.mixin.SpawnPlacementsInvokerMixin;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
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

        // SpawnPlacements.register is private in 1.20.1; SpawnPlacementsInvokerMixin exposes it.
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
        for (Map.Entry<EntityType<?>, SpawnPlacements.Type> override : MWSpawnRegistry.getPlacementOverrides().entrySet()) {
            registerPlacement(override.getKey(), override.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Mob> void registerPlacement(EntityType<?> entityType, SpawnPlacements.Type placementType) {
        // The NeoForge event used REPLACE with a permissive predicate. 1.20.1's
        // SpawnPlacements.register throws when a type already has a placement, so an existing
        // entry (usually a vanilla type) is left untouched instead of crashing the server.
        try {
            SpawnPlacementsInvokerMixin.mobweaveCore$register((EntityType<T>) entityType, placementType,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true);
        } catch (IllegalStateException exception) {
            MobweaveCore.LOGGER.debug("Spawn placement for {} was already registered", entityType, exception);
        }
    }
}
