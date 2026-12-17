// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client;

import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client entrypoint. Replaces the client-side half of the old {@code MMClientSetup}: particles,
 * the variant overlay render layer and the clientbound payload handlers.
 */
public class MobweaveCoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MMClientSetup.init();

        ClientPlayNetworking.registerGlobalReceiver(MessageMMParticle.TYPE, MessageMMParticle::handle);
        ClientPlayNetworking.registerGlobalReceiver(MessageMMTameable.TYPE, MessageMMTameable::handle);
        ClientPlayNetworking.registerGlobalReceiver(MessageMMVariant.TYPE, MessageMMVariant::handle);
    }
}
