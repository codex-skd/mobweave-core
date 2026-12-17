// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.spawn;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A resolved spawn entry. Combines the spawn settings configured through
 * {@link MWConfigSpawnEntry} (either registered by another mod or read from the config file)
 * with the resolved {@link EntityType} the entry refers to.
 *
 * @author Daveyx0
 */
public class MWSpawnEntry {
    private String entryName;
    private EntityType<?> entityType;

    private SpawnPlacements.Type spawnType;
    private WeatherCondition weatherCondition;
    private MobCategory creatureType;

    private int[] heightLevelRange;
    private int[] lightLevelRange;
    private int[] groupSizeRange;

    private List<EntityType<?>> entitiesNear;
    private List<BlockState> blocksNear;
    private List<BlockState> spawnBlocks;
    private List<ResourceLocation> biomes;
    private List<ResourceLocation> biomeTypes;
    private List<String> structures;
    private List<Integer> dimensions;

    private boolean allowedOnPeaceful;
    private boolean overrideEntityCanSpawnHere;
    private boolean isAllowedToSpawn;
    private boolean needsLoadsOfSpace;
    private boolean needsToSeeSky;

    private int spawnFrequency;
    private int additionalRarity;
    private int spawnWeight;
    private int variantID;

    public MWSpawnEntry(String entryName, EntityType<?> entityType, MWConfigSpawnEntry config) {
        this.entryName = entryName;
        this.entityType = entityType;
        this.reloadInfoFromConfig(config);
    }

    @Override
    public String toString() {
        return entryName + " " + entityType;
    }

    public void reloadInfoFromConfig(MWConfigSpawnEntry config) {
        spawnType = config.getSpawnPlacementType();
        heightLevelRange = config.getHeightLevelRange();
        lightLevelRange = config.getLightLevelRange();
        entitiesNear = config.getEntitiesNearList();
        blocksNear = config.getBlocksNearList();
        spawnBlocks = config.getSpawnBlockList();
        biomes = config.getBiomeList();
        biomeTypes = config.getBiomeTypeList();
        structures = config.getStructureList();
        dimensions = config.getDimensionIdList();
        allowedOnPeaceful = config.getAllowedOnPeaceful();
        overrideEntityCanSpawnHere = config.getOverridesEntityCanSpawnHere();
        isAllowedToSpawn = config.getIsAllowedToSpawn();
        needsLoadsOfSpace = config.getNeedsLoadsOfSpace();
        needsToSeeSky = config.getNeedsToSeeSky();
        spawnFrequency = config.getSpawnLimit();
        additionalRarity = config.getAdditionalRarity();
        weatherCondition = config.getWeatherCondition();
        spawnWeight = config.getSpawnWeight();
        creatureType = config.getCreatureType();
        groupSizeRange = config.getGroupSizeRange();
        variantID = config.getVariantID();
    }

    public String getEntryName() {
        return entryName;
    }

    public EntityType<?> getEntityType() {
        return entityType;
    }

    public Class<? extends net.minecraft.world.entity.Entity> getEntityClass() {
        return entityType.getBaseClass();
    }

    public int getSpawnLimit() {
        return spawnFrequency;
    }

    public int getSpawnWeight() {
        return spawnWeight;
    }

    public int getAdditionalRarity() {
        return additionalRarity;
    }

    public SpawnPlacements.Type getSpawnPlacementType() {
        return spawnType;
    }

    public WeatherCondition getWeatherCondition() {
        return weatherCondition;
    }

    public MobCategory getCreatureType() {
        return creatureType;
    }

    public int[] getHeightLevelRange() {
        return heightLevelRange;
    }

    public int[] getLightLevelRange() {
        return lightLevelRange;
    }

    public int[] getGroupSizeRange() {
        return groupSizeRange;
    }

    public List<EntityType<?>> getEntitiesNearList() {
        return entitiesNear;
    }

    public List<BlockState> getSpawnBlocksList() {
        return spawnBlocks;
    }

    public List<BlockState> getBlocksNearList() {
        return blocksNear;
    }

    public List<ResourceLocation> getBiomes() {
        return biomes;
    }

    public List<ResourceLocation> getBiomeTypes() {
        return biomeTypes;
    }

    public List<Integer> getDimensions() {
        return dimensions;
    }

    public List<String> getStructures() {
        return structures;
    }

    public boolean getIsAllowedOnPeaceful() {
        return allowedOnPeaceful;
    }

    public boolean getOverrideCanGetSpawnHere() {
        return overrideEntityCanSpawnHere;
    }

    public boolean getIsAllowedToSpawn() {
        return isAllowedToSpawn;
    }

    public boolean getNeedsMoreSpace() {
        return needsLoadsOfSpace;
    }

    public boolean getNeedsToSeeSky() {
        return needsToSeeSky;
    }

    public int getVariantID() {
        return variantID;
    }

    /** Weather condition required for the entry to spawn, mirroring the original enum. */
    public enum WeatherCondition {
        NONE,
        GENERAL_DOWNFALL,
        THUNDERSTORM,
        RAIN,
        SNOW
    }
}
