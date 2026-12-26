package com.kuronami.ricetomeetyou;

import com.kuronami.ricetomeetyou.device.FabricCapabilities;
import com.kuronami.ricetomeetyou.event.WandererTrades;
import com.kuronami.ricetomeetyou.event.WashokuVillagerEvents;
import com.kuronami.ricetomeetyou.config.DevFastForwardConfig;
import com.kuronami.ricetomeetyou.config.FishConfig;
import com.kuronami.ricetomeetyou.config.SquidConfig;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.PufferfishNigiri;
import com.kuronami.ricetomeetyou.entity.SquidAppearance;
import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.entity.Wagyu;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;
//? if >=26.1 {
/* *///?} else {
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.WandererTradesEvent;
//?}
import com.kuronami.ricetomeetyou.platform.fabric.FabricEventBridge;
import com.kuronami.ricetomeetyou.platform.fabric.PersistentData;
import com.kuronami.ricetomeetyou.register.FabricMenus;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModRegistries;
import com.kuronami.ricetomeetyou.world.FabricBiomeModifiers;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
//? if >=26.1 {
/* import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.AbstractCow;
*///?} else {
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.animal.Cow;
//?}
//? if >=1.21 {
import net.minecraft.world.entity.SpawnPlacementTypes;
//?}
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;

public class RiceToMeetYouFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ModRegistries.init();
        PufferfishNigiri.register();
        FabricMenus.register();
        FabricCapabilities.register();
        PersistentData.register();
        SquidAppearance.setConfigured(SquidConfig::replaceSquid);
        WaitTime.setConfiguredMultiplier(DevFastForwardConfig::fermentMultiplier);
        FishParams.set(FishConfig::params);
        WorkNetwork.register();
        FabricEventBridge.register();
        FabricBiomeModifiers.register();
        //? if >=26.1 {
        /* WandererTrades.register();
        *///?} else {
        TradeOfferHelper.registerWanderingTraderOffers(1,
                trades -> WandererTrades.onWandererTrades(new WandererTradesEvent(trades)));
        //?}
        WashokuVillagerEvents.register();
        //? if >=26.1 {
        /* net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.KAMADO_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.FERMENTATION_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.SUSHI_MIXING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.POT_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.PAN_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.TAKOYAKI_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.FRYER_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.GRILL_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.GRINDING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.DRYING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.STEAMING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.POUNDING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.SHAVING_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.TAIYAKI_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.PREP_TABLE_SERIALIZER.get());
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.GRIP_SERIALIZER.get());
        // 染め直せる家具の定形レシピ（レシピ種類はバニラの crafting なので、シリアライザ単位で同期する）。
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                com.kuronami.ricetomeetyou.register.ModRecipes.DYED_WOOL_FURNITURE_SERIALIZER.get());
        *///?}
        //? if >=26.1 {
        /* FabricDefaultAttributeRegistry.register(net.minecraft.world.entity.EntityTypes.PLAYER,
        *///?} else {
        FabricDefaultAttributeRegistry.register(net.minecraft.world.entity.EntityType.PLAYER,
        //?}
                net.minecraft.world.entity.player.Player.createAttributes()
                        //? if >=1.21 {
                        .add(EventAdapters.SWIM_SPEED, 1.0D).build());
                        //?} else {
                        /*.add(EventAdapters.SWIM_ATTRIBUTE, 1.0D).build());
                        *///?}
        registerAttributes();
        registerSpawnPlacements();
        //? if >=26.1 {
        /*net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS
                .build(net.minecraft.data.registries.VanillaRegistries.createWorldLookup())
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    private static EntityType<?>[] fishTypes() {
        return new EntityType<?>[] {
                ModEntities.TUNA.get(), ModEntities.SHRIMP.get(), ModEntities.BONITO.get(),
                ModEntities.SEA_BREAM.get(), ModEntities.MACKEREL.get(), ModEntities.YELLOWTAIL.get(),
                ModEntities.OCTOPUS.get(), ModEntities.EEL.get()
        };
    }

    private static void registerAttributes() {
        var attributes = RiceFish.createAttributes().build();
        for (EntityType<?> type : fishTypes()) {
            @SuppressWarnings("unchecked")
            EntityType<RiceFish> fish = (EntityType<RiceFish>) type;
            FabricDefaultAttributeRegistry.register(fish, attributes);
        }
        //? if >=26.1 {
        /* FabricDefaultAttributeRegistry.register(ModEntities.WAGYU.get(), AbstractCow.createAttributes().build());
        *///?} else {
        FabricDefaultAttributeRegistry.register(ModEntities.WAGYU.get(), Cow.createAttributes().build());
        //?}
    }

    private static void registerSpawnPlacements() {
        for (EntityType<?> type : fishTypes()) {
            @SuppressWarnings("unchecked")
            EntityType<RiceFish> riceFish = (EntityType<RiceFish>) type;
            //? if >=1.21 {
            SpawnPlacements.register(riceFish, SpawnPlacementTypes.IN_WATER,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RiceFish::canSpawnInWater);
            //?} else {
            /*SpawnPlacements.register(riceFish, SpawnPlacements.Type.IN_WATER,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RiceFish::canSpawnInWater);
            *///?}
        }
        //? if >=1.21 {
        SpawnPlacements.register(ModEntities.WAGYU.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkMobSpawnRules);
        //?} else {
        /*SpawnPlacements.register(ModEntities.WAGYU.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkMobSpawnRules);
        *///?}
    }
}
