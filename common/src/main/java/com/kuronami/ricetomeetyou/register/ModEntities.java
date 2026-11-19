package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;

public final class ModEntities {

    public static final RegistrationProvider<EntityType<?>> ENTITY_TYPES =
            RegistrationProvider.get(Registries.ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<EntityType<RiceFish>> TUNA = ENTITY_TYPES.register("tuna",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.TUNA),
                    FishSpecies.TUNA.category())
                    .sized(0.7f, 0.4f).build("tuna"));

    public static final RegistryHolder<EntityType<RiceFish>> SHRIMP = ENTITY_TYPES.register("shrimp",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.SHRIMP),
                    FishSpecies.SHRIMP.category())
                    .sized(0.45f, 0.3f).build("shrimp"));

    public static final RegistryHolder<EntityType<RiceFish>> BONITO = ENTITY_TYPES.register("bonito",
            () -> EntityType.Builder.<RiceFish>of((type, level) -> new RiceFish(type, level, FishSpecies.BONITO),
                    FishSpecies.BONITO.category())
                    .sized(0.6f, 0.4f).build("bonito"));

    private ModEntities() {
    }

    public static void init() {
    }
}
