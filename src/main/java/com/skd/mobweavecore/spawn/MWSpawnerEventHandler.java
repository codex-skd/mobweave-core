// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.spawn;

import java.util.Map;

import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.config.MWConfig;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

/**
 * Event wiring of the spawn system. Replaces the Forge subscriber of the original mod:
 * the world tick drives {@link MWWorldSpawner}, the position check performs the custom
 * {@link MMSpawnChecks} and the cluster size event applies the configured group size.
 *
 * @author Daveyx0
 */
public class MWSpawnerEventHandler {

    private static final MWWorldSpawner worldSpawner = new MWWorldSpawner();

    private MWSpawnerEventHandler() {}

    public static void register(BusGroup modBusGroup) {
        // Touch the entries early so filler entries exist before the config reload builds the list.
        MWSpawnRegistry.registerFillerSpawns();

        // EventBus 7: each event exposes its own BUS. LevelTickEvent.Post replaces phase == END.
        TickEvent.LevelTickEvent.Post.BUS.addListener(MWSpawnerEventHandler::onLevelTick);
        MobSpawnEvent.PositionCheck.BUS.addListener(MWSpawnerEventHandler::onPositionCheck);
        // Forge has no SpawnClusterSizeEvent; group sizes are enforced by MWWorldSpawner.maxGroupSize(entry).
        ServerStartedEvent.BUS.addListener(MWSpawnerEventHandler::onServerStarted);

        SpawnPlacementRegisterEvent.BUS.addListener(MWSpawnerEventHandler::onRegisterSpawnPlacements);
    }

    private static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (!(event.level() instanceof ServerLevel serverLevel) || !MWConfig.getUseAdditionalSpawning()) {
            return;
        }

        int delay = MWConfig.getSpawnTickDelay();

        if (delay > 0 && serverLevel.getGameTime() % delay == 0) {
            worldSpawner.findChunksForSpawning(serverLevel,
                    serverLevel.getGameRules().get(GameRules.SPAWN_MOBS), true, true);
        }
    }

    private static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getResult() == Result.DENY || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        Mob mob = event.getEntity();
        MWSpawnEntry matchedEntry = null;

        for (MWSpawnEntry entry : MWSpawnRegistry.getSpawnEntries()) {
            if (entry.getEntityType() != mob.getType()) {
                continue;
            }

            matchedEntry = entry;

            if (entry.getVariantID() != 0 && CapabilityVariantEntity.hasVariant(mob)) {
                VariantEntityHandler variant = CapabilityVariantEntity.getCapabilityOrNull(mob);

                if (variant != null) {
                    variant.setVariant(entry.getVariantID());
                }
            }

            if (MMSpawnChecks.performSpawnChecks(serverLevel, mob.blockPosition(), entry)) {
                if (!entry.getOverrideCanGetSpawnHere()) {
                    event.setResult(Result.DEFAULT);
                    return;
                }

                event.setResult(MMSpawnChecks.canEntitySpawnHere(mob, entry)
                        ? Result.ALLOW
                        : Result.DENY);
                return;
            }
        }

        // A matching entry exists but none of its biome/dimension/light conditions apply here.
        if (matchedEntry != null) {
            event.setResult(Result.DENY);
        }
    }

    private static void onServerStarted(ServerStartedEvent event) {
        // Registries are complete here, so entries referring to modded entity types resolve now.
        MWSpawnRegistry.loadSpawns();
    }

    private static void onRegisterSpawnPlacements(SpawnPlacementRegisterEvent event) {
        for (Map.Entry<EntityType<?>, SpawnPlacementType> override : MWSpawnRegistry.getPlacementOverrides().entrySet()) {
            registerPlacement(event, override.getKey(), override.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> void registerPlacement(SpawnPlacementRegisterEvent event, EntityType<?> entityType, SpawnPlacementType placementType) {
        // TODO(verify): the placement override uses REPLACE with a permissive predicate, matching the
        // original behaviour of forcing the configured spawn placement for the entity type.
        event.register((EntityType<T>) entityType, placementType, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> true, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
