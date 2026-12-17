// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.message;

import java.util.UUID;

import com.skd.mobweavecore.network.MMNetworkWrapper;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Facade over the library payloads, mirroring {@code MMMessageRegistry}. Registration now happens
 * through {@link ModNetwork} on {@code RegisterPayloadHandlersEvent}.
 */
public final class MMMessageRegistry {

    /** Kept for API compatibility with the original static field. */
    public static final MMNetworkWrapper network = new MMNetworkWrapper();

    private MMMessageRegistry() {}

    public static MMNetworkWrapper getWrapper() {
        return network;
    }

    public static void sendTameableToPlayer(ServerPlayer player, Entity target, UUID ownerId, int followState) {
        MMNetworkWrapper.sendToPlayer(player, new MessageMMTameable(target.getUUID().toString(), ownerId.toString(), followState));
    }

    public static void sendTameableAround(Entity target, UUID ownerId, int followState) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        MMNetworkWrapper.sendToPlayersNear(level, null, target.getX(), target.getY(), target.getZ(), 255.0D,
                new MessageMMTameable(target.getUUID().toString(), ownerId.toString(), followState));
    }

    public static void sendVariantTracking(Entity target, int variantId) {
        MMNetworkWrapper.sendToTrackingEntity(target, new MessageMMVariant(target.getUUID().toString(), variantId));
    }

    public static void sendParticleAround(Entity target, ParticleType<?> particle, int amount) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        MMNetworkWrapper.sendToPlayersNear(level, null, (float) target.getX() + 0.5F, (float) target.getY() + 0.5F,
                (float) target.getZ() + 0.5F, 64.0D,
                new MessageMMParticle(particle, amount, (float) target.getX() + 0.5F, (float) target.getY() + 0.5F,
                        (float) target.getZ() + 0.5F, 0.0D, 0.0D, 0.0D));
    }
}
