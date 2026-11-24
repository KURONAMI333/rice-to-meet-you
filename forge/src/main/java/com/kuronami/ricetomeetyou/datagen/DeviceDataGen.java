package com.kuronami.ricetomeetyou.datagen;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.data.event.GatherDataEvent;

//? if >=26.1 {
/* @Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
//?}
public final class DeviceDataGen {

    private DeviceDataGen() {
    }

    @SubscribeEvent
    //? if >=26.3 {
    /* static void gather(GatherDataEvent.Server event) {
    *///?} else {
    static void gather(GatherDataEvent event) {
    //?}
        //? if >=26.1 {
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
