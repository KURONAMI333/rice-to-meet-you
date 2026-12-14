package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P5eDishes;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.KakigoriShaving;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselContents;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;
import com.kuronami.ricetomeetyou.work.WorkStartInfo;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 0.5 P5-5: 寒天・黒蜜・片栗粉、かき氷削り器、かき氷3品・羊羹・あんみつ・わらび餅の受入。 */
@GameTestHolder("rice_to_meet_you")
public class P5eGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    private static final List<String> NEW_ITEMS = List.of("kanten", "kuromitsu", "katakuriko",
            "kakigori_shaver", "shaved_ice", "kanten_cut", "youkan_base", "warabi_mochi_base",
            "kakigori_matcha", "kakigori_azuki", "kakigori_ichigo", "youkan", "anmitsu", "warabi_mochi");

    private static final List<String> CHECKED_PARTS = List.of("shaved_ice", "youkan", "kanten_cut",
            "warabi_mochi_base");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP5eItemsAreRegistered(GameTestHelper helper) {
        for (String path : NEW_ITEMS) {
            check(helper, BuiltInRegistries.ITEM.containsKey(rl(path)), "missing item: " + path);
        }
        helper.succeed();
    }

    /** (a) 天草・サトウキビ・ジャガイモが実際の器具の経路で寒天・黒蜜・片栗粉になる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void materialsComeFromTheirDevices(GameTestHelper helper) {
        cookInPot(helper, new ItemStack(ModItems.TENGUSA.get()), ModItems.KANTEN.get(),
                DeviceBlockEntity.BUCKET_AMOUNT, "pot/kanten");
        cookInPot(helper, new ItemStack(Items.SUGAR_CANE), ModItems.KUROMITSU.get(), 0, "pot/kuromitsu");
        grind(helper, new ItemStack(Items.POTATO), ModItems.KATAKURIKO.get(), "grinding/katakuriko");

        var shaver = helper.getLevel().getRecipeManager().byKey(rl("kakigori_shaver"));
        check(helper, shaver.isPresent(), "the shaver has no crafting recipe");
        helper.succeed();
    }

    /** (b) 削り器を持って氷を回すとチェックが出て、削った氷に出来が付く。削り器が無いと削れない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shavingIceNeedsTheShaverAndCarriesTheCheck(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(POS);
        table.setMaterial(new ItemStack(Items.ICE));

        WorkStartInfo[] started = new WorkStartInfo[1];
        WorkRecordManager.StartListener previous = WorkRecordManager.getStartListener();
        WorkRecordManager.setStartListener(info -> started[0] = info);
        try {
            Player shaver = mockPlayer(helper, new ItemStack(ModItems.KAKIGORI_SHAVER.get()));
            int before = WorkRecordManager.recordCount();
            check(helper, helper.getBlockState(POS).useItemOn(shaver.getItemInHand(InteractionHand.MAIN_HAND),
                    helper.getLevel(), shaver, InteractionHand.MAIN_HAND, hitAt(abs))
                    == ItemInteractionResult.SUCCESS, "the prep table refused the shaver on the ice");
            check(helper, WorkRecordManager.recordCount() == before + 1, "shaving did not start a work record");
            check(helper, started[0] != null && started[0].type() == HandWorkType.SPIN,
                    "shaving did not use the spin work type");
            check(helper, started[0] != null && !started[0].needleFractions().isEmpty(),
                    "shaving must show a skill check like the other dishes");
            check(helper, KakigoriShaving.isShaver(new ItemStack(ModItems.KAKIGORI_SHAVER.get()))
                    && PrepTags.isPlaceableTool(new ItemStack(ModItems.KAKIGORI_SHAVER.get())),
                    "the shaver is not tagged as a prep table hand tool");

            UUID worker = shaver.getUUID();
            WorkRecordManager.Outcome outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.GREAT), table);
            check(helper, outcome.result() == WorkResult.COMPLETED, "shaving was discarded");
            check(helper, outcome.quality() == Quality.SUPERB, "shaving did not grade the check");
            ItemEntity dropped = shavedIceDrop(helper);
            check(helper, dropped != null, "the prep table did not drop shaved ice");
            check(helper, ModDataComponents.getQuality(dropped.getItem()) == Quality.SUPERB,
                    "shaved ice did not carry the shaving quality");
        } finally {
            WorkRecordManager.setStartListener(previous);
            WorkRecordManager.discard(UUID.randomUUID(), abs);
        }

        table.setMaterial(new ItemStack(Items.ICE));
        Player bare = mockPlayer(helper, ItemStack.EMPTY);
        int before = WorkRecordManager.recordCount();
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare, hitAt(abs))
                == InteractionResult.SUCCESS, "bare hands did not take the ice back");
        check(helper, WorkRecordManager.recordCount() == before, "bare hands started a shaving record");
        helper.succeed();
    }

    /** (c) 掛け物で別アイテムのかき氷3品が載り、削るチェックの出来を引き継ぐ。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void threeKakigoriDishesInheritTheShavingQuality(GameTestHelper helper) {
        ItemStack shaved = quality(new ItemStack(ModItems.SHAVED_ICE.get()), Quality.SUPERB);
        assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.CHAWAN,
                List.of(shaved.copy(), new ItemStack(ModItems.MATCHA_POWDER.get())),
                P5eDishes.KAKIGORI_MATCHA, Quality.SUPERB);
        assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.CHAWAN,
                List.of(shaved.copy(), new ItemStack(ModItems.ADZUKI_PASTE.get())),
                P5eDishes.KAKIGORI_AZUKI, Quality.SUPERB);
        assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.CHAWAN,
                List.of(shaved.copy(), new ItemStack(ModCrops.produce("strawberry").asItem())),
                P5eDishes.KAKIGORI_ICHIGO, Quality.SUPERB);
        check(helper, !P5eDishes.KAKIGORI_MATCHA.id().equals(P5eDishes.KAKIGORI_AZUKI.id())
                && !P5eDishes.KAKIGORI_AZUKI.id().equals(P5eDishes.KAKIGORI_ICHIGO.id()),
                "the three toppings did not make three different items");
        helper.succeed();
    }

    /** (d) 羊羹とあんみつは、包丁で切るチェックの出来を持つ。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void youkanAndAnmitsuCarryTheCutQuality(GameTestHelper helper) {
        GripRecipe youkanCut = gripRecipe(helper, "grip/youkan");
        GripRecipe kantenCut = gripRecipe(helper, "grip/kanten_cut");
        check(helper, youkanCut != null && kantenCut != null, "a sweet cut recipe is missing");
        check(helper, youkanCut.needsTool() && youkanCut.toolTag() == PrepTags.KNIVES
                && kantenCut.needsTool() && kantenCut.toolTag() == PrepTags.KNIVES,
                "the sweet cuts must use the knife");
        check(helper, youkanCut.matches(new ItemStack(ModItems.YOUKAN_BASE.get()), ItemStack.EMPTY)
                && kantenCut.matches(new ItemStack(ModItems.KANTEN.get()), ItemStack.EMPTY),
                "the sweet cut recipes do not take the right material");

        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(POS);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setMaterial(new ItemStack(ModItems.YOUKAN_BASE.get()));
        Player player = mockPlayer(helper, ItemStack.EMPTY);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hitAt(abs))
                == InteractionResult.SUCCESS, "the prep table refused to cut the yokan block");
        UUID worker = player.getUUID();
        WorkRecordManager.Outcome outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT), table);
        check(helper, outcome.result() == WorkResult.COMPLETED && outcome.quality() == Quality.SUPERB,
                "cutting the yokan block did not grade the check");
        ItemEntity cut = null;
        for (ItemEntity entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == ModItems.YOUKAN.get()) {
                cut = entity;
            }
        }
        check(helper, cut != null && ModDataComponents.getQuality(cut.getItem()) == Quality.SUPERB,
                "cut yokan did not carry the cut quality");
        WorkRecordManager.discard(worker, abs);

        assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.PLATE,
                List.of(quality(new ItemStack(ModItems.YOUKAN.get()), Quality.SUPERB)),
                P5eDishes.YOUKAN, Quality.SUPERB);
        assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.DONBURI,
                List.of(quality(new ItemStack(ModItems.KANTEN_CUT.get()), Quality.SUPERB),
                        new ItemStack(ModItems.ADZUKI_PASTE.get()),
                        new ItemStack(ModCrops.produce("strawberry").asItem()),
                        new ItemStack(ModItems.KUROMITSU.get())),
                P5eDishes.ANMITSU, Quality.SUPERB);
        helper.succeed();
    }

    /** (e) わらび餅は鍋で混ぜるチェックの出来を持ち、きな粉と黒蜜は器の上で掛ける。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void warabiMochiIsMixedInThePotAndFinishedOnThePlate(GameTestHelper helper) {
        DeviceRecipe recipe = deviceRecipe(helper, "pot/warabi_mochi_base");
        check(helper, recipe.requiresHandWork() && recipe.resultCarriesQuality(),
                "warabi mochi dough must have a mixing check and carry quality");
        check(helper, recipe.result().getItem() == ModItems.WARABI_MOCHI_BASE.get(),
                "pot/warabi_mochi_base has the wrong result");
        for (var ingredient : recipe.ingredients()) {
            check(helper, !ingredient.test(new ItemStack(ModItems.KINAKO.get()))
                    && !ingredient.test(new ItemStack(ModItems.KUROMITSU.get())),
                    "kinako or kuromitsu was put in the pot");
        }
        check(helper, P5eDishes.WARABI_MOCHI.ingredients().contains("rice_to_meet_you:kinako")
                && P5eDishes.WARABI_MOCHI.ingredients().contains("rice_to_meet_you:kuromitsu"),
                "the toppings are not assembled on the vessel");

        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.KATAKURIKO.get()), false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_B,
                new ItemStack(Items.SUGAR), false);
        UUID worker = UUID.randomUUID();
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, device.startHandWork(worker), "the pot did not start mixing warabi mochi");
            WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs, List.of(CheckOutcome.GREAT), device);
            tick(device, 60);
            ItemStack dough = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, dough.getItem() == ModItems.WARABI_MOCHI_BASE.get(), "the pot made no dough");
            check(helper, ModDataComponents.getQuality(dough) == Quality.SUPERB,
                    "the dough did not carry the mixing quality");
            assembled(helper, com.kuronami.ricetomeetyou.serving.VesselCatalog.PLATE,
                    List.of(dough.copy(), new ItemStack(ModItems.KINAKO.get()),
                            new ItemStack(ModItems.KUROMITSU.get())),
                    P5eDishes.WARABI_MOCHI, Quality.SUPERB);
        } finally {
            WorkRecordManager.discard(worker, abs);
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (f) 石臼の既存の挽く（抹茶の粉・きな粉）が変わっていない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillGrindingIsUnchanged(GameTestHelper helper) {
        DeviceRecipe matcha = deviceRecipe(helper, "grinding/matcha_powder");
        DeviceRecipe kinako = deviceRecipe(helper, "grinding/kinako");
        check(helper, matcha.result().getItem() == ModItems.MATCHA_POWDER.get()
                && matcha.ingredients().get(0).test(new ItemStack(ModItems.DRIED_TEA_LEAVES.get())),
                "the matcha grinding path was changed");
        check(helper, matcha.requiresHandWork() && !matcha.resultCarriesQuality(),
                "matcha powder still uses the check-free spin work");
        check(helper, kinako.result().getItem() == ModItems.KINAKO.get() && !kinako.requiresHandWork(),
                "the kinako grinding path was changed");

        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.DRIED_TEA_LEAVES.get()), false);
        Player player = mockPlayer(helper, ItemStack.EMPTY);
        player.setPos(Vec3.atCenterOf(abs));
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hitAt(abs))
                    == InteractionResult.SUCCESS, "the stone mill did not start the spin work");
            check(helper, device.completeHoldWork(player.getUUID(), player.position()), "spin work did not finish");
            tick(device, 15);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.MATCHA_POWDER.get(),
                    "the stone mill no longer grinds matcha powder");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** どの新しい料理にも、チェックのある作業を持つ部品が1つは入っている。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyNewDishHasACheckedHandStep(GameTestHelper helper) {
        for (FixedDish dish : P5eDishes.ALL) {
            check(helper, dish.workType() != null, dish.id() + " has no hand work type");
            boolean checked = false;
            for (String ingredient : dish.ingredients()) {
                if (CHECKED_PARTS.contains(ingredient.substring(ingredient.indexOf(':') + 1))) {
                    checked = true;
                }
            }
            check(helper, checked, dish.id() + " has no part with a checked hand step");
        }
        helper.succeed();
    }

    private static void cookInPot(GameTestHelper helper, ItemStack input, Item expected, int water, String recipeId) {
        DeviceRecipe recipe = deviceRecipe(helper, recipeId);
        check(helper, recipe.result().getItem() == expected, recipeId + " has the wrong result");
        check(helper, recipe.ingredients().get(0).test(input), recipeId + " does not take " + input.getItem());
        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        if (water > 0) {
            device.fillWater(water, false);
        }
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, input, false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == expected,
                    "the pot did not make " + expected);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    private static void grind(GameTestHelper helper, ItemStack input, Item expected, String recipeId) {
        DeviceRecipe recipe = deviceRecipe(helper, recipeId);
        check(helper, recipe.result().getItem() == expected, recipeId + " has the wrong result");
        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, input, false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 30);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == expected,
                    "the stone mill did not make " + expected);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    private static ItemEntity shavedIceDrop(GameTestHelper helper) {
        for (ItemEntity entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == ModItems.SHAVED_ICE.get()) {
                return entity;
            }
        }
        return null;
    }

    private static void assembled(GameTestHelper helper, VesselDefinition definition, List<ItemStack> parts,
                                  FixedDish dish, Quality expected) {
        VesselContents contents = new VesselContents(definition);
        for (int i = 0; i < parts.size(); i++) {
            int column = i % definition.columns();
            int row = i / definition.columns();
            float u = (column + 0.4F) / definition.columns();
            float v = (row + 0.4F) / definition.rows();
            check(helper, contents.place(u, v, parts.get(i)),
                    "the vessel refused part " + i + " of " + dish.id());
        }
        FixedDish matched = BowlAssembly.match(definition.id(), contents.placedItems());
        check(helper, matched != null && matched.id().equals(dish.id()), "parts did not match " + dish.id());
        ItemStack result = BowlAssembly.assemble(matched, contents.placedItems());
        check(helper, result.getItem() == item(dish.id()), dish.id() + " assembled the wrong item");
        check(helper, ModDataComponents.getQuality(result) == expected,
                dish.id() + " lost its quality: " + ModDataComponents.getQuality(result));
    }

    private static ItemStack quality(ItemStack stack, Quality quality) {
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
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

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        check(helper, found.isPresent(), "missing device recipe: " + path);
        return (DeviceRecipe) found.orElseThrow().value();
    }

    private static GripRecipe gripRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        return found.isPresent() && found.get().value() instanceof GripRecipe grip ? grip : null;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static BlockHitResult hitAt(BlockPos abs) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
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
