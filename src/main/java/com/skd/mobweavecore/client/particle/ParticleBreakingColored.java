// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.client.particle;

import com.skd.mobweavecore.mixin.ParticleAccessorMixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/**
 * Colored breaking particle, ported from {@code ParticleBreakingColored}. The color is applied on
 * top of the vanilla item breaking particle. The vanilla constructor is not public on Fabric (no
 * access widener in this mod), so a factory wrapping {@link BreakingItemParticle.Provider} is used
 * instead of subclassing; the returned particle is still the vanilla breaking-item particle.
 */
public final class ParticleBreakingColored {

    private ParticleBreakingColored() {}

    public static Particle create(ClientLevel level, double posXIn, double posYIn, double posZIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn, ItemStack stack, float r, float g, float b, RandomSource random) {
        ItemParticleOption options = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stack));
        Particle particle = new BreakingItemParticle.Provider().createParticle(options, level,
                posXIn, posYIn, posZIn, xSpeedIn, ySpeedIn, zSpeedIn, random);

        if (particle == null) {
            return null;
        }

        ((SingleQuadParticle) particle).setColor(r / 255f, g / 255f, b / 255f);
        // TODO(verify): the original used Blocks.SNOW.blockParticleGravity, removed in 1.21.
        ((ParticleAccessorMixin) particle).setGravity(0.1F);
        return particle;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return create(level, x, y, z, xSpeed, ySpeed, zSpeed,
                    new ItemStack(Items.SNOWBALL), 255f, 255f, 255f, random);
        }
    }
}
