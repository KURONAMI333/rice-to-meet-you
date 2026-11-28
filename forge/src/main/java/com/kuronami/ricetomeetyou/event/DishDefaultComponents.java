package com.kuronami.ricetomeetyou.event;

import java.util.List;

/**
 * 料理アイテムの一覧を持つ。1.20.1 では食物は登録時に {@code Item.Properties#food} で与える。
 *
 * <p>手で右クリックした時だけ食物成分を付けると、付いた枠と付いていない枠で成分が違い、
 * 同じ料理がインベントリやチェストで重ならない。登録時に持たせれば、どの経路で出来た料理も同じ成分になる。
 *
 * <p>一覧の実体は common の {@link com.kuronami.ricetomeetyou.dish.DishIds#ALL}。タグ
 * {@code rice_to_meet_you:dishes} との一致は GameTest（DishDefaultFoodGameTests）で確かめる。
 */
public final class DishDefaultComponents {

    /** {@link com.kuronami.ricetomeetyou.dish.DishIds#ALL} の別名。 */
    public static final List<String> DISH_PATHS = com.kuronami.ricetomeetyou.dish.DishIds.ALL;

    private DishDefaultComponents() {
    }
}
