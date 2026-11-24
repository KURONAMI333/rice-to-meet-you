package com.kuronami.ricetomeetyou.gather;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は DiggerItem の Tier が属性を持つ。
*///?}
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
//? if >=1.21.11 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
*///?} else {
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
//?}
import net.minecraft.world.level.block.Block;

/**
 * 磯ノミ（DESIGN 4.2.2「貝・ウニと素潜り」）。貝・ウニのブロックの適正ツールで、ほぼ一撃。
 * ツルハシ・素手でも獲れるが遅い。耐久は鉄のツルハシ程度（250）。
 * 付くエンチャントは効率強化と耐久力だけ（アイテムタグ enchantable/mining・durability で決まる）。
 */
//? if >=1.21.11 {
/*public final class IsoChiselItem extends Item {

    private static final ToolMaterial MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 12.0F, 1.0F, 14,
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(
                            com.kuronami.ricetomeetyou.RiceToMeetYou.MODID, "repairs_iso_chisel")));

    public IsoChiselItem(Item.Properties properties) {
        super(MATERIAL.applyToolProperties(properties, ShellfishTags.SHELLFISH, 1.0F, -2.8F, 0.0F));
    }
}
*///?} else {
public final class IsoChiselItem extends DiggerItem {

    private static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 250;
        }

        @Override
        public float getSpeed() {
            return 12.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_IRON_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 14;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.IRON_INGOT);
        }
    };

    public IsoChiselItem(Item.Properties properties) {
        //? if >=1.21 {
        super(TIER, ShellfishTags.SHELLFISH,
                properties.component(DataComponents.ATTRIBUTE_MODIFIERS, createAttributes(TIER, 1.0F, -2.8F)));
        //?} else {
        /*// 1.20.1 の DiggerItem は Tier から属性を組むため、Properties 側の差し替えは不要。
        super(TIER, ShellfishTags.SHELLFISH, properties);
        *///?}
    }
}
//?}
