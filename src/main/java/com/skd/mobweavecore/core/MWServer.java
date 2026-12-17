// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.core;

import org.jetbrains.annotations.Nullable;

import net.minecraft.server.MinecraftServer;

/**
 * Holds the currently running server. NeoForge exposed this through {@code ServerLifecycleHooks};
 * Fabric has no equivalent, so {@link MobweaveCore} captures it on SERVER_STARTING/SERVER_STOPPED.
 */
public final class MWServer {

    @Nullable
    private static MinecraftServer currentServer;

    private MWServer() {}

    public static void setCurrentServer(@Nullable MinecraftServer server) {
        currentServer = server;
    }

    /** @return the current server, or null when no server is running */
    @Nullable
    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }
}
