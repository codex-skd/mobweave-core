// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.Minecraft;

/**
 * NeoForge made {@code Minecraft.itemColors} public through an access transformer. Fabric has no
 * access transformer in this mod, so expose the field through a small accessor mixin.
 *
 * <p>26.1.2 removed {@code Minecraft.itemColors} entirely (item tinting moved to the item model
 * resolver), so the accessor no longer exists; this mixin is kept as an empty placeholder for API
 * compatibility and to avoid a broken mixin declaration.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessorMixin {
}
