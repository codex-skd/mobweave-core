// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Common contract of the clientbound packets of the library. 1.20.1 uses the classic Fabric
 * channel API ({@link ResourceLocation} channel ids plus {@link FriendlyByteBuf}), so every packet
 * exposes the channel it belongs to and writes itself into a buffer.
 */
public interface MMPacket {

    /** @return the channel id used to send this packet */
    ResourceLocation getChannel();

    /** Writes the packet body into the given buffer. */
    void write(FriendlyByteBuf buf);
}
