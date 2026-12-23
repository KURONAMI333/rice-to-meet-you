package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.prep.CuttingRules;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P2-5b: 魚介の握り9品と炙り2品。作る→出来→寿司下駄に盛る→食べる→器が戻る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_5bNigiriGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final BlockPos DEVICE = new BlockPos(0, 2, 1);

    private record Case(String id, Item topping, Item whole) {
    }

    private static final List<Case> CASES = List.of(
            new Case("zuke_nigiri", ModItems.ZUKE_FILLET.get(), ModItems.ZUKE_NIGIRI.get()),
            new Case("hamachi_nigiri", ModItems.YELLOWTAIL_FILLET.get(), ModItems.HAMACHI_NIGIRI.get()),
            new Case("sea_bream_nigiri", ModItems.SEA_BREAM_FILLET.get(), ModItems.SEA_BREAM_NIGIRI.get()),
            new Case("shime_saba_nigiri", ModItems.SHIME_SABA_FILLET.get(), ModItems.SHIME_SABA_NIGIRI.get()),
            new Case("katsuo_tataki_nigiri", ModItems.KATSUO_TATAKI_FILLET.get(), ModItems.KATSUO_TATAKI_NIGIRI.get()),
            new Case("shrimp_nigiri", ModItems.RAW_SHRIMP.get(), ModItems.SHRIMP_NIGIRI.get()),
            new Case("squid_nigiri", ModItems.RAW_SQUID.get(), ModItems.SQUID_NIGIRI.get()),
            new Case("octopus_nigiri", ModItems.RAW_OCTOPUS.get(), ModItems.OCTOPUS_NIGIRI.get()),
            new Case("scallop_nigiri", ModItems.SCALLOP.get(), ModItems.SCALLOP_NIGIRI.get()),
            new Case("seared_salmon_nigiri", ModItems.SEARED_SALMON_FILLET.get(), ModItems.SEARED_SALMON_NIGIRI.get()),
            new Case("seared_wagyu_nigiri", ModItems.SEARED_MARBLED_BEEF.get(), ModItems.SEARED_WAGYU_NIGIRI.get()));

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyNigiriIsMadeServedAndEatenWithItsOwnDish(GameTestHelper helper) {
        faceTable(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        for (Case item : CASES) {
            clearDrops(helper);
            table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
            table.setSecond(new ItemStack(item.topping()));
            finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.GOOD));

            ItemStack nigiri = drop(helper, item.whole());
            check(helper, nigiri.getItem() == item.whole(),
                    "the wrong nigiri came out of the prep table for " + item.id() + ": " + nigiri);
            check(helper, ModDataComponents.getQuality(nigiri) == Quality.FINE,
                    item.id() + " lost its grip quality");
            check(helper, nigiri.has(net.minecraft.core.component.DataComponents.FOOD),
                    item.id() + " is not edible");

            helper.setBlock(VESSEL, ModBlocks.SUSHI_GETA.get().defaultBlockState());
            place(helper, nigiri);
            VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == item.whole(),
                    "the sushi geta did not hold " + item.id());
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                    item.id() + " lost its quality on the geta");

            Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
            check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater, hit(helper))
                            == InteractionResult.SUCCESS,
                    "the geta refused to serve " + item.id());
            check(helper, helper.getBlockState(VESSEL).is(ModBlocks.SUSHI_GETA.get()),
                    "the geta was removed after " + item.id());
            check(helper, !holds(eater, ModItems.SUSHI_GETA.get()), "the geta was duplicated into the hand");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripMakesTheCrumbledFormOfEveryNigiri(GameTestHelper helper) {
        faceTable(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        for (Case item : CASES) {
            clearDrops(helper);
            table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
            table.setSecond(new ItemStack(item.topping()));
            finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP,
                    List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS));
            ItemStack crumbled = drop(helper, item.whole());
            check(helper, crumbled.getItem() == item.whole(),
                    "a poor grip did not crumble " + item.id() + ": " + crumbled);
            check(helper, ModDataComponents.getQuality(crumbled) == Quality.POOR,
                    item.id() + " crumbled form has the wrong quality");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cuttingYellowtailSeaBreamAndMackerelGivesSizedFillets(GameTestHelper helper) {
        Item[] whole = { ModItems.RAW_YELLOWTAIL.get(), ModItems.RAW_SEA_BREAM.get(),
                ModItems.RAW_MACKEREL.get() };
        Item[] fillet = { ModItems.YELLOWTAIL_FILLET.get(), ModItems.SEA_BREAM_FILLET.get(),
                ModItems.MACKEREL_FILLET.get() };
        for (int i = 0; i < whole.length; i++) {
            for (FishTier tier : new FishTier[] { FishTier.MEDIUM, FishTier.LARGE }) {
                longTable(helper);
                clearDrops(helper);
                PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
                table.setTool(new ItemStack(ModItems.KNIFE.get()));
                ItemStack fish = new ItemStack(whole[i]);
                FishSizes.attach(fish, new FishSizeData(1.9f, tier));
                table.setMaterial(fish);
                cut(helper);
                int count = 0;
                for (var entity : helper.getEntities(EntityType.ITEM)) {
                    if (entity.getItem().getItem() == fillet[i]) {
                        count += entity.getItem().getCount();
                    }
                }
                int expected = CuttingRules.cut(FishSizes.effectiveTier(fish), Quality.SUPERB, false,
                        FishParams.get()).fillets();
                check(helper, count == expected, "wrong fillet count for " + whole[i] + " at " + tier
                        + ": " + count + " instead of " + expected);
                check(helper, table.material().isEmpty(), "the whole fish was not consumed: " + whole[i]);
                helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeSurvivesTheMarinatingAndGrillingSteps(GameTestHelper helper) {
        Case[] steps = { CASES.get(0), CASES.get(3), CASES.get(4) };
        for (int i = 0; i < steps.length; i++) {
            for (boolean marked : new boolean[] { true, false }) {
                Item source = switch (i) {
                    case 0 -> ModItems.TUNA_AKAMI_FILLET.get();
                    case 1 -> ModItems.MACKEREL_FILLET.get();
                    default -> ModItems.RAW_BONITO.get();
                };
                String recipe = switch (i) {
                    case 0 -> "fermentation/zuke_tuna_fillet";
                    case 1 -> "fermentation/shime_saba_fillet";
                    default -> "grill/katsuo_tataki_fillet";
                };
                Case item = steps[i];
                ItemStack input = new ItemStack(source);
                if (marked) {
                    LiveFish.markFillet(input);
                }
                ItemStack intermediate = prepare(helper, recipe, input);
                check(helper, intermediate.getItem() == item.topping(),
                        recipe + " did not make " + item.id() + ": " + intermediate);
                check(helper, LiveFish.hasIkejime(intermediate) == marked,
                        recipe + " did not carry the ikejime mark");

                faceTable(helper);
                PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
                clearDrops(helper);
                table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
                table.setSecond(intermediate);
                finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.MISS));
                ItemStack nigiri = drop(helper, item.whole());
                Quality expected = marked ? Quality.FINE : Quality.REGULAR;
                check(helper, nigiri.getItem() == item.whole(), "the intermediate did not become " + item.id());
                check(helper, ModDataComponents.getQuality(nigiri) == expected,
                        item.id() + " from " + (marked ? "a marked" : "a plain") + " fish did not start "
                                + expected + ": " + ModDataComponents.getQuality(nigiri));
                helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plainFishNigiriStayRegularWhileMarkedFishStartFine(GameTestHelper helper) {
        faceTable(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        Item[] toppings = { ModItems.YELLOWTAIL_FILLET.get(), ModItems.SEA_BREAM_FILLET.get(),
                ModItems.RAW_SHRIMP.get(), ModItems.RAW_SQUID.get(), ModItems.RAW_OCTOPUS.get(),
                ModItems.SEARED_SALMON_FILLET.get(), ModItems.SEARED_MARBLED_BEEF.get() };
        for (Item topping : toppings) {
            for (boolean marked : new boolean[] { true, false }) {
                clearDrops(helper);
                ItemStack fish = new ItemStack(topping);
                if (marked) {
                    LiveFish.markFillet(fish);
                }
                table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
                table.setSecond(fish);
                finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.MISS));
                List<ItemStack> made = new ArrayList<>();
                for (var entity : helper.getEntities(EntityType.ITEM)) {
                    made.add(entity.getItem());
                }
                check(helper, !made.isEmpty(), "no nigiri from " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(topping));
                ItemStack nigiri = made.get(0);
                check(helper, ModDataComponents.getQuality(nigiri) == (marked ? Quality.FINE : Quality.REGULAR),
                        "the mark did not reach the nigiri from " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(topping));
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeWholeYellowtailGivesFineFilletNigiri(GameTestHelper helper) {
        for (boolean marked : new boolean[] { true, false }) {
            longTable(helper);
            clearDrops(helper);
            PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
            table.setTool(new ItemStack(ModItems.KNIFE.get()));
            ItemStack fish = new ItemStack(ModItems.RAW_YELLOWTAIL.get());
            FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
            if (marked) {
                LiveFish.markFillet(fish);
            }
            table.setMaterial(fish);
            cut(helper, List.of(CheckOutcome.MISS));
            ItemStack fillet = drop(helper, ModItems.YELLOWTAIL_FILLET.get());
            check(helper, fillet.getItem() == ModItems.YELLOWTAIL_FILLET.get(),
                    "the whole yellowtail did not become a fillet");
            check(helper, LiveFish.hasIkejime(fillet) == marked,
                    "cutting did not carry the whole fish's mark to the fillet");
            Quality filletQuality = marked ? Quality.FINE : Quality.REGULAR;
            check(helper, ModDataComponents.getQuality(fillet) == filletQuality,
                    "the whole fish's fillet had the wrong quality: " + ModDataComponents.getQuality(fillet));

            faceTable(helper);
            table = helper.getBlockEntity(TABLE);
            clearDrops(helper);
            table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
            table.setSecond(fillet);
            finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.MISS));
            ItemStack nigiri = drop(helper, ModItems.HAMACHI_NIGIRI.get());
            check(helper, nigiri.getItem() == ModItems.HAMACHI_NIGIRI.get(), "no hamachi nigiri was made");
            check(helper, ModDataComponents.getQuality(nigiri) == (marked ? Quality.FINE : Quality.REGULAR),
                    "the whole fish's mark did not reach the hamachi nigiri");
            helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
        }

        // 特上の切り身は、握りが並でも上へ引き上げる。
        longTable(helper);
        clearDrops(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        ItemStack fish = new ItemStack(ModItems.RAW_YELLOWTAIL.get());
        FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
        table.setMaterial(fish);
        cut(helper, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT));
        ItemStack superbFillet = drop(helper, ModItems.YELLOWTAIL_FILLET.get());
        check(helper, superbFillet.getItem() == ModItems.YELLOWTAIL_FILLET.get(),
                "the unmarked whole yellowtail did not become a fillet");
        check(helper, !LiveFish.hasIkejime(superbFillet), "an unmarked fish gave an ikejime fillet");
        check(helper, ModDataComponents.getQuality(superbFillet) == Quality.SUPERB,
                "a great cut did not give a superb fillet: " + ModDataComponents.getQuality(superbFillet));

        faceTable(helper);
        table = helper.getBlockEntity(TABLE);
        clearDrops(helper);
        table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
        table.setSecond(superbFillet);
        finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.MISS));
        ItemStack raised = drop(helper, ModItems.HAMACHI_NIGIRI.get());
        check(helper, raised.getItem() == ModItems.HAMACHI_NIGIRI.get(),
                "no hamachi nigiri was made from the superb fillet");
        check(helper, ModDataComponents.getQuality(raised) == Quality.FINE,
                "a regular grip with a superb fillet was not raised to fine: "
                        + ModDataComponents.getQuality(raised));
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceRecipesPreferItemIngredientsOverTags(GameTestHelper helper) {
        ItemStack bonito = prepare(helper, "grill/grilled_salmon", new ItemStack(ModItems.RAW_BONITO.get()));
        check(helper, bonito.getItem() == ModItems.KATSUO_TATAKI_FILLET.get(),
                "the salmon-fish tag recipe shadowed the item recipe for bonito: " + bonito);
        ItemStack salmon = prepare(helper, "grill/grilled_salmon", new ItemStack(Items.SALMON));
        check(helper, salmon.getItem() == ModItems.GRILLED_SALMON.get(), "vanilla salmon no longer grills: " + salmon);
        // 鮭のタグはバニラの鮭だけ（DESIGN 4.6.8: 知らない魚は刺身・海鮮丼・ちらしにだけ載る）。
        // 他の魚（このMODのマグロ丸ごとも）を焼き台に入れても焼き鮭にならない。
        helper.getLevel().destroyBlock(helper.absolutePos(DEVICE), true);
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(DEVICE, ModBlocks.GRILL.get().defaultBlockState());
        DeviceBlockEntity grill = helper.getBlockEntity(DEVICE);
        grill.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.RAW_TUNA.get()), false);
        check(helper, !grill.autoWork(), "a whole tuna started grilling as salmon");
        helper.getLevel().destroyBlock(helper.absolutePos(DEVICE), true);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void longPrepTableStillMakesKatsuobushiFromBonito(GameTestHelper helper) {
        longTable(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        table.setMaterial(new ItemStack(ModItems.RAW_BONITO.get()));
        check(helper, !table.canCutHere(knife), "bonito entered the cutting path even without a fillet recipe");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, knife);
        BlockPos absolute = helper.absolutePos(TABLE);
        BlockHitResult hit = new BlockHitResult(new Vec3(absolute.getX() + 0.5D, absolute.getY() + 1.0D,
                absolute.getZ() + 0.5D), Direction.UP, absolute, false);
        check(helper, helper.getBlockState(TABLE).useItemOn(knife, helper.getLevel(), player,
                        InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the knife did not start the prep recipe on a long table");
        ItemStack katsuobushi = drop(helper, ModItems.KATSUOBUSHI.get());
        check(helper, katsuobushi.getItem() == ModItems.KATSUOBUSHI.get(),
                "the bonito vanished instead of becoming katsuobushi on a long table");
        helper.succeed();
    }

    private static ItemStack prepare(GameTestHelper helper, String path, ItemStack input) {
        helper.getLevel().destroyBlock(helper.absolutePos(DEVICE), true);
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        boolean barrel = path.startsWith("fermentation/");
        helper.setBlock(DEVICE, (barrel ? ModBlocks.SHIKOMI_DARU.get() : ModBlocks.GRILL.get())
                .defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(DEVICE);
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(DEVICE), Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, input, false);
        switch (path) {
            case "fermentation/zuke_tuna_fillet" -> items.insertItem(DeviceBlockEntity.INPUT_B,
                    new ItemStack(ModItems.SOY_SAUCE.get()), false);
            case "fermentation/shime_saba_fillet" -> {
                items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SALT.get()), false);
                items.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(ModItems.VINEGAR.get()), false);
            }
            default -> {
            }
        }
        try {
            com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(20.0D);
            if (path.startsWith("grill/")) {
                check(helper, device.autoWork(), path + " did not start");
            }
            for (int i = 0; i < 120; i++) {
                device.serverTick();
            }
        } finally {
            com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack result = device.stackInSlot(DeviceBlockEntity.OUTPUT).copy();
        helper.getLevel().destroyBlock(helper.absolutePos(DEVICE), true);
        return result;
    }

    private static void faceTable(GameTestHelper helper) {
        for (int dx = -1; dx <= 1; dx++) {
            helper.setBlock(TABLE.offset(dx, 0, 0), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static void longTable(GameTestHelper helper) {
        for (int dx = 0; dx < 4; dx++) {
            helper.setBlock(new BlockPos(dx, 1, 1), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static void cut(GameTestHelper helper) {
        cut(helper, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT));
    }

    private static void cut(GameTestHelper helper, List<CheckOutcome> outcomes) {
        UUID worker = UUID.randomUUID();
        BlockPos absolute = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        WorkRecordManager.start(worker, absolute, PrepTableBlock.CUT_RECIPE,
                table.currentMaterials(), HandWorkType.CUT);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
    }

    private static void finish(GameTestHelper helper, net.minecraft.resources.ResourceLocation recipe,
                               HandWorkType work, List<CheckOutcome> outcomes) {
        clearDrops(helper);
        BlockPos absolute = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, absolute, recipe, table.currentMaterials(), work);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
    }

    private static void place(GameTestHelper helper, ItemStack stack) {
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(helper, helper.getBlockState(VESSEL).useItemOn(stack, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the geta refused a nigiri");
    }

    private static boolean holds(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack drop(GameTestHelper helper, Item... items) {
        for (ItemStack stack : drops(helper)) {
            for (Item item : items) {
                if (stack.getItem() == item) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> drops(GameTestHelper helper) {
        List<ItemStack> result = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            result.add(entity.getItem());
        }
        return result;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(VESSEL);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
