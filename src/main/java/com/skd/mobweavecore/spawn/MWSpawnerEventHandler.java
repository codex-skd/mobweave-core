// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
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
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;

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

    public static void register(IEventBus modEventBus) {
        // Touch the entries early so filler entries exist before the config reload builds the list.
        MWSpawnRegistry.registerFillerSpawns();

        MinecraftForge.EVENT_BUS.addListener(MWSpawnerEventHandler::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(MWSpawnerEventHandler::onPositionCheck);
        // Forge has no SpawnClusterSizeEvent; group sizes are enforced by MWWorldSpawner.maxGroupSize(entry).
        MinecraftForge.EVENT_BUS.addListener(MWSpawnerEventHandler::onServerStarted);

        modEventBus.addListener(MWSpawnerEventHandler::onRegisterSpawnPlacements);
    }

    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverLevel) || !MWConfig.getUseAdditionalSpawning()) {
            return;
        }

        int delay = MWConfig.getSpawnTickDelay();

        if (delay > 0 && serverLevel.getGameTime() % delay == 0) {
            worldSpawner.findChunksForSpawning(serverLevel,
                    serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING), true, true);
        }
    }

    private static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getResult() == Event.Result.DENY || !(event.getLevel() instanceof ServerLevel serverLevel)) {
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
                    event.setResult(Event.Result.DEFAULT);
                    return;
                }

                event.setResult(MMSpawnChecks.canEntitySpawnHere(mob, entry)
                        ? Event.Result.ALLOW
                        : Event.Result.DENY);
                return;
            }
        }

        // A matching entry exists but none of its biome/dimension/light conditions apply here.
        if (matchedEntry != null) {
            event.setResult(Event.Result.DENY);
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
