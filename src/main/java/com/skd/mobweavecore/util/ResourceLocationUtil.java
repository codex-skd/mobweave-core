// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.util;

import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;

import com.skd.mobweavecore.MobweaveCore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Resource helpers for the client side, ported from
 * {@code net.daveyx0.multimob.util.ResourceLocationUtil}.
 */
public final class ResourceLocationUtil {
    private ResourceLocationUtil() {}

    @Nullable
    public static Resource getResource(String domain, String path) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft == null) {
            return null;
        }

        try {
            ResourceManager manager = minecraft.getResourceManager();
            Optional<Resource> resource = manager.getResource(ResourceLocation.fromNamespaceAndPath(domain, path));

            return resource.orElse(null);
        } catch (Exception exception) {
            return null;
        }
    }

    /** Logs every line of a resource; only useful while investigating resource layouts. */
    public static void getModResourceLines(String domain, String path) {
        Resource resource = getResource(domain, path);

        if (resource == null) {
            return;
        }

        try (InputStream stream = resource.open();
                java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(stream))) {
            String line;

            while ((line = reader.readLine()) != null) {
                MobweaveCore.LOGGER.info(line);
            }
        } catch (IOException exception) {
            MobweaveCore.LOGGER.warn("Could not read resource {}:{}", domain, path, exception);
        }
    }

    /** @return every resource namespace known to the client */
    public static Set<String> getResourceDomains() {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft == null) {
            return Set.of();
        }

        return minecraft.getResourceManager().getNamespaces();
    }
}
