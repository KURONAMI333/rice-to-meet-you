package com.kuronami.ricetomeetyou.furniture;

import java.util.Collection;
import java.util.List;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
//? if <1.21.11 {
import net.minecraft.world.item.DyeItem;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
//?}
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 羊毛で作る布・傘・座面家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）の染め色。
 *
 * <p>ブロックは {@link #COLOR} を持ち、既定色（それぞれ赤・赤・白・赤・赤）のまま持ち運ぶアイテムは
 * 成分を一切持たない（既定アイテムとスタック互換）。既定色以外のアイテムだけが
 * {@link ModDataComponents#FURNITURE_COLOR} を持ち、1.21 以降はバニラの染色成分
 * {@code DYED_COLOR} も同時に持つ（26.x のアイテム定義 {@code minecraft:dye} の tint がこれを読む）。
 */
public final class FurnitureColors {

    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);

    private static final int OPAQUE = 0xFF000000;

    private FurnitureColors() {
    }

    // ---- 既定色 -------------------------------------------------------------------------------

    /** 染め色を持つブロックの既定色（登録時に決めた既定ステートの色）。持たなければ null。 */
    public static DyeColor defaultColor(Block block) {
        BlockState state = block.defaultBlockState();
        return state.hasProperty(COLOR) ? state.getValue(COLOR) : null;
    }

    /** 染め色を持つブロックのアイテムの既定色。それ以外のアイテムは null。 */
    public static DyeColor defaultColor(Item item) {
        return item instanceof BlockItem blockItem ? defaultColor(blockItem.getBlock()) : null;
    }

    // ---- 色の数値 -----------------------------------------------------------------------------

    /** 不透明な ARGB。和布家具に馴染むよう、原色寄りの青だけ落ち着いた藍色へ調整する。 */
    public static int tintRgb(DyeColor color) {
        if (color == DyeColor.BLUE) {
            return 0xFF43557A;
        }
        //? if >=1.21 {
        return color.getTextureDiffuseColor() | OPAQUE;
        //?} else {
        /*float[] rgb = color.getTextureDiffuseColors();
        int r = Math.round(rgb[0] * 255.0F);
        int g = Math.round(rgb[1] * 255.0F);
        int b = Math.round(rgb[2] * 255.0F);
        return OPAQUE | (r << 16) | (g << 8) | b;
        *///?}
    }

    /** ブロックの tintindex 0 の色。染め色を持たないステートや他の tintindex は白（無着色）。 */
    public static int blockTint(BlockState state, int tintIndex) {
        if (tintIndex != 0 || !state.hasProperty(COLOR)) {
            return -1;
        }
        return tintRgb(state.getValue(COLOR));
    }

    /** アイテムの tintindex 0 の色。染め色を持たないアイテムや他の tintindex は白（無着色）。 */
    public static int itemTint(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) {
            return -1;
        }
        DyeColor fallback = defaultColor(stack.getItem());
        if (fallback == null) {
            return -1;
        }
        return tintRgb(getColor(stack, fallback));
    }

    // ---- アイテムの色 -------------------------------------------------------------------------

    /** アイテムの染め色。成分が無ければ fallback（既定色）。 */
    public static DyeColor getColor(ItemStack stack, DyeColor fallback) {
        String name = ModDataComponents.get(stack, ModDataComponents.FURNITURE_COLOR);
        if (name == null) {
            return fallback;
        }
        DyeColor color = DyeColor.byName(name, null);
        return color == null ? fallback : color;
    }

    /**
     * アイテムへ染め色を刻む。既定色と同じなら成分をすべて外す（既定アイテムとスタック互換）。
     * 既定色以外は独自成分を持ち、1.21 以降はバニラの {@code DYED_COLOR} も同時に持つ。
     */
    public static void setColor(ItemStack stack, DyeColor color, DyeColor defaultColor) {
        if (stack.isEmpty()) {
            return;
        }
        if (color == defaultColor) {
            ModDataComponents.remove(stack, ModDataComponents.FURNITURE_COLOR);
            //? if >=1.21 {
            stack.remove(DataComponents.DYED_COLOR);
            //?}
            return;
        }
        ModDataComponents.set(stack, ModDataComponents.FURNITURE_COLOR, color.getSerializedName());
        //? if >=1.21.11 {
        /*stack.set(DataComponents.DYED_COLOR, new DyedItemColor(tintRgb(color) & 0xFFFFFF));
        *///?} elif >=1.21 {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(tintRgb(color) & 0xFFFFFF, false));
        //?}
    }

    /** 指定色の家具アイテム。 */
    public static ItemStack stackWithColor(ItemLike item, DyeColor color, DyeColor defaultColor) {
        ItemStack stack = new ItemStack(item);
        setColor(stack, color, defaultColor);
        return stack;
    }

    /** 設置済みブロックの色を引き継いだアイテム（破壊ドロップ・中クリックピック用）。 */
    public static ItemStack stackFromState(BlockState state) {
        Block block = state.getBlock();
        ItemStack stack = new ItemStack(block);
        if (state.hasProperty(COLOR)) {
            setColor(stack, state.getValue(COLOR), defaultColor(block));
        }
        return stack;
    }

    /** ドロップ品のうちこのブロック自身のアイテムへ、設置時の色を刻む。 */
    public static List<ItemStack> colorDrops(BlockState state, List<ItemStack> drops) {
        if (!state.hasProperty(COLOR)) {
            return drops;
        }
        Block block = state.getBlock();
        DyeColor defaultColor = defaultColor(block);
        for (ItemStack drop : drops) {
            if (drop.is(block.asItem())) {
                setColor(drop, state.getValue(COLOR), defaultColor);
            }
        }
        return drops;
    }

    // ---- 設置 ---------------------------------------------------------------------------------

    /** 設置するアイテムの染め色をステートへ反映する。染め色を持たないステートはそのまま。 */
    public static BlockState withPlacementColor(BlockState state, ItemStack stack) {
        if (!state.hasProperty(COLOR)) {
            return state;
        }
        return state.setValue(COLOR, getColor(stack, state.getValue(COLOR)));
    }

    public static BlockState withPlacementColor(BlockState state, BlockPlaceContext context) {
        return withPlacementColor(state, context.getItemInHand());
    }

    // ---- 染料の右クリック ---------------------------------------------------------------------

    /** 手に持った染料の色。染料でなければ null。 */
    public static DyeColor dyeOf(ItemStack stack) {
        //? if >=1.21.11 {
        /*return stack.get(DataComponents.DYE);
        *///?} else {
        return stack.getItem() instanceof DyeItem dye ? dye.getDyeColor() : null;
        //?}
    }

    /**
     * 染料でブロックの色を替える。替えられたら true（クライアントでも true を返して腕を振らせる）。
     * 染めるのは染め色を持つブロックだけで、同じ色の染料は消費しない。
     */
    public static boolean tryDye(Level level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        if (!state.hasProperty(COLOR) || player == null || !player.getAbilities().mayBuild) {
            return false;
        }
        DyeColor dye = dyeOf(stack);
        if (dye == null || state.getValue(COLOR) == dye) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(COLOR, dye), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return true;
    }

    // ---- 羊毛レシピ ---------------------------------------------------------------------------

    /** バニラの羊毛アイテムの色。羊毛でなければ null。 */
    public static DyeColor woolColor(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = key.getPath();
        if (!"minecraft".equals(key.getNamespace()) || !path.endsWith("_wool")) {
            return null;
        }
        return DyeColor.byName(path.substring(0, path.length() - "_wool".length()), null);
    }

    /** 名前が羊毛で終わるのに、色を決められない（他 MOD の羊毛）アイテムか。 */
    private static boolean isUnknownWool(ItemStack stack) {
        if (stack.isEmpty() || woolColor(stack) != null) {
            return false;
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("_wool");
    }

    /**
     * グリッド上の羊毛がすべて同じ色で、その色が除外色に含まれない時だけ、その色を返す。
     * 羊毛が無い・色が混ざる・除外色・色を決められない他 MOD の羊毛なら null。羊毛以外のアイテム（棒や板）は見ない。
     */
    public static DyeColor uniformWoolColor(Iterable<ItemStack> grid, Collection<DyeColor> excluded) {
        DyeColor found = null;
        for (ItemStack stack : grid) {
            if (isUnknownWool(stack)) {
                return null;
            }
            DyeColor color = woolColor(stack);
            if (color == null) {
                continue;
            }
            if (found != null && found != color) {
                return null;
            }
            found = color;
        }
        if (found == null || excluded.contains(found)) {
            return null;
        }
        return found;
    }
}
