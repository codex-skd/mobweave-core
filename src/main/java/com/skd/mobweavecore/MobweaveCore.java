// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore;

import com.mojang.logging.LogUtils;
import com.skd.mobweavecore.config.MWConfig;
import com.skd.mobweavecore.core.MMCapabilities;
import com.skd.mobweavecore.core.MMEvents;
import com.skd.mobweavecore.core.MWCreatureTypes;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.core.MWServer;
import com.skd.mobweavecore.network.ModNetwork;
import com.skd.mobweavecore.spawn.MWSpawnerEventHandler;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;

/**
 * Common entrypoint of the library. Corresponds to the common side of the original NeoForge
 * constructor. Client-only setup lives in {@code MobweaveCoreClient}, which Fabric loads through
 * the client entrypoint declared in {@code fabric.mod.json}.
 */
public class MobweaveCore implements ModInitializer {
    public static final String MODID = "mobweave_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Mobweave Core loading");
        LOGGER.debug("Environment: {}", FabricLoader.getInstance().getEnvironmentType());

        // Fabric has no common config spec/system: MWConfig owns a JSON file in config/.
        MWConfig.load();

        // Registrations are eager on Fabric, so consumer mods may call the public helpers from their
        // own onInitialize and immediately use the returned holders.
        MWRegistries.register();
        MMCapabilities.preInit();

        // Network payloads and the tameable/variant game event handlers.
        ModNetwork.registerPayloads();
        ModNetwork.registerServerReceivers();
        MMEvents.register();

        // Spawn system: registry, additional world spawner and its event wiring.
        MWSpawnerEventHandler.register();

        // Keep a static reference to the current server (replaces NeoForge ServerLifecycleHooks).
        ServerLifecycleEvents.SERVER_STARTING.register(MWServer::setCurrentServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> MWServer.setCurrentServer(null));

        // Touching the constants forces the MobCategory mixin to run, so a broken extension fails loudly at startup.
        LOGGER.info("Creature types: {}, {}, {}, {}", MWCreatureTypes.MULTIMOB_MONSTER, MWCreatureTypes.MULTIMOB_PASSIVE,
                MWCreatureTypes.MULTIMOB_WATER, MWCreatureTypes.MULTIMOB_LAVA);
    }
}
