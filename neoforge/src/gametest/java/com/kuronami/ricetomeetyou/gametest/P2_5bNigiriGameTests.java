package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.fish.LiveFish;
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

/** P2-5b: 魚介の握り10品と炙り2品。作る→出来→寿司下駄に盛る→食べる→器が戻る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_5bNigiriGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final BlockPos DEVICE = new BlockPos(0, 2, 1);

    private record Case(String id, Item topping, Item whole, Item crumbled) {
    }

    private static final List<Case> CASES = List.of(
            new Case("zuke_nigiri", ModItems.ZUKE_FILLET.get(), ModItems.ZUKE_NIGIRI.get(),
                    ModItems.BROKEN_ZUKE_NIGIRI.get()),
            new Case("hamachi_nigiri", ModItems.RAW_YELLOWTAIL.get(), ModItems.HAMACHI_NIGIRI.get(),
                    ModItems.BROKEN_HAMACHI_NIGIRI.get()),
            new Case("sea_bream_nigiri", ModItems.RAW_SEA_BREAM.get(), ModItems.SEA_BREAM_NIGIRI.get(),
                    ModItems.BROKEN_SEA_BREAM_NIGIRI.get()),
            new Case("shime_saba_nigiri", ModItems.SHIME_SABA_FILLET.get(), ModItems.SHIME_SABA_NIGIRI.get(),
                    ModItems.BROKEN_SHIME_SABA_NIGIRI.get()),
            new Case("katsuo_tataki_nigiri", ModItems.KATSUO_TATAKI_FILLET.get(),
                    ModItems.KATSUO_TATAKI_NIGIRI.get(), ModItems.BROKEN_KATSUO_TATAKI_NIGIRI.get()),
            new Case("shrimp_nigiri", ModItems.RAW_SHRIMP.get(), ModItems.SHRIMP_NIGIRI.get(),
                    ModItems.BROKEN_SHRIMP_NIGIRI.get()),
            new Case("squid_nigiri", ModItems.RAW_SQUID.get(), ModItems.SQUID_NIGIRI.get(),
                    ModItems.BROKEN_SQUID_NIGIRI.get()),
            new Case("octopus_nigiri", ModItems.RAW_OCTOPUS.get(), ModItems.OCTOPUS_NIGIRI.get(),
                    ModItems.BROKEN_OCTOPUS_NIGIRI.get()),
            new Case("scallop_nigiri", ModItems.SCALLOP.get(), ModItems.SCALLOP_NIGIRI.get(),
                    ModItems.BROKEN_SCALLOP_NIGIRI.get()),
            new Case("eel_nigiri", ModItems.GRILLED_EEL_FILLET.get(), ModItems.EEL_NIGIRI.get(),
                    ModItems.BROKEN_EEL_NIGIRI.get()),
            new Case("seared_salmon_nigiri", ModItems.SEARED_SALMON_FILLET.get(),
                    ModItems.SEARED_SALMON_NIGIRI.get(), ModItems.BROKEN_SEARED_SALMON_NIGIRI.get()),
            new Case("seared_wagyu_nigiri", ModItems.SEARED_MARBLED_BEEF.get(),
                    ModItems.SEARED_WAGYU_NIGIRI.get(), ModItems.BROKEN_SEARED_WAGYU_NIGIRI.get()));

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

            ItemStack nigiri = drop(helper, item.whole(), item.crumbled());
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
            check(helper, helper.getBlockState(VESSEL).isAir(), "the geta was not returned after " + item.id());
            check(helper, holds(eater, ModItems.SUSHI_GETA.get()), "the geta did not come back to the hand");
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
            ItemStack crumbled = drop(helper, item.crumbled(), item.whole());
            check(helper, crumbled.getItem() == item.crumbled(),
                    "a poor grip did not crumble " + item.id() + ": " + crumbled);
            check(helper, ModDataComponents.getQuality(crumbled) == Quality.POOR,
                    item.id() + " crumbled form has the wrong quality");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeSurvivesTheMarinatingAndGrillingSteps(GameTestHelper helper) {
        for (int i = 0; i < 4; i++) {
            for (boolean marked : new boolean[] { true, false }) {
                Item source = switch (i) {
                    case 0 -> ModItems.TUNA_AKAMI_FILLET.get();
                    case 1 -> ModItems.RAW_MACKEREL.get();
                    case 2 -> ModItems.RAW_BONITO.get();
                    default -> ModItems.RAW_EEL.get();
                };
                String recipe = switch (i) {
                    case 0 -> "fermentation/zuke_tuna_fillet";
                    case 1 -> "fermentation/shime_saba_fillet";
                    case 2 -> "grill/katsuo_tataki_fillet";
                    default -> "grill/grilled_eel_fillet";
                };
                Case item = new Case[] { CASES.get(0), CASES.get(3), CASES.get(4), CASES.get(9) }[i];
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
                ItemStack nigiri = drop(helper, item.whole(), item.crumbled());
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
        Item[] toppings = { ModItems.RAW_YELLOWTAIL.get(), ModItems.RAW_SEA_BREAM.get(),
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
