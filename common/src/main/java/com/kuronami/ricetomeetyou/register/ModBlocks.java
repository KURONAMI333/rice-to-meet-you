package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlock;
import com.kuronami.ricetomeetyou.gather.IsoTubBlock;
import com.kuronami.ricetomeetyou.gather.ShellfishBlock;
import com.kuronami.ricetomeetyou.gather.TrapBlock;
import com.kuronami.ricetomeetyou.furniture.EndaiBlock;
import com.kuronami.ricetomeetyou.furniture.NodateGasaBlock;
import com.kuronami.ricetomeetyou.furniture.NodateGasaPartBlock;
import com.kuronami.ricetomeetyou.furniture.NorenBlock;
import com.kuronami.ricetomeetyou.furniture.PartitionBlock;
import com.kuronami.ricetomeetyou.furniture.PlainNorenBlock;
import com.kuronami.ricetomeetyou.furniture.RamenCounterBlock;
import com.kuronami.ricetomeetyou.furniture.RedLanternBlock;
import com.kuronami.ricetomeetyou.furniture.SinkBlock;
import com.kuronami.ricetomeetyou.furniture.SushiCounterBlock;
import com.kuronami.ricetomeetyou.furniture.TicketMachineBlock;
import com.kuronami.ricetomeetyou.furniture.YataiBlock;
import com.kuronami.ricetomeetyou.furniture.TatamiBlock;
import com.kuronami.ricetomeetyou.furniture.ZabutonBlock;
import com.kuronami.ricetomeetyou.furniture.ZatakuBlock;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.StyledVesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.world.AmanoriBlock;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCropBlock;
import com.kuronami.ricetomeetyou.world.ModCrops;
import com.kuronami.ricetomeetyou.world.TengusaBlock;
import com.kuronami.ricetomeetyou.world.UdonDoughBlock;
import com.kuronami.ricetomeetyou.world.WakameBlock;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlock;
import com.kuronami.ricetomeetyou.storage.StorageKind;
import com.kuronami.ricetomeetyou.storage.ToolRackBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, RiceToMeetYou.MODID);

    public static final RegistryHolder<Block> AMANORI =
            BLOCKS.register("amanori", () -> new AmanoriBlock(AmanoriBlock.amanoriProperties()));
    public static final RegistryHolder<Block> WAKAME =
            BLOCKS.register("wakame", () -> new WakameBlock(WakameBlock.wakameProperties()));
    public static final RegistryHolder<Block> TENGUSA =
            BLOCKS.register("tengusa", () -> new TengusaBlock(TengusaBlock.tengusaProperties()));
    public static final RegistryHolder<Block> UDON_DOUGH =
            BLOCKS.register("udon_dough", UdonDoughBlock::new);
    public static final RegistryHolder<Block> SEA_URCHIN = BLOCKS.register("sea_urchin",
            () -> new ShellfishBlock(ShellfishBlock.Kind.SEA_URCHIN, ShellfishBlock.shellfishProperties()));
    public static final RegistryHolder<Block> SCALLOP = BLOCKS.register("scallop",
            () -> new ShellfishBlock(ShellfishBlock.Kind.SCALLOP, ShellfishBlock.shellfishProperties()));
    public static final RegistryHolder<Block> CLAM = BLOCKS.register("clam",
            () -> new ShellfishBlock(ShellfishBlock.Kind.CLAM, ShellfishBlock.shellfishProperties()));
    public static final RegistryHolder<Block> FISH_TANK = BLOCKS.register("fish_tank", FishTankBlock::new);
    public static final RegistryHolder<Block> OCTOPUS_POT = BLOCKS.register("octopus_pot",
            () -> new TrapBlock(TrapBlock.TrapKind.OCTOPUS_POT, TrapBlock.trapProperties()));
    public static final RegistryHolder<Block> FISHING_NET = BLOCKS.register("fishing_net",
            () -> new TrapBlock(TrapBlock.TrapKind.FISHING_NET, TrapBlock.trapProperties()));
    public static final RegistryHolder<Block> KAMADO = BLOCKS.register("kamado", KamadoBlock::new);
    public static final RegistryHolder<Block> KAMA =
            BLOCKS.register("kama", () -> new DeviceBlock(DeviceKind.KAMA));
    public static final RegistryHolder<Block> SHIKOMI_DARU =
            BLOCKS.register("shikomi_daru", () -> new DeviceBlock(DeviceKind.SHIKOMI_DARU));
    public static final RegistryHolder<Block> SUSHI_OKE =
            BLOCKS.register("sushi_oke", () -> new DeviceBlock(DeviceKind.SUSHI_OKE));
    public static final RegistryHolder<Block> POT =
            BLOCKS.register("pot", () -> new DeviceBlock(DeviceKind.POT));
    public static final RegistryHolder<Block> PAN =
            BLOCKS.register("pan", () -> new DeviceBlock(DeviceKind.PAN));
    public static final RegistryHolder<Block> TAKOYAKI_PLATE =
            BLOCKS.register("takoyaki_plate", () -> new DeviceBlock(DeviceKind.TAKOYAKI_PLATE));
    public static final RegistryHolder<Block> FRYER =
            BLOCKS.register("fryer", () -> new DeviceBlock(DeviceKind.FRYER));
    public static final RegistryHolder<Block> GRILL =
            BLOCKS.register("grill", com.kuronami.ricetomeetyou.device.GrillBlock::new);
    public static final RegistryHolder<Block> STONE_MILL =
            BLOCKS.register("stone_mill", () -> new DeviceBlock(DeviceKind.STONE_MILL));
    public static final RegistryHolder<Block> DRYING_BASKET =
            BLOCKS.register("drying_basket", () -> new DeviceBlock(DeviceKind.DRYING_BASKET));
    public static final RegistryHolder<Block> STEAMER =
            BLOCKS.register("steamer", () -> new DeviceBlock(DeviceKind.STEAMER));
    public static final RegistryHolder<Block> MORTAR =
            BLOCKS.register("mortar", () -> new DeviceBlock(DeviceKind.MORTAR));
    public static final RegistryHolder<Block> KAKIGORI_SHAVER =
            BLOCKS.register("kakigori_shaver", () -> new DeviceBlock(DeviceKind.KAKIGORI_SHAVER));
    public static final RegistryHolder<Block> TAIYAKI_MOLD =
            BLOCKS.register("taiyaki_mold", () -> new DeviceBlock(DeviceKind.TAIYAKI_MOLD));
    public static final RegistryHolder<Block> SUSHI_GETA =
            BLOCKS.register("sushi_geta", () -> new StyledVesselBlock(VesselCatalog.SUSHI_GETA));
    public static final RegistryHolder<Block> PLATE =
            BLOCKS.register("plate", () -> new StyledVesselBlock(VesselCatalog.PLATE));
    public static final RegistryHolder<Block> DONBURI =
            BLOCKS.register("donburi", () -> new StyledVesselBlock(VesselCatalog.DONBURI));
    public static final RegistryHolder<Block> CHAWAN =
            BLOCKS.register("chawan", () -> new StyledVesselBlock(VesselCatalog.CHAWAN));
    public static final RegistryHolder<Block> ISSHOBIN =
            BLOCKS.register("isshobin", () -> new VesselBlock(VesselCatalog.ISSHOBIN));
    public static final RegistryHolder<Block> SANPOU =
            BLOCKS.register("sanpou", () -> new VesselBlock(VesselCatalog.SANPOU));
    public static final RegistryHolder<Block> DONABE =
            BLOCKS.register("donabe", () -> new DonabeBlock(VesselCatalog.DONABE));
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
    public static final RegistryHolder<Block> DISH_CABINET =
            BLOCKS.register("dish_cabinet", () -> new FoodContainerBlock(StorageKind.DISH_CABINET));
    public static final RegistryHolder<Block> TATAMI = BLOCKS.register("tatami", TatamiBlock::new);
    public static final RegistryHolder<Block> TATAMI_BLOCK = BLOCKS.register("tatami_block", () -> new TatamiBlock(true));
    public static final RegistryHolder<Block> NOREN_SUSHI = BLOCKS.register("noren_sushi", () -> new NorenBlock("noren_sushi"));
    public static final RegistryHolder<Block> NOREN_RAMEN = BLOCKS.register("noren_ramen", () -> new NorenBlock("noren_ramen"));
    public static final RegistryHolder<Block> NOREN_SWEETS = BLOCKS.register("noren_sweets", () -> new NorenBlock("noren_sweets"));
    public static final RegistryHolder<Block> NOREN_PLAIN = BLOCKS.register("noren_plain", PlainNorenBlock::new);
    public static final RegistryHolder<Block> RED_LANTERN = BLOCKS.register("red_lantern", RedLanternBlock::new);
    public static final RegistryHolder<Block> SUSHI_COUNTER =
            BLOCKS.register("sushi_counter", () -> new SushiCounterBlock("sushi_counter"));
    public static final RegistryHolder<Block> RAMEN_COUNTER =
            BLOCKS.register("ramen_counter", RamenCounterBlock::new);
    public static final RegistryHolder<Block> YATAI = BLOCKS.register("yatai", YataiBlock::new);
    public static final RegistryHolder<Block> TICKET_MACHINE =
            BLOCKS.register("ticket_machine", TicketMachineBlock::new);
    public static final RegistryHolder<Block> PARTITION =
            BLOCKS.register("partition", PartitionBlock::new);
    public static final RegistryHolder<Block> ENDAI = BLOCKS.register("endai", EndaiBlock::new);
    public static final RegistryHolder<Block> NODATE_GASA =
            BLOCKS.register("nodate_gasa", NodateGasaBlock::new);
    public static final RegistryHolder<Block> NODATE_GASA_PART =
            BLOCKS.register("nodate_gasa_part", NodateGasaPartBlock::new);
    public static final RegistryHolder<Block> ZATAKU = BLOCKS.register("zataku", ZatakuBlock::new);
    public static final RegistryHolder<Block> SINK = BLOCKS.register("sink", SinkBlock::new);
    public static final RegistryHolder<Block> ZABUTON = BLOCKS.register("zabuton", ZabutonBlock::new);
    public static final RegistryHolder<Block> PREP_TABLE = BLOCKS.register("prep_table", PrepTableBlock::new);
    public static final RegistryHolder<Block> ISO_TUB = BLOCKS.register("iso_tub", IsoTubBlock::new);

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
