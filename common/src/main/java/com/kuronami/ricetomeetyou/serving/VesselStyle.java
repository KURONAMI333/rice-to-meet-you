package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.furniture.FurnitureColors;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * 主要 5 器（皿・丼・茶碗・寿司下駄・土鍋）の見た目バリエーション。
 * {@link #DEFAULT} 時はアイテムへコンポーネントを付与せず、既存アイテムとスタック互換を保つ。
 */
public enum VesselStyle implements StringRepresentable {

    DEFAULT("default"),
    BLACK("black"),
    VERMILION("vermilion"),
    CREAM("cream");

    public static final EnumProperty<VesselStyle> STYLE = EnumProperty.create("style", VesselStyle.class);

    private final String serializedName;

    VesselStyle(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    /** 次のスタイルへ循環する（DEFAULT → BLACK → VERMILION → CREAM → DEFAULT）。 */
    public VesselStyle next() {
        VesselStyle[] all = values();
        return all[(this.ordinal() + 1) % all.length];
    }

    /** 名前からスタイルを引く。null や未知の名前の場合は {@link #DEFAULT}。 */
    public static VesselStyle fromName(String name) {
        if (name == null) {
            return DEFAULT;
        }
        for (VesselStyle style : values()) {
            if (style.serializedName.equals(name)) {
                return style;
            }
        }
        return DEFAULT;
    }

    /** 染料アイテムを 4 種のスタイルへ対応づける。染料以外は null。 */
    public static VesselStyle fromDye(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        DyeColor dye = FurnitureColors.dyeOf(stack);
        if (dye == null) {
            return null;
        }
        return switch (dye) {
            case BLACK, GRAY, BROWN -> BLACK;
            case RED, ORANGE, PINK, MAGENTA -> VERMILION;
            case WHITE, LIGHT_GRAY, YELLOW -> CREAM;
            case BLUE, LIGHT_BLUE, CYAN, GREEN, LIME, PURPLE -> DEFAULT;
        };
    }

    /** アイテムからスタイルを読む。未設定や不正値なら {@link #DEFAULT}。 */
    public static VesselStyle readFrom(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return DEFAULT;
        }
        return fromName(ModDataComponents.get(stack, ModDataComponents.VESSEL_STYLE));
    }

    /** アイテムへスタイルを書き込む。{@link #DEFAULT}（または null）時はコンポーネントを削除する。 */
    public static void writeTo(ItemStack stack, VesselStyle style) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        if (style == null || style == DEFAULT) {
            ModDataComponents.remove(stack, ModDataComponents.VESSEL_STYLE);
            return;
        }
        ModDataComponents.set(stack, ModDataComponents.VESSEL_STYLE, style.serializedName);
    }

    /** 設置済みブロックのスタイルを引き継いだアイテムスタックを返す。 */
    public static ItemStack styledStack(BlockState state) {
        ItemStack stack = new ItemStack(state.getBlock());
        if (state.hasProperty(STYLE)) {
            writeTo(stack, state.getValue(STYLE));
        }
        return stack;
    }
}
