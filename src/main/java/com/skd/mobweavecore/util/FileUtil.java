// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Dumps registry contents to text files, ported from {@code net.daveyx0.multimob.util.FileUtil}.
 * Used by mods to find out which names they can use in the spawn configuration.
 */
public final class FileUtil {
    private FileUtil() {}

    public static void createTextFilesForModInfo(File directory) throws IOException {
        if (!directory.exists()) {
            directory.mkdirs();
        }

        listResourcesForRegistry(directory, "allEntities", BuiltInRegistries.ENTITY_TYPE.keySet());
        listResourcesForRegistry(directory, "allItems", BuiltInRegistries.ITEM.keySet());
        listResourcesForRegistry(directory, "allBlocks", BuiltInRegistries.BLOCK.keySet());
        listResourcesForRegistry(directory, "allPotions", BuiltInRegistries.POTION.keySet());
        listBlockStateResources(directory, "allBlockStates");
        listStructureResources(directory, "allVanillaStructures");

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

        if (server != null) {
            var biomes = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
            listResourcesForRegistry(directory, "allBiomes", new java.util.HashSet<>(biomes.keySet()));
            listResourcesForRegistry(directory, "allBiomeTypes", biomes.getTagNames().map(tag -> tag.location()).collect(java.util.stream.Collectors.toSet()));
        }
    }

    public static void listResourcesForRegistry(File directory, String fileName, java.util.Set<ResourceLocation> registry) throws IOException {
        List<String> lines = new ArrayList<>();

        for (ResourceLocation location : registry) {
            lines.add(location.toString());
        }

        createTextFile(directory, fileName, lines);
    }

    public static void listResourcesForRegistry(File directory, String fileName, List<ResourceLocation> registry) throws IOException {
        List<String> lines = new ArrayList<>();

        for (ResourceLocation location : registry) {
            lines.add(location.toString());
        }

        createTextFile(directory, fileName, lines);
    }

    public static void listBlockStateResources(File directory, String fileName) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Block block : BuiltInRegistries.BLOCK) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                lines.add(state.toString());
            }
        }

        createTextFile(directory, fileName, lines);
    }

    public static void listStructureResources(File directory, String fileName) throws IOException {
        List<String> lines = List.of(
                "stronghold",
                "mansion",
                "monument",
                "village",
                "mineshaft",
                "temple",
                "fortress",
                "endcity");

        createTextFile(directory, fileName, lines);
    }

    public static void createTextFile(File directory, String fileName, List<String> lines) throws IOException {
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File textFile = new File(directory, fileName + ".txt");

        if (textFile.exists()) {
            Files.deleteIfExists(textFile.toPath());
        }

        FileUtils.writeLines(textFile, lines);
    }
}
