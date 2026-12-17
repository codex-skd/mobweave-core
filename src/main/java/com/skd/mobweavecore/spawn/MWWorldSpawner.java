// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.spawn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;
import com.skd.mobweavecore.config.MWConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Additional world spawner of the original mod, adapted to 1.21. Instead of relying on the
 * (now data driven) vanilla biome spawn lists, it selects the registered {@link MWSpawnEntry}
 * of each creature type, runs {@link MMSpawnChecks} and spawns through the vanilla mob helpers.
 *
 * @author Daveyx0
 */
public class MWWorldSpawner {

    private static final int MOB_COUNT_DIV = (int) Math.pow(17.0D, 2.0D);

    private final Set<net.minecraft.world.level.ChunkPos> eligibleChunksForSpawning = new HashSet<>();

    /**
     * Adds all chunks within the spawn radius of the players to the eligible chunk set and then
     * attempts to spawn the registered entries. Mirrors the original {@code findChunksForSpawning}.
     *
     * @return the number of spawned mobs
     */
    public int findChunksForSpawning(ServerLevel level, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (!spawnHostileMobs && !spawnPeacefulMobs) {
            return 0;
        }

        List<Integer> dimensionWhiteList = MWConfig.getDimensionWhiteList();

        if (!dimensionWhiteList.isEmpty() && !dimensionWhiteList.contains(MMSpawnChecks.dimensionId(level))) {
            return 0;
        }

        this.eligibleChunksForSpawning.clear();
        int eligibleCount = 0;

        for (Player player : level.players()) {
            if (player.isSpectator() && !MWConfig.getSpawnInSpectate()) {
                continue;
            }

            int chunkX = Mth.floor(player.getX() / 16.0D);
            int chunkZ = Mth.floor(player.getZ() / 16.0D);

            for (int dx = -8; dx <= 8; ++dx) {
                for (int dz = -8; dz <= 8; ++dz) {
                    boolean isBorder = dx == -8 || dx == 8 || dz == -8 || dz == 8;
                    net.minecraft.world.level.ChunkPos chunkPos = new net.minecraft.world.level.ChunkPos(dx + chunkX, dz + chunkZ);

                    if (this.eligibleChunksForSpawning.contains(chunkPos)) {
                        continue;
                    }

                    ++eligibleCount;

                    if (!isBorder && level.getWorldBorder().isWithinBounds(chunkPos)
                            && level.getChunkSource().hasChunk(chunkPos.x(), chunkPos.z())) {
                        this.eligibleChunksForSpawning.add(chunkPos);
                    }
                }
            }
        }

        int spawned = 0;
        // 26.1 removed ServerLevel#getSharedSpawnPos; the respawn data's global position is the closest equivalent.
        BlockPos sharedSpawn = level.getRespawnData().globalPos().pos();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        Random shuffleRandom = new Random(level.getRandom().nextLong());

        for (MobCategory category : MobCategory.values()) {
            if (category == MobCategory.MISC) {
                continue;
            }

            boolean friendly = category.isFriendly();

            if (friendly && !spawnPeacefulMobs) {
                continue;
            }
            if (!friendly && !spawnHostileMobs) {
                continue;
            }
            if (category.isPersistent() && !spawnOnSetTickRate) {
                continue;
            }

            long currentCount = countEntities(level, category);
            int limit = (category.getMaxInstancesPerChunk() + MWConfig.getSpawnLimit(category)) * eligibleCount / MOB_COUNT_DIV;

            if (currentCount > limit) {
                continue;
            }

            List<MWSpawnEntry> entries = entriesFor(category);

            if (entries.isEmpty()) {
                continue;
            }

            List<net.minecraft.world.level.ChunkPos> shuffled = new ArrayList<>(this.eligibleChunksForSpawning);
            Collections.shuffle(shuffled, shuffleRandom);

            chunkLoop:
            for (net.minecraft.world.level.ChunkPos chunkPos : shuffled) {
                BlockPos base = getRandomChunkPosition(level, chunkPos.x(), chunkPos.z());

                if (level.getBlockState(base).isRedstoneConductor(level, base)) {
                    continue;
                }

                int baseX = base.getX();
                int baseY = base.getY();
                int baseZ = base.getZ();

                for (int attempt = 0; attempt < 3; ++attempt) {
                    int x = baseX;
                    int y = baseY;
                    int z = baseZ;
                    SpawnGroupData groupData = null;
                    int clusterSize = 0;
                    int tries = Mth.ceil(level.getRandom().nextFloat() * 4.0F);

                    for (int i = 0; i < tries; ++i) {
                        x += level.getRandom().nextInt(6) - level.getRandom().nextInt(6);
                        z += level.getRandom().nextInt(6) - level.getRandom().nextInt(6);
                        mutablePos.set(x, y, z);

                        double fx = x + 0.5D;
                        double fz = z + 0.5D;
                        Player nearest = level.getNearestPlayer(fx, y, fz, -1.0D, false);

                        if (nearest == null) {
                            continue;
                        }

                        double distanceSq = nearest.distanceToSqr(fx, y, fz);

                        if (distanceSq <= 576.0D || sharedSpawn.closerToCenterThan(new Vec3(fx, y, fz), 24.0D)) {
                            continue;
                        }

                        MWSpawnEntry entry = pickWeighted(entries, level);

                        if (entry == null) {
                            continue;
                        }

                        EntityType<?> entityType = entry.getEntityType();

                        if (entityType.getCategory() == MobCategory.MISC) {
                            continue;
                        }

                        int despawnDistance = entityType.getCategory().getDespawnDistance();

                        if (!entityType.canSpawnFarFromPlayer() && distanceSq > (double) (despawnDistance * despawnDistance)) {
                            continue;
                        }

                        if (!entry.getSpawnPlacementType().isSpawnPositionOk(level, mutablePos, entityType)) {
                            continue;
                        }

                        if (!SpawnPlacements.checkSpawnRules(entityType, level, EntitySpawnReason.NATURAL, mutablePos, level.getRandom())) {
                            continue;
                        }

                        if (!MMSpawnChecks.performSpawnChecks(level, mutablePos.immutable(), entry)) {
                            continue;
                        }

                        if (!level.noCollision(entityType.getSpawnAABB(fx, y, fz))) {
                            continue;
                        }

                        Mob mob = createMob(level, entityType);

                        if (mob == null) {
                            continue;
                        }

                        // Entity#moveTo is now snapTo; it positions and rotates the freshly created mob.
                        mob.snapTo(fx, y, fz, level.getRandom().nextFloat() * 360.0F, 0.0F);

                        // The NeoForge MobSpawnEvent.PositionCheck hook applied the entry's variant
                        // and spawn-block overrides to every natural spawn. Fabric has no such
                        // event, so the custom spawner applies them here instead; vanilla natural
                        // spawns no longer receive those overrides.
                        if (entry.getVariantID() != 0 && CapabilityVariantEntity.hasVariant(mob)) {
                            VariantEntityHandler variant = CapabilityVariantEntity.getCapabilityOrNull(mob);

                            if (variant != null) {
                                variant.setVariant(entry.getVariantID());
                            }
                        }

                        if (entry.getOverrideCanGetSpawnHere() && !MMSpawnChecks.canEntitySpawnHere(mob, entry)) {
                            continue;
                        }

                        // EventHooks.checkSpawnPosition has no Fabric equivalent; the placement and
                        // spawn rules were already checked above, so use the vanilla placement check.
                        if (!SpawnPlacements.isSpawnPositionOk(entityType, level, mutablePos)) {
                            continue;
                        }

                        groupData = mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.NATURAL, groupData);
                        ++clusterSize;
                        ++spawned;
                        level.addFreshEntityWithPassengers(mob);

                        int maxGroup = maxGroupSize(entry);

                        // EventHooks.getMaxSpawnClusterSize has no Fabric equivalent; only the
                        // configured group size limits the cluster, as with SpawnClusterSizeEvent.
                        if (clusterSize >= maxGroup) {
                            continue chunkLoop;
                        }
                    }
                }
            }
        }

