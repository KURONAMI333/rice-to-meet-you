package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<BlockEntityType<PrepTableBlockEntity>> PREP_TABLE =
            BLOCK_ENTITIES.register("prep_table", () -> com.kuronami.ricetomeetyou.platform.Services.PLATFORM
                    .createBlockEntityType(PrepTableBlockEntity::new, ModBlocks.PREP_TABLE.get()));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
