package com.kuronami.ricetomeetyou.gather;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;

/** 磯着。単体で水中に壊したブロックの落とし物をインベントリへ入れる。 */
public final class IsoWetsuitItem extends ArmorItem {

    public IsoWetsuitItem() {
        super(ArmorMaterials.LEATHER, Type.CHESTPLATE,
                new Item.Properties().durability(Type.CHESTPLATE.getDurability(5)));
    }
}
