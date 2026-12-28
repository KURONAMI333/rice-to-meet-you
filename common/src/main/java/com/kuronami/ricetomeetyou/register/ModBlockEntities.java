package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<BlockEntityType<DeviceBlockEntity>> DEVICE_TYPE =
            //? if >=1.21.11 {
            /*BLOCK_ENTITY_TYPES.register("device", () -> new BlockEntityType<>(
                    (pos, state) -> new DeviceBlockEntity(pos, state),
                    java.util.Set.of(
                            ModBlocks.KAMA.get(), ModBlocks.SHIKOMI_DARU.get(), ModBlocks.SUSHI_OKE.get(),
                            ModBlocks.POT.get(), ModBlocks.PAN.get(), ModBlocks.TAKOYAKI_PLATE.get(),
                            ModBlocks.FRYER.get(), ModBlocks.GRILL.get(),
                            ModBlocks.STONE_MILL.get(), ModBlocks.DRYING_BASKET.get(),
                            ModBlocks.STEAMER.get(), ModBlocks.MORTAR.get(),
                            ModBlocks.KAKIGORI_SHAVER.get(), ModBlocks.TAIYAKI_MOLD.get())));
            *///?} else {
            BLOCK_ENTITY_TYPES.register("device", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new DeviceBlockEntity(pos, state),
                    ModBlocks.KAMA.get(), ModBlocks.SHIKOMI_DARU.get(), ModBlocks.SUSHI_OKE.get(),
                    ModBlocks.POT.get(), ModBlocks.PAN.get(), ModBlocks.TAKOYAKI_PLATE.get(),
                    ModBlocks.FRYER.get(), ModBlocks.GRILL.get(),
                    ModBlocks.STONE_MILL.get(), ModBlocks.DRYING_BASKET.get(),
                    ModBlocks.STEAMER.get(), ModBlocks.MORTAR.get(),
                    ModBlocks.KAKIGORI_SHAVER.get(), ModBlocks.TAIYAKI_MOLD.get()
            ).build(null));
            //?}

    public static final RegistryHolder<BlockEntityType<VesselBlockEntity>> VESSEL_TYPE =
            //? if >=1.21.11 {
            /*BLOCK_ENTITY_TYPES.register("vessel", () -> new BlockEntityType<>(
                    (pos, state) -> {
                        Block block = state.getBlock();
                        var definition = block instanceof VesselBlock vessel
                                ? vessel.definition() : VesselCatalog.PLATE;
                        return new VesselBlockEntity(pos, state, definition);
                    },
                    java.util.Set.of(
                            ModBlocks.SUSHI_GETA.get(), ModBlocks.PLATE.get(), ModBlocks.DONBURI.get(),
                            ModBlocks.CHAWAN.get(), ModBlocks.ISSHOBIN.get(), ModBlocks.SANPOU.get(), ModBlocks.DONABE.get())));
            *///?} else {
            BLOCK_ENTITY_TYPES.register("vessel", () -> BlockEntityType.Builder.of(
                    (pos, state) -> {
                        Block block = state.getBlock();
                        var definition = block instanceof VesselBlock vessel
                                ? vessel.definition() : VesselCatalog.PLATE;
                        return new VesselBlockEntity(pos, state, definition);
                    },
                    ModBlocks.SUSHI_GETA.get(), ModBlocks.PLATE.get(), ModBlocks.DONBURI.get(),
                    ModBlocks.CHAWAN.get(), ModBlocks.ISSHOBIN.get(), ModBlocks.SANPOU.get(),
                    ModBlocks.DONABE.get()
            ).build(null));
            //?}

    public static final RegistryHolder<BlockEntityType<FoodContainerBlockEntity>> FOOD_STORAGE =
            BLOCK_ENTITY_TYPES.register("food_storage", () -> Services.PLATFORM.createBlockEntityType(
                    FoodContainerBlockEntity::create,
                    ModBlocks.BASKET.get(),
                    ModBlocks.RICE_BIN.get(),
                    ModBlocks.JAR.get(),
                    ModBlocks.FISH_BOX.get(),
                    ModBlocks.HANGING.get(),
                    ModBlocks.DISH_CABINET.get()));

    public static final RegistryHolder<BlockEntityType<ToolRackBlockEntity>> TOOL_RACK =
            BLOCK_ENTITY_TYPES.register("tool_rack", () -> Services.PLATFORM.createBlockEntityType(
                    ToolRackBlockEntity::new,
                    ModBlocks.TOOL_RACK.get()));

    public static final RegistryHolder<BlockEntityType<FishTankBlockEntity>> FISH_TANK_TYPE =
            BLOCK_ENTITY_TYPES.register("fish_tank", () -> Services.PLATFORM.createBlockEntityType(
                    FishTankBlockEntity::new, ModBlocks.FISH_TANK.get()));

    public static final RegistryHolder<BlockEntityType<PrepTableBlockEntity>> PREP_TABLE =
            BLOCK_ENTITY_TYPES.register("prep_table", () -> Services.PLATFORM
                    .createBlockEntityType(PrepTableBlockEntity::new, ModBlocks.PREP_TABLE.get()));

    public static final RegistryHolder<BlockEntityType<TrapBlockEntity>> TRAP =
            BLOCK_ENTITY_TYPES.register("trap", () -> Services.PLATFORM.createBlockEntityType(
                    TrapBlockEntity::new,
                    ModBlocks.OCTOPUS_POT.get(), ModBlocks.FISHING_NET.get()));

    public static final RegistryHolder<BlockEntityType<IsoTubBlockEntity>> ISO_TUB =
            BLOCK_ENTITY_TYPES.register("iso_tub", () -> Services.PLATFORM
                    .createBlockEntityType(IsoTubBlockEntity::new, ModBlocks.ISO_TUB.get()));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
