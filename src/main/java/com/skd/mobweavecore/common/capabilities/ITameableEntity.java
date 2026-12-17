// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.common.capabilities;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.world.entity.LivingEntity;

/**
 * Minimal tameable API used by the AI goals. Phase 4 will provide the attachment based
 * implementation; for now entities implement this interface directly.
 *
 * @author Daveyx0
 */
public interface ITameableEntity {

    /** @return true if this is a tamed entity */
    boolean isTamed();

    /** @param set true/false whether this is a tamed entity */
    void setTamed(boolean set);

    /**
     * Returns the owner of this tamed entity.
     *
     * @param entity the entity that has been tamed (used to get the entity level)
     * @return the owner, or null
     */
    @Nullable
    LivingEntity getOwner(LivingEntity entity);

    /** @return the unique id of the owner */
    UUID getOwnerId();

    /** @param id the unique id of the owner */
    void setOwner(UUID id);

    /**
     * Check if the tamed entity is following its owner.
     * 0 = sit, 1 = roam, 2 = follow, 3 = attack (not used by all)
     *
     * @return the follow state
     */
    int getFollowState();

    /** @param set the follow state to apply */
    void setFollowState(int set);
}
