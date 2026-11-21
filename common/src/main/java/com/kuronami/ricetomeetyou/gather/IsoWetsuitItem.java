package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModArmorMaterials;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** 磯着。単体で水中に壊したブロックの落とし物をインベントリへ入れる。 */
public final class IsoWetsuitItem extends ArmorItem {

    public IsoWetsuitItem() {
        super(ModArmorMaterials.isoHolder(), Type.CHESTPLATE,
                new Item.Properties().durability(Type.CHESTPLATE.getDurability(5)));
    }
}
