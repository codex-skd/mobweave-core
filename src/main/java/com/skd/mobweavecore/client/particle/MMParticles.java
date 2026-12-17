// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.client.particle;

import com.skd.mobweavecore.core.MWRegistries;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

/**
 * Client side particle helpers, ported from {@code MMParticles}. Particle types are registered in
 * {@link MWRegistries}; the providers are bound here.
 */
@OnlyIn(Dist.CLIENT)
public final class MMParticles {

    private MMParticles() {}

    public static void registerProviders(RegisterParticleProvidersEvent event) {
        event.registerSpecial(MWRegistries.PARTICLE_BREAKING_COLORED.get(), new ParticleBreakingColored.Provider());
        event.registerSpecial(MWRegistries.PARTICLE_LARGE_FLAME.get(), new ParticleLargeFlame.Provider());
    }

    @OnlyIn(Dist.CLIENT)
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
            particle = new ParticleBreakingColored(level, x, y, z, xSpeed, ySpeed, zSpeed, new ItemStack(Items.SNOWBALL),
                    rgb[0], rgb[1], rgb[2]);
        } else if ("flame".equals(name)) {
            particle = new ParticleLargeFlame(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }

        if (particle != null) {
            mc.particleEngine.add(particle);
        }

        return particle;
    }
}
