// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.entity;

import java.util.function.Predicate;

import net.minecraft.world.entity.Entity;

/** Marker interface for aquatic Multi Mob entities. */
public interface IMultiMobWater {
    /** Entity selector for IMultiMobWater types. */
    Predicate<Entity> MULTIMOB_SELECTOR = entity -> entity instanceof IMultiMobWater;
}
