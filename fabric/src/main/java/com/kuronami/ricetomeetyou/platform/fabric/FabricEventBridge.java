package com.kuronami.ricetomeetyou.platform.fabric;

import com.kuronami.ricetomeetyou.event.CreativeTabFiller;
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

//? if >=1.21 {
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
//?}
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;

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
                    level, hit.getBlockPos(), player, player.getItemInHand(hand), hit);
            TableSurfaceEvents.forwardToTheVesselAbove(event);
            return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            DishEatingEvents.ensureFoodComponent(
                    new EventAdapters.PlayerInteractEvent.RightClickItem(player.getItemInHand(hand)));
            return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            EventAdapters.AttackEntityEvent event = new EventAdapters.AttackEntityEvent(player, entity);
            P4fEffectEvents.onAttack(event);
            return InteractionResult.PASS;
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                WorkEvents.onLogout(new EventAdapters.PlayerEvent.PlayerLoggedOutEvent(handler.getPlayer())));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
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

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            EventAdapters.LivingDeathEvent event = new EventAdapters.LivingDeathEvent(entity, source);
            P2_7bEffectEvents.onDeath(event);
            P4fEffectEvents.onDeath(event);
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.NATURAL_BLOCKS,
                        stack -> entries.accept(stack))));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.TOOLS_AND_UTILITIES,
                        stack -> entries.accept(stack))));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.INGREDIENTS,
                        stack -> entries.accept(stack))));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.FOOD_AND_DRINKS,
                        stack -> entries.accept(stack))));

    }
}
