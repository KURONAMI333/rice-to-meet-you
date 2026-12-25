package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.dish.PufferfishNigiri;
import com.kuronami.ricetomeetyou.dish.VariableDishAssembly;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.fish.VanillaFish;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlock;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.prep.CuttingRules;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;

/** P2-4: 網・生け簀→活け締め→握る、締めた魚の出来、縦切り物の本体移し。 */
@GameTestHolder("rice_to_meet_you")
public class P2_4GameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos TANK = new BlockPos(1, 1, 1);
    private static final BlockPos NET = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void coldWaterNetCatchesSalmonAndCodWithFixedSize(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.COLD_OCEAN);
        boolean salmon = false;
        boolean cod = false;
        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 200; i++) {
            ItemStack fish = TrapBlockEntity.rollFish(helper.getLevel(), helper.absolutePos(NET),
                    TrapBlock.TrapKind.FISHING_NET, random);
            if (fish.getItem() == Items.SALMON) {
                salmon = true;
                check(helper, VanillaFish.BODY_SIZE == com.kuronami.ricetomeetyou.fish.FishSizes.data(fish).size(),
                        "the net salmon did not get the fixed body size");
            }
            if (fish.getItem() == Items.COD) {
                cod = true;
                check(helper, VanillaFish.BODY_SIZE == com.kuronami.ricetomeetyou.fish.FishSizes.data(fish).size(),
                        "the net cod did not get the fixed body size");
            }
            if (!fish.isEmpty()) {
                check(helper, LiveFish.isLiveFish(fish), "the net fish was not alive");
            }
        }
        check(helper, salmon, "a cold ocean net never caught salmon");
        check(helper, cod, "a cold ocean net never caught cod");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riverNetAlsoCatchesVanillaFish(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.RIVER);
        boolean found = false;
        for (int i = 0; i < 200; i++) {
            ItemStack fish = TrapBlockEntity.rollFish(helper.getLevel(), helper.absolutePos(NET),
                    TrapBlock.TrapKind.FISHING_NET, RandomSource.create(i));
            if (fish.getItem() == Items.SALMON || fish.getItem() == Items.COD) {
                found = true;
                break;
            }
        }
        check(helper, found, "a river net never caught salmon or cod");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void warmOceanNetStillCatchesOnlyOurFish(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.WARM_OCEAN);
        for (int i = 0; i < 200; i++) {
            ItemStack fish = TrapBlockEntity.rollFish(helper.getLevel(), helper.absolutePos(NET),
                    TrapBlock.TrapKind.FISHING_NET, RandomSource.create(i));
            check(helper, fish.getItem() != Items.SALMON && fish.getItem() != Items.COD,
                    "vanilla salmon or cod was caught outside cold water");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aNetFishGoesIntoTheTankAndComesBackAlive(GameTestHelper helper) {
        helper.setBlock(TANK, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        useTank(helper, new ItemStack(Items.WATER_BUCKET), player);
        ItemStack caught = VanillaFish.live(Items.SALMON);
        check(helper, useTank(helper, caught, player) == InteractionResult.SUCCESS,
                "a fish straight from the net was refused by the tank");
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(TANK));
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "the net fish did not reach the tank");
        ItemStack returned = takeFromTank(helper, player);
        check(helper, returned.getItem() == Items.SALMON && LiveFish.isLiveFish(returned),
                "the tank did not return the live salmon itself: " + returned);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aNetSalmonGoesAllTheWayToFineNigiri(GameTestHelper helper) {
        faceTable(helper);
        ItemStack caught = VanillaFish.live(Items.SALMON);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setMaterial(caught);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        finish(helper, PrepTableBlock.CUT_RECIPE, HandWorkType.CUT, List.of(CheckOutcome.GOOD));
        check(helper, LiveFish.hasIkejime(table.material()), "the net salmon was not ikejime'd");

        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        finish(helper, PrepTableBlock.CUT_RECIPE, HandWorkType.CUT, List.of(CheckOutcome.GOOD));
        ItemStack fillet = drop(helper, ModItems.SALMON_FILLET.get());
        check(helper, !fillet.isEmpty(), "cutting the net salmon produced no fillet");
        check(helper, LiveFish.hasIkejime(fillet), "the fillet lost the ikejime mark");

        table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
        table.setSecond(fillet);
        finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.MISS));
        ItemStack nigiri = drop(helper, ModItems.SALMON_NIGIRI.get());
        check(helper, !nigiri.isEmpty(), "the net salmon did not become nigiri");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.FINE,
                "an ikejime net salmon did not start at fine");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeSashimiAndKaisendonStartFine(GameTestHelper helper) {
        faceTable(helper);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        ItemStack fillet = new ItemStack(ModItems.SALMON_FILLET.get());
        LiveFish.markFillet(fillet);
        table.setMaterial(fillet);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        finish(helper, PrepTableBlock.CUT_RECIPE, HandWorkType.CUT, List.of(CheckOutcome.MISS));
        ItemStack piece = drop(helper, ModItems.SASHIMI_PIECE.get(), ModItems.SASHIMI_PIECE.get());
        check(helper, !piece.isEmpty(), "cutting the fillet produced no sashimi");
        check(helper, LiveFish.hasIkejime(piece), "the sashimi lost the ikejime mark");
        check(helper, ModDataComponents.getQuality(piece) == Quality.FINE,
                "ikejime sashimi did not start at fine");

        ItemStack bowl = VariableDishAssembly.assemble("donburi",
                List.of(new ItemStack(ModItems.COOKED_RICE.get()), piece));
        check(helper, bowl.getItem() == ModItems.KAISENDON.get(), "the sashimi did not make kaisendon");
        check(helper, ModDataComponents.getQuality(bowl) == Quality.FINE,
                "kaisendon from ikejime sashimi did not start at fine");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void theMainModKeepsTheSliceIdsAndThePoisonRule(GameTestHelper helper) {
        check(helper, !ModList.get().isLoaded("rice_to_meet_you_slice"), "the slice-only mod is still loaded");
        check(helper, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(
                ModItems.PUFFERFISH_NIGIRI.get()).toString().equals("rice_to_meet_you:pufferfish_nigiri"),
                "the pufferfish nigiri item id changed");
        check(helper, com.kuronami.ricetomeetyou.prep.NigiriRecipes.outputId(
                ModItems.PUFFERFISH_FILLET.get()).equals("rice_to_meet_you:pufferfish_nigiri"),
                "a poor pufferfish nigiri changed its item id");
        check(helper, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(
                com.kuronami.ricetomeetyou.register.ModMobEffects.POISON_BINDER.get())
                .toString().equals("rice_to_meet_you:poison_binder"), "the poison binder effect id changed");
        check(helper, com.kuronami.ricetomeetyou.dish.DishCatalog.FIXED.contains(PufferfishNigiri.DISH),
                "pufferfish nigiri is not in the main dish catalog");
        ItemStack nigiri = new ItemStack(ModItems.PUFFERFISH_NIGIRI.get());
        List<String> ids = new ArrayList<>();
        for (EffectApplication effect : DishEffects.effectsFor(nigiri)) {
            ids.add(effect.effectId());
        }
        check(helper, ids.contains(PufferfishNigiri.DISH.effects().get(0)),
                "eating pufferfish nigiri does not grant poison binder");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pufferfishOnlyLeavesPoisonWhenTheCutIsPoor(GameTestHelper helper) {
        check(helper, CuttingRules.cut(com.kuronami.ricetomeetyou.fish.FishTier.MEDIUM, Quality.POOR, true,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).poison(), "a poor cut should leave poison");
        check(helper, !CuttingRules.cut(com.kuronami.ricetomeetyou.fish.FishTier.MEDIUM, Quality.REGULAR, true,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).poison(), "a regular cut should clear poison");
        faceTable(helper);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setMaterial(new ItemStack(Items.PUFFERFISH));
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        finish(helper, PrepTableBlock.CUT_RECIPE, HandWorkType.CUT,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS));
        boolean poisoned = false;
        for (ItemStack fillet : drops(helper)) {
            if (fillet.getItem() == ModItems.PUFFERFISH_FILLET.get()
                    && ModDataComponents.get(fillet, ModDataComponents.POISON) != null) {
                poisoned = true;
            }
        }
        check(helper, poisoned, "the poor pufferfish cut left no poison");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeMarkSurvivesFishPrepRecipes(GameTestHelper helper) {
        ItemStack source = new ItemStack(ModItems.SALMON_FILLET.get());
        LiveFish.markFillet(source);
        ItemStack result = new ItemStack(ModItems.GRILLED_SALMON.get());
        LiveFish.carryIkejime(source, result);
        check(helper, LiveFish.hasIkejime(result), "a fish prep result lost the ikejime mark");
        helper.succeed();
    }

    /** 器具（焼き台）を通る魚にも活け締めが効く: 締めた鮭の塩焼きは並の作業でも上から始まり、締めていない鮭は並のまま。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeSalmonStartsFineOnTheGrill(GameTestHelper helper) {
        Quality marked = grillSaltSalmon(helper, new BlockPos(0, 2, 1), true);
        Quality plain = grillSaltSalmon(helper, new BlockPos(2, 2, 1), false);
        check(helper, marked == Quality.FINE, "an ikejime salmon on the grill did not start at fine: " + marked);
        check(helper, plain == Quality.REGULAR, "an ordinary salmon on the grill was lifted: " + plain);
        helper.succeed();
    }

    private static Quality grillSaltSalmon(GameTestHelper helper, BlockPos pos, boolean ikejime) {
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(pos, ModBlocks.GRILL.get().defaultBlockState());
        com.kuronami.ricetomeetyou.device.DeviceBlockEntity device = ForgeTestSupport.blockEntity(helper, pos);
        IItemHandler items = ForgeTestSupport.iitems(helper.getLevel(), abs, Direction.NORTH);
        // 焼き台の塩焼きはバニラの鮭（タグ rice_to_meet_you:salmon）を使う。締めた鮭は IKEJIME の印を持つ。
        ItemStack fillet = new ItemStack(Items.SALMON);
        if (ikejime) {
            ModDataComponents.set(fillet, ModDataComponents.IKEJIME, true);
        }
        items.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_A, fillet, false);
        items.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_B,
                new ItemStack(ModItems.SALT.get()), false);
        com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            Player player = helper.makeMockSurvivalPlayer();
            BlockState state = helper.getLevel().getBlockState(abs);
            ForgeTestSupport.noItemUse(state, helper.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
            WorkRecordManager.complete(player.getUUID(), Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.MISS), device);
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
        } finally {
            com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack out = device.stackInSlot(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.OUTPUT);
        check(helper, out.getItem() == ModItems.SALT_GRILLED_SALMON.get(),
                "the grill did not make salt-grilled salmon: " + out);
        return ModDataComponents.getQuality(out);
    }

    /** 焼き台の鮭の料理（塩焼き・焼き鮭・炙りサーモン）はバニラの鮭だけ。鱈などの他の生魚は鮭として焼けない（DESIGN 4.6.8）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void codIsNotGrilledAsSalmon(GameTestHelper helper) {
        check(helper, new ItemStack(Items.SALMON).is(com.kuronami.ricetomeetyou.device.DeviceTags.SALMON),
                "vanilla salmon is not in the salmon tag");
        for (Item other : List.of(Items.COD, Items.PUFFERFISH, Items.TROPICAL_FISH)) {
            check(helper, !new ItemStack(other).is(com.kuronami.ricetomeetyou.device.DeviceTags.SALMON),
                    "another raw fish counts as salmon: " + other);
        }
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(pos, ModBlocks.GRILL.get().defaultBlockState());
        com.kuronami.ricetomeetyou.device.DeviceBlockEntity device = ForgeTestSupport.blockEntity(helper, pos);
        device.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_A, new ItemStack(Items.COD), false);
        device.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_B,
                new ItemStack(ModItems.SALT.get()), false);
        com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            UUID worker = UUID.randomUUID();
            device.startHandWork(worker);
            WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs, List.of(CheckOutcome.GREAT), device);
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
        } finally {
            com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack out = device.stackInSlot(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.OUTPUT);
        check(helper, out.getItem() != ModItems.SALT_GRILLED_SALMON.get(),
                "a cod became salt-grilled salmon on the grill");
        helper.succeed();
    }

    /** 2人が同じ焼き台で個別に返しを始めても、後から終えた方で出来が上書きされない（先に終えた方の出来を採る）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void secondWorkerDoesNotOverwriteAFinishedGrill(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(pos, ModBlocks.GRILL.get().defaultBlockState());
        com.kuronami.ricetomeetyou.device.DeviceBlockEntity device = ForgeTestSupport.blockEntity(helper, pos);
        device.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_A, new ItemStack(Items.SALMON), false);
        device.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_B,
                new ItemStack(ModItems.SALT.get()), false);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        check(helper, device.startHandWork(first), "the first worker could not start turning");
        check(helper, device.startHandWork(second), "the second worker could not start turning");
        List<CheckOutcome> perfect = List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT,
                CheckOutcome.GREAT, CheckOutcome.GREAT);
        WorkRecordManager.Outcome firstDone = WorkRecordManager.complete(first, Vec3.atCenterOf(abs), abs,
                perfect, device);
        check(helper, firstDone.quality() != null && firstDone.quality() != Quality.REGULAR,
                "the first worker's perfect turning was not above regular: " + firstDone.quality());
        WorkRecordManager.complete(second, Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS), device);
        com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
        } finally {
            com.kuronami.ricetomeetyou.device.WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack out = device.stackInSlot(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.OUTPUT);
        check(helper, out.getItem() == ModItems.SALT_GRILLED_SALMON.get(), "the grill did not finish: " + out);
        check(helper, ModDataComponents.getQuality(out) == firstDone.quality(),
                "the second worker's late finish overwrote the quality: " + ModDataComponents.getQuality(out)
                        + " instead of " + firstDone.quality());
        helper.succeed();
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
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, absolute, recipe, table.currentMaterials(), work);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
    }

    private static InteractionResult useTank(GameTestHelper helper, ItemStack stack, Player player) {
        BlockPos pos = helper.absolutePos(TANK);
        BlockState state = helper.getLevel().getBlockState(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return ForgeTestSupport.useItemOn(state, stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static ItemStack takeFromTank(GameTestHelper helper, Player player) {
        BlockPos pos = helper.absolutePos(TANK);
        BlockState state = helper.getLevel().getBlockState(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)) == InteractionResult.SUCCESS,
                "the tank did not give back a fish");
        return player.getItemInHand(InteractionHand.MAIN_HAND);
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
        for (var entity : ForgeTestSupport.items(helper)) {
            result.add(entity.getItem());
        }
        return result;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(ForgeTestSupport.items(helper))) {
            entity.discard();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
