package com.kuronami.ricetomeetyou.platform.fabric;

import com.kuronami.ricetomeetyou.event.DishDefaultComponents;
import com.kuronami.ricetomeetyou.event.DishEatingEvents;
import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.event.GatherEvents;
import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.event.P3cEffectEvents;
import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.event.TableSurfaceEvents;
import com.kuronami.ricetomeetyou.event.WorkEvents;
import com.kuronami.ricetomeetyou.register.CreativeTabOrder.TabGroup;
import com.kuronami.ricetomeetyou.register.ModCreativeTab;
import com.kuronami.ricetomeetyou.sound.SoundKit;

//? if >=1.21 {
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
//?}
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
//? if >=26.1 {
/* import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTab;
*///?}
import net.minecraft.world.InteractionResult;

/** NeoForge の event 22本を Fabric の callback へつなぐ。 */
public final class FabricEventBridge {

    private FabricEventBridge() {
    }

    public static void register() {
        //? if >=1.21 {
        DefaultItemComponentEvents.MODIFY.register(context ->
                DishDefaultComponents.addFood(new EventAdapters.ModifyDefaultComponentsEvent(context)));
        //?}

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            EventAdapters.PlayerInteractEvent.RightClickBlock event = new EventAdapters.PlayerInteractEvent.RightClickBlock(
                    level, hit.getBlockPos(), player, hand, player.getItemInHand(hand), hit);
            TableSurfaceEvents.forwardToTheVesselAbove(event);
            return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            DishEatingEvents.ensureFoodComponent(
                    new EventAdapters.PlayerInteractEvent.RightClickItem(player.getItemInHand(hand)));
            //? if >=26.1 {
            /*return InteractionResult.PASS;
            *///?} else {
            return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));            //?}

        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            EventAdapters.AttackEntityEvent event = new EventAdapters.AttackEntityEvent(player, entity);
            P4fEffectEvents.onAttack(event);
            return InteractionResult.PASS;
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                WorkEvents.onLogout(new EventAdapters.PlayerEvent.PlayerLoggedOutEvent(handler.getPlayer())));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            SoundKit.tickDelayed(server);
            for (var player : server.getPlayerList().getPlayers()) {
                EventAdapters.PlayerTickEvent.Post event = new EventAdapters.PlayerTickEvent.Post(player);
                EffectEvents.onPlayerTick(event);
                P2_7EffectEvents.onPlayerTick(event);
                P3cEffectEvents.onPlayerTick(event);
                P4fEffectEvents.onPlayerTick(event);
                P5EffectEvents.onPlayerTick(event);
                GatherEvents.onPlayerTick(event);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SoundKit.clearDelayed());

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            EventAdapters.LivingDeathEvent event = new EventAdapters.LivingDeathEvent(entity, source);
            P2_7bEffectEvents.onDeath(event);
            P4fEffectEvents.onDeath(event);
        });

//? if >=26.1 {
        /* CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.MAIN_KEY).register(output ->
                ModCreativeTab.forEachDisplayStack(TabGroup.MAIN, output.getContext().holders(),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS)));
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.DISHES_KEY).register(output ->
                ModCreativeTab.forEachDisplayStack(TabGroup.DISHES, output.getContext().holders(),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS)));
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.INGREDIENTS_KEY).register(output ->
                ModCreativeTab.forEachDisplayStack(TabGroup.INGREDIENTS, output.getContext().holders(),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS)));
        *///?}

    }
}
