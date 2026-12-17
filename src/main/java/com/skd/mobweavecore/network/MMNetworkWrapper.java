// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.network;

import org.jetbrains.annotations.Nullable;

import com.skd.mobweavecore.core.MWServer;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Small network helper that replaces the original {@code MMNetworkWrapper}. The Forge
 * {@code SimpleNetworkWrapper} and {@code PacketDistributor} are gone on Fabric; the same
 * operations are exposed on top of {@link ServerPlayNetworking} and {@link PlayerLookup}.
 *
 * <p>1.20.1 uses the classic Fabric channel API: the packet writes itself into a
 * {@link FriendlyByteBuf} that is sent with the channel id exposed by {@link MMPacket}.
 */
public final class MMNetworkWrapper {

    /** Kept for API compatibility; the class only exposes static helpers. */
    public MMNetworkWrapper() {}

    public static void sendToAll(MMPacket payload) {
        if (MWServer.getCurrentServer() == null) {
            return;
        }

        for (ServerPlayer player : PlayerLookup.all(MWServer.getCurrentServer())) {
            send(player, payload);
        }
    }

    public static void sendToPlayer(ServerPlayer player, MMPacket payload) {
        send(player, payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, MMPacket payload) {
        for (ServerPlayer player : PlayerLookup.around(level, new Vec3(x, y, z), radius)) {
            if (player == excluded) {
                continue;
            }

            send(player, payload);
        }
    }

    public static void sendToTrackingEntity(Entity entity, MMPacket payload) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            send(player, payload);
        }
    }

    private static void send(ServerPlayer player, MMPacket payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ServerPlayNetworking.send(player, payload.getChannel(), buf);
    }
}
