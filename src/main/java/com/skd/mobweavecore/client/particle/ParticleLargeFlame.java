// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Oversized flame particle, ported from {@code ParticleLargeFlame}.
 */
@OnlyIn(Dist.CLIENT)
public class ParticleLargeFlame extends FlameParticle {

    public ParticleLargeFlame(ClientLevel level, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn) {
        super(level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
        this.quadSize = 3f;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new ParticleLargeFlame(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
