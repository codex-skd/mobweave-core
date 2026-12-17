// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.network;

import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers every clientbound payload of the library. Replaces {@code MMMessageRegistry.preInit}
 * of the original mod and is wired from the mod constructor.
 */
public final class ModNetwork {

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(MessageMMParticle.TYPE, MessageMMParticle.STREAM_CODEC, MessageMMParticle::handle);
        registrar.playToClient(MessageMMTameable.TYPE, MessageMMTameable.STREAM_CODEC, MessageMMTameable::handle);
        registrar.playToClient(MessageMMVariant.TYPE, MessageMMVariant.STREAM_CODEC, MessageMMVariant::handle);
    }
}
