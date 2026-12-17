// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.network;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Registers every clientbound payload of the library and exposes the send helpers used by
 * {@link MMNetworkWrapper}. Replaces {@code MMMessageRegistry.preInit} of the original mod.
 */
public final class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MobweaveCore.MODID, "main"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private static int messageId = 0;

    private ModNetwork() {}

    /**
     * Forces the class to load during mod construction, which creates the {@link SimpleChannel}
     * before the 1.20.1 network registry is frozen.
     */
    public static void init() {
    }

    public static void register() {
        CHANNEL.messageBuilder(MessageMMParticle.class, messageId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MessageMMParticle::encode)
                .decoder(MessageMMParticle::decode)
                .consumerMainThread(MessageMMParticle::handle)
                .add();
        CHANNEL.messageBuilder(MessageMMTameable.class, messageId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MessageMMTameable::encode)
                .decoder(MessageMMTameable::decode)
                .consumerMainThread(MessageMMTameable::handle)
                .add();
        CHANNEL.messageBuilder(MessageMMVariant.class, messageId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MessageMMVariant::encode)
                .decoder(MessageMMVariant::decode)
                .consumerMainThread(MessageMMVariant::handle)
                .add();
    }

    public static void sendToAll(Object payload) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
    }

    public static void sendToPlayer(ServerPlayer player, Object payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, Object payload) {
        // Forge's TargetPoint takes the squared radius, matching the value vanilla passes to broadcast.
        CHANNEL.send(PacketDistributor.NEAR.with(
                () -> new PacketDistributor.TargetPoint(excluded, x, y, z, radius, level.dimension())), payload);
    }

    public static void sendToTrackingEntity(Entity entity, Object payload) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), payload);
    }
}
