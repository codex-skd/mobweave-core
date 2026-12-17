// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client.particle;

import com.skd.mobweavecore.core.MWRegistries;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

/**
 * Client side particle helpers, ported from {@code MMParticles}. Particle types are registered in
 * {@link MWRegistries}; the providers are bound here.
 */
public final class MMParticles {

    private static SpriteSet flameSprites;

    private MMParticles() {}

    public static void registerProviders() {
        ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
        registry.register(MWRegistries.PARTICLE_BREAKING_COLORED, new ParticleBreakingColored.Provider());
        // The provider is created once the particle atlas is available; keep the sprite set so
        // spawnParticle can create the same oversized flame outside of the particle pipeline.
        registry.register(MWRegistries.PARTICLE_LARGE_FLAME, sprites -> {
            flameSprites = sprites;
            return new ParticleLargeFlame.Provider(sprites);
        });
    }

    public static Particle spawnParticle(String name, ClientLevel level, double x, double y, double z, double xSpeed,
            double ySpeed, double zSpeed, float[] rgb) {
        Minecraft mc = Minecraft.getInstance();

        if (level == null || mc.getCameraEntity() == null || mc.particleEngine == null) {
            return null;
        }

        double dx = mc.getCameraEntity().getX() - x;
        double dy = mc.getCameraEntity().getY() - y;
        double dz = mc.getCameraEntity().getZ() - z;

        if (dx * dx + dy * dy + dz * dz > 256.0D) {
            return null;
        }

        Particle particle = null;

        if ("slime".equals(name)) {
            particle = ParticleBreakingColored.create(level, x, y, z, xSpeed, ySpeed, zSpeed,
                    new ItemStack(Items.SNOWBALL), rgb[0], rgb[1], rgb[2], level.getRandom());
        } else if ("flame".equals(name) && flameSprites != null) {
            particle = ParticleLargeFlame.create(flameSprites, level, x, y, z, xSpeed, ySpeed, zSpeed, level.getRandom());
        }

        if (particle != null) {
            mc.particleEngine.add(particle);
        }

        return particle;
    }
}
