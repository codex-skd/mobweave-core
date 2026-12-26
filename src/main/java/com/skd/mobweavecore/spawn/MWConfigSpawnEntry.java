// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.spawn;

import java.util.ArrayList;
import java.util.List;

import com.skd.mobweavecore.core.MWCreatureTypes;
import com.skd.mobweavecore.spawn.MWSpawnEntry.WeatherCondition;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mutable, builder style spawn settings. This is the object other mods hand to
 * {@link MWSpawnRegistry#registerSpawnEntry(MWConfigSpawnEntry)} and the object the
 * extra entries of the config file are turned into.
 *
 * <p>The original mod read one Forge configuration section per entry. In 1.21 the config is a
 * {@code ModConfigSpec} without dynamic sections, so the values set here are used as the
 * defaults; the builder methods remain the public API for code driven entries.
 *
 * @author Daveyx0
 */
public class MWConfigSpawnEntry {

    private String entryName;
    public String entityName;

    private final int defaultSpawnWeight;
    private final boolean defaultIsAllowedToSpawn;

    private String spawnType = "GROUND";
    private String weatherCondition = "NONE";
    private String creatureType = "MULTIMOBMONSTER";
    private String[] entitiesNear = new String[] {""};
    private String[] spawnBlocks = new String[] {""};
    private String[] blocksNear = new String[] {""};
    private String[] biomes = new String[] {""};
    private String[] biomeTypes = new String[] {""};
    private String[] structures = new String[] {""};
    private int[] dimensions = new int[] {0};
    private int[] heightLevels = new int[] {-1, -1};
    private int[] lightLevels = new int[] {-1, -1};
    private int[] groupSize = new int[] {1, 1};
    private boolean allowedOnPeaceful = false;
    private boolean overrideEntityCanSpawnHere = false;
    private boolean isAllowedToSpawn;
    private boolean needsLoadsOfSpace = false;
    private boolean needsToSeeSky = false;
    private int spawnFrequency = -1;
    private int additionalRarity = -1;
    private int variantID = -1;

    public MWConfigSpawnEntry(String entryName, String entityName) {
        this(entryName, entityName, 100, true);
    }

    public MWConfigSpawnEntry(String entryName, String entityName, int spawnWeight, boolean isAllowedToSpawn) {
        this.entryName = entryName;
        this.entityName = entityName;
        this.defaultSpawnWeight = spawnWeight;
        this.defaultIsAllowedToSpawn = isAllowedToSpawn;
        this.isAllowedToSpawn = isAllowedToSpawn;
    }

    public String getEntryName() {
        return this.entryName;
    }

    public SpawnPlacementType getSpawnPlacementType() {
        return switch (spawnType) {
            case "LAVA" -> MWCreatureTypes.IN_LAVA;
            case "AIR" -> SpawnPlacementTypes.NO_RESTRICTIONS;
            case "WATER" -> SpawnPlacementTypes.IN_WATER;
            default -> SpawnPlacementTypes.ON_GROUND;
        };
    }

    public WeatherCondition getWeatherCondition() {
        return switch (weatherCondition) {
            case "DOWNFALL" -> WeatherCondition.GENERAL_DOWNFALL;
            case "THUNDER" -> WeatherCondition.THUNDERSTORM;
            case "RAIN" -> WeatherCondition.RAIN;
            case "SNOW" -> WeatherCondition.SNOW;
            default -> WeatherCondition.NONE;
        };
    }

    public List<EntityType<?>> getEntitiesNearList() {
        if (!isFilled(entitiesNear)) {
            return null;
        }

        List<EntityType<?>> entryList = new ArrayList<>();

        for (String entry : entitiesNear) {
            ResourceLocation id = ResourceLocation.tryParse(entry);

            if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                entryList.add(BuiltInRegistries.ENTITY_TYPE.get(id));
            }
        }

        return entryList;
    }

    public List<ResourceLocation> getBiomeList() {
        if (!isFilled(biomes)) {
            return null;
        }

        List<ResourceLocation> entryList = new ArrayList<>();

        for (String entry : biomes) {
            ResourceLocation id = ResourceLocation.tryParse(entry);

            // Biomes live in the dynamic registry, so the id is only validated when matched.
            if (id != null) {
                entryList.add(id);
            }
        }

        return entryList;
    }

    /**
     * Biome tags of the entry. Accepts either a full resource location (for example
     * {@code minecraft:is_forest}) or a legacy BiomeDictionary type name such as {@code FOREST},
     * which is translated to the vanilla {@code minecraft:is_forest} style tag.
     */
    public List<ResourceLocation> getBiomeTypeList() {
        if (!isFilled(biomeTypes)) {
            return null;
        }

        List<ResourceLocation> entryList = new ArrayList<>();

        for (String entry : biomeTypes) {
            ResourceLocation id = toBiomeTag(entry);

            if (id != null) {
                entryList.add(id);
            }
        }

        return entryList;
    }

    public static ResourceLocation toBiomeTag(String entry) {
        if (entry == null || entry.isEmpty()) {
            return null;
        }

        if (entry.contains(":")) {
            return ResourceLocation.tryParse(entry);
        }

        String lower = entry.toLowerCase(java.util.Locale.ROOT);

        return switch (lower) {
            case "mesa" -> ResourceLocation.withDefaultNamespace("is_badlands");
            case "mountain" -> ResourceLocation.withDefaultNamespace("is_mountain");
            case "nether" -> ResourceLocation.withDefaultNamespace("is_nether");
            case "end" -> ResourceLocation.withDefaultNamespace("is_end");
            case "ocean" -> ResourceLocation.withDefaultNamespace("is_ocean");
            case "beach" -> ResourceLocation.withDefaultNamespace("is_beach");
            case "river" -> ResourceLocation.withDefaultNamespace("is_river");
            case "swamp" -> ResourceLocation.withDefaultNamespace("is_swamp");
            default -> ResourceLocation.withDefaultNamespace("is_" + lower);
        };
    }

    public int[] getHeightLevelRange() {
        return heightLevels;
    }

    public int[] getLightLevelRange() {
        return lightLevels;
    }

    public List<BlockState> getBlocksNearList() {
        if (!isFilled(blocksNear)) {
            return null;
        }

        return createBlockStateList(blocksNear);
    }

    public List<BlockState> getSpawnBlockList() {
        if (!isFilled(spawnBlocks)) {
            return null;
        }

        return createBlockStateList(spawnBlocks);
    }

    public List<BlockState> createBlockStateList(String[] array) {
        List<BlockState> entryList = new ArrayList<>();

        for (String entry : array) {
            ResourceLocation id = ResourceLocation.tryParse(entry);

            if (id == null) {
                continue;
            }

            Block block = BuiltInRegistries.BLOCK.get(id);

            // TODO(verify): the original also accepted full block state strings; only default
            // states are supported here, which covers the ids used by the config.
            if (BuiltInRegistries.BLOCK.containsKey(id)) {
                entryList.add(block.defaultBlockState());
            }
        }

        return entryList;
    }

    public List<Integer> getDimensionIdList() {
        if (dimensions == null) {
            return null;
        }

        List<Integer> entryList = new ArrayList<>();

        for (int entry : dimensions) {
            entryList.add(entry);
        }

        return entryList;
    }

    public boolean getAllowedOnPeaceful() {
        return this.allowedOnPeaceful;
    }

    public boolean getOverridesEntityCanSpawnHere() {
        return this.overrideEntityCanSpawnHere;
    }

    public boolean getIsAllowedToSpawn() {
        return this.isAllowedToSpawn;
    }

    public boolean getNeedsLoadsOfSpace() {
        return this.needsLoadsOfSpace;
    }

    public boolean getNeedsToSeeSky() {
        return this.needsToSeeSky;
    }

    public int getSpawnLimit() {
        return this.spawnFrequency;
    }

    public int getAdditionalRarity() {
        return this.additionalRarity;
    }

    public int getVariantID() {
        return this.variantID;
    }

    public int getSpawnWeight() {
        return this.defaultSpawnWeight;
    }

    public MobCategory getCreatureType() {
        return switch (creatureType) {
            case "MULTIMOBMONSTER" -> MWCreatureTypes.MULTIMOB_MONSTER;
            case "MULTIMOBPASSIVE" -> MWCreatureTypes.MULTIMOB_PASSIVE;
            case "MULTIMOBWATER" -> MWCreatureTypes.MULTIMOB_WATER;
            case "MULTIMOBLAVA" -> MWCreatureTypes.MULTIMOB_LAVA;
            case "CREATURE" -> MobCategory.CREATURE;
            case "AMBIENT" -> MobCategory.AMBIENT;
            case "WATERCREATURE" -> MobCategory.WATER_CREATURE;
            default -> MobCategory.MONSTER;
        };
    }

    public int[] getGroupSizeRange() {
        return groupSize;
    }

    public List<String> getStructureList() {
        if (!isFilled(structures)) {
            return null;
        }

        List<String> entryList = new ArrayList<>();

        for (String entry : structures) {
            entryList.add(entry);
        }

        return entryList;
    }

    private static boolean isFilled(String[] array) {
        return array != null && array.length > 0 && !array[0].equals("");
    }

    public MWConfigSpawnEntry setSpawnType(String i) {
        spawnType = i;
        return this;
    }

    public MWConfigSpawnEntry setWeatherCondition(String i) {
        weatherCondition = i;
        return this;
    }

    public MWConfigSpawnEntry setEntitiesNear(String[] i) {
        entitiesNear = i;
        return this;
    }

    public MWConfigSpawnEntry setSpawnBlocks(String[] i) {
        spawnBlocks = i;
        return this;
    }

    public MWConfigSpawnEntry setBlocksNear(String[] i) {
        blocksNear = i;
        return this;
    }

    public MWConfigSpawnEntry setBiomes(String[] i) {
        biomes = i;
        return this;
    }

    public MWConfigSpawnEntry setBiomeTypes(String[] i) {
        biomeTypes = i;
        return this;
    }

    public MWConfigSpawnEntry setStructures(String[] i) {
        structures = i;
        return this;
    }

    public MWConfigSpawnEntry setDimensions(int[] i) {
        dimensions = i;
        return this;
    }

    public MWConfigSpawnEntry setAllowedOnPeacful(boolean i) {
        allowedOnPeaceful = i;
        return this;
    }

    public MWConfigSpawnEntry setOverrideCanSpawnHere(boolean i) {
        overrideEntityCanSpawnHere = i;
        return this;
    }

    public MWConfigSpawnEntry setNeedsMoreSpace(boolean i) {
        needsLoadsOfSpace = i;
        return this;
    }

    public MWConfigSpawnEntry setNeedsToSeeSky(boolean i) {
        needsToSeeSky = i;
        return this;
    }

    public MWConfigSpawnEntry setAdditionalRarity(int i) {
        additionalRarity = i;
        return this;
    }

    public MWConfigSpawnEntry setHeightLevel(int i, int j) {
        heightLevels[0] = i;
        heightLevels[1] = j;
        return this;
    }

    public MWConfigSpawnEntry setLightLevel(int i, int j) {
        lightLevels[0] = i;
        lightLevels[1] = j;
        return this;
    }

    public MWConfigSpawnEntry setSpawnLimit(int i) {
        spawnFrequency = i;
        return this;
    }

    public MWConfigSpawnEntry setCreatureType(String i) {
        creatureType = i;
        return this;
    }

    public MWConfigSpawnEntry setGroupSize(int i, int j) {
        groupSize[0] = i;
        groupSize[1] = j;
        return this;
    }

    public MWConfigSpawnEntry setVariantID(int i) {
        variantID = i;
        return this;
    }

    public MWConfigSpawnEntry setupBaseAnimalSpawnEntry(boolean overrideSpawnChecks) {
        this.spawnBlocks = new String[] {"minecraft:grass_block"};
        this.lightLevels[0] = 9;
        this.allowedOnPeaceful = true;
        this.overrideEntityCanSpawnHere = overrideSpawnChecks;
        return this;
    }

    public MWConfigSpawnEntry setupBaseMobSpawnEntry(boolean overrideSpawnChecks) {
        this.lightLevels[0] = -2;
        this.lightLevels[1] = -2;
        this.overrideEntityCanSpawnHere = overrideSpawnChecks;
        return this;
    }

    /** @return the tag key of a configured biome tag id */
    public static TagKey<Biome> biomeTag(ResourceLocation id) {
        return TagKey.create(Registries.BIOME, id);
    }
}
