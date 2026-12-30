package com.kuronami.ricetomeetyou;

import com.kuronami.ricetomeetyou.client.FishRenderers;
import com.kuronami.ricetomeetyou.client.SquidRenderers;
import com.kuronami.ricetomeetyou.client.WagyuRenderer;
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
import com.kuronami.ricetomeetyou.platform.registry.ForgeRegistrationProvider;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModRegistries;
import com.kuronami.ricetomeetyou.sound.SoundKit;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.ItemPort;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

@Mod(RiceToMeetYou.MODID)
public class RiceToMeetYouForge {

    public RiceToMeetYouForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistries.init();
        PufferfishNigiri.register();
        com.kuronami.ricetomeetyou.register.NeoForgeMenus.register();
        ForgeRegistrationProvider.registerAll(modEventBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SkillCheckConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SquidConfig.SPEC, "rice_to_meet_you-squid-client.toml");
        //? if >=26.1 {
        /* ModLoadingContext.get().registerConfig(ModConfig.Type.LOCAL, FishConfig.SPEC, "rice_to_meet_you-fish-server.toml");
        *///?} else {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, FishConfig.SPEC, "rice_to_meet_you-fish-server.toml");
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
        MinecraftForge.EVENT_BUS.addListener(WandererTrades::onWandererTrades);
        MinecraftForge.EVENT_BUS.addListener(WashokuVillagerEvents::onVillagerTrades);
        //?}
        MinecraftForge.EVENT_BUS.addListener(WashokuVillagerEvents::onChunkLoad);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onVanillaGameEvent);
        MinecraftForge.EVENT_BUS.addListener(PoisonBinderEvents::onMobEffectApplicable);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onEffectApplicable);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onBabySpawn);
        MinecraftForge.EVENT_BUS.addListener(P2_7EffectEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, true, P2_7bEffectEvents::onDeath);
        MinecraftForge.EVENT_BUS.addListener(P2_7bEffectEvents::onPlayerClone);
        MinecraftForge.EVENT_BUS.addListener(P2_7bEffectEvents::onPickupXp);
        MinecraftForge.EVENT_BUS.addListener(P2_7bEffectEvents::onEffectApplicable);
        MinecraftForge.EVENT_BUS.addListener(P2_7bEffectEvents::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(P2_7bEffectEvents::onDamagePre);
        MinecraftForge.EVENT_BUS.addListener(P3cEffectEvents::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener(P3cEffectEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onEffectApplicable);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onAttack);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onBreakSpeed);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onLivingFall);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onLivingBreathe);
        MinecraftForge.EVENT_BUS.addListener(EffectEvents::onBreakSpeed);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onDeath);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(P4fEffectEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onEffectRemoved);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onMobSpawnPositionCheck);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onLivingChangeTarget);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onIncomingDamage);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onPlayerSpawnPhantoms);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(P5EffectEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(GatherEvents::onBlockBreak);
        MinecraftForge.EVENT_BUS.addListener(GatherEvents::onItemJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(GatherEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                SoundKit.tickDelayed(event.getServer());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> SoundKit.clearDelayed());
        //? if >=26.1 {
        /* if (net.minecraftforge.fml.loading.FMLEnvironment.getDist().isClient()) {
        *///?} else {
        if (net.minecraftforge.fml.loading.FMLLoader.getDist().isClient()) {
        //?}
            modEventBus.addListener(FishRenderers::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.ThrownHarpoonRenderers::registerLayers);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.ThrownHarpoonRenderers::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.FishTankRenderers::register);
            modEventBus.addListener(WagyuRenderer::register);
            modEventBus.addListener(com.kuronami.ricetomeetyou.client.SeatRenderers::register);
            com.kuronami.ricetomeetyou.device.DeviceLoopHook.setClientTick(
                    com.kuronami.ricetomeetyou.client.MachineSoundPool::tickDevice);
            com.kuronami.ricetomeetyou.device.DeviceLoopHook.setRemoved(
                    com.kuronami.ricetomeetyou.client.MachineSoundPool::stopDevice);
            modEventBus.addListener(SquidRenderers::registerLayers);
            modEventBus.addListener(RiceToMeetYouForge::registerSpawnEggColors);
            modEventBus.addListener(RiceToMeetYouForge::registerFurnitureBlockColors);
            modEventBus.addListener(RiceToMeetYouForge::registerFurnitureItemColors);
        }
        SquidAppearance.setConfigured(SquidConfig::replaceSquid);
        com.kuronami.ricetomeetyou.device.WaitTime.setConfiguredMultiplier(
                () -> DevFastForwardConfig.fermentMultiplier());
        FishParams.set(FishConfig::params);
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, RiceToMeetYouForge::attachCapabilities);
    }

    // 羊毛で作る染め直せる家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）の色づけ。
    private static void registerFurnitureBlockColors(
            net.minecraftforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register(com.kuronami.ricetomeetyou.client.FurnitureTints.blockColor(),
                com.kuronami.ricetomeetyou.client.FurnitureTints.blocks());
    }

    private static void registerFurnitureItemColors(
            net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register(com.kuronami.ricetomeetyou.client.FurnitureTints.itemColor(),
                com.kuronami.ricetomeetyou.client.FurnitureTints.items());
    }

    private static void registerSpawnEggColors(
            net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> com.kuronami.ricetomeetyou.register.SpawnEggColors.tintFor(
                stack.getItem(), tintIndex),
                com.kuronami.ricetomeetyou.register.SpawnEggColors.registeredItems().toArray(new net.minecraft.world.item.Item[0]));
    }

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

    private void registerFishSpawnPlacements(SpawnPlacementRegisterEvent event) {
        SpawnPlacementRegisterEvent.Operation operation = SpawnPlacementRegisterEvent.Operation.REPLACE;
        event.register(ModEntities.TUNA.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.SHRIMP.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.BONITO.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.SEA_BREAM.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.MACKEREL.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.YELLOWTAIL.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.OCTOPUS.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RiceFish::canSpawnInWater, operation);
        event.register(ModEntities.EEL.get(), net.minecraft.world.entity.SpawnPlacements.Type.IN_WATER,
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

    private void registerWagyuSpawnPlacement(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.WAGYU.get(),
                net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.animal.Animal::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static void attachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();
        Supplier<ItemPort> portSupplier = itemPortSupplier(blockEntity);
        if (portSupplier != null) {
            ItemPortHandler itemPort = ItemPortHandler.lazy(portSupplier);
            event.addCapability(new ResourceLocation(RiceToMeetYou.MODID, "item_port"), itemPort);
            event.addListener(itemPort::invalidate);
        }
        if (blockEntity instanceof DeviceBlockEntity device) {
            DeviceCapabilities.DeviceProvider provider = DeviceCapabilities.create(device);
            event.addCapability(new ResourceLocation(RiceToMeetYou.MODID, "device"), provider);
            event.addListener(provider::invalidate);
        }
        if (blockEntity instanceof com.kuronami.ricetomeetyou.gather.FishTankBlockEntity fishTank) {
            DeviceCapabilities.FishTankFluidProvider provider = DeviceCapabilities.fishTankFluid(fishTank);
            event.addCapability(new ResourceLocation(RiceToMeetYou.MODID, "fish_tank_fluid"), provider);
            event.addListener(provider::invalidate);
        }
    }

    private static Supplier<ItemPort> itemPortSupplier(BlockEntity blockEntity) {
        if (blockEntity instanceof PrepTableBlockEntity prepTable) {
            return prepTable::itemPort;
        }
        if (blockEntity instanceof FishTankBlockEntity fishTank) {
            return fishTank::itemPort;
        }
        if (blockEntity instanceof IsoTubBlockEntity isoTub) {
            return isoTub::itemPort;
        }
        if (blockEntity instanceof TrapBlockEntity trap) {
            return trap::itemPort;
        }
        if (blockEntity instanceof ServingVesselBlockEntity vessel) {
            return vessel::itemPort;
        }
        if (blockEntity instanceof FoodContainerBlockEntity container) {
            return container::itemPort;
        }
        if (blockEntity instanceof ToolRackBlockEntity toolRack) {
            return toolRack::itemPort;
        }
        return null;
    }
}
