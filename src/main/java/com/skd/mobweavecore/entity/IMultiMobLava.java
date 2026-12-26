// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.entity;

import java.util.function.Predicate;

import net.minecraft.world.entity.Entity;

/** Marker interface for lava-dwelling Multi Mob entities. */
public interface IMultiMobLava {
    /** Entity selector for IMultiMobLava types. */
    Predicate<Entity> MULTIMOB_SELECTOR = entity -> entity instanceof IMultiMobLava;
}
