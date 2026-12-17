// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.client;

import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client entrypoint. Replaces the client-side half of the old {@code MMClientSetup}: particles,
 * the variant overlay render layer and the clientbound payload handlers.
 *
 * <p>1.20.1 uses the classic Fabric channel API, so the packets are decoded from the incoming
 * buffer and handled on the client thread.
 */
public class MobweaveCoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MMClientSetup.init();

        ClientPlayNetworking.registerGlobalReceiver(MessageMMParticle.CHANNEL, (client, handler, buf, responseSender) -> {
            MessageMMParticle message = new MessageMMParticle(buf);
            client.execute(() -> MessageMMParticle.handle(message, client));
        });

        ClientPlayNetworking.registerGlobalReceiver(MessageMMTameable.CHANNEL, (client, handler, buf, responseSender) -> {
            MessageMMTameable message = new MessageMMTameable(buf);
            client.execute(() -> MessageMMTameable.handle(message, client));
        });

        ClientPlayNetworking.registerGlobalReceiver(MessageMMVariant.CHANNEL, (client, handler, buf, responseSender) -> {
            MessageMMVariant message = new MessageMMVariant(buf);
            client.execute(() -> MessageMMVariant.handle(message, client));
        });
    }
}
