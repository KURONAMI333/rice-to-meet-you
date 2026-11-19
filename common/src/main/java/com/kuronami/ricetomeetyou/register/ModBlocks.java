package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.world.AramanoBlock;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCropBlock;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, RiceToMeetYou.MODID);

    public static final RegistryHolder<Block> ARAMANO =
            BLOCKS.register("aramano", () -> new AramanoBlock(AramanoBlock.aramanoProperties()));

    private ModBlocks() {
    }

    public static void init() {
        for (CropData crop : ModCrops.ALL) {
            RegistryHolder<Block> holder = BLOCKS.register(crop.id() + "_crop", () -> {
                ModCropBlock block = new ModCropBlock(ModCropBlock.cropProperties());
                block.configure(crop, ModCrops.seedSupplier(crop.id()));
                return block;
            });
            ModCrops.BLOCKS.put(crop.id(), holder);
        }
    }
}
