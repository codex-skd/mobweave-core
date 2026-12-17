// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.config;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skd.mobweavecore.MobweaveCore;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Common configuration of the library. The NeoForge {@code ModConfigSpec} is replaced by a plain
 * JSON file in {@code config/mobweave_core.json}, with the same keys, defaults and comments
 * (stored as {@code _comment_*} fields). Fabric has no built-in config screen, so the translation
 * keys below are kept for a future screen but no GUI is registered.
 */
public final class MWConfig {
    public static final String CATEGORY_ADDITIONAL_SPAWNING = "additionalSpawningOptions";
    public static final String CATEGORY_EXTRA_ENTRIES = "extraEntries";

    private static final String LANG_PREFIX = "mobweave_core.config.";
    private static final String COMMENT_PREFIX = "_comment_";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final List<Value<?>> VALUES = new ArrayList<>();

    // General options, only used by the additional world spawner.
    public static final IntValue SPAWN_TICK_DELAY = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".tickDelayBetweenSpawns", 10, 1, Integer.MAX_VALUE,
            "The tick delay between spawn attempts of the additional spawner. Lower for more common spawns.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".tickDelayBetweenSpawns");
    public static final BoolValue SPAWN_IN_SPECTATE = new BoolValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".allowSpawningInSpectate", false,
            "Allow the additional spawner to run while the player is in spectator mode.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".allowSpawningInSpectate");
    public static final BoolValue USE_ADDITIONAL_SPAWNING = new BoolValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".useAdditionalSpawning", false,
            "Enable an additional world spawner that adds extra mobs to the world on top of vanilla spawning.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".useAdditionalSpawning");
    public static final IntValue MONSTER_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobMonster", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the MultiMob Monster creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobMonster");
    public static final IntValue PASSIVE_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobPassive", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the MultiMob Passive creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobPassive");
    public static final IntValue WATER_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobWater", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the MultiMob Water creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobWater");
    public static final IntValue LAVA_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobLava", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the MultiMob Lava creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitMultiMobLava");
    public static final IntValue VANILLA_MONSTER_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaMonster", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the vanilla Monster creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaMonster");
    public static final IntValue VANILLA_AMBIENT_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaAmbient", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the vanilla Ambient creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaAmbient");
    public static final IntValue VANILLA_CREATURE_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaCreature", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the vanilla Creature creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaCreature");
    public static final IntValue VANILLA_WATER_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaWater", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of the vanilla Water creature type may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitVanillaWater");
    public static final IntValue OTHER_SPAWN_LIMIT = new IntValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitOther", 0, 0, Integer.MAX_VALUE,
            "How many extra mobs of creature types from other mods may be spawned by the additional spawner.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".spawnLimitOther");
    public static final IntListValue DIMENSION_WHITELIST = new IntListValue(
            CATEGORY_ADDITIONAL_SPAWNING + ".dimensions", List.of(0),
            "Dimensions (by registry id) in which the additional spawner is allowed to run.",
            LANG_PREFIX + CATEGORY_ADDITIONAL_SPAWNING + ".dimensions");

    public static final StringListValue EXTRA_SPAWN_ENTRIES = new StringListValue(
            CATEGORY_EXTRA_ENTRIES + ".mobSpawns", List.of(""),
            """
            Add additional spawn entries. Add a name for the entry, then '#' followed by the mob \
            resource name (like minecraft:zombie) to generate a new spawn entry. \
            Example: GreyZombie#minecraft:zombie""",
            LANG_PREFIX + CATEGORY_EXTRA_ENTRIES + ".mobSpawns");

    static {
        VALUES.add(SPAWN_TICK_DELAY);
        VALUES.add(SPAWN_IN_SPECTATE);
        VALUES.add(USE_ADDITIONAL_SPAWNING);
        VALUES.add(MONSTER_SPAWN_LIMIT);
        VALUES.add(PASSIVE_SPAWN_LIMIT);
        VALUES.add(WATER_SPAWN_LIMIT);
        VALUES.add(LAVA_SPAWN_LIMIT);
        VALUES.add(VANILLA_MONSTER_SPAWN_LIMIT);
        VALUES.add(VANILLA_AMBIENT_SPAWN_LIMIT);
        VALUES.add(VANILLA_CREATURE_SPAWN_LIMIT);
        VALUES.add(VANILLA_WATER_SPAWN_LIMIT);
        VALUES.add(OTHER_SPAWN_LIMIT);
        VALUES.add(DIMENSION_WHITELIST);
        VALUES.add(EXTRA_SPAWN_ENTRIES);
    }

    // Values are only read once the configuration is loaded, never while registries are filled.
    private static List<String> extraEntries = List.of("");

    private MWConfig() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("mobweave_core.json");
        JsonObject root = null;
        boolean rewrite = !Files.exists(file);

        if (!rewrite) {
            try (Reader reader = Files.newBufferedReader(file)) {
                var parsed = JsonParser.parseReader(reader);
                if (parsed.isJsonObject()) {
                    root = parsed.getAsJsonObject();
                } else {
                    rewrite = true;
                }
            } catch (Exception e) {
                MobweaveCore.LOGGER.error("Failed to read Mobweave Core config {}, using defaults", file, e);
                rewrite = true;
            }
        }

        if (root == null) {
            root = new JsonObject();
        }

        for (Value<?> value : VALUES) {
            if (!value.load(root)) {
                rewrite = true;
            }
        }

        if (rewrite) {
            try {
                Files.createDirectories(file.getParent());
                JsonObject out = new JsonObject();
                for (Value<?> value : VALUES) {
                    value.save(out);
                }
                try (Writer writer = Files.newBufferedWriter(file)) {
                    GSON.toJson(out, writer);
                }
            } catch (Exception e) {
                MobweaveCore.LOGGER.error("Failed to write Mobweave Core config {}", file, e);
            }
        }

        reload();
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
     * additional spawner can classify every creature type it may encounter. Both the NeoForge
     * underscore names and the Fabric mixin's namespaced names are accepted.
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
                case "mobweave_core:multimob_monster", "mobweave_core_multimob_monster" -> MULTIMOB_MONSTER;
                case "mobweave_core:multimob_passive", "mobweave_core_multimob_passive" -> MULTIMOB_PASSIVE;
                case "mobweave_core:multimob_water", "mobweave_core_multimob_water" -> MULTIMOB_WATER;
                case "mobweave_core:multimob_lava", "mobweave_core_multimob_lava" -> MULTIMOB_LAVA;
                case "monster" -> VANILLA_MONSTER;
                case "ambient" -> VANILLA_AMBIENT;
                case "creature" -> VANILLA_CREATURE;
                case "water_creature" -> VANILLA_WATER;
                default -> OTHER;
            };
        }
    }

    private abstract static class Value<T> {
        protected final String key;
        protected final String comment;
        protected final String translation;
        protected T value;

        Value(String key, T defaultValue, String comment, String translation) {
            this.key = key;
            this.comment = comment;
            this.translation = translation;
            this.value = defaultValue;
        }

        abstract boolean load(JsonObject root);

        abstract void save(JsonObject root);
    }

    private static class BoolValue extends Value<Boolean> {
        BoolValue(String key, boolean defaultValue, String comment, String translation) {
            super(key, defaultValue, comment, translation);
        }

        public boolean get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonPrimitive()) {
                return false;
            }
            try {
                value = root.get(key).getAsBoolean();
            } catch (Exception e) {
                return false;
            }
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty("_translation_" + key, translation);
            root.addProperty(key, value);
        }
    }

    private static class IntValue extends Value<Integer> {
        private final int min;
        private final int max;

        IntValue(String key, int defaultValue, int min, int max, String comment, String translation) {
            super(key, defaultValue, comment, translation);
            this.min = min;
            this.max = max;
        }

        public int get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonPrimitive()) {
                return false;
            }
            int parsed;
            try {
                parsed = root.get(key).getAsInt();
            } catch (Exception e) {
                return false;
            }
            value = Math.max(min, Math.min(max, parsed));
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty("_translation_" + key, translation);
            root.addProperty(key, value);
        }
    }

    private static class IntListValue extends Value<List<Integer>> {
        IntListValue(String key, List<Integer> defaultValue, String comment, String translation) {
            super(key, defaultValue, comment, translation);
        }

        public List<Integer> get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonArray()) {
                return false;
            }
            List<Integer> parsed = new ArrayList<>();
            try {
                JsonArray array = root.getAsJsonArray(key);
                for (var element : array) {
                    parsed.add(element.getAsInt());
                }
            } catch (Exception e) {
                return false;
            }
            value = parsed;
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty("_translation_" + key, translation);
            JsonArray array = new JsonArray();
            for (int entry : value) {
                array.add(entry);
            }
            root.add(key, array);
        }
    }

    private static class StringListValue extends Value<List<String>> {
        StringListValue(String key, List<String> defaultValue, String comment, String translation) {
            super(key, defaultValue, comment, translation);
        }

        public List<String> get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonArray()) {
                return false;
            }
            List<String> parsed = new ArrayList<>();
            try {
                JsonArray array = root.getAsJsonArray(key);
                for (var element : array) {
                    parsed.add(element.getAsString());
                }
            } catch (Exception e) {
                return false;
            }
            value = parsed;
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty("_translation_" + key, translation);
            JsonArray array = new JsonArray();
            for (String entry : value) {
                array.add(entry);
            }
            root.add(key, array);
        }
    }
}
