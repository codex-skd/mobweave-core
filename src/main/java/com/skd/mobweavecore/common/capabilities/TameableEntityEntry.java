// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.21.1).
package com.skd.mobweavecore.common.capabilities;

import net.minecraft.world.item.Item;

/**
 * Registry entry describing how an entity type can be tamed and healed.
 *
 * @author Daveyx0
 */
public class TameableEntityEntry {

    Item[] itemsUsedToTame = null;
    Item[] itemsUsedToHeal = null;
    float tamedNewHealth = 20f;
    int chanceToTame = 100;
    boolean canBeTamedWithItem = true;

    public TameableEntityEntry(Item[] tameItems, Item[] healItems, float newHealth, int tameChance, boolean conventionalTame) {
        this.itemsUsedToTame = tameItems;
        this.itemsUsedToHeal = healItems;
        this.tamedNewHealth = newHealth;
        this.chanceToTame = tameChance;
        this.canBeTamedWithItem = conventionalTame;
    }

    public Item[] getTameItems() {
        return this.itemsUsedToTame;
    }

    public Item[] getHealItems() {
        return this.itemsUsedToHeal;
    }

    public float getTamedHealth() {
        return this.tamedNewHealth;
    }

    public int getTameChance() {
        return this.chanceToTame;
    }

    public boolean getCanBeTamedWithItem() {
        return this.canBeTamedWithItem;
    }
}
