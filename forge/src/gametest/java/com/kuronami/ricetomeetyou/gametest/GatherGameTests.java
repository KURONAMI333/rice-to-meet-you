package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.gather.GatherRules;
import com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlock;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 銛・タコ壺・仕掛けの網（DESIGN l.824-829・l.854）。 */
@GameTestHolder("rice_to_meet_you")
public class GatherGameTests {

    private static final BlockPos TRAP = new BlockPos(1, 2, 1);
    private static final BlockPos PLAYER = new BlockPos(1, 2, 1);
    private static final BlockPos FISH = new BlockPos(1, 2, 2);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chargedHarpoonInWaterThrowsAndAquaticHitIsStrongest(GameTestHelper helper) {
        fillWater(helper);
        Player player = player(helper);
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        held.getItem().releaseUsing(held, helper.getLevel(), player, 0);

        List<ThrownHarpoonEntity> thrown = thrownHarpoons(helper);
        helper.assertTrue(!thrown.isEmpty(), "a fully charged harpoon in water should throw an entity");
        helper.assertTrue(thrown.get(0).getWaterInertia() >= 0.98F,
                "the thrown harpoon should barely slow down in water");

        var fish = helper.spawn(ModEntities.MACKEREL.get(), FISH);
        helper.assertTrue(ThrownHarpoonEntity.damageFor(fish, true) == GatherRules.HARPOON_AQUATIC_DAMAGE,
                "an aquatic target in water should take the aquatic damage");
        helper.assertTrue(ThrownHarpoonEntity.damageFor(fish, false) == GatherRules.HARPOON_LAND_DAMAGE,
                "the same target on land should only take the land damage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unchargedHarpoonDoesNotThrow(GameTestHelper helper) {
        fillWater(helper);
        Player player = player(helper);
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        held.getItem().releaseUsing(held, helper.getLevel(), player, 72000 - 5);
        helper.assertTrue(thrownHarpoons(helper).isEmpty(),
                "a harpoon held for less than the charge time should not be thrown");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void harpoonOnLandThrowsButStaysWeak(GameTestHelper helper) {
        Player player = player(helper);
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        held.getItem().releaseUsing(held, helper.getLevel(), player, 0);
        helper.assertTrue(!thrownHarpoons(helper).isEmpty(),
                "a charged harpoon should still be thrown on land");
        var fish = helper.spawn(ModEntities.MACKEREL.get(), FISH);
        helper.assertTrue(ThrownHarpoonEntity.damageFor(fish, false) == GatherRules.HARPOON_LAND_DAMAGE,
                "a harpoon on land should only deal the land damage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void thrownHarpoonHitsFishAndReturnsToHand(GameTestHelper helper) {
        fillWater(helper);
        Player player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var fish = helper.spawn(ModEntities.MACKEREL.get(), FISH);
        fish.setHealth(fish.getMaxHealth());

        ThrownHarpoonEntity harpoon = new ThrownHarpoonEntity(helper.getLevel(), player,
                new ItemStack(ModItems.HARPOON.get()));
        harpoon.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        harpoon.setThrownUnderwater(true);
        harpoon.onHitEntity(new net.minecraft.world.phys.EntityHitResult(fish));

        helper.assertTrue(harpoon.isReturning(), "a harpoon that hits a fish should start returning");

        for (int i = 0; i < 80 && !harpoon.isRemoved(); i++) {
            harpoon.tick();
        }
        helper.assertTrue(harpoon.isRemoved(), "the returning harpoon should reach the owner and be picked up");
        helper.assertTrue(player.getMainHandItem().getItem() == ModItems.HARPOON.get(),
                "the returning harpoon should come back to the owner's hand");
        int reeled = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.RAW_MACKEREL.get())) {
                reeled += stack.getCount();
            }
        }
        if (player.getOffhandItem().is(ModItems.RAW_MACKEREL.get())) {
            reeled += player.getOffhandItem().getCount();
        }
        helper.assertTrue(reeled > 0, "the returning harpoon should bring the fish to the owner's inventory");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void thrownHarpoonReturnsToOriginalHotbarSlotEvenAfterSwitchingHands(GameTestHelper helper) {
        fillWater(helper);
        Player player = player(helper);
        player.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE));
        player.getInventory().setItem(5, new ItemStack(ModItems.HARPOON.get()));
        player.getInventory().selected = 5;
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        held.getItem().releaseUsing(held, helper.getLevel(), player, 0);
        player.getInventory().selected = 0;
        List<ThrownHarpoonEntity> thrown = thrownHarpoons(helper);
        helper.assertTrue(!thrown.isEmpty(), "a fully charged harpoon should be thrown");
        ThrownHarpoonEntity harpoon = thrown.get(0);
        harpoon.setReturning(true);
        for (int i = 0; i < 80 && !harpoon.isRemoved(); i++) {
            harpoon.tick();
        }
        helper.assertTrue(harpoon.isRemoved(), "the returning harpoon should reach the owner and be picked up");
        helper.assertTrue(player.getInventory().getItem(5).is(ModItems.HARPOON.get()),
                "the returning harpoon should come back to its original hotbar slot");
        helper.assertTrue(player.getInventory().getItem(0).is(Items.COBBLESTONE),
                "the selected slot item should stay untouched");
        helper.assertTrue(player.getInventory().getItem(1).isEmpty(),
                "the returning harpoon should not spill into another hotbar slot");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void thrownHarpoonFromOffhandReturnsToOffhand(GameTestHelper helper) {
        fillWater(helper);
        Player player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.HARPOON.get()));
        player.startUsingItem(InteractionHand.OFF_HAND);
        ItemStack held = player.getItemInHand(InteractionHand.OFF_HAND);
        held.getItem().releaseUsing(held, helper.getLevel(), player, 0);
        List<ThrownHarpoonEntity> thrown = thrownHarpoons(helper);
        helper.assertTrue(!thrown.isEmpty(), "an offhand harpoon should be thrown");
        ThrownHarpoonEntity harpoon = thrown.get(0);
        harpoon.setReturning(true);
        for (int i = 0; i < 80 && !harpoon.isRemoved(); i++) {
            harpoon.tick();
        }
        helper.assertTrue(harpoon.isRemoved(), "the returning harpoon should reach the owner and be picked up");
        helper.assertTrue(player.getOffhandItem().is(ModItems.HARPOON.get()),
                "the returning offhand harpoon should come back to the offhand");
        helper.assertTrue(player.getInventory().getItem(0).is(Items.COBBLESTONE),
                "the main hand item should stay untouched");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void octopusPotFillsWithTimeInWarmOcean(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.WARM_OCEAN);
        TrapBlockEntity pot = placeTrap(helper, ModBlocks.OCTOPUS_POT.get());
        for (int i = 0; i < GatherRules.TRAP_INTERVAL_TICKS; i++) {
            pot.serverTick();
        }
        helper.assertTrue(pot.catchCount() == 1, "the pot should hold one octopus after waiting (" + pot.catchCount() + ")");
        helper.assertTrue(helper.getBlockState(TRAP).getValue(TrapBlock.FILLED),
                "a filled pot should show the filled model");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingAFilledPotRemovesItAndDropsTheCatchOnce(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.WARM_OCEAN);
        TrapBlockEntity pot = placeTrap(helper, ModBlocks.OCTOPUS_POT.get());
        for (int i = 0; i < GatherRules.TRAP_INTERVAL_TICKS; i++) {
            pot.serverTick();
        }
        helper.assertTrue(helper.getBlockState(TRAP).getValue(TrapBlock.FILLED), "the pot did not fill");
        helper.getLevel().destroyBlock(helper.absolutePos(TRAP), true);
        helper.assertFalse(helper.getBlockState(TRAP).getBlock() instanceof TrapBlock,
                "the broken pot stayed in the world");
        helper.assertTrue(droppedFish(helper) != null, "the caught octopus was not dropped");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void octopusPotStaysEmptyOutsideWarmOcean(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.OCEAN);
        TrapBlockEntity pot = placeTrap(helper, ModBlocks.OCTOPUS_POT.get());
        for (int i = 0; i < GatherRules.TRAP_INTERVAL_TICKS * 2; i++) {
            pot.serverTick();
        }
        helper.assertTrue(pot.catchCount() == 0, "the pot should stay empty outside a warm ocean");
        helper.assertFalse(helper.getBlockState(TRAP).getValue(TrapBlock.FILLED),
                "an empty pot should show the empty model");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishingNetFillsWithTimeAndStopsAtCapacity(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.OCEAN);
        TrapBlockEntity net = placeTrap(helper, ModBlocks.FISHING_NET.get());
        for (int i = 0; i < GatherRules.TRAP_INTERVAL_TICKS * (GatherRules.FISHING_NET_CAPACITY * 6 + 5); i++) {
            net.serverTick();
        }
        helper.assertTrue(net.catchCount() > 0, "fish should be caught over time");
        helper.assertTrue(net.catchCount() == GatherRules.FISHING_NET_CAPACITY,
                "the net should stop at " + GatherRules.FISHING_NET_CAPACITY + " fish (got " + net.catchCount() + ")");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishingNetNeverCatchesLargeFish(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.DEEP_OCEAN);
        int caught = 0;
        for (int seed = 0; seed < 200; seed++) {
            ItemStack fish = TrapBlockEntity.rollFish(helper.getLevel(), helper.absolutePos(TRAP),
                    TrapBlock.TrapKind.FISHING_NET, RandomSource.create(seed));
            if (fish.isEmpty()) {
                continue;
            }
            caught++;
            helper.assertTrue(FishSizes.tier(fish) != FishTier.LARGE,
                    "a large fish must not be caught in the net");
        }
        helper.assertTrue(caught > 0, "the roll should produce some fish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void liftingTrapGivesALiveFish(GameTestHelper helper) {
        ForgeTestSupport.setBiomeOf(helper, Biomes.WARM_OCEAN);
        TrapBlockEntity pot = placeTrap(helper, ModBlocks.OCTOPUS_POT.get());
        for (int i = 0; i < GatherRules.TRAP_INTERVAL_TICKS; i++) {
            pot.serverTick();
        }
        Player player = player(helper);
        helper.useBlock(TRAP, player);
        helper.assertTrue(pot.catchCount() == 0, "lifting the pot should empty it");
        ItemStack dropped = droppedFish(helper);
        helper.assertTrue(dropped != null, "lifting the pot should drop the fish");
        helper.assertTrue(LiveFish.isLiveFish(dropped), "the dropped fish should still be alive");
        helper.assertTrue(FishSpecies.forFishItem(dropped.getItem()).orElse(null) == FishSpecies.OCTOPUS,
                "the pot should contain an octopus");
        helper.assertTrue(!helper.getBlockState(TRAP).getValue(TrapBlock.FILLED),
                "an emptied pot should show the empty model");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isoChiselDoesNotCrackWaterRocks(GameTestHelper helper) {
        fillWater(helper);
        BlockPos rock = new BlockPos(2, 2, 2);
        Player player = helper.makeMockSurvivalPlayer();
        player.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))));
        for (Block block : List.of(Blocks.COBBLESTONE, Blocks.SAND)) {
            helper.setBlock(rock, block);
            ItemStack chisel = new ItemStack(ModItems.ISO_CHISEL.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, chisel);
            BlockPos abs = helper.absolutePos(rock);
            net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                    Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false);
            helper.assertTrue(chisel.useOn(new net.minecraft.world.item.context.UseOnContext(
                    player, InteractionHand.MAIN_HAND, hit)) == net.minecraft.world.InteractionResult.PASS,
                    "the chisel should not crack " + block);
            helper.assertTrue(countDroppedItems(helper) == 0,
                    "not cracking " + block + " should drop no items");
        }
        helper.succeed();
    }

    private static int countDroppedItems(GameTestHelper helper) {
        int total = 0;
        for (var drop : helper.getEntities(net.minecraft.world.entity.EntityType.ITEM,
                new BlockPos(2, 2, 2), 3.0D)) {
            total += drop.getItem().getCount();
        }
        return total;
    }

    private static void fillWater(GameTestHelper helper) {
        for (int y = 2; y <= 3; y++) {
            for (int x = 1; x <= 3; x++) {
                for (int z = 1; z <= 3; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.WATER);
                }
            }
        }
    }

    private static List<ThrownHarpoonEntity> thrownHarpoons(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ThrownHarpoonEntity.class,
                new AABB(helper.absolutePos(PLAYER)).inflate(6));
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setPos(Vec3.atCenterOf(helper.absolutePos(PLAYER)));
        player.setXRot(0.0F);
        player.setYRot(0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.HARPOON.get().getDefaultInstance());
        return player;
    }

    private static TrapBlockEntity placeTrap(GameTestHelper helper, Block block) {
        BlockState state = block.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        helper.setBlock(TRAP, state);
        var entity = ForgeTestSupport.blockEntity(helper, TRAP);
        helper.assertTrue(entity instanceof TrapBlockEntity, "the trap should have a block entity");
        return (TrapBlockEntity) entity;
    }

    private static ItemStack droppedFish(GameTestHelper helper) {
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(TRAP)).inflate(3));
        for (ItemEntity drop : drops) {
            if (LiveFish.isLiveFish(drop.getItem())) {
                return drop.getItem();
            }
        }
        return null;
    }
}
