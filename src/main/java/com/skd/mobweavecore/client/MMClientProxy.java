// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/**
 * Useful parts of the original {@code MMClientProxy}: access to the local player and level.
 * The thread listener and proxy plumbing of 1.12 are unnecessary on Fabric.
 */
public final class MMClientProxy {

    private MMClientProxy() {}

    @Nullable
    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    @Nullable
    public static ClientLevel getClientWorld() {
        return Minecraft.getInstance().level;
    }
}
