// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Colored breaking particle, ported from {@code ParticleBreakingColored}. The color is applied on
 * top of the vanilla item breaking particle.
 */
@OnlyIn(Dist.CLIENT)
public class ParticleBreakingColored extends BreakingItemParticle {

    public ParticleBreakingColored(ClientLevel level, double posXIn, double posYIn, double posZIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn, ItemStack stack, float r, float g, float b) {
        // Forge does not open the package-private velocity constructor of BreakingItemParticle;
        // the protected base constructor plus the inherited velocity fields give the same result.
        super(level, posXIn, posYIn, posZIn, stack);
        this.xd = xSpeedIn;
        this.yd = ySpeedIn;
        this.zd = zSpeedIn;
        this.setColor(r / 255f, g / 255f, b / 255f);
        // TODO(verify): the original used Blocks.SNOW.blockParticleGravity, removed in 1.20.1.
        this.gravity = 0.1F;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new ParticleBreakingColored(level, x, y, z, xSpeed, ySpeed, zSpeed,
                    new ItemStack(Items.SNOWBALL), 255f, 255f, 255f);
        }
    }
}