        return spawned;
    }

    private static long countEntities(ServerLevel level, MobCategory category) {
        long count = 0;

        for (Entity entity : level.getAllEntities()) {
            if (entity.getType().getCategory() == category) {
                ++count;
            }
        }

        return count;
    }

    private static List<MWSpawnEntry> entriesFor(MobCategory category) {
        List<MWSpawnEntry> entries = new ArrayList<>();

        for (MWSpawnEntry entry : MWSpawnRegistry.getSpawnEntries()) {
            if (entry.getCreatureType() == category && entry.getSpawnWeight() > 0 && entry.getIsAllowedToSpawn()) {
                entries.add(entry);
            }
        }

        return entries;
    }

    private static int maxGroupSize(MWSpawnEntry entry) {
        int[] range = entry.getGroupSizeRange();

        if (range == null || range.length < 2) {
            return 1;
        }

        return Math.max(1, range[1]);
    }

    private static MWSpawnEntry pickWeighted(List<MWSpawnEntry> entries, ServerLevel level) {
        int total = 0;

        for (MWSpawnEntry entry : entries) {
            total += entry.getSpawnWeight();
        }

        if (total <= 0) {
            return null;
        }

        int roll = level.getRandom().nextInt(total);

        for (MWSpawnEntry entry : entries) {
            roll -= entry.getSpawnWeight();

            if (roll < 0) {
                return entry;
            }
        }

        return entries.get(entries.size() - 1);
    }

    private static Mob createMob(ServerLevel level, EntityType<?> entityType) {
        try {
            Entity entity = entityType.create(level, EntitySpawnReason.NATURAL);

            if (entity instanceof Mob mob) {
                return mob;
            }
        } catch (Exception exception) {
            com.skd.mobweavecore.MobweaveCore.LOGGER.warn("Failed to create mob for spawn entry of {}", entityType, exception);
        }

        return null;
    }

    private static BlockPos getRandomChunkPosition(ServerLevel level, int x, int z) {
        int worldX = x * 16 + level.getRandom().nextInt(16);
        int worldZ = z * 16 + level.getRandom().nextInt(16);
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, worldX, worldZ);
        int y = Mth.randomBetweenInclusive(level.getRandom(), level.getMinY(), Math.max(surface, level.getMinY() + 1));

        return new BlockPos(worldX, y, worldZ);
    }
}
