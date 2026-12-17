// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.util;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * Block state and position helpers for tags, ported from
 * {@code net.daveyx0.multimob.util.NBTUtil}.
 */
public final class NBTUtil {
    private NBTUtil() {}

    /** Writes a block position to a tag, splitting the key into X/Y/Z entries. */
    public static void setBlockPosToNBT(BlockPos pos, String key, CompoundTag compound) {
        compound.putInt(key + "X", pos.getX());
        compound.putInt(key + "Y", pos.getY());
        compound.putInt(key + "Z", pos.getZ());
    }

    /** Reads back a block position written with {@link #setBlockPosToNBT}. */
    public static BlockPos getBlockPosFromNBT(String key, CompoundTag compound) {
        int x = compound.getIntOr(key + "X", 0);
        int y = compound.getIntOr(key + "Y", 0);
        int z = compound.getIntOr(key + "Z", 0);

        return new BlockPos(x, y, z);
    }
}
