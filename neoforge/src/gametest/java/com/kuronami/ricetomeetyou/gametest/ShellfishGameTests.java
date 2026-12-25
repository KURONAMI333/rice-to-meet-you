package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.gather.ShellfishBlock;
import com.kuronami.ricetomeetyou.gather.ShellfishTags;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 貝・ウニのブロックと磯ノミ（DESIGN 4.2.2「貝・ウニと素潜り」）。
 * アサリは乾いた砂の浜と水深1ブロックまでの浅瀬だけ、ウニ・ホタテは水中の海底。
 */
@GameTestHolder("rice_to_meet_you")
public class ShellfishGameTests {

    private static final BlockPos FLOOR = new BlockPos(1, 1, 1);
    private static final BlockPos TARGET = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void clamSitsOnDrySand(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.AIR);
        BlockState dry = shellfish(ModBlocks.CLAM.get(), false);
        helper.assertTrue(dry.canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                "clam should survive on dry sand");
        helper.assertFalse(shellfish(ModBlocks.CLAM.get(), true)
                        .canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                "waterlogged clam should not survive on dry sand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void clamSitsInOneDeepWaterOnly(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.WATER);
        BlockState shallow = shellfish(ModBlocks.CLAM.get(), true);
        helper.assertTrue(shallow.canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                "clam should survive in one block of water");

        helper.setBlock(TARGET.above(), Blocks.WATER);
        helper.assertFalse(shallow.canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                "clam should not survive in water two blocks deep");

        helper.setBlock(TARGET.above(), Blocks.AIR);
        helper.setBlock(FLOOR, Blocks.STONE);
        helper.assertFalse(shallow.canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                "clam should sit on sand only");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void urchinAndScallopSitOnTheSeabed(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.WATER);
        helper.setBlock(TARGET.above(), Blocks.WATER);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get())) {
            helper.assertTrue(shellfish(block, true).canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                    block + " should survive on the seabed");
        }
        helper.setBlock(FLOOR, Blocks.DIRT);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get())) {
            helper.assertTrue(shellfish(block, true).canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                    block + " should survive on a dirt seabed");
        }
        helper.setBlock(FLOOR, Blocks.OAK_PLANKS);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get())) {
            helper.assertFalse(shellfish(block, true).canSurvive(helper.getLevel(), helper.absolutePos(TARGET)),
                    block + " should not survive on planks");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingShellfishDropsTheFoodItem(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.WATER);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get(),
                ModBlocks.CLAM.get())) {
            BlockState placed = shellfish(block, true);
            helper.setBlock(TARGET, placed);
            List<ItemStack> drops = Block.getDrops(helper.getBlockState(TARGET), helper.getLevel(),
                    helper.absolutePos(TARGET), null);
            helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(block.asItem())),
                    "breaking " + block + " should drop its item (drops=" + drops + ")");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyShellfishIsTagged(GameTestHelper helper) {
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get(),
                ModBlocks.CLAM.get())) {
            helper.assertTrue(block.defaultBlockState().is(ShellfishTags.SHELLFISH),
                    block + " should be in the shellfish block tag");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chiselMinesShellfishFasterThanHandAndPickaxe(GameTestHelper helper) {
        ItemStack chisel = ModItems.ISO_CHISEL.get().getDefaultInstance();
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get(),
                ModBlocks.CLAM.get())) {
            BlockState state = shellfish(block, true);
            float byChisel = chisel.getDestroySpeed(state);
            float byHand = ItemStack.EMPTY.getDestroySpeed(state);
            float byPickaxe = pickaxe.getDestroySpeed(state);
            helper.assertTrue(chisel.isCorrectToolForDrops(state),
                    "the iso chisel should be the correct tool for " + block);
            helper.assertTrue(byChisel > byHand,
                    "iso chisel should be faster than the hand (" + byChisel + " vs " + byHand + ")");
            helper.assertTrue(byChisel > byPickaxe,
                    "iso chisel should be faster than a pickaxe (" + byChisel + " vs " + byPickaxe + ")");
            helper.assertTrue(pickaxe.getDestroySpeed(state) > 0.0F,
                    "a pickaxe should still break " + block + ", only slowly");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chiselDoesNotMineStoneOrSandFast(GameTestHelper helper) {
        ItemStack chisel = ModItems.ISO_CHISEL.get().getDefaultInstance();
        for (Block block : List.of(Blocks.STONE, Blocks.SAND, Blocks.GRAVEL, Blocks.PRISMARINE)) {
            BlockState state = block.defaultBlockState();
            helper.assertFalse(chisel.isCorrectToolForDrops(state),
                    "iso chisel should not be the correct tool for " + block);
            helper.assertTrue(chisel.getDestroySpeed(state) <= 1.0F,
                    "iso chisel should not mine " + block + " fast");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chiselIsEnchantableWithEfficiencyAndUnbreakingOnly(GameTestHelper helper) {
        ItemStack chisel = ModItems.ISO_CHISEL.get().getDefaultInstance();
        helper.assertTrue(chisel.getMaxDamage() == 250,
                "the iso chisel should last like an iron pickaxe (max damage=" + chisel.getMaxDamage() + ")");
        helper.assertTrue(chisel.isEnchantable(), "the iso chisel should be enchantable");
        var level = helper.getLevel();
        var efficiency = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        var unbreaking = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING);
        var sharpness = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        helper.assertTrue(efficiency.value().canEnchant(chisel), "efficiency should fit the iso chisel");
        helper.assertTrue(unbreaking.value().canEnchant(chisel), "unbreaking should fit the iso chisel");
        helper.assertFalse(sharpness.value().canEnchant(chisel), "sharpness should not fit the iso chisel");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shellfishCountDefaultsToOneAndStacksToThree(GameTestHelper helper) {
        BlockPos absolute = helper.absolutePos(TARGET);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get(),
                ModBlocks.CLAM.get())) {
            check(helper, block.defaultBlockState().getValue(ShellfishBlock.COUNT) == 1,
                    block + " should default to count 1");
            for (int count = 1; count <= 3; count++) {
                BlockState placed = shellfish(block, true).setValue(ShellfishBlock.COUNT, count);
                helper.setBlock(TARGET, placed);
                ItemStack stack = new ItemStack(block);
                BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit);
                boolean canReplace = ((ShellfishBlock) block).canBeReplaced(placed, context);
                check(helper, canReplace == (count < 3),
                        block + " count " + count + " canBeReplaced should be " + (count < 3));
                if (count < 3) {
                    BlockState next = block.getStateForPlacement(context);
                    check(helper, next != null && next.is(block)
                                    && next.getValue(ShellfishBlock.COUNT) == count + 1
                                    && next.getValue(BlockStateProperties.WATERLOGGED),
                            block + " count " + count + " did not increment while keeping waterlogged");
                }
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shellfishDropsMatchTheirCount(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.WATER);
        for (Block block : List.of(ModBlocks.SEA_URCHIN.get(), ModBlocks.SCALLOP.get(),
                ModBlocks.CLAM.get())) {
            for (int count = 1; count <= 3; count++) {
                helper.setBlock(TARGET, shellfish(block, true).setValue(ShellfishBlock.COUNT, count));
                List<ItemStack> drops = Block.getDrops(helper.getBlockState(TARGET), helper.getLevel(),
                        helper.absolutePos(TARGET), null);
                int total = drops.stream().filter(stack -> stack.is(block.asItem()))
                        .mapToInt(ItemStack::getCount).sum();
                check(helper, total == count,
                        "breaking " + block + " count " + count + " dropped " + total + " (drops=" + drops + ")");
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void playerPlacedShellfishNeverDupesWithIsoChisel(GameTestHelper helper) {
        helper.setBlock(FLOOR, Blocks.SAND);
        helper.setBlock(TARGET, Blocks.WATER);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos absolute = helper.absolutePos(TARGET);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        ItemStack clam = new ItemStack(ModBlocks.CLAM.get());

        BlockState placed = ModBlocks.CLAM.get().getStateForPlacement(
                new BlockPlaceContext(player, InteractionHand.MAIN_HAND, clam, hit));
        check(helper, placed != null && placed.is(ModBlocks.CLAM.get())
                        && placed.getValue(ShellfishBlock.COUNT) == 1
                        && !placed.getValue(ShellfishBlock.NATURAL),
                "a placed clam should start at count 1 with natural=false (state=" + placed + ")");

        helper.setBlock(TARGET, shellfish(ModBlocks.CLAM.get(), true)
                .setValue(ShellfishBlock.COUNT, 1)
                .setValue(ShellfishBlock.NATURAL, true));
        BlockState stacked = ModBlocks.CLAM.get().getStateForPlacement(
                new BlockPlaceContext(player, InteractionHand.MAIN_HAND, clam, hit));
        check(helper, stacked != null && stacked.is(ModBlocks.CLAM.get())
                        && stacked.getValue(ShellfishBlock.COUNT) == 2
                        && !stacked.getValue(ShellfishBlock.NATURAL),
                "stacking onto a natural clam should give count 2 with natural=false (state=" + stacked + ")");

        helper.setBlock(TARGET, shellfish(ModBlocks.CLAM.get(), true)
                .setValue(ShellfishBlock.COUNT, 1)
                .setValue(ShellfishBlock.NATURAL, false));
        ItemStack chisel = new ItemStack(ModItems.ISO_CHISEL.get());
        chisel.getItem().mineBlock(chisel, helper.getLevel(), helper.getBlockState(TARGET),
                helper.absolutePos(TARGET), player);
        check(helper, nearbyItems(helper, TARGET) == 0,
                "a placed clam should not give extra drops to the iso chisel");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isoChiselHarvestsWildWakameColumnWithBonus(GameTestHelper helper) {
        ServerPlayer player = submergedPlayer(helper);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        ItemStack chisel = new ItemStack(ModItems.ISO_CHISEL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, chisel);
        BlockPos bottom = new BlockPos(2, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        BlockState wild = ModBlocks.WAKAME.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true)
                .setValue(ShellfishBlock.NATURAL, true);
        helper.setBlock(bottom, wild);
        helper.setBlock(bottom.above(), wild);

        chisel.getItem().mineBlock(chisel, helper.getLevel(), helper.getBlockState(bottom),
                helper.absolutePos(bottom), player);

        check(helper, helper.getBlockState(bottom.above()).is(Blocks.WATER),
                "the chisel should clear the upper wakame layer to water (state="
                        + helper.getBlockState(bottom.above()) + ")");
        int collected = countWakame(player);
        check(helper, collected >= 2,
                "the wild wakame column should give the upper layer plus a bonus (got " + collected + ")");
        check(helper, nearbyItems(helper, bottom) == 0,
                "the wetsuit should collect every wakame drop without floating items");

        helper.setBlock(bottom, ModBlocks.WAKAME.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true)
                .setValue(ShellfishBlock.NATURAL, false));
        int before = countWakame(player);
        chisel.getItem().mineBlock(chisel, helper.getLevel(), helper.getBlockState(bottom),
                helper.absolutePos(bottom), player);
        check(helper, countWakame(player) == before && nearbyItems(helper, bottom) == 0,
                "a placed wakame should not give any extra drops");
        helper.succeed();
    }

    private static ServerPlayer submergedPlayer(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 3; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.WATER);
                }
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        BlockPos center = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(center.getX() + 0.5D, center.getY() - 0.5D, center.getZ() + 0.5D);
        helper.assertTrue(player.level().getFluidState(BlockPos.containing(player.getEyePosition()))
                .is(net.minecraft.tags.FluidTags.WATER), "mock player eye was not underwater");
        return player;
    }

    private static int countWakame(Player player) {
        int total = player.getOffhandItem().is(ModItems.WAKAME.get()) ? player.getOffhandItem().getCount() : 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.WAKAME.get())) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static long nearbyItems(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(pos)).inflate(3.0D)).size();
    }

    private static BlockState shellfish(Block block, boolean waterlogged) {
        return block.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, waterlogged);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
