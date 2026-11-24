package com.kuronami.ricetomeetyou.event;

import net.minecraft.world.entity.player.Player;

/** マシマシ: FoodData に持ち主のプレイヤーを覚えさせる口。MashimashiFoodCapMixin が実装する。 */
public interface MashimashiFoodOwner {

    void riceToMeetYou$setOwner(Player player);

    /** プレイヤーの FoodData に持ち主を渡す。FoodData は毎 tick の tick(Player) でも自分で覚える。 */
    static void bind(Player player) {
        ((MashimashiFoodOwner) player.getFoodData()).riceToMeetYou$setOwner(player);
    }
}
