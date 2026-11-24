package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModArmorMaterials;

//? if >=1.21.11 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
//?}

/** 磯着。単体で水中に壊したブロックの落とし物をインベントリへ入れる。 */
//? if >=1.21.11 {
/*public final class IsoWetsuitItem extends Item {

    public IsoWetsuitItem() {
        super(new Item.Properties().humanoidArmor(ModArmorMaterials.isoMaterial(), ArmorType.CHESTPLATE));
    }
}
*///?} else {
public final class IsoWetsuitItem extends ArmorItem {

    public IsoWetsuitItem() {
        super(
                //? if <1.21 {
                /*ModArmorMaterials.isoHolder().value()
                *///?} else {
                ModArmorMaterials.isoHolder()
                //?}
                , Type.CHESTPLATE,
                new Item.Properties().durability(com.kuronami.ricetomeetyou.compat.Numeric.durability(Type.CHESTPLATE, 5)));
    }
}
//?}
