package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, RiceToMeetYou.MODID);

    public static final RegistryHolder<Block> KAMADO = BLOCKS.register("kamado", KamadoBlock::new);
    public static final RegistryHolder<Block> KAMA =
            BLOCKS.register("kama", () -> new DeviceBlock(DeviceKind.KAMA));
    public static final RegistryHolder<Block> SHIKOMI_DARU =
            BLOCKS.register("shikomi_daru", () -> new DeviceBlock(DeviceKind.SHIKOMI_DARU));
    public static final RegistryHolder<Block> SUSHI_OKE =
            BLOCKS.register("sushi_oke", () -> new DeviceBlock(DeviceKind.SUSHI_OKE));

    private ModBlocks() {
    }

    public static void init() {
    }
}
