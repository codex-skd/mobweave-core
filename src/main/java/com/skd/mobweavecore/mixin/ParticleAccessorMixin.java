// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.particle.Particle;

/**
 * NeoForge made {@code Particle.gravity} public via an access transformer. Fabric has no access
 * widener in this mod, so expose it through an accessor mixin for the custom colored particle.
 */
@Mixin(Particle.class)
public interface ParticleAccessorMixin {

    @Accessor("gravity")
    void setGravity(float gravity);
}
