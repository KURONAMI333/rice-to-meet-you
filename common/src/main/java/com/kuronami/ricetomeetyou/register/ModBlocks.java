package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.world.AmanoriBlock;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCropBlock;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, RiceToMeetYou.MODID);

    public static final RegistryHolder<Block> AMANORI =
            BLOCKS.register("amanori", () -> new AmanoriBlock(AmanoriBlock.amanoriProperties()));
    public static final RegistryHolder<Block> KAMADO = BLOCKS.register("kamado", KamadoBlock::new);
    public static final RegistryHolder<Block> KAMA =
            BLOCKS.register("kama", () -> new DeviceBlock(DeviceKind.KAMA));
    public static final RegistryHolder<Block> SHIKOMI_DARU =
            BLOCKS.register("shikomi_daru", () -> new DeviceBlock(DeviceKind.SHIKOMI_DARU));
    public static final RegistryHolder<Block> SUSHI_OKE =
            BLOCKS.register("sushi_oke", () -> new DeviceBlock(DeviceKind.SUSHI_OKE));
    public static final RegistryHolder<Block> PLATE =
            BLOCKS.register("plate", () -> new VesselBlock(VesselCatalog.PLATE));
    public static final RegistryHolder<Block> DONBURI =
            BLOCKS.register("donburi", () -> new VesselBlock(VesselCatalog.DONBURI));
    public static final RegistryHolder<Block> CHAWAN =
            BLOCKS.register("chawan", () -> new VesselBlock(VesselCatalog.CHAWAN));
    public static final RegistryHolder<Block> ISSHOBIN =
            BLOCKS.register("isshobin", () -> new VesselBlock(VesselCatalog.ISSHOBIN));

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
