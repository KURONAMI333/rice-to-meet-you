package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.furniture.FurnitureColors;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;

//? if >=1.21.11 {
/*import java.util.List;
import java.util.Set;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
*///?} else {
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 染め直せる家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）の色づけ（クライアント専用）。
 *
 * <p>モデルの布の面は tintindex 0。ブロックはステートの {@code color}、アイテムはアイテムの染め色（成分）から
 * 色を決める。26.x のアイテムは、アイテム定義の {@code minecraft:dye} の tint が染色成分を読むので、
 * ここに登録するのはブロックの色だけ。
 */
public final class FurnitureTints {

    private FurnitureTints() {
    }

    public static Block[] blocks() {
        return new Block[] {
                ModBlocks.NODATE_GASA.get(),
                ModBlocks.NODATE_GASA_PART.get(),
                ModBlocks.ZABUTON.get(),
                ModBlocks.NOREN_PLAIN.get(),
                ModBlocks.YATAI.get(),
                ModBlocks.RAMEN_COUNTER.get(),
                ModBlocks.RED_LANTERN.get(),
                ModBlocks.ENDAI.get()
        };
    }

    public static Item[] items() {
        return new Item[] {
                ModItems.NODATE_GASA.get(),
                ModItems.ZABUTON.get(),
                ModItems.NOREN_PLAIN.get(),
                ModItems.YATAI.get(),
                ModItems.RAMEN_COUNTER.get(),
                ModItems.RED_LANTERN.get(),
                ModItems.ENDAI.get()
        };
    }

    //? if >=1.21.11 {
    /*// 26.x のブロック色。color が変わると周囲のチャンクを描き直す。
    public static List<BlockTintSource> blockTintSources() {
        return List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return FurnitureColors.blockTint(state, 0);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(FurnitureColors.COLOR);
            }
        });
    }
    *///?} else {
    public static BlockColor blockColor() {
        return (state, level, pos, tintIndex) -> FurnitureColors.blockTint(state, tintIndex);
    }

    public static ItemColor itemColor() {
        return (stack, tintIndex) -> FurnitureColors.itemTint(stack, tintIndex);
    }
    //?}
}
