// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.core;

import java.util.function.Supplier;

import net.minecraft.resources.Identifier;

/**
 * Tiny replacement for the NeoForge {@code DeferredHolder}/{@code DeferredItem} wrappers.
 * Registrations are eager on Fabric, so the holder just exposes the registered value together with
 * its id; {@link #get()} keeps the supplier-style access used by consumer mods.
 */
public final class RegistryHolder<T> implements Supplier<T> {

    private final Identifier id;
    private final T value;

    public RegistryHolder(Identifier id, T value) {
        this.id = id;
        this.value = value;
    }

    /** @return the registered value */
    @Override
    public T get() {
        return this.value;
    }

    /** @return the registry id of the value */
    public Identifier getId() {
        return this.id;
    }
}
