// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.core;

import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;

/**
 * Extension point kept from the original mod. Capability registration no longer exists in
 * NeoForge; the data is registered as attachments by {@link MWRegistries} instead.
 */
public final class MMCapabilities {

    private MMCapabilities() {}

    public static void preInit() {
        CapabilityTameableEntity.register();
        CapabilityVariantEntity.register();
    }
}
