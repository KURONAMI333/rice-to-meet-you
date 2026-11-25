package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.prep.PrepTags;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID)
public final class DishEatingEvents {

    private DishEatingEvents() {
    }

    /** 手に持った料理に食物成分を与える。満腹ならバニラと同じく食べられない。 */
    @SubscribeEvent
    static void ensureFoodComponent(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(PrepTags.DISHES)) {
            if (!stack.has(DataComponents.FOOD)) {
                stack.set(DataComponents.FOOD, DishFood.PROPERTIES);
            }
            //? if >=26.1 {
            /*if (!stack.has(DataComponents.CONSUMABLE)) {
                DishFood.setConsumable(stack);
            }
            *///?}
        }
    }

    /** 手に持った料理を食べ切った時に効果を付ける。器の上で食べる経路は VesselBlock が処理する。 */
    @SubscribeEvent
    static void applyEffects(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (stack.is(PrepTags.DISHES)) {
            DishEffects.apply(stack, player);
        } else {
            DishEffects.applyPoison(stack, player);
        }
    }
}
