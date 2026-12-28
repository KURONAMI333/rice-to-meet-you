package com.kuronami.ricetomeetyou;

//? if <26.4 {
import com.kuronami.ricetomeetyou.client.FishRenderers;
//?}
import com.kuronami.ricetomeetyou.client.NeoForgeClientRegistrar;
import com.kuronami.ricetomeetyou.client.SquidRenderers;
//? if <26.4 {
import com.kuronami.ricetomeetyou.client.WagyuRenderer;
//?}
import com.kuronami.ricetomeetyou.config.DevFastForwardConfig;
import com.kuronami.ricetomeetyou.config.FishConfig;
import com.kuronami.ricetomeetyou.config.SkillCheckConfig;
import com.kuronami.ricetomeetyou.config.SquidConfig;
import com.kuronami.ricetomeetyou.entity.SquidAppearance;
import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.loot.DaifukuLootModifier;
import com.kuronami.ricetomeetyou.loot.FishingCatchLootModifier;
import com.kuronami.ricetomeetyou.loot.FishSizeLootModifier;
import com.kuronami.ricetomeetyou.loot.MeatCutsLootModifier;
import com.kuronami.ricetomeetyou.loot.SquidMeatLootModifier;
import com.kuronami.ricetomeetyou.loot.TakenokoLootModifier;
import com.kuronami.ricetomeetyou.event.CreativeTabFiller;
import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.event.GatherEvents;
import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.event.P3cEffectEvents;
import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.event.WandererTrades;
import com.kuronami.ricetomeetyou.event.WashokuVillagerEvents;
import com.kuronami.ricetomeetyou.device.DeviceCapabilities;
import com.kuronami.ricetomeetyou.dish.PufferfishNigiri;
import com.kuronami.ricetomeetyou.event.PoisonBinderEvents;
import com.kuronami.ricetomeetyou.platform.ItemPortHandler;
import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.platform.registry.NeoForgeRegistrationProvider;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModRegistries;
import com.kuronami.ricetomeetyou.sound.SoundKit;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(RiceToMeetYou.MODID)
public class RiceToMeetYouNeoForge {

