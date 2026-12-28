package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.gecko.FishGeoRenderer;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModEntities;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
//? if <26.4 {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

public final class FishRenderers {

    private static final Map<FishSpecies, RegistryHolder<EntityType<RiceFish>>> ENTITIES = Map.of(
            FishSpecies.TUNA, ModEntities.TUNA,
            FishSpecies.SHRIMP, ModEntities.SHRIMP,
            FishSpecies.BONITO, ModEntities.BONITO,
            FishSpecies.SEA_BREAM, ModEntities.SEA_BREAM,
            FishSpecies.MACKEREL, ModEntities.MACKEREL,
            FishSpecies.YELLOWTAIL, ModEntities.YELLOWTAIL,
            FishSpecies.OCTOPUS, ModEntities.OCTOPUS,
            FishSpecies.EEL, ModEntities.EEL);

    private FishRenderers() {
    }

    //? if >=26.4 {
    /*public static void register() {
        ENTITIES.forEach((species, holder) ->
                NeoForgeClientRegistrar.entityRenderer(holder, context -> FishGeoRenderer.create(context, species)));
    }
    *///?} else {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        ENTITIES.forEach((species, holder) ->
                event.registerEntityRenderer(holder.get(), context -> FishGeoRenderer.create(context, species)));
    }
    //?}
}
