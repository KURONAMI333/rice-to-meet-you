package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishRules;
import com.kuronami.ricetomeetyou.dish.ExtraDishes;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.loot.SquidMeatLootModifier;
import com.kuronami.ricetomeetyou.prep.CuttingRules;
import com.kuronami.ricetomeetyou.prep.ExtraPrepSetup;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.prep.PoisonMark;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** P2-5c: 0.2 の料理9品の登録・出来・盛り付け・食べる・器が戻る・毒・命名。 */
@GameTestHolder("rice_to_meet_you")
public class P2C5DishGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allExtraFixedDishesRegistered(GameTestHelper helper) {
        check(helper, ExtraDishes.ALL.size() == 8, "P2-5c must register exactly eight fixed dishes (chirashi is variable)");
        for (FixedDish dish : ExtraDishes.ALL) {
            FixedDish found = null;
            for (FixedDish candidate : DishCatalog.FIXED) {
                if (candidate.id().equals(dish.id())) {
                    found = candidate;
                    break;
                }
            }
            check(helper, found != null, dish.id() + " is not in DishCatalog.FIXED");
            check(helper, found.vessel().equals(dish.vessel()), dish.id() + " has the wrong vessel");
            check(helper, found.workType() == dish.workType(), dish.id() + " has the wrong work type");
            check(helper, found.ingredients().equals(dish.ingredients()), dish.id() + " has the wrong ingredients");
            check(helper, found.effects().equals(dish.effects()), dish.id() + " has different effects than its definition");
            Item item = BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(dish.id()));
            check(helper, item != net.minecraft.world.item.Items.AIR, dish.id() + " has no item");
            check(helper, VesselCatalog.byId(dish.vessel()) != null, dish.id() + " uses an unknown vessel");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.UNADON, ModItems.UNADON.get(), ModBlocks.DONBURI.get(),
                VesselCatalog.DONBURI, HandWorkType.LIFT, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chirashiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.CHIRASHI, ModItems.CHIRASHI.get(), ModBlocks.DONBURI.get(),
                VesselCatalog.DONBURI, HandWorkType.LIFT, Quality.SUPERB);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tessaServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.TESSA, ModItems.TESSA.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.CUT, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void araJiruServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ARA_JIRU, ModItems.ARA_JIRU.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chawanmushiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.CHAWANMUSHI, ModItems.CHAWANMUSHI.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.SUPERB);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void asariMisoServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ASARI_MISO, ModItems.ASARI_MISO.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void itawasaServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ITAWASA, ModItems.ITAWASA.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.CUT, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kimoSuiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.KIMO_SUI, ModItems.KIMO_SUI.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikaShiozukeServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.IKA_SHIOZUKE, ModItems.IKA_SHIOZUKE.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.MIX, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorQualityDishesHaveNoEffects(GameTestHelper helper) {
        for (FixedDish dish : ExtraDishes.ALL) {
            Item item = BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(dish.id()));
            ItemStack stack = new ItemStack(item);
            ModDataComponents.set(stack, ModDataComponents.QUALITY, new QualityData(Quality.POOR));
            check(helper, DishEffects.isCatalogDish(stack), dish.id() + " is not a catalog dish");
            check(helper, DishEffects.effectsFor(stack).isEmpty(), dish.id() + " has effects on POOR");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tessaPoisonOnlyWhenCutPoorly(GameTestHelper helper) {
        FishSizeRules.Params params = FishSizeRules.DEFAULT;
        CuttingRules.Result poor = CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, true, params);
        CuttingRules.Result regular = CuttingRules.cut(FishTier.MEDIUM, Quality.REGULAR, true, params);
        check(helper, poor.poison(), "a badly cut pufferfish must keep its poison");
        check(helper, !regular.poison(), "a properly cut pufferfish must not keep its poison");

        ItemStack poisonousFillet = new ItemStack(ModItems.PUFFERFISH_FILLET.get());
        ModDataComponents.set(poisonousFillet, ModDataComponents.POISON, new PoisonMark(true));
        ItemStack tessa = new ItemStack(ModItems.TESSA.get());
        check(helper, ModDataComponents.get(ExtraPrepSetup.carryPoison(poisonousFillet, tessa), ModDataComponents.POISON) != null,
                "tessa did not inherit the poison mark");
        check(helper, ModDataComponents.get(tessa, ModDataComponents.POISON).poisonous(), "tessa's poison mark is not poisonous");

        ItemStack cleanFillet = new ItemStack(ModItems.PUFFERFISH_FILLET.get());
        ItemStack cleanTessa = new ItemStack(ModItems.TESSA.get());
        check(helper, ModDataComponents.get(ExtraPrepSetup.carryPoison(cleanFillet, cleanTessa), ModDataComponents.POISON) == null,
                "tessa inherited poison from a clean fillet");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonAndChirashiAreNotRenamedByToppings(GameTestHelper helper) {
        String defaultName = DishRules.nameFor(DishCatalog.KAISENDON,
                List.of("rice_to_meet_you:eel_fillet"));
        check(helper, defaultName.equals(DishCatalog.KAISENDON.id()),
                "an eel topping must not rename kaisendon");
        String chirashiName = DishRules.nameFor(DishCatalog.KAISENDON,
                List.of("rice_to_meet_you:sashimi_piece"));
        check(helper, chirashiName.equals(DishCatalog.KAISENDON.id()),
                "a sashimi topping must not rename kaisendon");
        boolean unadonVariable = false;
        for (var other : DishCatalog.VARIABLE) {
            unadonVariable |= other.id().equals(ExtraDishes.UNADON.id());
        }
        check(helper, !unadonVariable, "unadon is a variable dish and can be renamed");
        // ちらしは具を好きに並べる料理だが、何を載せても名前は変わらない（DESIGN 4.6.7）。
        String chirashiByToppings = DishRules.nameFor(DishCatalog.CHIRASHI,
                List.of("rice_to_meet_you:tuna_akami", "minecraft:salmon"));
        check(helper, chirashiByToppings.equals(DishCatalog.CHIRASHI.id()), "toppings renamed chirashi");
        helper.succeed();
    }

    private static void serveAndEat(GameTestHelper helper, FixedDish dish, Item dishItem, Block vesselBlock,
                                    VesselDefinition definition, HandWorkType workType, Quality quality) {
        check(helper, dish.workType() == workType, dish.id() + " has the wrong work type");
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, vesselBlock.defaultBlockState());
        VesselBlockEntity vessel = ForgeTestSupport.blockEntity(helper, pos);
        check(helper, vessel != null, dish.id() + " vessel has no block entity");
        check(helper, vessel.definition().id().equals(definition.id()),
                dish.id() + " was placed on the wrong vessel");

        ItemStack serving = new ItemStack(dishItem);
        ModDataComponents.set(serving, ModDataComponents.QUALITY, new QualityData(quality));
        Player player = mockPlayer(helper, serving, false);
        BlockState state = helper.getBlockState(pos);
        float[] uv = uv(0, definition);
        check(helper, ForgeTestSupport.useItemOn(state, player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv)) == InteractionResult.SUCCESS,
                dish.id() + " was refused by its vessel");
        check(helper, vessel.contents().count() == 1, dish.id() + " was not placed on the vessel");

        ItemStack placed = vessel.contents().placedItems().get(0);
        check(helper, itemId(placed).equals(dish.id()), "the vessel holds " + itemId(placed)
                + " instead of " + dish.id());
        check(helper, ModDataComponents.get(placed, ModDataComponents.QUALITY).quality() == quality,
                dish.id() + " lost its quality on the vessel");
        int expectedEffects = quality == Quality.POOR ? 0 : dish.effects().size();
        check(helper, DishEffects.effectsFor(placed).size() == expectedEffects,
                dish.id() + " serves " + DishEffects.effectsFor(placed).size() + " effects instead of " + expectedEffects);

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), eater, hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                dish.id() + " could not be eaten");
        check(helper, helper.getBlockState(pos).is(vesselBlock), dish.id() + " removed the vessel after eating");
        check(helper, !hasItem(eater, vesselBlock.asItem()), dish.id() + " duplicated the vessel into the hand");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void codButcheringGivesSashimiAndAra(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        BlockPos absolute = helper.absolutePos(pos);
        Quality[] qualities = {Quality.FINE, Quality.SUPERB};
        int[] expectedSashimiCounts = {2, 3};
        for (int round = 0; round < qualities.length; round++) {
            Quality quality = qualities[round];
            int expectedSashimi = expectedSashimiCounts[round];
            ForgeTestSupport.clearDroppedItems(helper);
            table.setMaterial(new ItemStack(Items.COD));
            cutWith(table, absolute, quality);
            check(helper, countDrops(helper, ModItems.ARA.get()) == 1,
                    quality + " cod cut must give exactly one ara");
            check(helper, countDrops(helper, Items.COD) == 0, quality + " cod was not consumed");
            check(helper, countFilletDrops(helper) == 0, "cod must not give a fish fillet");
            check(helper, countDrops(helper, ModItems.TUNA_AKAMI_FILLET.get()) == 0
                    && countDrops(helper, ModItems.SEA_BREAM_FILLET.get()) == 0,
                    "cod gave another fish's fillet");
            int sashimi = 0;
            for (var drop : ForgeTestSupport.items(helper)) {
                ItemStack stack = drop.getItem();
                if (stack.is(ModItems.SASHIMI_PIECE.get())) {
                    sashimi += stack.getCount();
                    var ingredients = ModDataComponents.getIngredients(stack);
                    check(helper, ingredients.size() == 1 && ingredients.get(0).id().equals("minecraft:cod"),
                            "cod sashimi must carry minecraft:cod as its ingredient: " + ingredients);
                }
            }
            check(helper, sashimi == expectedSashimi,
                    quality + " medium cod must give " + expectedSashimi + " sashimi pieces, got " + sashimi);
            check(helper, table.material().isEmpty(), "the cod is still on the table");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eelButcheringGivesFilletsAndRareLiver(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        BlockPos absolute = helper.absolutePos(pos);
        int lastFillets = 0;
        for (int i = 0; i < 64; i++) {
            table.setMaterial(new ItemStack(ModItems.RAW_EEL.get()));
            cutWith(table, absolute, Quality.SUPERB);
            check(helper, table.material().isEmpty(), "the eel was not consumed on cut " + i);
            int fillets = countDrops(helper, ModItems.EEL_FILLET.get());
            check(helper, fillets > lastFillets, "cut " + i + " gave no eel fillet");
            lastFillets = fillets;
        }
        int livers = countDrops(helper, ModItems.EEL_LIVER.get());
        check(helper, livers >= 1, "eel liver never appeared in 64 cuts");
        check(helper, livers < 64, "eel liver appeared on every cut");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void squidGutsAreRareButPossible(GameTestHelper helper) {
        RandomSource random = RandomSource.create(42L);
        int withGuts = 0;
        for (int i = 0; i < 200; i++) {
            ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
            SquidMeatLootModifier.addGuts(loot, random);
            int guts = 0;
            for (ItemStack stack : loot) {
                if (stack.getItem() == ModItems.SQUID_GUTS.get()) {
                    guts++;
                }
            }
            check(helper, guts <= 1, "addGuts added more than one guts");
            if (guts == 1) {
                withGuts++;
            }
        }
        check(helper, withGuts >= 1 && withGuts < 200, "squid guts must be rare but possible: " + withGuts);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pufferfishCuttingMakesPoisonousTessaThatPoisonsEater(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        BlockPos absolute = helper.absolutePos(pos);

        table.setMaterial(new ItemStack(Items.PUFFERFISH));
        cutWith(table, absolute, Quality.POOR);
        ItemStack poisonousFillet = findDrop(helper, ModItems.PUFFERFISH_FILLET.get());
        check(helper, !poisonousFillet.isEmpty(), "poor work gave no pufferfish fillet");
        check(helper, ModDataComponents.get(poisonousFillet, ModDataComponents.POISON) != null
                && ModDataComponents.get(poisonousFillet, ModDataComponents.POISON).poisonous(),
                "poor work did not poison the fillet");

        table.setMaterial(poisonousFillet);
        cutWith(table, absolute, Quality.SUPERB);
        ItemStack tessa = findDrop(helper, ModItems.TESSA.get());
        check(helper, !tessa.isEmpty(), "cutting a pufferfish fillet gave no tessa");
        check(helper, ModDataComponents.get(tessa, ModDataComponents.POISON) != null
                && ModDataComponents.get(tessa, ModDataComponents.POISON).poisonous(), "tessa did not inherit the poison mark");
        check(helper, ModDataComponents.getQuality(tessa) == Quality.POOR,
                "poor poisonous fillet must not be rescued to higher quality");

        Player eater = placeAndEat(helper, tessa, ModBlocks.PLATE.get(), VesselCatalog.PLATE);
        check(helper, eater.hasEffect(MobEffects.POISON), "eating poisonous tessa did not apply poison");
        check(helper, eater.getEffect(MobEffects.POISON).getAmplifier() == 1,
                "poison amplifier does not match the vanilla pufferfish");
        check(helper, eater.hasEffect(MobEffects.HUNGER) && eater.hasEffect(MobEffects.CONFUSION),
                "the vanilla pufferfish hunger and nausea are missing");

        Player handheld = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.applyPoison(tessa, handheld);
        check(helper, handheld.hasEffect(MobEffects.POISON), "the handheld path did not apply poison");

        ItemStack nigiri = NigiriRecipes.create(poisonousFillet, Quality.REGULAR);
        check(helper, itemId(nigiri).equals("rice_to_meet_you:pufferfish_nigiri"),
                "the poisonous fillet did not make a pufferfish nigiri");
        check(helper, ModDataComponents.get(nigiri, ModDataComponents.POISON) != null
                && ModDataComponents.get(nigiri, ModDataComponents.POISON).poisonous(), "the nigiri lost the poison mark");

        ItemStack cleanTessa = ExtraPrepSetup.createTessa(
                new ItemStack(ModItems.PUFFERFISH_FILLET.get()), Quality.SUPERB);
        Player clean = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.applyPoison(cleanTessa, clean);
        check(helper, !clean.hasEffect(MobEffects.POISON), "a clean tessa poisoned the eater");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonIsAssembledFromRiceAndKabayakiQuality(GameTestHelper helper) {
        check(helper, BowlAssembly.BOWL_DISH_IDS.contains("rice_to_meet_you:unadon"),
                "unadon is not assembled in a bowl");
        check(helper, ExtraDishes.UNADON.ingredients().equals(
                List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:kabayaki")),
                "unadon is not made of cooked rice and kabayaki");

        ItemStack superb = new ItemStack(ModItems.KABAYAKI.get());
        ModDataComponents.set(superb, ModDataComponents.QUALITY, new QualityData(Quality.SUPERB));
        ItemStack assembled = assembleInDonburi(superb);
        check(helper, itemId(assembled).equals("rice_to_meet_you:unadon"), "kabayaki and rice did not make unadon");
        check(helper, ModDataComponents.getQuality(assembled) == Quality.SUPERB, "unadon lost the superb quality");

        ItemStack regular = new ItemStack(ModItems.KABAYAKI.get());
        ModDataComponents.set(regular, ModDataComponents.QUALITY, new QualityData(Quality.REGULAR));
        ItemStack plain = assembleInDonburi(regular);
        check(helper, itemId(plain).equals("rice_to_meet_you:unadon"), "regular kabayaki did not make unadon");
        check(helper, ModDataComponents.getQuality(plain) == Quality.REGULAR, "unadon did not keep regular quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nineDishesHaveTheCraftingPathsFromTheDecision(GameTestHelper helper) {
        DeviceRecipe kabayaki = device(helper, "grill/kabayaki");
        check(helper, kabayaki.result().getItem() == ModItems.KABAYAKI.get(), "kabayaki recipe result is wrong");
        expectIngredients(helper, kabayaki, ModItems.EEL_FILLET.get());
        check(helper, kabayaki.requiresHandWork() && kabayaki.resultCarriesQuality(),
                "kabayaki must need hand work and carry quality");

        DeviceRecipe surimi = device(helper, "pounding/surimi");
        check(helper, surimi.result().getItem() == ModItems.SURIMI.get(), "surimi recipe result is wrong");
        expectIngredients(helper, surimi, Items.COD);

        GripRecipe chirashi = grip(helper, "grip/chirashi");
        check(helper, chirashi.input().test(new ItemStack(ModItems.SUSHI_RICE.get())),
                "chirashi has no sushi rice");
        check(helper, chirashi.second().test(new ItemStack(ModItems.SASHIMI_PIECE.get())),
                "chirashi has no sashimi piece");

        expectDevice(helper, "pot/ara_jiru", ModItems.ARA_JIRU.get(),
                ModItems.ARA.get(), ModItems.MISO.get(), ModItems.DASHI.get());
        expectDevice(helper, "pot/asari_miso", ModItems.ASARI_MISO.get(),
                ModItems.CLAM.get(), ModItems.MISO.get(), ModItems.DASHI.get());
        expectDevice(helper, "pot/kimo_sui", ModItems.KIMO_SUI.get(),
                ModItems.EEL_LIVER.get(), ModItems.DASHI.get());
        expectDevice(helper, "steaming/chawanmushi", ModItems.CHAWANMUSHI.get(),
                Items.EGG, ModItems.DASHI.get(), ModItems.HOT_WATER.get());
        expectDevice(helper, "steaming/kamaboko", ModItems.KAMABOKO.get(), ModItems.SURIMI.get());
        expectDevice(helper, "fermentation/ika_shiozuke", ModItems.IKA_SHIOZUKE.get(),
                ModItems.SQUID_GUTS.get(), ModItems.RAW_SQUID.get(), ModItems.SALT.get());

        PrepTableRecipe itawasa = prep(helper, "prep_table/itawasa");
        check(helper, itawasa.result().getItem() == ModItems.ITAWASA.get(), "itawasa recipe result is wrong");
        check(helper, itawasa.matchesInput(new ItemStack(ModItems.KAMABOKO.get())),
                "itawasa does not take kamaboko");
        check(helper, itawasa.matchesSecond(new ItemStack(
                BuiltInRegistries.ITEM.get(new ResourceLocation("rice_to_meet_you:wasabi")))),
                "itawasa does not take wasabi");

        for (String path : List.of("grip/unadon", "prep_table/tessa", "prep_table/eel_fillet",
                "prep_table/eel_liver", "prep_table/squid_guts", "prep_table/ara")) {
            check(helper, helper.getLevel().getRecipeManager()
                    .byKey(new ResourceLocation("rice_to_meet_you", path)).isEmpty(),
                    "stale recipe is still loaded: " + path);
        }
        helper.succeed();
    }

    private static void cutWith(PrepTableBlockEntity table, BlockPos absolute, Quality quality) {
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, absolute, PrepTableBlock.CUT_RECIPE,
                table.currentMaterials(), HandWorkType.CUT);
        List<CheckOutcome> outcomes = switch (quality) {
            case POOR -> List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS);
            case REGULAR -> List.of(CheckOutcome.GREAT, CheckOutcome.GOOD, CheckOutcome.MISS);
            case FINE -> List.of(CheckOutcome.GOOD, CheckOutcome.GOOD, CheckOutcome.GOOD);
            case SUPERB -> List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT);
        };
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
    }

    private static int countDrops(GameTestHelper helper, Item item) {
        int count = 0;
        for (var drop : ForgeTestSupport.items(helper)) {
            if (drop.getItem().getItem() == item) {
                count += drop.getItem().getCount();
            }
        }
        return count;
    }

    private static int countFilletDrops(GameTestHelper helper) {
        int count = 0;
        for (var drop : ForgeTestSupport.items(helper)) {
            if (com.kuronami.ricetomeetyou.prep.PrepTags.isFillet(drop.getItem())) {
                count += drop.getItem().getCount();
            }
        }
        return count;
    }

    private static ItemStack findDrop(GameTestHelper helper, Item item) {
        for (var drop : ForgeTestSupport.items(helper)) {
            if (drop.getItem().getItem() == item) {
                return drop.getItem().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static Player placeAndEat(GameTestHelper helper, ItemStack serving, Block vesselBlock,
                                      VesselDefinition definition) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, vesselBlock.defaultBlockState());
        Player server = mockPlayer(helper, serving.copy(), false);
        BlockState state = helper.getBlockState(pos);
        BlockPos absolute = helper.absolutePos(pos);
        check(helper, ForgeTestSupport.useItemOn(state, server.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), server, InteractionHand.MAIN_HAND, hitAt(absolute, uv(0, definition)))
                == InteractionResult.SUCCESS, "the plate refused the dish");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), eater, hitAt(absolute, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "the plate did not serve the dish");
        return eater;
    }

    private static ItemStack assembleInDonburi(ItemStack kabayaki) {
        List<ItemStack> parts = List.of(new ItemStack(ModItems.COOKED_RICE.get()), kabayaki.copy());
        FixedDish matched = BowlAssembly.match(VesselCatalog.DONBURI.id(), parts);
        return matched == null ? ItemStack.EMPTY : BowlAssembly.assemble(matched, parts);
    }

    private static DeviceRecipe device(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(new ResourceLocation("rice_to_meet_you", path))
                .orElseThrow();
    }

    private static GripRecipe grip(GameTestHelper helper, String path) {
        return (GripRecipe) helper.getLevel().getRecipeManager()
                .byKey(new ResourceLocation("rice_to_meet_you", path))
                .orElseThrow();
    }

    private static PrepTableRecipe prep(GameTestHelper helper, String path) {
        return (PrepTableRecipe) helper.getLevel().getRecipeManager()
                .byKey(new ResourceLocation("rice_to_meet_you", path))
                .orElseThrow();
    }

    private static void expectDevice(GameTestHelper helper, String path, Item result, Item... ingredients) {
        DeviceRecipe recipe = device(helper, path);
        check(helper, recipe.result().getItem() == result, path + " has the wrong result");
        expectIngredients(helper, recipe, ingredients);
    }

    private static void expectIngredients(GameTestHelper helper, DeviceRecipe recipe, Item... expected) {
        check(helper, recipe.ingredients().size() == expected.length, "wrong ingredient count in a recipe");
        for (Item item : expected) {
            boolean found = false;
            for (Ingredient ingredient : recipe.ingredients()) {
                found |= ingredient.test(new ItemStack(item));
            }
            check(helper, found, "missing ingredient " + BuiltInRegistries.ITEM.getKey(item));
        }
    }

    private static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static float[] uv(int index, VesselDefinition definition) {
        int column = index % definition.columns();
        int row = index / definition.columns();
        return new float[]{
                (column + 0.5F) / definition.columns(),
                (row + 0.5F) / definition.rows()
        };
    }

    private static BlockHitResult hitAt(BlockPos pos, float[] uv) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) uv[0], pos.getY() + 1.0D, pos.getZ() + (double) uv[1]),
                Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
