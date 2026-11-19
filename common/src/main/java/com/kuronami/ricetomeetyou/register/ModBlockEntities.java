package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<BlockEntityType<FoodContainerBlockEntity>> FOOD_STORAGE =
            BLOCK_ENTITIES.register("food_storage", () -> BlockEntityType.Builder.of(
                    FoodContainerBlockEntity::create,
                    ModBlocks.BASKET.get(),
                    ModBlocks.RICE_BIN.get(),
                    ModBlocks.JAR.get(),
                    ModBlocks.FISH_BOX.get(),
                    ModBlocks.HANGING.get()).build(null));

    public static final RegistryHolder<BlockEntityType<ToolRackBlockEntity>> TOOL_RACK =
            BLOCK_ENTITIES.register("tool_rack", () -> BlockEntityType.Builder.of(
                    ToolRackBlockEntity::new,
                    ModBlocks.TOOL_RACK.get()).build(null));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
