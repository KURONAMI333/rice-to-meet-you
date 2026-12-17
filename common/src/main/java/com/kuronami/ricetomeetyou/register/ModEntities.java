package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.entity.Wagyu;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.furniture.SeatEntity;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {

    //? if >=1.21.11 {
    /*private static net.minecraft.resources.ResourceKey<EntityType<?>> key(String name) {
        return net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE,
                net.minecraft.resources.Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, name));
    }
    *///?} else {
    private static String key(String name) {
        return name;
    }
    //?}

    public static final RegistrationProvider<EntityType<?>> ENTITY_TYPES =
            RegistrationProvider.get(Registries.ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<EntityType<RiceFish>> TUNA = ENTITY_TYPES.register("tuna",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.TUNA),
                    FishSpecies.TUNA.category())
                    .sized(0.7f, 0.4f).build(key("tuna")));

    public static final RegistryHolder<EntityType<RiceFish>> SHRIMP = ENTITY_TYPES.register("shrimp",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.SHRIMP),
                    FishSpecies.SHRIMP.category())
                    .sized(0.45f, 0.3f).build(key("shrimp")));

    public static final RegistryHolder<EntityType<RiceFish>> BONITO = ENTITY_TYPES.register("bonito",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.BONITO),
                    FishSpecies.BONITO.category())
                    .sized(0.6f, 0.4f).build(key("bonito")));

    public static final RegistryHolder<EntityType<RiceFish>> SEA_BREAM = ENTITY_TYPES.register("sea_bream",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.SEA_BREAM),
                    FishSpecies.SEA_BREAM.category())
                    .sized(0.6f, 0.4f).build(key("sea_bream")));

    public static final RegistryHolder<EntityType<RiceFish>> MACKEREL = ENTITY_TYPES.register("mackerel",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.MACKEREL),
                    FishSpecies.MACKEREL.category())
                    .sized(0.5f, 0.35f).build(key("mackerel")));

    public static final RegistryHolder<EntityType<RiceFish>> YELLOWTAIL = ENTITY_TYPES.register("yellowtail",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.YELLOWTAIL),
                    FishSpecies.YELLOWTAIL.category())
                    .sized(0.7f, 0.4f).build(key("yellowtail")));

    public static final RegistryHolder<EntityType<RiceFish>> OCTOPUS = ENTITY_TYPES.register("octopus",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.OCTOPUS),
                    FishSpecies.OCTOPUS.category())
                    .sized(0.6f, 0.45f).build(key("octopus")));

    public static final RegistryHolder<EntityType<RiceFish>> EEL = ENTITY_TYPES.register("eel",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.EEL),
                    FishSpecies.EEL.category())
                    .sized(0.7f, 0.3f).build(key("eel")));

    public static final RegistryHolder<EntityType<Wagyu>> WAGYU = ENTITY_TYPES.register("wagyu",
            () -> EntityType.Builder.<Wagyu>of(Wagyu::new, net.minecraft.world.entity.MobCategory.CREATURE)
                    .sized(0.9f, 1.4f).build(key("wagyu")));

    public static final RegistryHolder<EntityType<SeatEntity>> SEAT = ENTITY_TYPES.register("seat",
            () -> EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(0.001f, 0.001f).noSave().build(key("seat")));

    public static final RegistryHolder<EntityType<com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity>> THROWN_HARPOON =
            ENTITY_TYPES.register("thrown_harpoon",
                    () -> EntityType.Builder.<com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity>of(
                            com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20)
                            .build(key("thrown_harpoon")));

    private ModEntities() {
    }

    public static void init() {
    }
}
