// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.network;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Small network helper that replaces the original {@code MMNetworkWrapper}. The Slimeknights
 * wrapper around {@code SimpleNetworkWrapper} is gone in 1.21; the same operations are exposed
 * on top of the Forge {@code SimpleChannel} in {@link ModNetwork}.
 */
public final class MMNetworkWrapper {

    /** Kept for API compatibility; the class only exposes static helpers. */
    public MMNetworkWrapper() {}

    public static void sendToAll(CustomPacketPayload payload) {
        ModNetwork.sendToAll(payload);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ModNetwork.sendToPlayer(player, payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, CustomPacketPayload payload) {
        ModNetwork.sendToPlayersNear(level, excluded, x, y, z, radius, payload);
    }

    public static void sendToTrackingEntity(Entity entity, CustomPacketPayload payload) {
        ModNetwork.sendToTrackingEntity(entity, payload);
    }
}
