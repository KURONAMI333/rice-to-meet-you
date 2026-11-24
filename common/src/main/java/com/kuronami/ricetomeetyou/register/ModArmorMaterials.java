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
*///?} else {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
//?}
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
    *///?} else {
    public static final RegistrationProvider<ArmorMaterial> ARMOR_MATERIALS =
            RegistrationProvider.get(Registries.ARMOR_MATERIAL, RiceToMeetYou.MODID);

    public static final RegistryHolder<ArmorMaterial> ISO =
            ARMOR_MATERIALS.register("iso", ModArmorMaterials::iso);

    private static final ResourceKey<ArmorMaterial> ISO_KEY = ResourceKey.create(
            Registries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"));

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
                        ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"))),
                0.0F,
                0.0F);
    }

    public static Holder<ArmorMaterial> isoHolder() {
        return BuiltInRegistries.ARMOR_MATERIAL.getHolderOrThrow(ISO_KEY);
    }
    //?}

    private ModArmorMaterials() {
    }

    public static void init() {
    }
}
