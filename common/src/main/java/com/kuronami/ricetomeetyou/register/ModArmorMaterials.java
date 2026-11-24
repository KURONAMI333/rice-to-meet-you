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
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {

    public static final RegistrationProvider<ArmorMaterial> ARMOR_MATERIALS =
            RegistrationProvider.get(Registries.ARMOR_MATERIAL, RiceToMeetYou.MODID);

    public static final RegistryHolder<ArmorMaterial> ISO =
            ARMOR_MATERIALS.register("iso", ModArmorMaterials::iso);

    private static final ResourceKey<ArmorMaterial> ISO_KEY = ResourceKey.create(
            //? if >=1.21.11 {
            /*Registries.ARMOR_MATERIAL, Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"));
            *///?} else {
            Registries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"));
            //?}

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
                        //? if >=1.21.11 {
                        /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"))),
                        *///?} else {
                        ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso"))),
                        //?}
                0.0F,
                0.0F);
    }

    public static Holder<ArmorMaterial> isoHolder() {
        return BuiltInRegistries.ARMOR_MATERIAL.getHolderOrThrow(ISO_KEY);
    }

    private ModArmorMaterials() {
    }

    public static void init() {
    }
}
