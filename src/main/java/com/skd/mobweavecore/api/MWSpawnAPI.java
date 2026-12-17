// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.api;

import java.util.List;

import javax.annotation.Nullable;

import com.skd.mobweavecore.spawn.MWConfigSpawnEntry;
import com.skd.mobweavecore.spawn.MWSpawnEntry;
import com.skd.mobweavecore.spawn.MWSpawnRegistry;

import net.minecraft.world.entity.EntityType;

/**
 * Public entry point of the spawn system for other mods. Wrap the registry so the internals can
 * change without breaking dependants.
 *
 * @author Daveyx0
 */
public final class MWSpawnAPI {

    private MWSpawnAPI() {}

    /**
     * Registers a code driven spawn entry. The entry is resolved against the entity registry when
     * the spawn list is (re)built, so it may reference an entity type registered later.
     */
    public static void registerSpawnEntry(MWConfigSpawnEntry entry) {
        MWSpawnRegistry.registerSpawnEntry(entry);
    }

    /** @return an immutable view of the currently loaded spawn entries */
    public static List<MWSpawnEntry> getSpawnEntries() {
        return List.copyOf(MWSpawnRegistry.getSpawnEntries());
    }

    /** @return the loaded entry of the given entity type, or null */
    @Nullable
    public static MWSpawnEntry getSpawnEntry(EntityType<?> entityType) {
        return MWSpawnRegistry.getSpawnEntryFromEntityType(entityType);
    }

    /** @return a new builder style spawn entry for the given name and entity id */
    public static MWConfigSpawnEntry createEntry(String entryName, String entityName) {
        return new MWConfigSpawnEntry(entryName, entityName);
    }
}
