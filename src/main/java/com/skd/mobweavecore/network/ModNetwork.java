// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.network;

import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Registers every clientbound payload of the library. Replaces {@code MMMessageRegistry.preInit}
 * of the original mod. Clientbound receivers are registered by {@code MobweaveCoreClient}.
 */
public final class ModNetwork {

    private ModNetwork() {}

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(MessageMMParticle.TYPE, MessageMMParticle.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageMMTameable.TYPE, MessageMMTameable.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageMMVariant.TYPE, MessageMMVariant.STREAM_CODEC);
    }

    /** The library only sends clientbound payloads, so there are no server receivers to wire. */
    public static void registerServerReceivers() {
    }
}
