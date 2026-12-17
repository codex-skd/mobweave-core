// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.util;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.annotation.Nullable;
import javax.imageio.ImageIO;

import com.mojang.blaze3d.platform.NativeImage;
import com.skd.mobweavecore.MobweaveCore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Util class that allows you to get RGB colours from blockstates and itemstacks.
 *
 * @author Daveyx0
 */
@OnlyIn(Dist.CLIENT)
public class ColorUtil {

    // Gets the RGB colour of a blockstate.
    public static int[] getBlockStateColor(BlockState state, @Nullable BlockPos pos, @Nullable Level level, boolean useExtendedState) {
        return getBlockStateColor(state, pos, level, Direction.UP, useExtendedState);
    }

    // Gets the RGB colour of a blockstate.
    public static int[] getBlockStateColor(BlockState state, @Nullable BlockPos pos, @Nullable Level level, Direction face, boolean useExtendedState) {
        int[] color = null;
        int colorMultiplier;
        Minecraft minecraft = Minecraft.getInstance();

        // The 1.12 "extended state" concept (IBlockState#getExtendedState) no longer exists in
        // 1.21; the flag is kept for API compatibility but has no effect.
        // 26.1 replaced BlockColors#getColor with BlockTintSource; state-only tinting is the
        // closest available equivalent (world/biome-aware tinting is no longer exposed here).
        net.minecraft.client.color.block.BlockTintSource tint = minecraft.getBlockColors().getTintSource(state, 0);
        colorMultiplier = tint != null ? tint.color(state) : -1;

        // BlockRenderDispatcher and BlockModelShaper were removed in 26.1.2; the block model
        // set now supplies the particle sprite directly.
        TextureAtlasSprite sprite = minecraft.getModelManager().getBlockStateModelSet().getParticleMaterial(state).sprite();
        String textureName = sprite != null ? sprite.contents().name().toString() : "";

        if (state.getBlock() != Blocks.AIR) {
            Color colour = new Color(colorMultiplier, true);

            if (colorMultiplier != -1 && !(colour.getRed() == colour.getGreen() && colour.getGreen() == colour.getBlue())
                    && state.getBlock() != Blocks.TALL_GRASS && state.getBlock() != Blocks.LARGE_FERN) {
                color = new int[] {colour.getRed(), colour.getGreen(), colour.getBlue()};
            } else {
                String topTextureName = "";

                // The face-quad lookup is gone; the particle sprite is the closest equivalent.
                if (sprite != null) {
                    topTextureName = sprite.contents().name().toString();
                }

                if (!topTextureName.isEmpty() && !topTextureName.equals("missingno")) {
                    color = getTextureColor(topTextureName, "block");
                } else if (!textureName.isEmpty() && !textureName.equals("missingno")) {
                    color = getTextureColor(textureName, "block");
                }
            }

            if (color == null && colorMultiplier == -1) {
                MapColor mapcolor = state.getMapColor(level, pos);

                if (mapcolor != null) {
                    Color mapColour = new Color(mapcolor.col, true);
                    color = new int[] {mapColour.getRed(), mapColour.getGreen(), mapColour.getBlue()};
                }
            }
        }

        if (isColorInvalid(color) && useExtendedState) {
            color = getBlockStateColor(state, pos, level, face, false);
        }

        return color;
    }

    // Gets the RGB colour of the item in an ItemStack. Use only on actual Items; when using Blocks try the other method.
    public static int[] getItemStackColor(ItemStack stack, Level level) {
        int[] color = null;
        Minecraft minecraft = Minecraft.getInstance();

        // ItemColors and ItemRenderer#getModel were removed in 26.1.2. The item's top model now
        // supplies a particle sprite, the closest equivalent of the old model quad; item tints
        // are no longer readable through a colour registry, so the sprite colour is used.
        int colorMultiplier = -1;
        String textureName = "";
        ItemStackRenderState renderState = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(renderState, stack, ItemDisplayContext.GROUND, level, null, 0);
        Material.Baked material = renderState.pickParticleMaterial(RandomSource.create(1L));

        if (material != null) {
            textureName = material.sprite().contents().name().toString();
        }

        if (!textureName.isEmpty() && !textureName.equals("missingno")) {
            color = getTextureColor(textureName, "item");
        }

        return color;
    }

    // Used to get the colour of any texture.
    public static int[] getTextureColor(String name, String type) {
        int[] rgb = null;

        Resource resource = getResource(name, type);

        if (resource != null) {
            try (InputStream stream = resource.open()) {
                rgb = ImageUtil.main(stream);
            } catch (Exception exception) {
                MobweaveCore.LOGGER.warn("Could not read the colour of texture {}", name, exception);
            }
        }

        return rgb;
    }

