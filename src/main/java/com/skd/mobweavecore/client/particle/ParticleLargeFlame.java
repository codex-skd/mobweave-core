// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to NeoForge 1.21.1).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/**
 * Oversized flame particle, ported from {@code ParticleLargeFlame}.
 */
public class ParticleLargeFlame extends FlameParticle {

    public ParticleLargeFlame(ClientLevel level, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn, TextureAtlasSprite sprite) {
        super(level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, sprite);
        this.quadSize = 3f;
    }

    /**
     * Compatibility overload with the old sprite-less signature. FlameParticle now requires a
     * sprite, so the vanilla flame sprite is used.
     */
    public ParticleLargeFlame(ClientLevel level, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn) {
        this(level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, flameSprite());
    }

    /** @return the vanilla flame sprite, which is the closest equivalent of the old hard-coded sprite. */
    public static TextureAtlasSprite flameSprite() {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES)
                .getSprite(Identifier.withDefaultNamespace("flame"));
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ParticleLargeFlame(level, x, y, z, xSpeed, ySpeed, zSpeed, flameSprite());
        }
    }
}
