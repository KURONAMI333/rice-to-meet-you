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
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
*///?} else {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//?}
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
                ModCreativeTab.forEachDisplayStack(stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS)));
        *///?} else if >=1.21.2 {
        ItemGroupEvents.modifyEntriesEvent(ModCreativeTab.MAIN_KEY).register(entries ->
                ModCreativeTab.forEachDisplayStack(stack -> entries.accept(stack, net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS)));
        //?}
//? if >=26.1 {
        /* CreativeModeTabEvents.modifyOutputEvent(tabKey("natural_blocks")).register(output ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        tabKey("natural_blocks"),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS))));
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.NATURAL_BLOCKS,
                        stack -> entries.accept(stack))));
        //?}
//? if >=26.1 {
        /* CreativeModeTabEvents.modifyOutputEvent(tabKey("tools_and_utilities")).register(output ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        tabKey("tools_and_utilities"),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS))));
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.TOOLS_AND_UTILITIES,
                        stack -> entries.accept(stack))));
        //?}
//? if >=26.1 {
        /* CreativeModeTabEvents.modifyOutputEvent(tabKey("ingredients")).register(output ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        tabKey("ingredients"),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS))));
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.INGREDIENTS,
                        stack -> entries.accept(stack))));
        //?}
//? if >=26.1 {
        /* CreativeModeTabEvents.modifyOutputEvent(tabKey("food_and_drinks")).register(output ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        tabKey("food_and_drinks"),
                        stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS))));
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries ->
                CreativeTabFiller.buildContents(new EventAdapters.BuildCreativeModeTabContentsEvent(
                        CreativeModeTabs.FOOD_AND_DRINKS,
                        stack -> entries.accept(stack))));
        //?}

    }
    //? if >=26.1 {
    /* private static ResourceKey<CreativeModeTab> tabKey(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath("minecraft", path));
    }
    *///?}

}
