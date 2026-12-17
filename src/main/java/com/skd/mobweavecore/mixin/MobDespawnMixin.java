// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.20.1).
package com.skd.mobweavecore.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;

import net.minecraft.world.entity.Mob;

/**
 * Fabric has no {@code MobDespawnEvent}. NeoForge used it to deny despawning for tamed mobs, so we
 * cancel vanilla's despawn pass for those entities instead. This is the smallest hook that keeps
 * the original behaviour without changing the entity classes of consumer mods.
 */
@Mixin(Mob.class)
public abstract class MobDespawnMixin {

    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void mobweaveCore$keepTamedMobs(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;

        if (CapabilityTameableEntity.isTameableEntity(mob)) {
            TameableEntityHandler data = CapabilityTameableEntity.getCapabilityOrNull(mob);

            if (data != null && data.isTamed()) {
                ci.cancel();
            }
        }
    }
}
