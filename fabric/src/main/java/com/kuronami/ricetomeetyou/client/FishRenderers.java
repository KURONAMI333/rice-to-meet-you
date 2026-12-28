package com.kuronami.ricetomeetyou.client;
//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}

import com.kuronami.ricetomeetyou.compat.gecko.FishGeoRenderer;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModEntities;
import java.util.Map;
import net.minecraft.world.entity.EntityType;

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

    public static void register() {
        //? if >=26.4 {
        /*ENTITIES.forEach((species, holder) ->
                FabricClientRegistrar.entityRenderer(holder, context -> FishGeoRenderer.create(context, species)));
        *///?} else {
        ENTITIES.forEach((species, holder) ->
                EntityRendererRegistry.register(holder.get(), context -> FishGeoRenderer.create(context, species)));
        //?}
    }
}
