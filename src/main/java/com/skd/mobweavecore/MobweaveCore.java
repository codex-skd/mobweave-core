// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore;

import com.mojang.logging.LogUtils;
import com.skd.mobweavecore.client.MMClientSetup;
import com.skd.mobweavecore.config.MWConfig;
import com.skd.mobweavecore.core.MMCapabilities;
import com.skd.mobweavecore.core.MMEvents;
import com.skd.mobweavecore.core.MWCreatureTypes;
import com.skd.mobweavecore.core.MWRegistries;
import com.skd.mobweavecore.network.ModNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(MobweaveCore.MODID)
public class MobweaveCore {
    public static final String MODID = "mobweave_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MobweaveCore(FMLJavaModLoadingContext context) {
        // EventBus 7: lifecycle events hang off the mod's own BusGroup, game events expose a BUS.
        BusGroup modBusGroup = context.getModBusGroup();
        LOGGER.info("Mobweave Core loading");

        context.registerConfig(ModConfig.Type.COMMON, MWConfig.SPEC);
        MWConfig.register(modBusGroup);
        MWRegistries.register(modBusGroup);
        MMCapabilities.preInit();

        // Network payloads and the tameable/variant game event handlers.
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(ModNetwork::register));
        MMEvents.register();

        // Spawn system: registry, additional world spawner and its event wiring.
        com.skd.mobweavecore.spawn.MWSpawnerEventHandler.register(modBusGroup);

        // Client-only setup (particles and the variant overlay). The class is only loaded on the client.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MMClientSetup.init(modBusGroup);
        }

        // Touching the constants forces the enum-extension lookups, so a broken extension fails loudly at startup.
        LOGGER.debug("Creature types: {}, {}, {}, {}", MWCreatureTypes.MULTIMOB_MONSTER, MWCreatureTypes.MULTIMOB_PASSIVE,
                MWCreatureTypes.MULTIMOB_WATER, MWCreatureTypes.MULTIMOB_LAVA);
    }
}
