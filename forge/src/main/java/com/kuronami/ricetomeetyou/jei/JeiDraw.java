package com.kuronami.ricetomeetyou.jei;

import com.kuronami.ricetomeetyou.compat.RL;

import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;

/**
 * 和風の JEI レシピカード（textures/gui/jei_recipes.png）の描画をまとめる。
 * カード A は機械・調理台・握り、カード B は盛り付け用。
 */
final class JeiDraw {

    /** カード上の文字色（墨）。 */
    static final int TEXT_COLOR = 0x3A2B1C;

    private final IDrawableStatic cardA;
    private final IDrawableStatic cardB;
    private final IDrawableStatic slotFrame;
    private final IDrawableStatic outputFrame;
    private final IDrawableStatic blockFrame;
    private final IDrawableStatic toolFrame;
    private final IDrawableStatic arrow;
    private final IDrawableStatic flame;
    private final IDrawableStatic droplet;
    private final IDrawableStatic hand;

    JeiDraw(IGuiHelper guiHelper) {
        var texture = RL.of("rice_to_meet_you", "textures/gui/jei_recipes.png");
        this.cardA = guiHelper.createDrawable(texture, 0, 0, 166, 76);
        this.cardB = guiHelper.createDrawable(texture, 0, 80, 186, 76);
        this.slotFrame = guiHelper.createDrawable(texture, 0, 160, 18, 18);
        this.outputFrame = guiHelper.createDrawable(texture, 20, 160, 22, 22);
        this.blockFrame = guiHelper.createDrawable(texture, 44, 160, 20, 20);
        this.toolFrame = guiHelper.createDrawable(texture, 66, 160, 18, 18);
        this.arrow = guiHelper.createDrawable(texture, 86, 160, 22, 16);
        this.flame = guiHelper.createDrawable(texture, 110, 160, 14, 14);
        this.droplet = guiHelper.createDrawable(texture, 126, 160, 14, 14);
        this.hand = guiHelper.createDrawable(texture, 142, 160, 14, 14);
    }

    IDrawableStatic cardA() {
        return this.cardA;
    }

    IDrawableStatic cardB() {
        return this.cardB;
    }

    /** 通常の 18x18 入力スロット枠。 */
    IDrawableStatic slotFrame() {
        return this.slotFrame;
    }

    /** 出力用の 22x22 赤枠。 */
    IDrawableStatic outputFrame() {
        return this.outputFrame;
    }

    /** ブロック・触媒用の 20x20 枠。 */
    IDrawableStatic blockFrame() {
        return this.blockFrame;
    }

    /** 道具用の 18x18 枠。 */
    IDrawableStatic toolFrame() {
        return this.toolFrame;
    }

    IDrawableStatic arrow() {
        return this.arrow;
    }

    IDrawableStatic flame() {
        return this.flame;
    }

    IDrawableStatic droplet() {
        return this.droplet;
    }

    IDrawableStatic hand() {
        return this.hand;
    }

    //? if >=26.1 {
    /*void text(GuiGraphicsExtractor graphics, Component text, int x, int y) {
        graphics.text(Minecraft.getInstance().font, text, x, y, TEXT_COLOR, false);
    }
    *///?} else {
    void text(GuiGraphics graphics, Component text, int x, int y) {
        graphics.drawString(Minecraft.getInstance().font, text, x, y, TEXT_COLOR, false);
    }
    //?}
}
