// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.skd.mobweavecore.mixin.SpriteContentsAccessorMixin;
import com.skd.mobweavecore.MobweaveCore;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Image helpers used to extract colours from textures, ported from
 * {@code net.daveyx0.multimob.util.ImageUtil}. Credit to the original author.
 */
public final class ImageUtil {
    private ImageUtil() {}

    /**
     * Reads an image and returns its average colour as RGBA.
     */
    public static int[] main(InputStream fileloc) throws Exception {
        ImageInputStream stream = ImageIO.createImageInputStream(fileloc);

        if (stream == null) {
            throw new IOException("Unable to read the image");
        }

        Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);

        if (!readers.hasNext()) {
            MobweaveCore.LOGGER.error("Cannot load the specified file");
            stream.close();
            return new int[] {0, 0, 0, 255};
        }

        ImageReader imageReader = readers.next();
        imageReader.setInput(stream);

        BufferedImage imageOld = imageReader.read(0);
        BufferedImage image = getScaledImage(imageOld, 8, 8);

        int[] colour = getAverageColour(image);

        try {
            stream.close();
        } catch (IOException ignored) {
            // Nothing to do here.
        }

        return colour;
    }

    public static int[] getMostCommonColour(BufferedImage image) {
        int height = image.getHeight();
        int width = image.getWidth();
        Map<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                int rgb = image.getRGB(i, j);
                int[] rgba = getRGBArr(rgb);

                if (rgba[3] != 0) {
                    map.merge(rgb, 1, Integer::sum);
                }
            }
        }

        List<Map.Entry<Integer, Integer>> list = new LinkedList<>(map.entrySet());
        list.sort(Comparator.comparingInt(Map.Entry::getValue));

        if (list.isEmpty()) {
            return new int[] {0, 0, 0, 255};
        }

        return getRGBArr(list.get(list.size() - 1).getKey());
    }

    public static int[] getAverageColour(BufferedImage image) {
        int height = image.getHeight();
        int width = image.getWidth();
        List<int[]> list = new ArrayList<>();

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                int rgb = image.getRGB(i, j);
                int[] rgba = getRGBArr(rgb);

                if (rgba[3] != 0) {
                    list.add(rgba);
                }
            }
        }

        if (!list.isEmpty()) {
            int totalRed = 0;
            int totalGreen = 0;
            int totalBlue = 0;

            for (int[] color : list) {
                totalRed += color[0];
                totalGreen += color[1];
                totalBlue += color[2];
            }

            return new int[] {totalRed / list.size(), totalGreen / list.size(), totalBlue / list.size(), 1};
        }

        return new int[] {0, 0, 0, 255};
    }

    public static int[] getRGBArr(int pixel) {
        int alpha = (pixel >> 24) & 0xff;
        int red = (pixel >> 16) & 0xff;
        int green = (pixel >> 8) & 0xff;
        int blue = pixel & 0xff;

        return new int[] {red, green, blue, alpha};
    }

    private static BufferedImage getScaledImage(BufferedImage src, int width, int height) {
        int finalWidth = width;
        int finalHeight = height;
        double factor = 1.0D;

        if (src.getWidth() > src.getHeight()) {
            factor = (double) src.getHeight() / src.getWidth();
            finalHeight = (int) (width * factor);
        } else {
            factor = (double) src.getWidth() / src.getHeight();
            finalWidth = (int) (height * factor);
        }

        if (finalWidth <= 0) {
            finalWidth = width;
        }

        if (finalHeight <= 0) {
            finalHeight = height;
        }

        BufferedImage resizedImg = new BufferedImage(finalWidth, finalHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = resizedImg.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(src, 0, 0, finalWidth, finalHeight, null);
        graphics.dispose();

        return resizedImg;
    }

    /**
     * Reads the first frame of a {@link TextureAtlasSprite} into a buffered image.
     */
    public static BufferedImage getBufferedImage(TextureAtlasSprite sprite) {
        final int iconWidth = sprite.contents().width();
        final int iconHeight = sprite.contents().height();

        if (iconWidth <= 0 || iconHeight <= 0) {
            return null;
        }

        BufferedImage bufferedImage = new BufferedImage(iconWidth, iconHeight, BufferedImage.TYPE_INT_ARGB);
        final com.mojang.blaze3d.platform.NativeImage image = ((SpriteContentsAccessorMixin) sprite.contents()).getOriginalImage();
        int[] frame = null;

        if (image != null) {
            frame = new int[iconWidth * iconHeight];

            for (int y = 0; y < iconHeight; y++) {
                for (int x = 0; x < iconWidth; x++) {
                    // 26.1 replaced NativeImage#getPixelRGBA (ABGR) with #getPixel (ARGB).
                    final int argb = image.getPixel(x, y);
                    final int a = (argb >>> 24) & 0xFF;
                    final int r = (argb >>> 16) & 0xFF;
                    final int g = (argb >>> 8) & 0xFF;
                    final int b = argb & 0xFF;
                    frame[y * iconWidth + x] = (a << 24) | (r << 16) | (g << 8) | b;
                }
            }
        }

        if (frame != null) {
            bufferedImage.setRGB(0, 0, iconWidth, iconHeight, frame, 0, iconWidth);
        }

        return bufferedImage;
    }
}
