// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.network;

/**
 * Networking setup of the library. 1.20.1 Fabric uses the classic channel API, where the channel
 * id lives on each packet and no S2C payload type needs to be registered; client receivers are
 * registered by {@code MobweaveCoreClient}. The methods are kept so the entrypoint stays the same.
 */
public final class ModNetwork {

    private ModNetwork() {}

    public static void registerPayloads() {
        // No payload type registration exists in the 1.20.1 Fabric networking API.
    }

    /** The library only sends clientbound payloads, so there are no server receivers to wire. */
    public static void registerServerReceivers() {
    }
}