    @Nullable
    public static Resource getResource(String name, String type) {
        if (name.contains(":")) {
            String[] divided = name.split(":");

            if (divided.length > 0) {
                return ResourceLocationUtil.getResource(divided[0], "textures/" + divided[1] + ".png");
            }
        } else {
            for (String domain : ResourceLocationUtil.getResourceDomains()) {
                Resource resource = ResourceLocationUtil.getResource(domain, "textures/" + type + "/" + name + ".png");

                if (resource != null) {
                    return resource;
                }
            }
        }

        return null;
    }

    public static int[] setBrightness(int[] rgb, float brightness) {
        float newRed = rgb[0] / 255f;
        float newGreen = rgb[1] / 255f;
        float newBlue = rgb[2] / 255f;

        if (brightness < 0) {
            float newBrightness = brightness * -1;
            newBrightness = 1 - (newBrightness / 100);
            newRed = newRed * newBrightness;
            newGreen = newGreen * newBrightness;
            newBlue = newBlue * newBrightness;
        } else if (brightness > 0) {
            float newBrightness = brightness / 100;
            float tempRed = (1 - newRed) * newBrightness;
            float tempGreen = (1 - newGreen) * newBrightness;
            float tempBlue = (1 - newBlue) * newBrightness;
            newRed = newRed + tempRed;
            newGreen = newGreen + tempGreen;
            newBlue = newBlue + tempBlue;
        }

        if (newRed > 1) {
            newRed = 1;
        }
        if (newGreen > 1) {
            newGreen = 1;
        }
        if (newBlue > 1) {
            newBlue = 1;
        }

        int[] newColor = new int[3];
        newColor[0] = Math.round(newRed * 255f);
        newColor[1] = Math.round(newGreen * 255f);
        newColor[2] = Math.round(newBlue * 255f);

        return newColor;
    }

    public static int getBlockColor(Entity entity) {
        int i = Mth.floor(entity.getX());
        int j = Mth.floor(entity.getBoundingBox().minY);
        int k = Mth.floor(entity.getZ());
        Level level = entity.level();

        if (level.getBlockState(new BlockPos(i, j, k)).getBlock() == Blocks.AIR) {
            j = Mth.floor(entity.getBoundingBox().minY - 0.1);
        }

        BlockPos pos = new BlockPos(i, j, k);
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() != Blocks.AIR) {
            int[] newColor = ColorUtil.getBlockStateColor(state, pos, level, false);

            if (newColor != null) {
                Color color = new Color(newColor[0], newColor[1], newColor[2]);
                return color.hashCode();
            }
        }

        return -1;
    }

    public static BlockState getBlockState(Entity entity) {
        int i = Mth.floor(entity.getX());
        int j = Mth.floor(entity.getBoundingBox().minY);
        int k = Mth.floor(entity.getZ());
        Level level = entity.level();

        if (level.getBlockState(new BlockPos(i, j, k)).getBlock() == Blocks.AIR) {
            j = Mth.floor(entity.getBoundingBox().minY - 0.1);
        }

        BlockPos pos = new BlockPos(i, j, k);

        return level.getBlockState(pos);
    }

    @Nullable
    public static Identifier convertToGreyScale(Identifier resource) {
        Minecraft minecraft = Minecraft.getInstance();

        try {
            Resource source = minecraft.getResourceManager().getResource(resource).orElse(null);

            if (source == null) {
                return null;
            }

            BufferedImage bufferedImage;

            try (InputStream stream = source.open()) {
                bufferedImage = ImageIO.read(stream);
            }

            if (bufferedImage == null) {
                return null;
            }

            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, width, height, false);

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = bufferedImage.getRGB(x, y);
                    int alpha = (argb >>> 24) & 0xFF;
                    int red = (argb >> 16) & 0xFF;
                    int green = (argb >> 8) & 0xFF;
                    int blue = argb & 0xFF;
                    int luma = (int) (0.299 * red + 0.587 * green + 0.114 * blue);
                    nativeImage.setPixel(x, y, (alpha << 24) | (luma << 16) | (luma << 8) | luma);
                }
            }

            Identifier greyscaleTexture = Identifier.fromNamespaceAndPath(resource.getNamespace(),
                    "greyscale/" + resource.getPath());
            minecraft.getTextureManager().register(greyscaleTexture, new DynamicTexture(() -> greyscaleTexture.toString(), nativeImage));

            return greyscaleTexture;
        } catch (IOException exception) {
            MobweaveCore.LOGGER.warn("Could not create a greyscale texture for {}", resource, exception);
        }

        return null;
    }

    public static boolean isColorInvalid(int[] color) {
        return color == null || color.length == 0 || (color[0] == 0 && color[1] == 0 && color[2] == 0);
    }
}
