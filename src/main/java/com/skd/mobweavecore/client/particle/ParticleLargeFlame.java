// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Oversized flame particle, ported from {@code ParticleLargeFlame}.
 *
 * <p>Forge does not open the package-private {@code FlameParticle} constructor, so this class
 * extends {@link RisingParticle} and reproduces the four FlameParticle overrides verbatim.
 */
@OnlyIn(Dist.CLIENT)
public class ParticleLargeFlame extends RisingParticle {

    public ParticleLargeFlame(ClientLevel level, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn) {
        super(level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
        this.quadSize = 3f;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void move(double xDelta, double yDelta, double zDelta) {
        this.setBoundingBox(this.getBoundingBox().move(xDelta, yDelta, zDelta));
        this.setLocationFromBoundingbox();
    }

    @Override
    public float getQuadSize(float partialTick) {
        float f = ((float) this.age + partialTick) / (float) this.lifetime;
        return this.quadSize * (1.0F - f * f * 0.5F);
    }

    @Override
    public int getLightColor(float partialTick) {
        float f = ((float) this.age + partialTick) / (float) this.lifetime;
        f = Mth.clamp(f, 0.0F, 1.0F);
        int i = super.getLightColor(partialTick);
        int j = i & 255;
        int k = i >> 16 & 255;
        j += (int) (f * 15.0F * 16.0F);

        if (j > 240) {
            j = 240;
        }

        return j | k << 16;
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
