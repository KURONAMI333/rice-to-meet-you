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

    public static int survivalBottomClearance(
            boolean survivalStatusVisible,
            float maxHealth,
            float currentHealth,
            float absorption,
            int armorValue,
            boolean showAir,
            int vehicleMaxHearts) {
        if (!survivalStatusVisible) {
            return 28;
        }
        float effectiveHealth = Math.max(Math.max(0.0F, maxHealth), Math.max(0.0F, currentHealth));
        int absorptionInt = (int) Math.ceil(Math.max(0.0F, absorption));
        int healthRows = Math.max(1, (int) Math.ceil((effectiveHealth + absorptionInt) / 2.0F / 10.0F));
        int rowHeight = Math.max(10 - (healthRows - 2), 3);
        int leftTop = 39 + (healthRows - 1) * rowHeight + (armorValue > 0 ? 10 : 0);
        int vehicleRows = vehicleMaxHearts > 0 ? Math.max(1, (int) Math.ceil(vehicleMaxHearts / 10.0D)) : 0;
        int rightTop = 39 + (vehicleRows > 1 ? (vehicleRows - 1) * 10 : 0) + (showAir ? 10 : 0);
        return Math.max(leftTop, rightTop) + 6;
    }

    public static int plateY(int guiScaledHeight) {
        return plateY(guiScaledHeight, SURVIVAL_BOTTOM_CLEARANCE);
    }

    public static int plateY(int guiScaledHeight, int bottomClearance) {
        int cy = guiScaledHeight / 2;
        int maxPlateY = guiScaledHeight - bottomClearance - HUD_TOTAL_H;
        return Math.max(MIN_TOP_Y, Math.min(cy + PREFERRED_BELOW_CENTER, maxPlateY));
    }
}
