package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModArmorMaterials;

//? if >=1.21.11 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
//?}

/** 磯メガネ。単体で水中の貝・ウニのブロックが見える。 */
//? if >=1.21.11 {
/*public final class IsoGogglesItem extends Item {

    public IsoGogglesItem() {
        super(new Item.Properties().humanoidArmor(ModArmorMaterials.isoMaterial(), ArmorType.HELMET));
    }
}
*///?} else {
public final class IsoGogglesItem extends ArmorItem {

    public IsoGogglesItem() {
        super(
                //? if <1.21 {
                /*ModArmorMaterials.isoHolder().value()
                *///?} else {
                ModArmorMaterials.isoHolder()
                //?}
                , Type.HELMET,
                new Item.Properties().durability(com.kuronami.ricetomeetyou.compat.Numeric.durability(Type.HELMET, 5)));
    }
}
//?}
