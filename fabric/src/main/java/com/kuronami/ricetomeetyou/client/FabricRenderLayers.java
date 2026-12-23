package com.kuronami.ricetomeetyou.client;

import java.util.Set;

import com.kuronami.ricetomeetyou.register.ModBlocks;

//? if <1.21.11 {
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
//?}

/** Fabric はモデル JSON の render_type を読まないので、ブロックをレンダーレイヤへ登録する。 */
public final class FabricRenderLayers {

    //? if <1.21.11 {
    /** common の models/block/*.json の render_type と blockstates/*.json から生成した一覧。 */
    private static final Set<String> CUTOUT = Set.of(
            "adzuki_crop", "amanori", "buckwheat_crop", "cabbage_crop", "chili_crop",
            "clam", "daikon_crop", "dish_cabinet", "endai", "fishing_net",
            "garlic_crop", "ginger_crop", "glutinous_rice_crop", "grill", "nodate_gasa", "nodate_gasa_part",
            "noren_plain", "noren_ramen", "noren_sushi", "noren_sweets", "onion_crop",
            "partition", "ramen_counter", "red_lantern", "rice_crop", "scallion_crop",
            "scallop", "sink", "soybean_crop", "strawberry_crop", "sushi_counter",
            "tatami", "tea_crop", "tengusa", "ticket_machine", "wakame",
            "wasabi_crop", "yatai", "zabuton", "zataku");

    private static final Set<String> TRANSLUCENT = Set.of("fish_tank");
    //?}

    private FabricRenderLayers() {
    }

    public static void register() {
        //? if <1.21.11 {
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            String path = holder.getId().getPath();
            if (CUTOUT.contains(path)) {
                BlockRenderLayerMap.INSTANCE.putBlock(holder.get(), RenderType.cutout());
            } else if (TRANSLUCENT.contains(path)) {
                BlockRenderLayerMap.INSTANCE.putBlock(holder.get(), RenderType.translucent());
            }
        }
        //?}
    }
}
