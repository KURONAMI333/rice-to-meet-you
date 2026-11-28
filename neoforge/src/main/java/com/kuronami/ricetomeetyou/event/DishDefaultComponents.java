package com.kuronami.ricetomeetyou.event;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishFood;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * 料理アイテムの既定の成分に食物を持たせる。
 *
 * <p>手で右クリックした時だけ食物成分を付けると、付いた枠と付いていない枠で成分が違い、
 * 同じ料理がインベントリやチェストで重ならない。既定に持たせれば、どの経路で出来た料理も同じ成分になる。
 * 器に向けた右クリックはブロックの処理が先に走るので、盛る・置く操作は変わらない。
 *
 * <p>既定の成分はタグの読み込みより前に決まるのでタグ {@code rice_to_meet_you:dishes} を引けない。
 * 一覧の実体は common の {@link com.kuronami.ricetomeetyou.dish.DishIds#ALL}。タグとの一致は
 * GameTest（DishDefaultFoodGameTests）で確かめる。
 */
//? if >=26.1 {
/* @EventBusSubscriber(modid = RiceToMeetYou.MODID)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class DishDefaultComponents {

    /** {@link com.kuronami.ricetomeetyou.dish.DishIds#ALL} の別名。 */
    public static final List<String> DISH_PATHS = com.kuronami.ricetomeetyou.dish.DishIds.ALL;

    private DishDefaultComponents() {
    }

    @SubscribeEvent
    static void addFood(ModifyDefaultComponentsEvent event) {
        for (String path : DISH_PATHS) {
            //? if >=1.21.11 {
            /* Identifier id = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            *///?} else {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            //?}
            //? if >=26.1 {
            /* BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                    event.modify(item, (builder, registries, holder) -> {
                        builder.set(DataComponents.FOOD, DishFood.PROPERTIES);
                        DishFood.setConsumable(builder);
                    }));
            *///?} else {
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                    event.modify(item, builder -> builder.set(DataComponents.FOOD, DishFood.PROPERTIES)));
            //?}
        }
    }
}
