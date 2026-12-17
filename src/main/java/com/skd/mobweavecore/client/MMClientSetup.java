// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client;

import com.skd.mobweavecore.client.particle.MMParticles;
import com.skd.mobweavecore.client.renderer.MMRenderManager;

/**
 * Client-only setup, called from {@code MobweaveCoreClient} (Fabric's client entrypoint), so the
 * client classes it references never reach a dedicated server.
 *
 * <p>The original {@code MMItemModelManager} is obsolete in 1.21 (item models are declared through
 * JSON model files and the item model definition registry) and is intentionally not ported.
 * Fabric also has no built-in config screen; the translated option keys remain in the lang files
 * for a future screen, but no GUI is registered.
 */
public final class MMClientSetup {

    private MMClientSetup() {}

    public static void init() {
        MMParticles.registerProviders();
        MMRenderManager.addVariantOverlayLayers();
    }
}
