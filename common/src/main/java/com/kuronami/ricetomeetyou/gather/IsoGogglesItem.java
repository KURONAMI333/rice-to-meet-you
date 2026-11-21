package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModArmorMaterials;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** 磯メガネ。単体で水中の貝・ウニのブロックが見える。 */
public final class IsoGogglesItem extends ArmorItem {

    public IsoGogglesItem() {
        super(ModArmorMaterials.isoHolder(), Type.HELMET,
                new Item.Properties().durability(Type.HELMET.getDurability(5)));
    }
}
