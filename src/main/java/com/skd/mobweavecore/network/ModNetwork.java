// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.network;

import javax.annotation.Nullable;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.message.MessageMMParticle;
import com.skd.mobweavecore.message.MessageMMTameable;
import com.skd.mobweavecore.message.MessageMMVariant;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * Registers every clientbound payload of the library and exposes the send helpers used by
 * {@link MMNetworkWrapper}. Replaces {@code MMMessageRegistry.preInit} of the original mod.
 */
public final class ModNetwork {

    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(MessageMMParticle.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> msg.write(buf))
                .decoder(MessageMMParticle::new)
                .consumerMainThread(MessageMMParticle::handle)
                .add();
        CHANNEL.messageBuilder(MessageMMTameable.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> msg.write(buf))
                .decoder(MessageMMTameable::new)
                .consumerMainThread(MessageMMTameable::handle)
                .add();
        CHANNEL.messageBuilder(MessageMMVariant.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> msg.write(buf))
                .decoder(MessageMMVariant::new)
                .consumerMainThread(MessageMMVariant::handle)
                .add();
    }

    public static void sendToAll(CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.ALL.noArg());
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, CustomPacketPayload payload) {
        // Forge's TargetPoint takes the squared radius, matching the value vanilla passes to broadcast.
        CHANNEL.send(payload, PacketDistributor.NEAR.with(
                new PacketDistributor.TargetPoint(excluded, x, y, z, radius, level.dimension())));
    }

    public static void sendToTrackingEntity(Entity entity, CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
    }
}
