package com.kuronami.ricetomeetyou.jei;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** JEI のレシピ画面に出す短いラベル。内部 ID をそのまま出さない。 */
final class JeiText {

    private JeiText() {
    }

    static Component handWork(String workId) {
        return Component.translatable("rice_to_meet_you.jei.handwork." + workId);
    }

    /** 回数・個数の短い表示。 */
    static Component count(int count) {
        return Component.translatable("rice_to_meet_you.jei.count", count);
    }

    static Component join(List<Component> parts) {
        MutableComponent line = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                line.append(" · ");
            }
            line.append(parts.get(i));
        }
        return line;
    }
}
