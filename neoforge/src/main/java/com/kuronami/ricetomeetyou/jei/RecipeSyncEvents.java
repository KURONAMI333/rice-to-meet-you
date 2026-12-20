package com.kuronami.ricetomeetyou.jei;

//? if >=26.1 {
/* import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.recipeview.ClientRecipeSync;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

public final class RecipeSyncEvents {

    public static void onRecipesReceived(RecipesReceivedEvent event) {
        ClientRecipeSync.set(event.getRecipeMap().values().stream()
                .filter(holder -> com.kuronami.ricetomeetyou.RiceToMeetYou.MODID.equals(
                        holder.id().identifier().getNamespace()))
                .toList());
    }

    public static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        ClientRecipeSync.clear();
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(
                ModRecipes.KAMADO_TYPE.get(),
                ModRecipes.FERMENTATION_TYPE.get(),
                ModRecipes.SUSHI_MIXING_TYPE.get(),
                ModRecipes.POT_TYPE.get(),
                ModRecipes.PAN_TYPE.get(),
                ModRecipes.TAKOYAKI_TYPE.get(),
                ModRecipes.FRYER_TYPE.get(),
                ModRecipes.GRILL_TYPE.get(),
                ModRecipes.GRINDING_TYPE.get(),
                ModRecipes.DRYING_TYPE.get(),
                ModRecipes.STEAMING_TYPE.get(),
                ModRecipes.POUNDING_TYPE.get(),
                ModRecipes.SHAVING_TYPE.get(),
                ModRecipes.TAIYAKI_TYPE.get(),
                ModRecipes.PREP_TABLE_TYPE.get(),
                ModRecipes.GRIP_TYPE.get(),
                // 染め直せる家具の定形レシピ（dyed_wool_furniture）はバニラの crafting 種類に属する。
                net.minecraft.world.item.crafting.RecipeType.CRAFTING);
    }

    private RecipeSyncEvents() {
    }
}
*///?}
