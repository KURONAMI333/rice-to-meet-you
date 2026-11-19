package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlock;
import com.kuronami.ricetomeetyou.storage.StorageKind;
import com.kuronami.ricetomeetyou.storage.ToolRackBlock;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, RiceToMeetYou.MODID);

    public static final RegistryHolder<Block> TOOL_RACK =
            BLOCKS.register("tool_rack", ToolRackBlock::new);
    public static final RegistryHolder<Block> BASKET =
            BLOCKS.register("basket", () -> new FoodContainerBlock(StorageKind.BASKET));
    public static final RegistryHolder<Block> RICE_BIN =
            BLOCKS.register("rice_bin", () -> new FoodContainerBlock(StorageKind.RICE_BIN));
    public static final RegistryHolder<Block> JAR =
            BLOCKS.register("jar", () -> new FoodContainerBlock(StorageKind.JAR));
    public static final RegistryHolder<Block> FISH_BOX =
            BLOCKS.register("fish_box", () -> new FoodContainerBlock(StorageKind.FISH_BOX));
    public static final RegistryHolder<Block> HANGING =
            BLOCKS.register("hanging", () -> new FoodContainerBlock(StorageKind.HANGING));

    private ModBlocks() {
    }

    public static void init() {
    }
}
