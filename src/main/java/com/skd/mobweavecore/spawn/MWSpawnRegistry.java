// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.spawn;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.config.MWConfig;
import com.skd.mobweavecore.core.MWCreatureTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType;

/**
 * Registry of all spawn entries. Other mods add entries through
 * {@link #registerSpawnEntry(MWConfigSpawnEntry)}; user entries come from
 * {@link MWConfig#getConfiguredEntries()}.
 *
 * <p>The original mod injected its entries into the vanilla biome spawn lists. In 1.20.1 those lists
 * are data driven, so {@link #addRegularSpawn(MWSpawnEntry)} is a no-op and {@link MWWorldSpawner}
 * picks the entries directly after evaluating {@link MMSpawnChecks}.
 *
 * @author Daveyx0
 */
public class MWSpawnRegistry {

    public static final List<MWSpawnEntry> SPAWNS = new ArrayList<>();

    private static final List<MWConfigSpawnEntry> EXTERNAL_SPAWNS = new ArrayList<>();
    private static final Map<EntityType<?>, SpawnPlacements.Type> PLACEMENT_OVERRIDES = new LinkedHashMap<>();
    private static boolean fillersRegistered = false;

    private MWSpawnRegistry() {}

    /**
     * Registers the filler entries of the original mod. They keep the custom creature types
     * represented, but are not allowed to spawn, exactly like the originals.
     */
    public static void registerFillerSpawns() {
        if (fillersRegistered) {
            return;
        }

        fillersRegistered = true;

        registerSpawnEntry(new MWConfigSpawnEntry("_Filler_MMMonster", "minecraft:zombie", 100, false).setupBaseMobSpawnEntry(false).setCreatureType("MULTIMOBMONSTER"));
        registerSpawnEntry(new MWConfigSpawnEntry("_Filler_MMPassive", "minecraft:zombie", 50, false).setupBaseMobSpawnEntry(false).setCreatureType("MULTIMOBPASSIVE"));
        registerSpawnEntry(new MWConfigSpawnEntry("_Filler_MMWater", "minecraft:zombie", 50, false).setupBaseMobSpawnEntry(false).setCreatureType("MULTIMOBWATER"));
        registerSpawnEntry(new MWConfigSpawnEntry("_Filler_MMLava", "minecraft:zombie", 50, false).setupBaseMobSpawnEntry(false).setCreatureType("MULTIMOBLAVA"));
    }

    public static List<MWSpawnEntry> getSpawnEntries() {
        return SPAWNS;
    }

    public static void loadSpawns() {
        SPAWNS.clear();

        List<MWConfigSpawnEntry> configs = new ArrayList<>(EXTERNAL_SPAWNS);

        for (String[] names : MWConfig.getConfiguredEntries()) {
            configs.add(new MWConfigSpawnEntry(names[0], names[1]));
        }

        for (MWConfigSpawnEntry config : configs) {
            MWSpawnEntry entry = getSpawnEntryFromConfig(config);

            if (entry != null && entry.getEntityType() != null) {
                SPAWNS.add(entry);
            }
        }

        registerRegularSpawns();
    }

    public static void registerSpawnEntry(MWConfigSpawnEntry entry) {
        EXTERNAL_SPAWNS.add(entry);
    }

    @Nullable
    public static MWSpawnEntry getSpawnEntryFromEntityType(EntityType<?> entityType) {
        for (MWSpawnEntry entry : SPAWNS) {
            if (entry.getEntityType() == entityType) {
                return entry;
            }
        }

        return null;
    }

    @Nullable
    public static MWSpawnEntry getSpawnEntryFromEntityClass(Class<? extends net.minecraft.world.entity.Entity> entityClass) {
        for (MWSpawnEntry entry : SPAWNS) {
            if (entry.getEntityClass().equals(entityClass)) {
                return entry;
            }
        }

        return null;
    }

    @Nullable
    public static MWSpawnEntry getSpawnEntryFromConfig(MWConfigSpawnEntry configEntry) {
        ResourceLocation id = ResourceLocation.tryParse(configEntry.entityName);

        if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(id);
            return new MWSpawnEntry(configEntry.getEntryName(), entityType, configEntry);
        }

        MobweaveCore.LOGGER.info("Was not able to make {} entry for {}", configEntry.getEntryName(), configEntry.entityName);
        return null;
    }

    public static void registerRegularSpawns() {
        for (MWSpawnEntry entry : SPAWNS) {
            addRegularSpawn(entry);
            setSpawnPlacementType(entry);
        }
    }

    public static void addRegularSpawn(MWSpawnEntry entry) {
        // 1.20.1 spawns are driven by data packs, the additional world spawner selects this entry
        // directly instead of injecting it into the vanilla biome spawn lists.
    }

    public static void setSpawnPlacementType(MWSpawnEntry entry) {
        // Only the custom placement needs a global override; vanilla placements are known already.
        if (entry.getSpawnPlacementType() == MWCreatureTypes.IN_LAVA) {
            PLACEMENT_OVERRIDES.put(entry.getEntityType(), entry.getSpawnPlacementType());
        }
    }

    /** Custom spawn placements that must be applied through {@code RegisterSpawnPlacementsEvent}. */
    public static Map<EntityType<?>, SpawnPlacements.Type> getPlacementOverrides() {
        return PLACEMENT_OVERRIDES;
    }
}
