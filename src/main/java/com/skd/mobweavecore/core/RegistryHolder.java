// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.core;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

/**
 * Tiny replacement for the NeoForge {@code DeferredHolder}/{@code DeferredItem} wrappers.
 * Registrations are eager on Fabric, so the holder just exposes the registered value together with
 * its id; {@link #get()} keeps the supplier-style access used by consumer mods.
 */
public final class RegistryHolder<T> implements Supplier<T> {

    private final ResourceLocation id;
    private final T value;

    public RegistryHolder(ResourceLocation id, T value) {
        this.id = id;
        this.value = value;
    }

    /** @return the registered value */
    @Override
    public T get() {
        return this.value;
    }

    /** @return the registry id of the value */
    public ResourceLocation getId() {
        return this.id;
    }
}
