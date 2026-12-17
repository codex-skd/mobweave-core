// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.network;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Small network helper that replaces the original {@code MMNetworkWrapper}. The Slimeknights
 * wrapper around {@code SimpleNetworkWrapper} is gone; the same operations are exposed on top
 * of the Forge {@code SimpleChannel} in {@link ModNetwork}.
 */
public final class MMNetworkWrapper {

    /** Kept for API compatibility; the class only exposes static helpers. */
    public MMNetworkWrapper() {}

    public static void sendToAll(Object payload) {
        ModNetwork.sendToAll(payload);
    }

    public static void sendToPlayer(ServerPlayer player, Object payload) {
        ModNetwork.sendToPlayer(player, payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
            double radius, Object payload) {
        ModNetwork.sendToPlayersNear(level, excluded, x, y, z, radius, payload);
    }

    public static void sendToTrackingEntity(Entity entity, Object payload) {
        ModNetwork.sendToTrackingEntity(entity, payload);
    }
}
