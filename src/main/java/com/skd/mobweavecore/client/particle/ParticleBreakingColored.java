// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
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
            double ySpeedIn, double zSpeedIn, TextureAtlasSprite sprite, float r, float g, float b) {
        super(level, posXIn, posYIn, posZIn, sprite);
        this.xd = xSpeedIn;
        this.yd = ySpeedIn;
        this.zd = zSpeedIn;
        this.setColor(r / 255f, g / 255f, b / 255f);
        // TODO(verify): the original used Blocks.SNOW.blockParticleGravity, removed in 1.21.
        this.gravity = 0.1F;
    }

    /**
     * Compatibility overload with the old ItemStack argument. 26.1.2 breaking particles take a
     * sprite directly, so the sprite is resolved from the stack's top item model.
     */
    public ParticleBreakingColored(ClientLevel level, double posXIn, double posYIn, double posZIn, double xSpeedIn,
            double ySpeedIn, double zSpeedIn, ItemStack stack, float r, float g, float b) {
        this(level, posXIn, posYIn, posZIn, xSpeedIn, ySpeedIn, zSpeedIn,
                spriteFor(stack, level, RandomSource.create()), r, g, b);
    }

    /** Resolves the particle sprite of an item the same way the vanilla breaking-item provider does. */
    public static TextureAtlasSprite spriteFor(ItemStack stack, ClientLevel level, RandomSource random) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStackRenderState renderState = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(renderState, stack, ItemDisplayContext.GROUND, level, null, 0);
        Material.Baked material = renderState.pickParticleMaterial(random);
        return material != null ? material.sprite() : minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS).missingSprite();
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ParticleBreakingColored(level, x, y, z, xSpeed, ySpeed, zSpeed,
                    spriteFor(new ItemStack(Items.SNOWBALL), level, random), 255f, 255f, 255f);
        }
    }
}
