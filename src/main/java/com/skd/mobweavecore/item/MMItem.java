// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 1.20.1).
package com.skd.mobweavecore.item;

import net.minecraft.world.item.Item;

/**
 * Base item of the library. In 1.20.1 the registry name and creative tab are supplied through the
 * {@link Item.Properties} and the deferred item registration.
 *
 * @author Daveyx0
 */
public class MMItem extends Item {

    public MMItem(Item.Properties properties) {
        super(properties);
    }
}
