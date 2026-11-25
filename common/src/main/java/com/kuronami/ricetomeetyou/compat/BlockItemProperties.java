package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.item.Item;

/** Properties for block items. 26.3 defaults block items to the item description prefix,
 * so the block prefix has to be requested explicitly to keep the existing translation keys. */
public final class BlockItemProperties {

    private BlockItemProperties() {
    }

    public static Item.Properties of() {
        //? if >=1.21.11 {
        /*return new Item.Properties().useBlockDescriptionPrefix();
        *///?} else {
        return new Item.Properties();
        //?}
    }
}
