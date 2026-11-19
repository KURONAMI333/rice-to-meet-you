package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<BlockEntityType<DeviceBlockEntity>> DEVICE_TYPE =
            BLOCK_ENTITY_TYPES.register("device", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new DeviceBlockEntity(pos, state),
                    ModBlocks.KAMA.get(), ModBlocks.SHIKOMI_DARU.get(), ModBlocks.SUSHI_OKE.get()
            ).build(null));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
