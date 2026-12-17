// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.SpriteContents;

/**
 * The original mod read the source image of a sprite through an accessor that NeoForge widened.
 * Fabric has no access widener in this mod, so expose the private field via a mixin accessor.
 */
@Mixin(SpriteContents.class)
public interface SpriteContentsAccessorMixin {

    @Accessor("originalImage")
    NativeImage getOriginalImage();
}
