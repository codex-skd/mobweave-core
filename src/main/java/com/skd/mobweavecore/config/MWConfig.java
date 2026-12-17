// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;


import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common configuration of the library. Replaces the Forge {@code Configuration} file of the
 * original mod with a {@link ForgeConfigSpec}; Forge does not provide a generated config GUI.
 */
public final class MWConfig {
    public static final String CATEGORY_ADDITIONAL_SPAWNING = "additionalSpawningOptions";
    public static final String CATEGORY_EXTRA_ENTRIES = "extraEntries";

    private static final String LANG_PREFIX = "mobweave_core.config.";

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // General options, only used by the additional world spawner.
    public static final ForgeConfigSpec.IntValue SPAWN_TICK_DELAY = BUILDER
            .comment("The tick delay between spawn attempts of the additional spawner. Lower for more common spawns.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".tickDelayBetweenSpawns")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".tickDelayBetweenSpawns", 10, 1, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.BooleanValue SPAWN_IN_SPECTATE = BUILDER
            .comment("Allow the additional spawner to run while the player is in spectator mode.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".allowSpawningInSpectate")
            .define(CATEGORY_ADDITIONAL_SPAWNING + ".allowSpawningInSpectate", false);
    public static final ForgeConfigSpec.BooleanValue USE_ADDITIONAL_SPAWNING = BUILDER
            .comment("Enable an additional world spawner that adds extra mobs to the world on top of vanilla spawning.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".useAdditionalSpawning")
            .define(CATEGORY_ADDITIONAL_SPAWNING + ".useAdditionalSpawning", false);
    public static final ForgeConfigSpec.IntValue MONSTER_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the MultiMob Monster creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobMonster")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobMonster", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue PASSIVE_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the MultiMob Passive creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobPassive")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobPassive", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue WATER_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the MultiMob Water creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobWater")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobWater", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue LAVA_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the MultiMob Lava creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobLava")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobLava", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue VANILLA_MONSTER_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the vanilla Monster creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaMonster")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaMonster", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue VANILLA_AMBIENT_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the vanilla Ambient creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaAmbient")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaAmbient", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue VANILLA_CREATURE_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the vanilla Creature creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaCreature")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaCreature", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue VANILLA_WATER_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of the vanilla Water creature type may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaWater")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaWater", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.IntValue OTHER_SPAWN_LIMIT = BUILDER
            .comment("How many extra mobs of creature types from other mods may be spawned by the additional spawner.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitOther")
            .defineInRange(CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitOther", 0, 0, Integer.MAX_VALUE);
    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> DIMENSION_WHITELIST = BUILDER
            .comment("Dimensions (by registry id) in which the additional spawner is allowed to run.")
            .translation(LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".dimensions")
            .defineListAllowEmpty(CATEGORY_ADDITIONAL_SPAWNING + ".dimensions", () -> List.of(0), o -> o instanceof Integer);

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA_SPAWN_ENTRIES = BUILDER
            .comment("""
                    Add additional spawn entries. Add a name for the entry, then '#' followed by the mob \
                    resource name (like minecraft:zombie) to generate a new spawn entry. \
                    Example: GreyZombie#minecraft:zombie""")
            .translation(LANG_PREFIX + CATEGORY_EXTRA_ENTRIES + ".mobSpawns")
            .defineListAllowEmpty(CATEGORY_EXTRA_ENTRIES + ".mobSpawns", () -> List.of(""), o -> o instanceof String);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    // Values are only read once the configuration is loaded, never while registries are filled.
    private static List<String> extraEntries = List.of("");

    private MWConfig() {}

    public static ForgeConfigSpec getSpec() {
        return SPEC;
    }

    public static void register(BusGroup modBusGroup) {
        // EventBus 7: config events are mod-bus events addressed through their own bus.
        ModConfigEvent.Loading.getBus(modBusGroup).addListener(MWConfig::onConfigLoad);
        ModConfigEvent.Reloading.getBus(modBusGroup).addListener(MWConfig::onConfigReload);
    }

    public static void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }

    public static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }

    private static void reload() {
        extraEntries = new ArrayList<>();
        for (String entry : EXTRA_SPAWN_ENTRIES.get()) {
            extraEntries.add(entry == null ? "" : entry);
        }

        // The spawn registry is rebuilt from the configured entries on every (re)load.
        com.skd.mobweavecore.spawn.MWSpawnRegistry.loadSpawns();
    }

    /**
     * Names of the spawn entries configured by the user, split at the '#' separator.
     */
    public static List<String[]> getConfiguredEntries() {
        List<String[]> result = new ArrayList<>();

        for (String entry : extraEntries) {
            if (entry == null || entry.isEmpty()) {
                continue;
            }

            String[] names = entry.split("#");

            if (names.length < 2) {
                continue;
            }

            result.add(names);
        }

        return result;
    }

    public static int getSpawnTickDelay() {
        return SPAWN_TICK_DELAY.get();
    }

    public static boolean getSpawnInSpectate() {
        return SPAWN_IN_SPECTATE.get();
    }

    public static boolean getUseAdditionalSpawning() {
        return USE_ADDITIONAL_SPAWNING.get();
    }

    public static List<Integer> getDimensionWhiteList() {
        return new ArrayList<>(DIMENSION_WHITELIST.get());
    }

    public static int getSpawnLimit(net.minecraft.world.entity.MobCategory type) {
        return getSpawnLimit(MWCreatureTypeKey.of(type));
    }

    public static int getSpawnLimit(MWCreatureTypeKey key) {
        return switch (key) {
            case MULTIMOB_MONSTER -> MONSTER_SPAWN_LIMIT.get();
            case MULTIMOB_PASSIVE -> PASSIVE_SPAWN_LIMIT.get();
            case MULTIMOB_WATER -> WATER_SPAWN_LIMIT.get();
            case MULTIMOB_LAVA -> LAVA_SPAWN_LIMIT.get();
            case VANILLA_MONSTER -> VANILLA_MONSTER_SPAWN_LIMIT.get();
            case VANILLA_AMBIENT -> VANILLA_AMBIENT_SPAWN_LIMIT.get();
            case VANILLA_CREATURE -> VANILLA_CREATURE_SPAWN_LIMIT.get();
            case VANILLA_WATER -> VANILLA_WATER_SPAWN_LIMIT.get();
            case OTHER -> OTHER_SPAWN_LIMIT.get();
        };
    }

    /**
     * Keeps the original spawn limit lookups independent from extended enums, so that the
     * additional spawner can classify every creature type it may encounter.
     */
    public enum MWCreatureTypeKey {
        MULTIMOB_MONSTER,
        MULTIMOB_PASSIVE,
        MULTIMOB_WATER,
        MULTIMOB_LAVA,
        VANILLA_MONSTER,
        VANILLA_AMBIENT,
        VANILLA_CREATURE,
        VANILLA_WATER,
        OTHER;

        public static MWCreatureTypeKey of(net.minecraft.world.entity.MobCategory type) {
            if (type == null) {
                return OTHER;
            }

            String name = type.getSerializedName();

            return switch (name) {
                case "mobweave_core:multimob_monster" -> MULTIMOB_MONSTER;
                case "mobweave_core:multimob_passive" -> MULTIMOB_PASSIVE;
                case "mobweave_core:multimob_water" -> MULTIMOB_WATER;
                case "mobweave_core:multimob_lava" -> MULTIMOB_LAVA;
                case "monster" -> VANILLA_MONSTER;
                case "ambient" -> VANILLA_AMBIENT;
                case "creature" -> VANILLA_CREATURE;
                case "water_creature" -> VANILLA_WATER;
                default -> OTHER;
            };
        }
    }
}
