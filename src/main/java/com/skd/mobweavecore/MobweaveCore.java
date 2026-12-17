// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore;

import com.mojang.logging.LogUtils;
import com.skd.mobweavecore.client.MMClientSetup;
import com.skd.mobweavecore.config.MWConfig;
import com.skd.mobweavecore.core.MMCapabilities;
import com.skd.mobweavecore.core.MMEvents;
import com.skd.mobweavecore.core.MWCreatureTypes;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.network.ModNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(MobweaveCore.MODID)
public class MobweaveCore {
    public static final String MODID = "mobweave_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MobweaveCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Mobweave Core loading");

        MWConfig.register(modContainer, modEventBus);
        MWRegistries.register(modEventBus);
        MMCapabilities.preInit();

        // Network payloads and the tameable/variant game event handlers.
        modEventBus.addListener(ModNetwork::register);
        MMEvents.register();

        // Spawn system: registry, additional world spawner and its event wiring.
        com.skd.mobweavecore.spawn.MWSpawnerEventHandler.register(modEventBus);

        // Client-only setup (config screen, particles and the variant overlay). The class is only loaded on the client.
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            MMClientSetup.init(modEventBus, modContainer);
        }

        // Touching the constants forces the enum-extension lookups, so a broken extension fails loudly at startup.
        LOGGER.debug("Creature types: {}, {}, {}, {}", MWCreatureTypes.MULTIMOB_MONSTER, MWCreatureTypes.MULTIMOB_PASSIVE,
                MWCreatureTypes.MULTIMOB_WATER, MWCreatureTypes.MULTIMOB_LAVA);
    }
}
