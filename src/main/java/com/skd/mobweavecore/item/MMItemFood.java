// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * Base food item of the library. The food data is an immutable {@link FoodProperties} built with
 * {@link FoodProperties.Builder} and attached to the {@link Item.Properties}.
 *
 * @author Daveyx0
 */
public class MMItemFood extends Item {

    private final boolean wolfFood;

    public MMItemFood(Item.Properties properties, int amount, float saturation, boolean isWolfFood) {
        super(properties.food(buildFood(amount, saturation, isWolfFood)));
        this.wolfFood = isWolfFood;
    }

    /**
     * Builds the food data of the item. 1.21 has no wolf-food flag on {@link FoodProperties}: wolves
     * recognise their food through the {@code minecraft:wolf_food} item tag.
     */
    public static FoodProperties buildFood(int amount, float saturation, boolean isWolfFood) {
        return new FoodProperties.Builder()
                .nutrition(amount)
                .saturationModifier(saturation)
                .build();
    }

    /** @return whether the original item flagged this food as edible by wolves */
    public boolean isWolfFood() {
        return this.wolfFood;
    }
}
