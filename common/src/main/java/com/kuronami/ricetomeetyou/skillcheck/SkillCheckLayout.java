package com.kuronami.ricetomeetyou.skillcheck;

/**
 * 調理プレート HUD の垂直配置計算。
 * 標準 854x480 (guiScaledHeight=240) のサバイバル防具バー・体力ハート・満腹度バー、
 * および画面中央のクロスヘアのいずれにも干渉しない Y 座標を返す。
 */
public final class SkillCheckLayout {

    public static final int PLATE_H = 36;
    public static final int DOTS_OFFSET_Y = PLATE_H + 2;
    public static final int KEY_HINT_OFFSET_Y = PLATE_H + 11;
    public static final int HUD_TOTAL_H = PLATE_H + 22;
    public static final int SURVIVAL_BOTTOM_CLEARANCE = 54;
    public static final int MIN_TOP_Y = 16;
    public static final int PREFERRED_BELOW_CENTER = 14;

    private SkillCheckLayout() {
    }

    public static int plateY(int guiScaledHeight) {
        int cy = guiScaledHeight / 2;
        int maxPlateY = guiScaledHeight - SURVIVAL_BOTTOM_CLEARANCE - HUD_TOTAL_H;
        return Math.max(MIN_TOP_Y, Math.min(cy + PREFERRED_BELOW_CENTER, maxPlateY));
    }
}
