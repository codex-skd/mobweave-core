// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * Oversized flame particle, ported from {@code ParticleLargeFlame}. The vanilla constructor is not
 * public on Fabric (no access widener in this mod), so a factory wrapping
 * {@link FlameParticle.Provider} is used instead of subclassing; the sprite set supplied by Fabric
 * for the particle type is passed straight through.
 */
public final class ParticleLargeFlame {

    private ParticleLargeFlame() {}

    public static Particle create(SpriteSet sprites, ClientLevel level, double xCoordIn, double yCoordIn, double zCoordIn,
            double xSpeedIn, double ySpeedIn, double zSpeedIn, RandomSource random) {
        Particle particle = new FlameParticle.Provider(sprites).createParticle(ParticleTypes.FLAME, level,
                xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, random);

        if (particle != null) {
            particle.scale(3f);
        }

        return particle;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return create(this.sprites, level, x, y, z, xSpeed, ySpeed, zSpeed, random);
        }
    }
}