    public RiceToMeetYouNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistries.init();
        PufferfishNigiri.register();
        com.kuronami.ricetomeetyou.register.NeoForgeMenus.register();
        NeoForgeRegistrationProvider.registerAll(modEventBus);
        modContainer.registerConfig(ModConfig.Type.CLIENT, SkillCheckConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, SquidConfig.SPEC, "rice_to_meet_you-squid-client.toml");
        //? if >=26.1 {
        /* modContainer.registerConfig(ModConfig.Type.LOCAL, FishConfig.SPEC, "rice_to_meet_you-fish-server.toml");
        *///?} else {
        modContainer.registerConfig(ModConfig.Type.SERVER, FishConfig.SPEC, "rice_to_meet_you-fish-server.toml");
        //?}
        modEventBus.addListener(WorkNetwork::register);
        modEventBus.addListener(FishSizeLootModifier::register);
        modEventBus.addListener(FishingCatchLootModifier::register);
        modEventBus.addListener(SquidMeatLootModifier::register);
        modEventBus.addListener(DaifukuLootModifier::register);
        modEventBus.addListener(TakenokoLootModifier::register);
        modEventBus.addListener(MeatCutsLootModifier::register);
        modEventBus.addListener(this::registerFishSpawnPlacements);
        modEventBus.addListener(this::registerFishAttributes);
        modEventBus.addListener(this::registerWagyuAttributes);
        modEventBus.addListener(this::registerWagyuSpawnPlacement);
        modEventBus.addListener(CreativeTabFiller::buildContents);
        //? if >=26.1 {
        /* modEventBus.addListener(WandererTrades::register);
        *///?} else {
        NeoForge.EVENT_BUS.addListener(WandererTrades::onWandererTrades);
        NeoForge.EVENT_BUS.addListener(WashokuVillagerEvents::onVillagerTrades);
        //?}
        NeoForge.EVENT_BUS.addListener(WashokuVillagerEvents::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(EffectEvents::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(EffectEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(EffectEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EffectEvents::onVanillaGameEvent);
        NeoForge.EVENT_BUS.addListener(PoisonBinderEvents::onMobEffectApplicable);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onBabySpawn);
        NeoForge.EVENT_BUS.addListener(P2_7EffectEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, true, P2_7bEffectEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(P2_7bEffectEvents::onPlayerClone);
        NeoForge.EVENT_BUS.addListener(P2_7bEffectEvents::onPickupXp);
        NeoForge.EVENT_BUS.addListener(P2_7bEffectEvents::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(P2_7bEffectEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(P2_7bEffectEvents::onDamagePre);
        NeoForge.EVENT_BUS.addListener(P3cEffectEvents::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(P3cEffectEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onAttack);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onBreakSpeed);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(P4fEffectEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onEffectRemoved);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onMobSpawnPositionCheck);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onLivingChangeTarget);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onPlayerSpawnPhantoms);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(P5EffectEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GatherEvents::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(GatherEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> SoundKit.tickDelayed(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> SoundKit.clearDelayed());
        modEventBus.addListener(DeviceCapabilities::register);
        //? if >=26.1 {
        /* NeoForge.EVENT_BUS.addListener(com.kuronami.ricetomeetyou.jei.RecipeSyncEvents::onDatapackSync);
        *///?}
        //? if >=26.1 {
        /* if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) {
            NeoForge.EVENT_BUS.addListener(com.kuronami.ricetomeetyou.jei.RecipeSyncEvents::onRecipesReceived);
            NeoForge.EVENT_BUS.addListener(com.kuronami.ricetomeetyou.jei.RecipeSyncEvents::onLoggingOut);
        *///?} else {
        if (net.neoforged.fml.loading.FMLLoader.getDist().isClient()) {
        //?}
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.ThrownHarpoonRenderers::registerLayers);
            modEventBus.addListener(SquidRenderers::registerLayers);
            //? if >=26.4 {
            /*NeoForgeClientRegistrar.register(modEventBus);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.SquidRendererHook264::register);
            *///?} else {
            modEventBus.addListener(FishRenderers::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.ThrownHarpoonRenderers::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.FishTankRenderers::register);
            modEventBus.addListener(WagyuRenderer::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.SeatRenderers::register);
            //?}
            com.kuronami.ricetomeetyou.device.DeviceLoopHook.setClientTick(
                    com.kuronami.ricetomeetyou.client.MachineSoundPool::tickDevice);
            com.kuronami.ricetomeetyou.device.DeviceLoopHook.setRemoved(
                    com.kuronami.ricetomeetyou.client.MachineSoundPool::stopDevice);
            //? if <1.21.11 {
            modEventBus.addListener(RiceToMeetYouNeoForge::registerSpawnEggColors);
            //?}
            //? if >=1.21.11 {
            /*modEventBus.addListener(RiceToMeetYouNeoForge::registerFurnitureTints);
            *///?} else {
            modEventBus.addListener(RiceToMeetYouNeoForge::registerFurnitureBlockColors);
            modEventBus.addListener(RiceToMeetYouNeoForge::registerFurnitureItemColors);
            //?}
        }
        SquidAppearance.setConfigured(SquidConfig::replaceSquid);
        com.kuronami.ricetomeetyou.device.WaitTime.setConfiguredMultiplier(
                () -> DevFastForwardConfig.fermentMultiplier());
        FishParams.set(FishConfig::params);
        modEventBus.addListener(this::registerCapabilities);
    }

    // 羊毛で作る染め直せる家具の色づけ。26.x はブロックの色だけ（アイテムはアイテム定義の minecraft:dye）。
    //? if >=1.21.11 {
    /*private static void registerFurnitureTints(
            net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(com.kuronami.ricetomeetyou.client.FurnitureTints.blockTintSources(),
                com.kuronami.ricetomeetyou.client.FurnitureTints.blocks());
    }
    *///?} else {
    private static void registerFurnitureBlockColors(
            net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register(com.kuronami.ricetomeetyou.client.FurnitureTints.blockColor(),
                com.kuronami.ricetomeetyou.client.FurnitureTints.blocks());
    }

    private static void registerFurnitureItemColors(
            net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register(com.kuronami.ricetomeetyou.client.FurnitureTints.itemColor(),
                com.kuronami.ricetomeetyou.client.FurnitureTints.items());
    }
    //?}

    //? if <1.21.11 {
    private static void registerSpawnEggColors(
            net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> com.kuronami.ricetomeetyou.register.SpawnEggColors.tintFor(
                stack.getItem(), tintIndex),
                com.kuronami.ricetomeetyou.register.SpawnEggColors.registeredItems().toArray(new net.minecraft.world.item.Item[0]));
    }
    //?}

    private void registerFishAttributes(EntityAttributeCreationEvent event) {
        var attributes = RiceFish.createAttributes().build();
        event.put(ModEntities.TUNA.get(), attributes);
        event.put(ModEntities.SHRIMP.get(), attributes);
        event.put(ModEntities.BONITO.get(), attributes);
        event.put(ModEntities.SEA_BREAM.get(), attributes);
        event.put(ModEntities.MACKEREL.get(), attributes);
        event.put(ModEntities.YELLOWTAIL.get(), attributes);
        event.put(ModEntities.OCTOPUS.get(), attributes);
        event.put(ModEntities.EEL.get(), attributes);
    }

    private void registerFishSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        RegisterSpawnPlacementsEvent.Operation operation = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(ModEntities.TUNA.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.SHRIMP.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.BONITO.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.SEA_BREAM.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.MACKEREL.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.YELLOWTAIL.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.OCTOPUS.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.EEL.get(), net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
    }

    private void registerWagyuAttributes(EntityAttributeCreationEvent event) {
        //? if >=26.1 {
        /* event.put(ModEntities.WAGYU.get(), net.minecraft.world.entity.animal.cow.AbstractCow.createAttributes().build());
        *///?} else {
        event.put(ModEntities.WAGYU.get(), net.minecraft.world.entity.animal.Cow.createAttributes().build());
        //?}
    }

    private void registerWagyuSpawnPlacement(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.WAGYU.get(),
                net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.animal.Animal::checkMobSpawnRules,
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        //? if >=1.21.11 {
        /* event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FOOD_STORAGE.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.TOOL_RACK.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FISH_TANK_TYPE.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.TRAP.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.ISO_TUB.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.VESSEL_TYPE.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.PREP_TABLE.get(),
                (blockEntity, side) -> ItemPortHandler.get(blockEntity.itemPort()));
        *///?} else {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FOOD_STORAGE.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.TOOL_RACK.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FISH_TANK_TYPE.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.TRAP.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ISO_TUB.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.VESSEL_TYPE.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.PREP_TABLE.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        //?}
    }
}
