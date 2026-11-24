package com.kuronami.ricetomeetyou.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
//? if >=1.21.11 {
/* import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
//? if >=1.21.11 {
/* import net.minecraft.world.item.crafting.Recipe;
*///?}

public final class DeviceRecipeGen extends RecipeProvider {

    //? if >=1.21.11 {
    /* public DeviceRecipeGen(BootstrapContext<Recipe<?>> recipeOutput,
            BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {
        generate(this.output, this.output.lookup(Registries.ITEM));
    }
    *///?} else {
    public DeviceRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output, HolderLookup.Provider registries) {
        generate(output, registries.lookupOrThrow(Registries.ITEM));
    }
    //?}

    private void generate(RecipeOutput output, HolderGetter<Item> itemGetter) {
        output.accept(id("kamado/cooked_rice"), make(DeviceKind.KAMA, ModRecipes.KAMADO_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.RICE)), 1000,
                stack(ModItems.COOKED_RICE.get(), 2), 200, false, false), null);
        output.accept(id("kamado/salt"), makeOutcome(DeviceKind.KAMA, ModRecipes.KAMADO_SERIALIZER.get(),
                DeviceRecipe.DEFAULT_FLUID, List.of(), 1000,
                stack(ModItems.SALT.get(), 1), ItemStack.EMPTY, stack(ModItems.NIGARI.get(), 1),
                200, false, false), null);

        output.accept(id("fermentation/sake"), makeOutcome(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(tagIngredient(itemGetter, DeviceTags.RICE)), 1000,
                stack(ModItems.SAKE.get(), 1), ItemStack.EMPTY, stack(ModItems.SAKE_LEES.get(), 1),
                400, true, true), null);
        output.accept(id("fermentation/vinegar"), make(DeviceKind.SHIKOMI_DARU, ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SAKE.get())), 0,
                stack(ModItems.VINEGAR.get(), 1), 300, false, false), null);
        output.accept(id("fermentation/bean_sprouts"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN)), 1000,
                stack(ModItems.BEAN_SPROUTS.get(), 1), 2400, false, false), null);
        output.accept(id("fermentation/soy_sauce"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN), tagIngredient(itemGetter, DeviceTags.WHEAT),
                        Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.SOY_SAUCE.get(), 1), 3600, false, false), null);
        output.accept(id("fermentation/miso"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN), tagIngredient(itemGetter, DeviceTags.RICE),
                        Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.MISO.get(), 1), 3600, false, false), null);
        output.accept(id("fermentation/red_ginger"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("ginger")), Ingredient.of(ModItems.VINEGAR.get())), 0,
                stack(ModItems.RED_GINGER.get(), 1), 1800, false, false), null);
        output.accept(id("sushi_mixing/sushi_rice"), make(DeviceKind.SUSHI_OKE,
                ModRecipes.SUSHI_MIXING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.COOKED_RICE.get()), Ingredient.of(ModItems.VINEGAR.get())), 0,
                stack(ModItems.SUSHI_RICE.get(), 1), 1, true, false), null);

        output.accept(id("grinding/wheat_flour"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.WHEAT)), 0,
                stack(ModItems.WHEAT_FLOUR.get(), 1), 200, true, false), null);
        output.accept(id("grinding/rice_flour"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.RICE)), 0,
                stack(ModItems.RICE_FLOUR.get(), 1), 200, true, false), null);
        output.accept(id("grinding/matcha_powder"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_TEA_LEAVES)), 0,
                stack(ModItems.MATCHA_POWDER.get(), 1), 200, true, false), null);
        output.accept(id("grinding/soybean_oil"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN)), 0,
                stack(ModItems.SOYBEAN_OIL.get(), 1), 200, true, false), null);
        // きな粉は炒った大豆から挽く（乾燥大豆のままだと大豆油と同じ入力になり、片方しか選ばれない）。
        output.accept(id("grinding/kinako"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.ROASTED_SOYBEAN.get())), 0,
                stack(ModItems.KINAKO.get(), 1), 200, false, false), null);
        // P5-5: バニラのじゃがいもを石臼で挽いて片栗粉にする（材料の工程なのでスキルチェックは出さない）。
        output.accept(id("grinding/katakuriko"), make(DeviceKind.STONE_MILL, ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(Ingredient.of(Items.POTATO)), 0,
                stack(ModItems.KATAKURIKO.get(), 1), 200, false, false), null);

        output.accept(id("drying/dried_soybean"), make(DeviceKind.DRYING_BASKET, ModRecipes.DRYING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.EDAMAME)), 0,
                stack(ModItems.DRIED_SOYBEAN.get(), 1), 600, false, false), null);
        output.accept(id("drying/nori"), make(DeviceKind.DRYING_BASKET, ModRecipes.DRYING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.AMANORI.get())), 0,
                stack(ModItems.NORI.get(), 1), 600, false, false), null);
        output.accept(id("drying/tea_leaves"), make(DeviceKind.DRYING_BASKET, ModRecipes.DRYING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.STEAMED_TEA.get())), 0,
                stack(ModItems.DRIED_TEA_LEAVES.get(), 1), 600, false, false), null);
        // P5-C: 揉んだ茶葉を干して緑茶葉にする（抹茶の道は drying/tea_leaves のまま）。
        output.accept(id("drying/sencha_leaves"), make(DeviceKind.DRYING_BASKET, ModRecipes.DRYING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.ROLLED_TEA_LEAVES.get())), 0,
                stack(ModItems.SENCHA_LEAVES.get(), 1), 600, false, false), null);

        output.accept(id("pot/dashi"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_KELP), tagIngredient(itemGetter, DeviceTags.KATSUOBUSHI)), 1000,
                stack(ModItems.DASHI.get(), 8), 600, false, false), null);
        output.accept(id("pot/tsuyu"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.DASHI.get()), Ingredient.of(ModItems.SOY_SAUCE.get()),
                        tagIngredient(itemGetter, DeviceTags.SUGAR)), 0,
                stack(ModItems.TSUYU.get(), 1), 400, false, false), null);
        output.accept(id("pot/sauce"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SOY_SAUCE.get()), tagIngredient(itemGetter, DeviceTags.SUGAR)), 0,
                stack(ModItems.SAUCE.get(), 1), 400, false, false), null);
        output.accept(id("pot/tonkotsu_broth"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.PORK)), 1000,
                stack(ModItems.TONKOTSU_BROTH.get(), 1), 4800, false, false), null);
        output.accept(id("pot/chashu"), makeOutcome(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                DeviceRecipe.DEFAULT_FLUID,
                List.of(tagIngredient(itemGetter, DeviceTags.PORK), Ingredient.of(ModItems.SOY_SAUCE.get())), 500,
                stack(ModItems.CHASHU.get(), 1), ItemStack.EMPTY, stack(ModItems.BACK_FAT.get(), 1),
                1200, false, false), null);
        output.accept(id("pot/adzuki_paste"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("adzuki")), tagIngredient(itemGetter, DeviceTags.SUGAR)), 500,
                stack(ModItems.ADZUKI_PASTE.get(), 1), 900, false, false), null);
        output.accept(id("pot/white_an"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.WHITE_ADZUKI.get()), tagIngredient(itemGetter, DeviceTags.SUGAR)), 500,
                stack(ModItems.WHITE_AN.get(), 1), 900, false, false), null);

        output.accept(id("steaming/steamed_glutinous_rice"), make(DeviceKind.STEAMER,
                ModRecipes.STEAMING_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("glutinous_rice"))), 1000,
                stack(ModItems.STEAMED_GLUTINOUS_RICE.get(), 1), 600, false, false), null);
        output.accept(id("steaming/steamed_tea"), make(DeviceKind.STEAMER, ModRecipes.STEAMING_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("tea"))), 500,
                stack(ModItems.STEAMED_TEA.get(), 1), 200, false, false), null);
        output.accept(id("pounding/mochi"), make(DeviceKind.MORTAR, ModRecipes.POUNDING_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.STEAMED_GLUTINOUS_RICE)), 0,
                stack(ModItems.MOCHI.get(), 1), 300, true, true), null);
        output.accept(id("grill/yaki_mochi"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.MOCHI.get())), 0,
                stack(ModItems.YAKI_MOCHI.get(), 1), 200, true, true), null);
        output.accept(id("grill/grilled_salmon"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.SALMON)), 0,
                stack(ModItems.GRILLED_SALMON.get(), 1), 300, true, false), null);
        output.accept(id("grill/seared_salmon_fillet"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.SALMON)), 0,
                stack(ModItems.SEARED_SALMON_FILLET.get(), 1), 300, true, false), null);
        output.accept(id("grill/seared_marbled_beef"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.MARBLED_BEEF.get())), 0,
                stack(ModItems.SEARED_MARBLED_BEEF.get(), 1), 300, true, true), null);

        output.accept(id("fermentation/zuke_tuna_fillet"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.TUNA_AKAMI_FILLET.get()), Ingredient.of(ModItems.SOY_SAUCE.get())), 0,
                stack(ModItems.ZUKE_FILLET.get(), 1), 600, false, false), null);
        output.accept(id("fermentation/shime_saba_fillet"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.MACKEREL_FILLET.get()), Ingredient.of(ModItems.SALT.get()),
                        Ingredient.of(ModItems.VINEGAR.get())), 0,
                stack(ModItems.SHIME_SABA_FILLET.get(), 1), 600, false, false), null);
        output.accept(id("grill/katsuo_tataki_fillet"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.RAW_BONITO.get())), 0,
                stack(ModItems.KATSUO_TATAKI_FILLET.get(), 1), 300, true, false), null);
        output.accept(id("pan/tamagoyaki"), makeOutcome(DeviceKind.PAN,
                ModRecipes.PAN_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(net.minecraft.world.item.Items.EGG),
                        Ingredient.of(ModItems.DASHI.get())), 0,
                stack(ModItems.TAMAGOYAKI.get(), 1), stack(ModItems.TAMAGOYAKI.get(), 1),
                ItemStack.EMPTY, 200, true, true), null);
        // P5-C: 緑茶葉と米を鍋で炒る（返す・チェックあり）。
        output.accept(id("pan/hojicha_leaves"), make(DeviceKind.PAN, ModRecipes.PAN_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SENCHA_LEAVES.get())), 0,
                stack(ModItems.HOJICHA_LEAVES.get(), 1), 200, true, true), null);
        output.accept(id("pan/roasted_rice"), make(DeviceKind.PAN, ModRecipes.PAN_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.RICE)), 0,
                stack(ModItems.ROASTED_RICE.get(), 1), 200, true, true), null);
        output.accept(id("pan/roasted_soybean"), make(DeviceKind.PAN, ModRecipes.PAN_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN)), 0,
                stack(ModItems.ROASTED_SOYBEAN.get(), 1), 200, true, true), null);
        output.accept(id("pot/tofu"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN), Ingredient.of(ModItems.NIGARI.get())), 1000,
                stack(ModItems.TOFU.get(), 1), 600, false, false), null);
        output.accept(id("fryer/fried_tofu"), makeFluid(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), List.of(Ingredient.of(ModItems.TOFU.get())), 1000,
                oilId(), stack(ModItems.FRIED_TOFU.get(), 1), 200, false, false), null);

        output.accept(id("fryer/oil"), makeFluid(DeviceKind.FRYER, ModRecipes.FRYER_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SOYBEAN_OIL.get())), 1000, oilId(),
                stack(ModItems.SOYBEAN_OIL.get(), 1), 1, false, false), null);

        output.accept(id("pot/boiled_noodles_thin"), make(DeviceKind.POT,
                ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.CHUKA_MEN_THIN.get())), 1000,
                stack(ModItems.BOILED_NOODLES_THIN.get(), 1), 200, true, true), null);
        output.accept(id("pot/boiled_noodles_medium"), make(DeviceKind.POT,
                ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.CHUKA_MEN_MEDIUM.get())), 1000,
                stack(ModItems.BOILED_NOODLES_MEDIUM.get(), 1), 200, true, true), null);
        output.accept(id("pot/boiled_noodles_thick"), make(DeviceKind.POT,
                ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.CHUKA_MEN_THICK.get())), 1000,
                stack(ModItems.BOILED_NOODLES_THICK.get(), 1), 200, true, true), null);

        output.accept(id("fryer/shrimp_tempura"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BATTERED_SHRIMP.get())), 1000,
                stack(ModItems.SHRIMP_TEMPURA.get(), 1), ItemStack.EMPTY,
                stack(ModItems.TEMPURA_CRUMBS.get(), 1), 200, true, true), null);
        output.accept(id("fryer/squid_tempura"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BATTERED_SQUID.get())), 1000,
                stack(ModItems.SQUID_TEMPURA.get(), 1), ItemStack.EMPTY,
                stack(ModItems.TEMPURA_CRUMBS.get(), 1), 200, true, true), null);
        output.accept(id("fryer/pumpkin_tempura"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BATTERED_PUMPKIN.get())), 1000,
                stack(ModItems.PUMPKIN_TEMPURA.get(), 1), ItemStack.EMPTY,
                stack(ModItems.TEMPURA_CRUMBS.get(), 1), 200, true, true), null);

        output.accept(id("grill/yakitori_momo"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.YAKITORI_SKEWER_RAW.get()),
                        Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.YAKITORI_MOMO.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("grill/yakitori_momo_tare"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.YAKITORI_SKEWER_RAW.get()),
                        Ingredient.of(ModItems.SAUCE.get())), 0,
                stack(ModItems.YAKITORI_MOMO_TARE.get(), 1),
                ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("grill/salt_grilled_salmon"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(tagIngredient(itemGetter, DeviceTags.SALMON), Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.SALT_GRILLED_SALMON.get(), 1),
                ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);

        // P3-A: 0.3 の原材料と中間品
        output.accept(id("grinding/buckwheat_flour"), make(DeviceKind.STONE_MILL,
                ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("buckwheat"))), 0,
                stack(ModItems.BUCKWHEAT_FLOUR.get(), 1), 200, true, false), null);
        output.accept(id("pot/chicken_broth"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.CHICKEN_CARCASS.get())), 1000,
                stack(ModItems.CHICKEN_BROTH.get(), 1), 4800, false, false), null);
        output.accept(id("pot/boiled_takenoko"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.TAKENOKO.get())), 1000,
                stack(ModItems.BOILED_TAKENOKO.get(), 1), 600, false, false), null);
        output.accept(id("fermentation/menma"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.BOILED_TAKENOKO.get())), 0,
                stack(ModItems.MENMA.get(), 1), 3600, false, false), null);
        output.accept(id("pot/boiled_egg"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(net.minecraft.world.item.Items.EGG)), 1000,
                stack(ModItems.BOILED_EGG.get(), 1), 400, false, false), null);
        output.accept(id("fermentation/ajitama"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.BOILED_EGG.get()), Ingredient.of(ModItems.SOY_SAUCE.get())), 0,
                stack(ModItems.AJITAMA.get(), 1), 1800, false, false), null);
        output.accept(id("steaming/naruto"), make(DeviceKind.STEAMER, ModRecipes.STEAMING_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SURIMI.get()),
                        Ingredient.of(net.minecraft.world.item.Items.BEETROOT)), 500,
                stack(ModItems.NARUTO.get(), 1), 400, false, false), null);
        output.accept(id("pot/ichiran_sauce"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("chili")), Ingredient.of(ModItems.SOY_SAUCE.get()),
                        Ingredient.of(ModCrops.produce("garlic"))), 0,
                stack(ModItems.ICHIRAN_SAUCE.get(), 1), 600, false, false), null);
        output.accept(id("pot/simmered_beef"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(net.minecraft.world.item.Items.BEEF),
                        Ingredient.of(ModCrops.produce("onion")), Ingredient.of(ModItems.SAUCE.get())), 0,
                stack(ModItems.SIMMERED_BEEF.get(), 1), 1200, false, false), null);
        output.accept(id("grill/chikuwa"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SURIMI.get())), 0,
                stack(ModItems.CHIKUWA.get(), 1), 300, true, true), null);
        output.accept(id("fryer/chikuwa_tempura"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BATTERED_CHIKUWA.get())), 1000,
                stack(ModItems.CHIKUWA_TEMPURA.get(), 1), ItemStack.EMPTY,
                stack(ModItems.TEMPURA_CRUMBS.get(), 1), 200, true, true), null);
        output.accept(id("fermentation/soba_dough"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.BUCKWHEAT_FLOUR.get())), 1000,
                stack(ModItems.SOBA_DOUGH.get(), 1), 200, true, false), null);
        output.accept(id("fermentation/udon_dough"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.WHEAT_FLOUR.get()), Ingredient.of(ModItems.SALT.get())), 1000,
                stack(ModItems.UDON_DOUGH.get(), 1), 200, true, false), null);
        output.accept(id("pot/boiled_soba"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SOBA_NOODLES.get())), 1000,
                stack(ModItems.BOILED_SOBA.get(), 1), 200, true, true), null);
        output.accept(id("pot/boiled_udon"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.UDON_NOODLES.get())), 1000,
                stack(ModItems.BOILED_UDON.get(), 1), 200, true, true), null);

        // P4-A: 0.4 の原材料と中間品
        output.accept(id("pot/sauce_base"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModCrops.produce("onion")), Ingredient.of(Items.CARROT),
                        Ingredient.of(Items.APPLE)), 1000,
                stack(ModItems.SAUCE_BASE.get(), 1), 600, false, false), null);
        output.accept(id("pot/okonomi_sauce"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SAUCE_BASE.get()), Ingredient.of(ModItems.VINEGAR.get()),
                        tagIngredient(itemGetter, DeviceTags.SUGAR)), 0,
                stack(ModItems.OKONOMI_SAUCE.get(), 1), 600, false, false), null);
        output.accept(id("fermentation/mentaiko"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.TARAKO.get()), Ingredient.of(ModCrops.produce("chili"))), 0,
                stack(ModItems.MENTAIKO.get(), 1), 1800, false, false), null);
        output.accept(id("fermentation/cheese"), makeOutcome(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(Items.MILK_BUCKET), Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.CHEESE.get(), 1), ItemStack.EMPTY, stack(Items.BUCKET, 1),
                2400, false, false), null);
        output.accept(id("grinding/panko"), make(DeviceKind.STONE_MILL,
                ModRecipes.GRINDING_SERIALIZER.get(),
                List.of(Ingredient.of(Items.BREAD)), 0,
                stack(ModItems.PANKO.get(), 1), 200, true, false), null);
        output.accept(id("pot/kombu_tsukudani"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_KELP), Ingredient.of(ModItems.SOY_SAUCE.get()),
                        tagIngredient(itemGetter, DeviceTags.SUGAR)), 0,
                stack(ModItems.KOMBU_TSUKUDANI.get(), 1), 600, false, false), null);
        output.accept(id("pot/soy_milk"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.DRIED_SOYBEAN)), 1000,
                stack(ModItems.SOY_MILK.get(), 1), 600, false, false), null);
        output.accept(id("pot/yuba"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SOY_MILK.get())), 0,
                stack(ModItems.YUBA.get(), 1), 400, true, false), null);

        // P4-B: たこ焼きの具と仕上げ
        output.accept(id("fermentation/takoyaki_batter"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.WHEAT_FLOUR.get()), Ingredient.of(Items.EGG),
                        Ingredient.of(ModItems.DASHI.get())), 0,
                stack(ModItems.TAKOYAKI_BATTER.get(), 1), 600, false, false), null);
        output.accept(id("takoyaki/grilled_takoyaki"), makeOutcome(DeviceKind.TAKOYAKI_PLATE,
                ModRecipes.TAKOYAKI_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.TAKOYAKI_BATTER.get()),
                        Ingredient.of(ModItems.CHOPPED_OCTOPUS.get()),
                        Ingredient.of(ModItems.TEMPURA_CRUMBS.get())), 0,
                stack(ModItems.GRILLED_TAKOYAKI.get(), 1),
                stack(ModItems.GRILLED_TAKOYAKI.get(), 1), ItemStack.EMPTY,
                200, true, true), null);
        // P4-C: 0.4 の「返す」の族（焼き鳥・焼き魚・卵焼き・牛タン焼き・お好み焼き）
        yakitori(output, "negima", ModItems.NEGIMA_SKEWER_RAW.get(),
                ModItems.YAKITORI_NEGIMA.get(), ModItems.YAKITORI_NEGIMA_TARE.get());
        yakitori(output, "tsukune", ModItems.TSUKUNE_SKEWER_RAW.get(),
                ModItems.YAKITORI_TSUKUNE.get(), ModItems.YAKITORI_TSUKUNE_TARE.get());
        yakitori(output, "kawa", ModItems.KAWA_SKEWER_RAW.get(),
                ModItems.YAKITORI_KAWA.get(), ModItems.YAKITORI_KAWA_TARE.get());
        yakitori(output, "reba", ModItems.REBA_SKEWER_RAW.get(),
                ModItems.YAKITORI_REBA.get(), ModItems.YAKITORI_REBA_TARE.get());
        yakitori(output, "bonjiri", ModItems.BONJIRI_SKEWER_RAW.get(),
                ModItems.YAKITORI_BONJIRI.get(), ModItems.YAKITORI_BONJIRI_TARE.get());
        yakitori(output, "sunagimo", ModItems.SUNAGIMO_SKEWER_RAW.get(),
                ModItems.YAKITORI_SUNAGIMO.get(), ModItems.YAKITORI_SUNAGIMO_TARE.get());
        yakitori(output, "hatsu", ModItems.HATSU_SKEWER_RAW.get(),
                ModItems.YAKITORI_HATSU.get(), ModItems.YAKITORI_HATSU_TARE.get());

        output.accept(id("grill/salt_grilled_mackerel"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.MACKEREL_FILLET.get()), Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.GRILLED_MACKEREL.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("fermentation/saikyo_salmon"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SALMON_FILLET.get()), Ingredient.of(ModItems.MISO.get())), 0,
                stack(ModItems.SAIKYO_SALMON.get(), 1), 600, false, false), null);
        output.accept(id("grill/saikyo_grilled_salmon"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.SAIKYO_SALMON.get())), 0,
                stack(ModItems.GRILLED_SAIKYO_SALMON.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("pan/dashimaki_tamago"), makeOutcome(DeviceKind.PAN,
                ModRecipes.PAN_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(Items.EGG), Ingredient.of(ModItems.DASHI.get()),
                        Ingredient.of(ModItems.SOY_SAUCE.get())), 0,
                stack(ModItems.DASHIMAKI_TAMAGO.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("grill/grilled_beef_tongue"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.BEEF_TONGUE.get()), Ingredient.of(ModItems.SALT.get())), 0,
                stack(ModItems.GRILLED_BEEF_TONGUE.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("fermentation/okonomiyaki_batter"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.WHEAT_FLOUR.get()), Ingredient.of(Items.EGG),
                        Ingredient.of(ModCrops.produce("cabbage"))), 0,
                stack(ModItems.OKONOMIYAKI_BATTER.get(), 1), 600, false, false), null);
        output.accept(id("pan/grilled_okonomiyaki"), makeOutcome(DeviceKind.PAN,
                ModRecipes.PAN_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(ModItems.OKONOMIYAKI_BATTER.get()),
                        Ingredient.of(Items.PORKCHOP), Ingredient.of(ModItems.TEMPURA_CRUMBS.get())), 0,
                stack(ModItems.GRILLED_OKONOMIYAKI.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        // P4-D: 0.4 の「上げる」の族（天かすは天ぷら・かき揚げだけ）
        output.accept(id("fryer/kakiage"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BATTERED_KAKIAGE.get())), 1000,
                stack(ModItems.KAKIAGE.get(), 1), ItemStack.EMPTY,
                stack(ModItems.TEMPURA_CRUMBS.get(), 1), 200, true, true), null);
        output.accept(id("fryer/tonkatsu"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BREADED_PORK.get())), 1000,
                stack(ModItems.FRIED_TONKATSU.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("fryer/gyukatsu"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.BREADED_BEEF.get())), 1000,
                stack(ModItems.FRIED_GYUKATSU.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("fryer/agedashi_tofu"), makeOutcome(DeviceKind.FRYER,
                ModRecipes.FRYER_SERIALIZER.get(), oilId(),
                List.of(Ingredient.of(ModItems.DUSTED_TOFU.get())), 1000,
                stack(ModItems.FRIED_AGEDASHI_TOFU.get(), 1), ItemStack.EMPTY,
                ItemStack.EMPTY, 200, true, true), null);

        // P4-E: 握る・切る・混ぜるの族の器具レシピ（握る・調理台のレシピは JSON で持つ）
        output.accept(id("pot/beef_shigureni"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SIMMERED_BEEF.get()),
                        Ingredient.of(ModCrops.produce("ginger"))), 0,
                stack(ModItems.BEEF_SHIGURENI.get(), 1), 600, true, true), null);
        output.accept(id("pot/oyako_toji"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.CHICKEN_AND_ONION.get()), Ingredient.of(Items.EGG),
                        Ingredient.of(ModItems.TSUYU.get())), 0,
                stack(ModItems.OYAKO_TOJI.get(), 1), 400, true, true), null);
        output.accept(id("pot/katsu_toji"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.FRIED_TONKATSU.get()), Ingredient.of(Items.EGG),
                        Ingredient.of(ModItems.TSUYU.get())), 0,
                stack(ModItems.KATSU_TOJI.get(), 1), 400, true, true), null);
        output.accept(id("pot/miso_soup"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.TOFU.get()), Ingredient.of(ModItems.WAKAME.get()),
                        Ingredient.of(ModItems.MISO.get())), 500,
                stack(ModItems.MISO_SOUP.get(), 1), 400, true, true), null);
        output.accept(id("pot/amazake"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SAKE_LEES.get()), Ingredient.of(Items.SUGAR)), 500,
                stack(ModItems.AMAZAKE.get(), 1), 400, true, true), null);
        // P5-5: 天草を煮て寒天に、サトウキビを煮詰めて黒蜜にする（待つ工程。チェックはこの後切る時だけ）。
        output.accept(id("pot/kanten"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.TENGUSA.get())), 500,
                stack(ModItems.KANTEN.get(), 1), 600, false, false), null);
        output.accept(id("pot/kuromitsu"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(Items.SUGAR_CANE)), 0,
                stack(ModItems.KUROMITSU.get(), 1), 600, false, false), null);
        // こしあん・寒天・砂糖を練って固め、包丁で切って羊羹にする（チェックは切る時）。
        output.accept(id("pot/youkan_base"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.KOSHI_AN.get()), Ingredient.of(ModItems.KANTEN.get()),
                        Ingredient.of(Items.SUGAR)), 0,
                stack(ModItems.YOUKAN_BASE.get(), 1), 600, false, false), null);
        // 片栗粉を砂糖と水で火にかけて練る（混ぜる・チェックあり。きな粉と黒蜜は器の上で掛ける）。
        output.accept(id("pot/warabi_mochi_base"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.KATAKURIKO.get()), Ingredient.of(Items.SUGAR)), 500,
                stack(ModItems.WARABI_MOCHI_BASE.get(), 1), 400, true, true), null);
        output.accept(id("pot/tonjiru"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(Ingredient.of(Items.PORKCHOP), Ingredient.of(ModItems.TONJIRU_VEGETABLES.get()),
                        Ingredient.of(ModItems.MISO.get())), 500,
                stack(ModItems.TONJIRU.get(), 1), 400, true, true), null);
        output.accept(id("grill/yaki_onigiri"), make(DeviceKind.GRILL, ModRecipes.GRILL_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SALT_ONIGIRI.get()), Ingredient.of(ModItems.SOY_SAUCE.get())), 0,
                stack(ModItems.YAKI_ONIGIRI.get(), 1), 200, true, true), null);

        // P5-3: 甘味の生地・求肥・焼き物（握る・調理台のレシピは JSON で持つ）
        output.accept(id("fermentation/sweet_batter"), make(DeviceKind.SHIKOMI_DARU,
                ModRecipes.FERMENTATION_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.WHEAT_FLOUR.get()), Ingredient.of(Items.EGG),
                        tagIngredient(itemGetter, DeviceTags.SUGAR)), 0,
                stack(ModItems.SWEET_BATTER.get(), 1), 600, false, false), null);
        output.accept(id("pot/gyuhi"), make(DeviceKind.POT, ModRecipes.POT_SERIALIZER.get(),
                List.of(tagIngredient(itemGetter, DeviceTags.STEAMED_GLUTINOUS_RICE), tagIngredient(itemGetter, DeviceTags.SUGAR)), 300,
                stack(ModItems.GYUHI.get(), 1), 400, true, true), null);
        output.accept(id("pan/taiyaki"), make(DeviceKind.PAN, ModRecipes.PAN_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.RAW_TAIYAKI.get())), 0,
                stack(ModItems.TAIYAKI.get(), 1), 200, true, true), null);
        output.accept(id("pan/dorayaki_shell"), make(DeviceKind.PAN, ModRecipes.PAN_SERIALIZER.get(),
                List.of(Ingredient.of(ModItems.SWEET_BATTER.get())), 0,
                stack(ModItems.DORAYAKI_SHELL.get(), 1), 200, true, true), null);
    }

    private static void yakitori(RecipeOutput output, String part, Item raw, Item salted, Item tared) {
        output.accept(id("grill/yakitori_" + part), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(raw), Ingredient.of(ModItems.SALT.get())), 0,
                stack(salted, 1), ItemStack.EMPTY, ItemStack.EMPTY, 200, true, true), null);
        output.accept(id("grill/yakitori_" + part + "_tare"), makeOutcome(DeviceKind.GRILL,
                ModRecipes.GRILL_SERIALIZER.get(), DeviceRecipe.DEFAULT_FLUID,
                List.of(Ingredient.of(raw), Ingredient.of(ModItems.SAUCE.get())), 0,
                stack(tared, 1), ItemStack.EMPTY, ItemStack.EMPTY, 200, true, true), null);
    }

    private static ItemStack stack(net.minecraft.world.level.ItemLike item, int count) {
        return new ItemStack(item.asItem(), count);
    }

    private static DeviceRecipe make(DeviceKind kind, RecipeSerializer<?> serializer,
                                     List<Ingredient> ingredients, int water, ItemStack result, int duration,
                                     boolean requiresHandWork, boolean resultCarriesQuality) {
        return new DeviceRecipe(type(kind), serializer, ingredients, water, result, duration,
                requiresHandWork, resultCarriesQuality);
    }

    private static DeviceRecipe makeFluid(DeviceKind kind, RecipeSerializer<?> serializer,
                                          //? if >=1.21.11 {
                                          /* List<Ingredient> ingredients, int water, Identifier fluid,
                                          *///?} else {
                                          List<Ingredient> ingredients, int water, ResourceLocation fluid,
                                          //?}
                                          ItemStack result, int duration,
                                          boolean requiresHandWork, boolean resultCarriesQuality) {
        return new DeviceRecipe(type(kind), serializer, ingredients, water, fluid, result, duration,
                requiresHandWork, resultCarriesQuality);
    }

    private static DeviceRecipe makeOutcome(DeviceKind kind, RecipeSerializer<?> serializer,
                                            //? if >=1.21.11 {
                                            /* Identifier fluid, List<Ingredient> ingredients, int water,
                                            *///?} else {
                                            ResourceLocation fluid, List<Ingredient> ingredients, int water,
                                            //?}
                                            ItemStack result, ItemStack poorResult, ItemStack byproduct,
                                            int duration, boolean requiresHandWork,
                                            boolean resultCarriesQuality) {
        return new DeviceRecipe(type(kind), serializer, ingredients, water, fluid, result,
                poorResult, byproduct, duration, requiresHandWork, resultCarriesQuality);
    }

    //? if >=1.21.11 {
    /* static Identifier oilId() {
    *///?} else {
    static ResourceLocation oilId() {
    //?}
        //? if >=1.21.11 {
        /* return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "soybean_oil");
        *///?} else {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "soybean_oil");
        //?}
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.world.item.crafting.RecipeType<DeviceRecipe> type(DeviceKind kind) {
        Object raw = net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE.get(kind.recipeTypeId());
        return raw instanceof net.minecraft.world.item.crafting.RecipeType<?> type
                ? (net.minecraft.world.item.crafting.RecipeType<DeviceRecipe>) type : null;
    }

    //? if >=1.21.11 {
    /* private static ResourceKey<Recipe<?>> id(String path) {
        return ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path));
    }
    *///?} else {
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
    }
    //?}

    private static Ingredient tagIngredient(HolderGetter<Item> getter, TagKey<Item> tag) {
        //? if >=1.21.11 {
        /* return Ingredient.of(getter.get(tag).orElseThrow());
        *///?} else {
        return Ingredient.of(tag);
        //?}
    }
}
