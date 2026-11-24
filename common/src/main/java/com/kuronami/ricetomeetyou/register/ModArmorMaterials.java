package com.kuronami.ricetomeetyou.register;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
*///?} else if >=1.21 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
//?} else {
/*import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
*///?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {

    //? if >=1.21.11 {
    /*private static final ResourceKey<EquipmentAsset> ISO_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"));

    private static final ArmorMaterial ISO = new ArmorMaterial(
            5,
            Map.of(ArmorType.BOOTS, 1, ArmorType.LEGGINGS, 2, ArmorType.CHESTPLATE, 3,
                    ArmorType.HELMET, 1, ArmorType.BODY, 3),
            15,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            net.minecraft.tags.TagKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "repairs_iso_armor")),
            ISO_ASSET);

    public static ArmorMaterial isoMaterial() {
        return ISO;
    }
    *///?} else if >=1.21 {
    public static final RegistrationProvider<ArmorMaterial> ARMOR_MATERIALS =
            RegistrationProvider.get(Registries.ARMOR_MATERIAL, RiceToMeetYou.MODID);

    public static final RegistryHolder<ArmorMaterial> ISO =
            ARMOR_MATERIALS.register("iso", ModArmorMaterials::iso);

    private static final ResourceKey<ArmorMaterial> ISO_KEY = ResourceKey.create(
            Registries.ARMOR_MATERIAL, com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "iso"));

    private static ArmorMaterial iso() {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 1);
        defense.put(ArmorItem.Type.LEGGINGS, 2);
        defense.put(ArmorItem.Type.CHESTPLATE, 3);
        defense.put(ArmorItem.Type.HELMET, 1);
        defense.put(ArmorItem.Type.BODY, 3);
        return new ArmorMaterial(
                defense,
                15,
                SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(Items.LEATHER),
                List.of(new ArmorMaterial.Layer(
                        com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "iso"))),
                0.0F,
                0.0F);
    }

    public static Holder<ArmorMaterial> isoHolder() {
        return BuiltInRegistries.ARMOR_MATERIAL.getHolderOrThrow(ISO_KEY);
    }
    //?} else {
    /*private static final ArmorMaterial ISO = new ArmorMaterial() {
        private final Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);

        {
            defense.put(ArmorItem.Type.BOOTS, 1);
            defense.put(ArmorItem.Type.LEGGINGS, 2);
            defense.put(ArmorItem.Type.CHESTPLATE, 3);
            defense.put(ArmorItem.Type.HELMET, 1);
        }

        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 13;
                case LEGGINGS -> 22;
                case CHESTPLATE -> 25;
                default -> 11;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return defense.getOrDefault(type, 1);
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public net.minecraft.sounds.SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.LEATHER);
        }

        @Override
        public String getName() {
            return RiceToMeetYou.MODID + ":iso";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    public static Holder<ArmorMaterial> isoHolder() {
        return Holder.direct(ISO);
    }
    *///?}

    private ModArmorMaterials() {
    }

    public static void init() {
    }
}
