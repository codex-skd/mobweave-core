// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;

/**
 * NeoForge made {@code Minecraft.itemColors} public through an access transformer. Fabric has no
 * access transformer in this mod, so expose the field through a small accessor mixin.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessorMixin {

    @Accessor("itemColors")
    ItemColors getItemColors();
}
