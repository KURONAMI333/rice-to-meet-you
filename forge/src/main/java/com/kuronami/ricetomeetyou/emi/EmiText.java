package com.kuronami.ricetomeetyou.emi;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** EMI のレシピ画面に出す短いラベル。JEI と同じ lang キーを使う。 */
final class EmiText {

    private EmiText() {
    }

    static Component handWork(String workId) {
        return Component.translatable("rice_to_meet_you.jei.handwork." + workId);
    }

    static Component join(List<Component> parts) {
        MutableComponent line = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                line.append(" | ");
            }
            line.append(parts.get(i));
        }
        return line;
    }
}
