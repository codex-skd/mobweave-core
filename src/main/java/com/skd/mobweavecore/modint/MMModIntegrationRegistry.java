// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.modint;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

/**
 * Registry of optional mod integrations. The original Dynamic Trees and Just Enough Resources
 * integrations are not ported (no 1.20.1 equivalent); this class is kept as an empty extension
 * point other mods can use.
 *
 * @author Daveyx0
 */
public final class MMModIntegrationRegistry {

    private static final Map<String, IModIntegration> INTEGRATIONS = new LinkedHashMap<>();

    private MMModIntegrationRegistry() {}

    /** Registers an integration for the given mod id, replacing any previous registration. */
    public static IModIntegration register(String modId, IModIntegration integration) {
        INTEGRATIONS.put(modId, integration);

        return integration;
    }

    @Nullable
    public static IModIntegration get(String modId) {
        return INTEGRATIONS.get(modId);
    }

    /** Initialises every registered integration. */
    public static void loadAll() {
        for (IModIntegration integration : INTEGRATIONS.values()) {
            integration.init();
        }
    }

    /** @return an unmodifiable view of the registered integrations */
    public static Map<String, IModIntegration> getIntegrations() {
        return Collections.unmodifiableMap(INTEGRATIONS);
    }
}
