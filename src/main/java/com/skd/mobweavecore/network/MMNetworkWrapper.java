// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.network;

import org.jetbrains.annotations.Nullable;

import com.skd.mobweavecore.core.MWServer;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Small network helper that replaces the original {@code MMNetworkWrapper}. The Forge
 * {@code SimpleNetworkWrapper} and {@code PacketDistributor} are gone on Fabric; the same
 * operations are exposed on top of {@link ServerPlayNetworking} and {@link PlayerLookup}.
 */
public final class MMNetworkWrapper {

    /** Kept for API compatibility; the class only exposes static helpers. */
    public MMNetworkWrapper() {}

    public static void sendToAll(CustomPacketPayload payload) {
        if (MWServer.getCurrentServer() == null) {
            return;
        }

        for (ServerPlayer player : PlayerLookup.all(MWServer.getCurrentServer())) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.around(level, new Vec3(x, y, z), radius)) {
            if (player == excluded) {
                continue;
            }

            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToTrackingEntity(Entity entity, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
