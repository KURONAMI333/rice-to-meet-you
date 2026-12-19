package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P5dDishes;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipes;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 0.5 P5-3: 練り切り4種・たい焼き・どら焼き・求肥・いちご大福・桜餅の受入。 */
@GameTestHolder("rice_to_meet_you")
public class P5dGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    private static final List<String> NEW_ITEMS = List.of(
            "nerikiri_mold_sakura", "nerikiri_mold_asagao", "nerikiri_mold_momiji", "nerikiri_mold_tsubaki",
            "taiyaki_mold", "sweet_batter", "gyuhi", "raw_taiyaki", "dorayaki_shell", "ichigo_an",
            "sakura_mochi_base", "nerikiri_sakura", "nerikiri_asagao", "nerikiri_momiji", "nerikiri_tsubaki",
            "taiyaki", "dorayaki", "ichigo_daifuku", "sakura_mochi");

    private static final String[] NERIKIRI = {"sakura", "asagao", "momiji", "tsubaki"};

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP5dItemsAreRegistered(GameTestHelper helper) {
        for (String path : NEW_ITEMS) {
            check(helper, BuiltInRegistries.ITEM.containsKey(rl(path)), "missing item: " + path);
        }
        for (FixedDish dish : P5dDishes.ALL) {
            check(helper, com.kuronami.ricetomeetyou.dish.DishCatalog.FIXED.contains(dish),
                    "dish is not registered: " + dish.id());
        }
        helper.succeed();
    }

    /** (a) 木型ごとに練り切りが決まり、別の木型では別の物になり、握るチェックの出来が付く。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eachMoldPressesItsOwnNerikiri(GameTestHelper helper) {
        ItemStack whiteAn = new ItemStack(ModItems.WHITE_AN.get());
        Item[] molds = {ModItems.NERIKIRI_MOLD_SAKURA.get(), ModItems.NERIKIRI_MOLD_ASAGAO.get(),
                ModItems.NERIKIRI_MOLD_MOMIJI.get(), ModItems.NERIKIRI_MOLD_TSUBAKI.get()};
        Item[] dishes = {ModItems.NERIKIRI_SAKURA.get(), ModItems.NERIKIRI_ASAGAO.get(),
                ModItems.NERIKIRI_MOMIJI.get(), ModItems.NERIKIRI_TSUBAKI.get()};
        for (int i = 0; i < NERIKIRI.length; i++) {
            GripRecipe recipe = gripRecipe(helper, "grip/nerikiri_" + NERIKIRI[i]);
            check(helper, recipe != null, "missing grip recipe for nerikiri " + NERIKIRI[i]);
            check(helper, recipe.needsTool() && recipe.tool().equals(rl("nerikiri_mold_" + NERIKIRI[i])),
                    "the wrong mold is required for nerikiri " + NERIKIRI[i]);
            check(helper, !recipe.matches(whiteAn, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY),
                    "white an can be pressed into nerikiri without a mold");
            check(helper, recipe.matches(whiteAn, ItemStack.EMPTY, new ItemStack(molds[i]), ItemStack.EMPTY),
                    "the " + NERIKIRI[i] + " mold cannot press its nerikiri");
            for (int j = 0; j < NERIKIRI.length; j++) {
                if (i == j) {
                    continue;
                }
                check(helper, !recipe.matches(whiteAn, ItemStack.EMPTY, new ItemStack(molds[j]), ItemStack.EMPTY),
                        "the " + NERIKIRI[j] + " mold made " + NERIKIRI[i] + " nerikiri");
            }
            ItemStack made = GripRecipes.create(recipe, Quality.SUPERB);
            check(helper, made.getItem() == dishes[i],
                    "the " + NERIKIRI[i] + " mold made the wrong nerikiri");
            check(helper, ModDataComponents.getQuality(made) == Quality.SUPERB,
                    "nerikiri " + NERIKIRI[i] + " did not carry the grip quality");
        }
        check(helper, GripRecipes.find(helper.getLevel(), whiteAn, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY) == null, "white an was gripped into a dish with no mold");
        helper.succeed();
    }

    /** (b) たい焼きは竈の上のたい焼き器で生地とあんこを返して焼き、チェックの出来を引き継ぐ。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void taiyakiNeedsTheMakerAndBakesOnTheKamado(GameTestHelper helper) {
        DeviceRecipe recipe = deviceRecipe(helper, "taiyaki/taiyaki");
        check(helper, recipe != null, "taiyaki/taiyaki is missing");
        check(helper, recipe.result().getItem() == ModItems.TAIYAKI.get(), "taiyaki/taiyaki has the wrong result");
        check(helper, checked(recipe), "taiyaki has no checked turn work");
        check(helper, recipe.ingredients().size() == 2
                && recipe.ingredients().get(0).test(new ItemStack(ModItems.SWEET_BATTER.get()))
                && recipe.ingredients().get(1).test(new ItemStack(ModItems.ADZUKI_PASTE.get())),
                "taiyaki/taiyaki does not take sweet batter and red bean paste");
        DeviceRecipe fromRaw = deviceRecipe(helper, "taiyaki/taiyaki_from_raw");
        check(helper, fromRaw != null && fromRaw.result().getItem() == ModItems.TAIYAKI.get()
                && fromRaw.ingredients().get(0).test(new ItemStack(ModItems.RAW_TAIYAKI.get())),
                "taiyaki/taiyaki_from_raw no longer bakes a raw taiyaki");

        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.TAIYAKI_MOLD.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.SWEET_BATTER.get()), false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_B,
                new ItemStack(ModItems.ADZUKI_PASTE.get()), false);
        check(helper, !device.startHandWork(UUID.randomUUID()),
                "the taiyaki maker started without heat from the kamado");
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        UUID worker = UUID.randomUUID();
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, device.startHandWork(worker), "the taiyaki maker did not start taiyaki");
            WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.GREAT), device);
            tick(device, 30);
            ItemStack out = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, out.getItem() == ModItems.TAIYAKI.get(), "the taiyaki maker did not bake taiyaki");
            check(helper, ModDataComponents.getQuality(out) != null,
                    "the taiyaki maker did not carry the turn quality");
            check(helper, ModDataComponents.getQuality(out) == Quality.SUPERB,
                    "the taiyaki maker carried the wrong turn quality: " + ModDataComponents.getQuality(out));
        } finally {
            WorkRecordManager.discard(worker, abs);
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (b) どら焼きの皮は生地をフライパンで焼き、あんを握って挟むと皮の出来を引き継ぐ。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dorayakiBakesAShellAndFillsIt(GameTestHelper helper) {
        ItemStack shell = bake(helper, new ItemStack(ModItems.SWEET_BATTER.get()),
                ModItems.DORAYAKI_SHELL.get(), "pan/dorayaki_shell", Quality.SUPERB);
        GripRecipe fill = gripRecipe(helper, "grip/dorayaki");
        check(helper, fill != null, "grip/dorayaki is missing");
        check(helper, fill.partQuality(), "dorayaki does not carry the quality of the baked shell");
        check(helper, fill.matches(shell, new ItemStack(ModItems.ADZUKI_PASTE.get())),
                "a shell and red bean paste do not make dorayaki");
        Quality expected = QualityRules.dishQuality(Quality.SUPERB, false,
                ModDataComponents.peekQuality(shell));
        ItemStack made = GripRecipes.create(fill, expected);
        check(helper, made.getItem() == ModItems.DORAYAKI.get(), "the shell and an did not make dorayaki");
        check(helper, ModDataComponents.getQuality(made) == expected, "dorayaki lost the shell quality");
        check(helper, expected == Quality.SUPERB, "a superb grip over a superb shell must end as superb");

        ItemStack poorerShell = quality(new ItemStack(ModItems.DORAYAKI_SHELL.get()), Quality.FINE);
        Quality weaker = QualityRules.dishQuality(Quality.SUPERB, false,
                ModDataComponents.peekQuality(poorerShell));
        check(helper, weaker == Quality.FINE, "a fine shell must cap the filling quality at fine");
        check(helper, ModDataComponents.getQuality(GripRecipes.create(fill, weaker)) == Quality.FINE,
                "dorayaki did not carry the capped quality");
        helper.succeed();
    }

    /** (c) 求肥は蒸したもち米を鍋で練って作り、いちごあんと合わせていちご大福になる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gyuhiWrapsStrawberryAndAnIntoIchigoDaifuku(GameTestHelper helper) {
        DeviceRecipe gyuhi = deviceRecipe(helper, "pot/gyuhi");
        check(helper, gyuhi.result().getItem() == ModItems.GYUHI.get(), "pot/gyuhi has the wrong result");
        check(helper, gyuhi.requiresHandWork() && gyuhi.resultCarriesQuality(),
                "gyuhi must be kneaded with a check and carry its quality");
        check(helper, gyuhi.ingredients().get(0).test(new ItemStack(ModItems.STEAMED_GLUTINOUS_RICE.get())),
                "gyuhi does not take steamed glutinous rice");

        GripRecipe an = gripRecipe(helper, "grip/ichigo_an");
        check(helper, an != null && an.matches(new ItemStack(ModItems.ADZUKI_PASTE.get()),
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("strawberry").asItem())),
                "strawberry and an do not make ichigo an");
        ItemStack anStack = GripRecipes.create(an, Quality.SUPERB);
        check(helper, anStack.getItem() == ModItems.ICHIGO_AN.get(), "grip/ichigo_an made the wrong item");

        GripRecipe wrap = gripRecipe(helper, "grip/ichigo_daifuku");
        check(helper, wrap != null && wrap.partQuality(), "ichigo daifuku must carry its part quality");
        ItemStack gyuhiStack = quality(new ItemStack(ModItems.GYUHI.get()), Quality.FINE);
        check(helper, wrap.matches(gyuhiStack, anStack), "gyuhi and ichigo an do not make ichigo daifuku");
        Quality expected = QualityRules.dishQuality(Quality.SUPERB, false,
                ModDataComponents.peekQuality(gyuhiStack), ModDataComponents.peekQuality(anStack));
        ItemStack made = GripRecipes.create(wrap, expected);
        check(helper, made.getItem() == ModItems.ICHIGO_DAIFUKU.get(), "the wrap did not make ichigo daifuku");
        check(helper, ModDataComponents.getQuality(made) == Quality.FINE, "ichigo daifuku lost the gyuhi quality");
        helper.succeed();
    }

    /** (d) 桜餅は道明寺であんを包み、バニラの桜の葉を巻く。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakuraMochiUsesVanillaCherryLeaves(GameTestHelper helper) {
        GripRecipe base = gripRecipe(helper, "grip/sakura_mochi_base");
        check(helper, base != null && base.matches(new ItemStack(ModItems.STEAMED_GLUTINOUS_RICE.get()),
                new ItemStack(ModItems.ADZUKI_PASTE.get())), "the domyoji base cannot be made");
        ItemStack baseStack = GripRecipes.create(base, Quality.SUPERB);
        check(helper, baseStack.getItem() == ModItems.SAKURA_MOCHI_BASE.get(), "grip made the wrong base");

        GripRecipe leaf = gripRecipe(helper, "grip/sakura_mochi");
        check(helper, leaf != null && leaf.partQuality(), "sakura mochi must carry the wrapped part's quality");
        ItemStack leaves = new ItemStack(Items.CHERRY_LEAVES);
        check(helper, leaf.matches(baseStack, leaves), "a cherry leaf does not wrap the domyoji base");
        ItemStack made = GripRecipes.create(leaf, ModDataComponents.peekQuality(baseStack));
        check(helper, made.getItem() == ModItems.SAKURA_MOCHI.get(), "the leaf did not make sakura mochi");
        check(helper, ModDataComponents.getQuality(made) == Quality.SUPERB, "sakura mochi lost the grip quality");
        check(helper, P5dDishes.SAKURA_MOCHI.ingredients()
                .contains("rice_to_meet_you:sakura_mochi"), "the sakura mochi dish lost its item");
        helper.succeed();
    }

    /** (e) 0.1 の大福のレシピと出力は変わっていない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daifukuFromZeroPointOneIsUnchanged(GameTestHelper helper) {
        GripRecipe daifuku = gripRecipe(helper, "grip/daifuku");
        check(helper, daifuku != null, "the 0.1 daifuku recipe is missing");
        ItemStack mochi = new ItemStack(ModItems.MOCHI.get());
        ItemStack an = new ItemStack(ModItems.ADZUKI_PASTE.get());
        check(helper, daifuku.input().test(mochi) && daifuku.second().test(an),
                "the daifuku ingredients changed");
        check(helper, !daifuku.needsTool(), "the daifuku recipe now needs a tool");
        ItemStack made = GripRecipes.create(daifuku, Quality.SUPERB);
        check(helper, made.getItem() == ModItems.DAIFUKU.get(), "the daifuku output changed");
        check(helper, GripRecipes.find(helper.getLevel(), mochi, an, ItemStack.EMPTY, ItemStack.EMPTY) != null,
                "a plain mochi and an are no longer gripped into daifuku");
        helper.succeed();
    }

    /** 新しい料理はすべて、チェックのある手の作業で出来た品を皿に1つ載せる形で登録されている。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP5dDishHasACheckedHandWork(GameTestHelper helper) {
        for (FixedDish dish : P5dDishes.ALL) {
            check(helper, dish.vessel().equals("plate") && dish.ingredients().size() == 1
                    && dish.ingredients().get(0).equals(dish.id()),
                    dish.id() + " does not plate its own checked item");
            check(helper, dish.workType() != null, dish.id() + " has no hand work type");
        }
        for (String name : NERIKIRI) {
            GripRecipe recipe = gripRecipe(helper, "grip/nerikiri_" + name);
            check(helper, recipe != null && recipe.needsTool(),
                    "nerikiri " + name + " has no checked mold work");
        }
        check(helper, checked(deviceRecipe(helper, "taiyaki/taiyaki")), "taiyaki has no checked maker work");
        check(helper, checked(deviceRecipe(helper, "pan/dorayaki_shell")), "dorayaki has no checked pan work");
        check(helper, checked(deviceRecipe(helper, "pot/gyuhi")), "gyuhi has no checked pot work");
        check(helper, gripRecipe(helper, "grip/dorayaki").partQuality(), "dorayaki has no checked filling work");
        check(helper, gripRecipe(helper, "grip/ichigo_daifuku").partQuality(),
                "ichigo daifuku has no checked wrap work");
        check(helper, gripRecipe(helper, "grip/sakura_mochi").partQuality(),
                "sakura mochi has no checked leaf work");
        helper.succeed();
    }

    private static boolean checked(DeviceRecipe recipe) {
        return recipe.requiresHandWork() && recipe.resultCarriesQuality();
    }

    private static ItemStack bake(GameTestHelper helper, ItemStack input, Item result,
                                  String recipeId, Quality outcome) {
        DeviceRecipe recipe = deviceRecipe(helper, recipeId);
        check(helper, recipe.result().getItem() == result, recipeId + " has the wrong result");
        check(helper, checked(recipe), recipeId + " has no check");
        check(helper, recipe.ingredients().get(0).test(input), recipeId + " does not take the input");
        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.PAN.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, quality(input.copy(), Quality.FINE), false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        UUID worker = UUID.randomUUID();
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, device.startHandWork(worker), "the pan did not start " + recipeId);
            WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.GREAT), device);
            tick(device, 30);
            ItemStack out = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, out.getItem() == result, "the pan did not bake " + result);
            check(helper, ModDataComponents.getQuality(out) != null,
                    "the pan did not carry the turn quality");
            check(helper, ModDataComponents.getQuality(out) == outcome,
                    "the pan carried the wrong turn quality: " + ModDataComponents.getQuality(out));
            return out;
        } finally {
            WorkRecordManager.discard(worker, abs);
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    private static GripRecipe gripRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        return found.isPresent() && found.get().value() instanceof GripRecipe grip ? grip : null;
    }

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        return found.isPresent() && found.get().value() instanceof DeviceRecipe recipe ? recipe : null;
    }

    private static ItemStack quality(ItemStack stack, Quality quality) {
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static DeviceBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static IItemHandler handler(GameTestHelper helper, BlockPos abs) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, "no item capability on the device");
        return items;
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD, path);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
