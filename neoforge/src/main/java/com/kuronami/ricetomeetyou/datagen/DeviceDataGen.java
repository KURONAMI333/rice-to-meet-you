package com.kuronami.ricetomeetyou.datagen;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
//? if >=26.4 {
/*import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
*///?}

//? if >=26.1 {
/* @EventBusSubscriber(modid = RiceToMeetYou.MODID)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class DeviceDataGen {

    private DeviceDataGen() {
    }

    //? if >=26.4 {
    /*@SubscribeEvent
    static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(DeviceRecipeGen::new);
    }
    *///?}

    @SubscribeEvent
    //? if >=26.3 {
    /*static void gather(GatherDataEvent.Server event) {
    *///?} else {
    static void gather(GatherDataEvent event) {
    //?}
        //? if >=26.4 {
        /*event.addProvider((output, registries) -> new com.kuronami.ricetomeetyou.event.WandererTrades.TagGen(
                output, registries));
        *///?} else if >=26.1 {
        /* event.getDefaultPackGenerator().createWorldRegistryObjects(new net.minecraft.core.RegistrySetBuilder()
                .add(net.minecraft.data.recipes.RecipeProvider.asBootstrap(DeviceRecipeGen::new)));
        event.addProvider(new com.kuronami.ricetomeetyou.event.WandererTrades.TagGen(
                event.getGenerator().getPackOutput(), event.getWorldLookupProvider()));
        *///?} else {
        if (event.includeServer()) {
            event.addProvider(new DeviceRecipeGen(
                    event.getGenerator().getPackOutput(), event.getLookupProvider()));
        }
        //?}
    }
}
