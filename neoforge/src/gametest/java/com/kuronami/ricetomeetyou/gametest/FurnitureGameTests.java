package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.EndaiBlock;
import com.kuronami.ricetomeetyou.furniture.FurnitureColors;
import com.kuronami.ricetomeetyou.furniture.NodateGasaPartBlock;
import com.kuronami.ricetomeetyou.furniture.NorenBlock;
import com.kuronami.ricetomeetyou.furniture.PartitionBlock;
import com.kuronami.ricetomeetyou.furniture.RedLanternBlock;
import com.kuronami.ricetomeetyou.furniture.TatamiBlock;
import com.kuronami.ricetomeetyou.furniture.ZabutonBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.StorageKind;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 食器棚・畳・暖簾・赤提灯の、当たり・向き・支持・光の扱い。 */
@GameTestHolder("rice_to_meet_you")
public class FurnitureGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dishCabinetStoresEveryVesselKind(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        check(helper, ModItems.DISH_CABINET.get() instanceof net.minecraft.world.item.BlockItem,
                "dish cabinet has no block item");
        check(helper, Block.byItem(ModItems.DISH_CABINET.get()) == ModBlocks.DISH_CABINET.get(),
                "dish cabinet block item places a different block");

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        check(helper, helper.getBlockEntity(pos) instanceof FoodContainerBlockEntity,
                "dish cabinet has no block entity");
        FoodContainerBlockEntity cabinet = helper.getBlockEntity(pos);
        check(helper, cabinet.kind() == StorageKind.DISH_CABINET, "dish cabinet has the wrong storage kind");

        Item[] vessels = {ModItems.CHAWAN.get(), ModItems.DONBURI.get(), ModItems.PLATE.get(),
                ModItems.SUSHI_GETA.get(), Items.BOWL};
        for (Item vessel : vessels) {
            helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
            FoodContainerBlockEntity each = helper.getBlockEntity(pos);
            check(helper, each.insert(new ItemStack(vessel, 2)).isEmpty(),
                    "dish cabinet rejected " + vessel);
            check(helper, each.storedCount() == 2, "dish cabinet stored the wrong amount of " + vessel);
            check(helper, each.extract(2).getItem() == vessel, "dish cabinet lost " + vessel);
        }

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        FoodContainerBlockEntity filled = helper.getBlockEntity(pos);
        check(helper, filled.insert(new ItemStack(ModItems.CHAWAN.get())).isEmpty(),
                "dish cabinet rejected a chawan while empty");
        check(helper, filled.insert(new ItemStack(ModItems.PLATE.get())).getCount() == 1,
                "dish cabinet mixed two vessel kinds");
        check(helper, filled.insert(new ItemStack(Items.CARROT)).getCount() == 1,
                "dish cabinet accepted food that is not a vessel");
        check(helper, filled.insert(new ItemStack(Items.COBBLESTONE)).getCount() == 1,
                "dish cabinet accepted stone");

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        IItemHandler capability = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        check(helper, capability != null, "dish cabinet has no item capability");
        check(helper, capability.extractItem(0, StorageKind.DISH_CABINET.capacity(), false).getCount() == 1,
                "dish cabinet did not hand out the chawan it held");
        check(helper, capability.insertItem(0, new ItemStack(Items.BOWL, 3), false).isEmpty(),
                "capability could not insert a bowl");
        check(helper, capability.extractItem(0, 1, false).getItem() == Items.BOWL,
                "capability could not extract a bowl");
        capability.extractItem(0, StorageKind.DISH_CABINET.capacity(), false);

        FoodContainerBlockEntity filler = helper.getBlockEntity(pos);
        filler.insert(new ItemStack(ModItems.CHAWAN.get(), StorageKind.DISH_CABINET.capacity()));
        check(helper, filler.storedCount() == StorageKind.DISH_CABINET.capacity(),
                "dish cabinet did not fill to capacity");
        check(helper, filler.visualStage() == StorageKind.DISH_CABINET.stageCount(),
                "dish cabinet did not reach the final visual stage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tatamiIsThinAndTurnsWithRotation(GameTestHelper helper) {
        Block tatami = ModBlocks.TATAMI.get();
        BlockState state = tatami.defaultBlockState();
        check(helper, state.getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "tatami does not default to the x axis");

        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, state);
        AABB bounds = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        check(helper, near(bounds.maxY, 2.0D / 16.0D), "tatami is not 2/16 high: " + bounds);
        check(helper, near(bounds.maxX, 1.0D) && near(bounds.maxZ, 1.0D), "tatami is not a full floor tile");

        BlockState turned = state.rotate(Rotation.CLOCKWISE_90);
        check(helper, turned.getValue(TatamiBlock.AXIS) == Direction.Axis.Z,
                "a quarter turn did not move the tatami border to the z axis");
        check(helper, turned.rotate(Rotation.CLOCKWISE_90).getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "a half turn did not turn the tatami border back to the x axis");
        check(helper, state.rotate(Rotation.NONE) == state, "no rotation changed the tatami axis");
        check(helper, state.mirror(Mirror.LEFT_RIGHT).getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "a mirror changed the tatami border axis");

        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModItems.TATAMI.get(), pos, 2.0);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenIsPassableAndFacesThePlayer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.STONE);
        Block noren = ModBlocks.NOREN_SUSHI.get();
        helper.setBlock(pos.below(), noren);
        BlockState state = helper.getBlockState(pos.below());
        check(helper, state.getValue(NorenBlock.FACING) == Direction.NORTH,
                "noren does not default to facing north");
        check(helper, state.getCollisionShape(helper.getLevel(), helper.absolutePos(pos.below())).isEmpty(),
                "noren still blocks movement");
        AABB bounds = state.getShape(helper.getLevel(), helper.absolutePos(pos.below())).bounds();
        check(helper, near(bounds.maxY, 1.0D) && near(bounds.minY, 1.0D / 16.0D),
                "noren hitbox does not follow its model (y=1..16)");

        BlockState turned = state.rotate(Rotation.CLOCKWISE_90);
        check(helper, turned.getValue(NorenBlock.FACING) == Direction.EAST,
                "a quarter turn did not turn the noren to the east");
        check(helper, state.mirror(Mirror.LEFT_RIGHT).getValue(NorenBlock.FACING) == Direction.SOUTH,
                "a mirror did not flip the noren facing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenPatternsAreSeparateBlocks(GameTestHelper helper) {
        Block[] patterns = {ModBlocks.NOREN_SUSHI.get(), ModBlocks.NOREN_RAMEN.get(),
                ModBlocks.NOREN_SWEETS.get(), ModBlocks.NOREN_PLAIN.get()};
        for (int i = 0; i < patterns.length; i++) {
            for (int j = i + 1; j < patterns.length; j++) {
                check(helper, patterns[i] != patterns[j], "two noren patterns share one block");
            }
        }
        check(helper, ModBlocks.NOREN_PLAIN.get().defaultBlockState().getBlock() == ModBlocks.NOREN_PLAIN.get(),
                "the plain noren block state points elsewhere");
        check(helper, ModBlocks.NOREN_SUSHI.get().defaultBlockState().getValue(NorenBlock.FACING)
                        == ModBlocks.NOREN_RAMEN.get().defaultBlockState().getValue(NorenBlock.FACING),
                "two noren patterns do not start in the same direction");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenFallsWhenItsCeilingGoesAway(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.above(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.NOREN_RAMEN.get());
        check(helper, helper.getBlockState(pos).getBlock() == ModBlocks.NOREN_RAMEN.get(),
                "noren did not stay under a ceiling");

        helper.setBlock(pos.above(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void redLanternLightsThirteenInBothShapes(GameTestHelper helper) {
        Block lantern = ModBlocks.RED_LANTERN.get();
        BlockPos pos = new BlockPos(1, 1, 1);

        BlockState standing = lantern.defaultBlockState();
        check(helper, !standing.getValue(RedLanternBlock.HANGING), "a red lantern does not default to standing");
        helper.setBlock(pos, standing);
        check(helper, helper.getBlockState(pos).getLightEmission(helper.getLevel(), helper.absolutePos(pos)) == 13,
                "a standing red lantern does not light 13");

        BlockState hanging = standing.setValue(RedLanternBlock.HANGING, true);
        helper.setBlock(pos, hanging);
        check(helper, helper.getBlockState(pos).getLightEmission(helper.getLevel(), helper.absolutePos(pos)) == 13,
                "a hanging red lantern does not light 13");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(lantern);
        BlockPos absolute = helper.absolutePos(pos);
        BlockState placedUnder = lantern.getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.DOWN, absolute, false)));
        check(helper, placedUnder != null && placedUnder.getValue(RedLanternBlock.HANGING),
                "clicking a ceiling did not hang the red lantern");
        BlockState placedOnTop = lantern.getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, placedOnTop != null && !placedOnTop.getValue(RedLanternBlock.HANGING),
                "clicking a floor did not stand the red lantern");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void redLanternFallsWithoutSupport(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.RED_LANTERN.get());
        check(helper, helper.getBlockState(pos).getBlock() == ModBlocks.RED_LANTERN.get(),
                "a standing red lantern did not stay on a floor");

        helper.setBlock(pos.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaPlacesPartsAndCoversUmbrella(GameTestHelper helper) {
        Block root = ModBlocks.NODATE_GASA.get();
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(root);
        BlockPlaceContext context = contextAt(player, stack, absolute);

        helper.setBlock(pos.above(), Blocks.STONE);
        check(helper, root.getStateForPlacement(context) == null,
                "nodate parasol could be placed with a block at pole height");
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.setBlock(pos.above(2), Blocks.STONE);
        check(helper, root.getStateForPlacement(context) == null,
                "nodate parasol could be placed with a block at canopy height");
        helper.setBlock(pos.above(2), Blocks.AIR);
        helper.setBlock(pos.offset(1, 2, 0), Blocks.STONE);

        BlockState state = root.getStateForPlacement(context);
        check(helper, state != null, "nodate parasol could not be placed on open ground");
        helper.setBlock(pos, state);
        root.setPlacedBy(helper.getLevel(), absolute, state, null, stack);

        BlockState pole = helper.getBlockState(pos.above(1));
        check(helper, pole.getBlock() == ModBlocks.NODATE_GASA_PART.get()
                        && pole.getValue(NodateGasaPartBlock.SLOT) == NodateGasaPartBlock.PartSlot.POLE,
                "y+1 is not the middle pole part");
        check(helper, helper.getBlockState(pos.offset(0, 1, -1)).isAir(),
                "space under the canopy at y+1 must remain open for players");

        BlockState center = helper.getBlockState(pos.above(2));
        check(helper, center.getBlock() == ModBlocks.NODATE_GASA_PART.get(),
                "the block at y+2 of a nodate parasol is not its center part");
        check(helper, center.getValue(NodateGasaPartBlock.SLOT) == NodateGasaPartBlock.PartSlot.CENTER,
                "the block at y+2 of a nodate parasol is not the center slot");
        check(helper, helper.getBlockState(pos.offset(0, 2, -1)).getBlock() == ModBlocks.NODATE_GASA_PART.get()
                        && helper.getBlockState(pos.offset(0, 2, -1)).getValue(NodateGasaPartBlock.SLOT)
                        == NodateGasaPartBlock.PartSlot.NORTH,
                "the northern canopy part was not placed");
        check(helper, helper.getBlockState(pos.offset(-1, 2, 1)).getBlock() == ModBlocks.NODATE_GASA_PART.get()
                        && helper.getBlockState(pos.offset(-1, 2, 1)).getValue(NodateGasaPartBlock.SLOT)
                        == NodateGasaPartBlock.PartSlot.SOUTH_WEST,
                "the south-western canopy part was not placed");
        check(helper, helper.getBlockState(pos.offset(1, 2, 0)).getBlock() == Blocks.STONE,
                "a wall next to the parasol canopy was overwritten by a part");

        AABB centerBounds = center.getShape(helper.getLevel(), helper.absolutePos(pos.above(2))).bounds();
        check(helper, !center.getShape(helper.getLevel(), helper.absolutePos(pos.above(2))).isEmpty()
                        && near(centerBounds.minY, 0.0D) && near(centerBounds.maxY, 1.0D),
                "the center part does not cover the pole and canopy: " + centerBounds);
        BlockState north = helper.getBlockState(pos.offset(0, 2, -1));
        check(helper, north.blocksMotion(), "the northern canopy part must resist flowing water");
        AABB northBounds = north.getShape(helper.getLevel(), helper.absolutePos(pos.offset(0, 2, -1))).bounds();
        check(helper, near(northBounds.minZ, 0.0D) && near(northBounds.maxZ, 1.0D)
                        && near(northBounds.minY, 4.0D / 16.0D) && near(northBounds.maxY, 10.0D / 16.0D),
                "the northern canopy part has the wrong hitbox: " + northBounds);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaPartBreakDropsSingleRootInSurvival(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        placeParasol(helper, pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos centerPos = pos.above(2);
        BlockState center = helper.getBlockState(centerPos);
        center.getBlock().playerWillDestroy(helper.getLevel(), helper.absolutePos(centerPos), center, player);

        assertAllPartsGone(helper, pos);
        check(helper, countDroppedParasols(helper, pos) == 1,
                "breaking a part in survival did not drop exactly one parasol");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaPartBreakInCreativeDropsNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        placeParasol(helper, pos);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        BlockPos northPos = pos.offset(0, 2, -1);
        BlockState north = helper.getBlockState(northPos);
        check(helper, north.getBlock() == ModBlocks.NODATE_GASA_PART.get(), "the northern part is missing");
        north.getBlock().playerWillDestroy(helper.getLevel(), helper.absolutePos(northPos), north, player);

        assertAllPartsGone(helper, pos);
        check(helper, countDroppedParasols(helper, pos) == 0,
                "breaking a part in creative dropped a parasol");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaRootBreakRemovesAllParts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        placeParasol(helper, pos);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);

        assertAllPartsGone(helper, pos);
        check(helper, countDroppedParasols(helper, pos) == 1,
                "breaking the root did not leave exactly one parasol drop");
        helper.succeed();
    }

    // ---- 羊毛で作る染め直せる家具（野点傘・座布団）----------------------------------------------

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaDyeThroughAPartRecolorsTheRoot(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        placeParasol(helper, pos);
        check(helper, helper.getBlockState(pos).getValue(FurnitureColors.COLOR) == DyeColor.RED,
                "a freshly placed parasol is not red");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack dye = new ItemStack(Items.BLUE_DYE, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);

        // 傘の布（真上の中央パーツ）を染料で右クリックしても、根本の傘が染まる。
        BlockPos centerPos = pos.above(2);
        check(helper, useOn(helper, centerPos, player, dye), "right-clicking the canopy with dye did nothing");
        check(helper, helper.getBlockState(pos).getValue(FurnitureColors.COLOR) == DyeColor.BLUE,
                "the parasol root was not recolored through its canopy part");
        check(helper, helper.getBlockState(centerPos).getValue(FurnitureColors.COLOR) == DyeColor.BLUE,
                "the parasol canopy part color did not sync");
        check(helper, dye.getCount() == 1, "the dye was not consumed exactly once");

        // 同じ色の染料は受け付けず、消費もしない。
        check(helper, !useOn(helper, centerPos, player, dye), "dye of the current color was accepted");
        check(helper, dye.getCount() == 1, "dye of the current color was consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaKeepsItsColorWhenBrokenOrPicked(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        placeParasol(helper, pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack dye = new ItemStack(Items.LIME_DYE);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);
        check(helper, useOn(helper, pos, player, dye), "right-clicking the parasol root with dye did nothing");

        // 中クリックは、根本からも傘のパーツからも染め色つきの野点傘を返す。
        ItemStack fromRoot = pick(helper, pos);
        ItemStack fromPart = pick(helper, pos.above(2));
        check(helper, FurnitureColors.getColor(fromRoot, DyeColor.RED) == DyeColor.LIME,
                "picking the root lost the color");
        check(helper, FurnitureColors.getColor(fromPart, DyeColor.RED) == DyeColor.LIME,
                "picking a canopy part lost the color");

        // 傘のパーツを壊すと、根本の色を保った野点傘が1つ落ちる。
        BlockPos northPos = pos.offset(0, 2, -1);
        BlockState north = helper.getBlockState(northPos);
        north.getBlock().playerWillDestroy(helper.getLevel(), helper.absolutePos(northPos), north, player);
        ItemStack dropped = droppedParasol(helper, pos);
        check(helper, dropped != null, "breaking a canopy part dropped no parasol");
        check(helper, FurnitureColors.getColor(dropped, DyeColor.RED) == DyeColor.LIME,
                "the dropped parasol lost its color");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void furnitureCustomizationSuiteWorks(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // 1. のれん縦連結＆連動開閉
        BlockPos ceiling = new BlockPos(1, 2, 1);
        helper.setBlock(ceiling, Blocks.STONE);
        BlockPos nTop = ceiling.below();
        BlockPos nBot = nTop.below();
        helper.setBlock(nTop, ModBlocks.NOREN_PLAIN.get().defaultBlockState());
        BlockState placedBot = ModBlocks.NOREN_PLAIN.get().getStateForPlacement(
                contextAt(player, new ItemStack(ModBlocks.NOREN_PLAIN.get()), helper.absolutePos(nBot)));
        check(helper, placedBot != null && placedBot.getValue(NorenBlock.UP), "lower noren did not connect upward");
        helper.setBlock(nBot, placedBot);
        check(helper, helper.getBlockState(nTop).getValue(NorenBlock.DOWN), "upper noren did not detect lower");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sitOn(helper, nTop, player);
        check(helper, helper.getBlockState(nTop).getValue(NorenBlock.OPEN)
                        && helper.getBlockState(nBot).getValue(NorenBlock.OPEN),
                "opening top noren did not open linked lower noren");
        helper.getLevel().destroyBlock(helper.absolutePos(nTop), true);
        check(helper, helper.getBlockState(nBot).isAir(), "lower noren did not cascade break when upper broke");

        // 2. 座布団 1->4 重ね上限・しゃがみ素手1段取り・ドロップ数
        BlockPos zPos = new BlockPos(0, 1, 0);
        helper.setBlock(zPos, ModBlocks.ZABUTON.get().defaultBlockState());
        ItemStack zItem = new ItemStack(ModBlocks.ZABUTON.get());
        BlockState stacked = ModBlocks.ZABUTON.get().getStateForPlacement(
                contextAt(player, zItem, helper.absolutePos(zPos)));
        check(helper, stacked != null && stacked.getValue(ZabutonBlock.LAYERS) == 2, "zabuton did not stack to 2");
        helper.setBlock(zPos, stacked);
        List<ItemStack> zDrops = Block.getDrops(stacked, helper.getLevel(), helper.absolutePos(zPos), null);
        check(helper, zDrops.size() == 1 && zDrops.get(0).getCount() == 2, "2-layer zabuton did not drop 2");
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sitOn(helper, zPos, player);
        player.setShiftKeyDown(false);
        check(helper, helper.getBlockState(zPos).getValue(ZabutonBlock.LAYERS) == 1, "sneak pop did not reduce layers");
        helper.setBlock(zPos, ModBlocks.ZABUTON.get().defaultBlockState().setValue(ZabutonBlock.LAYERS, 4));
        check(helper, !helper.getBlockState(zPos).canBeReplaced(contextAt(player, zItem, helper.absolutePos(zPos))),
                "4-layer zabuton accepted a 5th layer");

        // 3. 縁台毛氈の染色・ドロップ色保持とハサミ除去
        BlockPos ePos = new BlockPos(2, 1, 0);
        helper.setBlock(ePos, ModBlocks.ENDAI.get().defaultBlockState());
        ItemStack blueDye = new ItemStack(Items.BLUE_DYE);
        player.setItemInHand(InteractionHand.MAIN_HAND, blueDye);
        check(helper, useOn(helper, ePos, player, blueDye), "dyeing endai cloth failed");
        BlockState blueEndai = helper.getBlockState(ePos);
        check(helper, blueEndai.getValue(EndaiBlock.CLOTH)
                        && blueEndai.getValue(FurnitureColors.COLOR) == DyeColor.BLUE,
                "endai cloth did not turn blue");
        List<ItemStack> eDrops = Block.getDrops(blueEndai, helper.getLevel(), helper.absolutePos(ePos), null);
        check(helper, eDrops.size() == 1 && FurnitureColors.getColor(eDrops.get(0), DyeColor.RED) == DyeColor.BLUE,
                "dyed endai did not preserve blue color on drop");
        ItemStack shears = new ItemStack(Items.SHEARS);
        player.setItemInHand(InteractionHand.MAIN_HAND, shears);
        check(helper, useOn(helper, ePos, player, shears), "shearing endai cloth failed");
        check(helper, !helper.getBlockState(ePos).getValue(EndaiBlock.CLOTH), "endai cloth was not removed");
        check(helper, near(helper.getBlockState(ePos).getShape(helper.getLevel(), helper.absolutePos(ePos)).bounds().maxY,
                        8.0D / 16.0D),
                "bare-wood endai shape did not drop to 8/16");

        // 4. 畳カーペット & 畳フルブロックの形状・回転・任意位置区切り・縁なし切替
        BlockPos tPos = new BlockPos(2, 1, 2);
        helper.setBlock(tPos, ModBlocks.TATAMI.get().defaultBlockState());
        player.setShiftKeyDown(true);
        check(helper, useOn(helper, tPos, player, shears), "toggling tatami carpet borderless with sneak shears failed");
        check(helper, helper.getBlockState(tPos).getValue(TatamiBlock.BORDERLESS), "tatami carpet did not turn borderless");
        player.setShiftKeyDown(false);
        BlockPos tbPos = new BlockPos(2, 1, 0);
        helper.setBlock(tbPos, ModBlocks.TATAMI_BLOCK.get().defaultBlockState());
        AABB tbBounds = helper.getBlockState(tbPos).getShape(helper.getLevel(), helper.absolutePos(tbPos)).bounds();
        check(helper, near(tbBounds.maxY, 1.0D) && near(tbBounds.maxX, 1.0D) && near(tbBounds.maxZ, 1.0D),
                "tatami_block is not a full cube: " + tbBounds);
        check(helper, helper.getBlockState(tbPos).rotate(Rotation.CLOCKWISE_90).getValue(TatamiBlock.AXIS) == Direction.Axis.Z,
                "tatami_block did not rotate axis");
        player.setShiftKeyDown(true);
        check(helper, useOn(helper, tbPos, player, shears), "toggling tatami_block borderless with sneak shears failed");
        check(helper, helper.getBlockState(tbPos).getValue(TatamiBlock.BORDERLESS), "tatami_block did not turn borderless");
        player.setShiftKeyDown(false);
        helper.getLevel().destroyBlock(helper.absolutePos(tbPos), true);
        helper.assertItemEntityPresent(ModItems.TATAMI_BLOCK.get(), tbPos, 2.0);

        // 5. 赤ちょうちん点灯/消灯＆染色＆ドロップ色保持 + L字仕切り席の無突起検証
        BlockPos lPos = new BlockPos(0, 1, 2);
        helper.setBlock(lPos.below(), Blocks.STONE);
        helper.setBlock(lPos, ModBlocks.RED_LANTERN.get().defaultBlockState());
        ItemStack yellowDye = new ItemStack(Items.YELLOW_DYE);
        player.setItemInHand(InteractionHand.MAIN_HAND, yellowDye);
        check(helper, useOn(helper, lPos, player, yellowDye), "dyeing lantern failed");
        BlockState yellowLantern = helper.getBlockState(lPos);
        check(helper, yellowLantern.getValue(FurnitureColors.COLOR) == DyeColor.YELLOW,
                "lantern did not turn yellow");
        List<ItemStack> lDrops = Block.getDrops(yellowLantern, helper.getLevel(), helper.absolutePos(lPos), null);
        check(helper, lDrops.size() == 1 && FurnitureColors.getColor(lDrops.get(0), DyeColor.RED) == DyeColor.YELLOW,
                "dyed lantern did not preserve yellow color on drop");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sitOn(helper, lPos, player);
        check(helper, !helper.getBlockState(lPos).getValue(RedLanternBlock.LIT), "lantern did not toggle off");

        BlockState lCorner = ModBlocks.PARTITION.get().defaultBlockState()
                .setValue(PartitionBlock.FACING, Direction.NORTH)
                .setValue(PartitionBlock.LEFT, true)
                .setValue(PartitionBlock.FRONT, true);
        AABB lBounds = lCorner.getShape(helper.getLevel(), helper.absolutePos(lPos)).bounds();
        check(helper, near(lBounds.minX, 7.0D / 16.0D) && near(lBounds.maxX, 1.0D)
                        && near(lBounds.minZ, 0.0D) && near(lBounds.maxZ, 9.0D / 16.0D),
                "L-corner partition left a protruding stub: " + lBounds);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zabutonDyeKeepsSeatingAndColor(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack dye = new ItemStack(Items.YELLOW_DYE, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);

        check(helper, useOn(helper, pos, player, dye), "right-clicking the zabuton with dye did nothing");
        check(helper, helper.getBlockState(pos).getValue(FurnitureColors.COLOR) == DyeColor.YELLOW,
                "the zabuton was not recolored");
        check(helper, dye.getCount() == 2, "the dye was not consumed exactly once");
        check(helper, !player.isPassenger(), "the player sat down instead of dyeing the zabuton");

        // 染料を持たなければ、色を替えた後でもこれまでどおり座れる。
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, sitOn(helper, pos, player), "the dyed zabuton did not seat the player");
        check(helper, player.isPassenger(), "the player is not riding the dyed zabuton");

        // 破壊ドロップと中クリックは色を保つ。
        ItemStack picked = pick(helper, pos);
        check(helper, FurnitureColors.getColor(picked, DyeColor.RED) == DyeColor.YELLOW,
                "picking the zabuton lost the color");
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(),
                helper.absolutePos(pos), null);
        check(helper, drops.size() == 1 && drops.get(0).is(ModItems.ZABUTON.get())
                        && FurnitureColors.getColor(drops.get(0), DyeColor.RED) == DyeColor.YELLOW,
                "the zabuton drop lost its color: " + drops);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void defaultColoredFurnitureDropsAPlainStack(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(),
                helper.absolutePos(pos), null);
        check(helper, drops.size() == 1
                        && ItemStack.isSameItemSameComponents(drops.get(0), new ItemStack(ModItems.ZABUTON.get())),
                "a red zabuton must drop a stack identical to a crafted red zabuton: " + drops);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tatamiShearsSeamSplitsAndRejoinsWithNeighborAndPreservesDurability(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack shears = new ItemStack(Items.SHEARS);
        player.setItemInHand(InteractionHand.MAIN_HAND, shears);

        // axis=x の3連畳: 境界を1クリックで両側連動分割 → 1x1半畳 → 再クリックで再連結
        BlockState tx = ModBlocks.TATAMI_BLOCK.get().defaultBlockState().setValue(TatamiBlock.AXIS, Direction.Axis.X);
        BlockPos x0 = new BlockPos(0, 1, 0);
        BlockPos x1 = new BlockPos(1, 1, 0);
        BlockPos x2 = new BlockPos(2, 1, 0);
        helper.setBlock(x0, tx);
        helper.setBlock(x1, tx);
        helper.setBlock(x2, tx);

        check(helper, useOnAt(helper, x0, player, shears, 0.8D, 1.0D, 0.5D), "shears seam split X failed");
        check(helper, helper.getBlockState(x0).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END, "x0 seam != END");
        check(helper, helper.getBlockState(x1).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.START, "x1 seam != START");
        check(helper, helper.getBlockState(x2).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.NONE, "x2 seam != NONE");

        check(helper, useOnAt(helper, x1, player, shears, 0.8D, 1.0D, 0.5D), "shears second seam split X failed");
        check(helper, helper.getBlockState(x1).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.BOTH, "x1 seam != BOTH");
        check(helper, helper.getBlockState(x2).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.START, "x2 seam != START");

        check(helper, useOnAt(helper, x0, player, shears, 0.8D, 1.0D, 0.5D), "shears seam rejoin X failed");
        check(helper, helper.getBlockState(x0).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.NONE, "x0 seam did not rejoin");
        check(helper, helper.getBlockState(x1).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END, "x1 seam did not revert to END");

        // axis=z の3連置き畳: 境界を1クリックで両側連動分割 → 再連結
        BlockState tz = ModBlocks.TATAMI.get().defaultBlockState().setValue(TatamiBlock.AXIS, Direction.Axis.Z);
        BlockPos z0 = new BlockPos(0, 2, 0);
        BlockPos z1 = new BlockPos(0, 2, 1);
        BlockPos z2 = new BlockPos(0, 2, 2);
        helper.setBlock(z0, tz);
        helper.setBlock(z1, tz);
        helper.setBlock(z2, tz);

        check(helper, useOnAt(helper, z0, player, shears, 0.5D, 0.125D, 0.8D), "shears seam split Z failed");
        check(helper, helper.getBlockState(z0).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END, "z0 seam != END");
        check(helper, helper.getBlockState(z1).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.START, "z1 seam != START");
        check(helper, helper.getBlockState(z2).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.NONE, "z2 seam != NONE");
        check(helper, useOnAt(helper, z1, player, shears, 0.5D, 0.125D, 0.2D), "shears seam rejoin Z failed");
        check(helper, helper.getBlockState(z0).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.NONE, "z0 seam did not rejoin");
        check(helper, helper.getBlockState(z1).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.NONE, "z1 seam did not rejoin");

        // しゃがみハサミ・しゃがみ素手で縁なし切替、縁なし状態でも区切りトグル可、ハサミ耐久消費0
        player.setShiftKeyDown(true);
        check(helper, useOnAt(helper, z0, player, shears, 0.5D, 0.125D, 0.5D), "sneak shears borderless failed");
        check(helper, helper.getBlockState(z0).getValue(TatamiBlock.BORDERLESS), "z0 did not turn borderless");
        player.setShiftKeyDown(false);
        check(helper, useOnAt(helper, z0, player, shears, 0.5D, 0.125D, 0.2D), "borderless seam toggle failed");
        check(helper, helper.getBlockState(z0).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.START, "borderless z0 seam != START");
        check(helper, shears.getDamageValue() == 0, "shears consumed durability on tatami: " + shears.getDamageValue());

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        BlockPos absZ0 = helper.absolutePos(z0);
        check(helper, helper.getBlockState(z0).useWithoutItem(helper.getLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(absZ0), Direction.UP, absZ0, false)).consumesAction(),
                "sneak bare-hand borderless toggle failed");
        check(helper, !helper.getBlockState(z0).getValue(TatamiBlock.BORDERLESS), "bare-hand did not restore border");
        player.setShiftKeyDown(false);

        // 回転・鏡映で SEAM も正しく追従する
        BlockState rotated = tx.setValue(TatamiBlock.SEAM, TatamiBlock.Seam.START).rotate(Rotation.CLOCKWISE_90);
        check(helper, rotated.getValue(TatamiBlock.AXIS) == Direction.Axis.Z
                && rotated.getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.START, "CW90 from X/START failed");
        BlockState rotated2 = rotated.rotate(Rotation.CLOCKWISE_90);
        check(helper, rotated2.getValue(TatamiBlock.AXIS) == Direction.Axis.X
                && rotated2.getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END, "CW90 from Z/START failed");
        check(helper, tx.setValue(TatamiBlock.SEAM, TatamiBlock.Seam.START).mirror(Mirror.FRONT_BACK)
                .getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END, "FRONT_BACK mirror on X failed");
        helper.succeed();
    }

    private static boolean useOnAt(GameTestHelper helper, BlockPos pos, Player player, ItemStack held,
                                   double dx, double dy, double dz) {
        BlockPos absolute = helper.absolutePos(pos);
        BlockState state = helper.getBlockState(pos);
        Vec3 hit = new Vec3(absolute.getX() + dx, absolute.getY() + dy, absolute.getZ() + dz);
        return state.useItemOn(held, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(hit, Direction.UP, absolute, false)).consumesAction();
    }

    /** 染料などを手に持って、ブロックの面を右クリックした時の結果（腕を振るなら true）。 */
    private static boolean useOn(GameTestHelper helper, BlockPos pos, Player player, ItemStack held) {
        BlockPos absolute = helper.absolutePos(pos);
        BlockState state = helper.getBlockState(pos);
        return state.useItemOn(held, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)).consumesAction();
    }

    private static boolean sitOn(GameTestHelper helper, BlockPos pos, Player player) {
        BlockPos absolute = helper.absolutePos(pos);
        player.moveTo(absolute.getX() + 0.5D, absolute.getY(), absolute.getZ() + 0.5D, 0.0F, 0.0F);
        return helper.getBlockState(pos).useWithoutItem(helper.getLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)).consumesAction();
    }

    private static ItemStack pick(GameTestHelper helper, BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        return helper.getBlockState(pos).getBlock().getCloneItemStack(helper.getLevel(), absolute,
                helper.getBlockState(pos));
    }

    private static ItemStack droppedParasol(GameTestHelper helper, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(helper.absolutePos(pos));
        for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(center, center).inflate(4.0D))) {
            if (item.getItem().is(ModItems.NODATE_GASA.get())) {
                return item.getItem();
            }
        }
        return null;
    }

    private static BlockPlaceContext contextAt(Player player, ItemStack stack, BlockPos absolute) {
        return new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
    }

    private static void placeParasol(GameTestHelper helper, BlockPos pos) {
        Block root = ModBlocks.NODATE_GASA.get();
        BlockPos absolute = helper.absolutePos(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(root);
        BlockState state = root.getStateForPlacement(contextAt(player, stack, absolute));
        check(helper, state != null, "nodate parasol could not be placed");
        helper.setBlock(pos, state);
        root.setPlacedBy(helper.getLevel(), absolute, state, null, stack);
    }

    private static void assertAllPartsGone(GameTestHelper helper, BlockPos pos) {
        check(helper, helper.getBlockState(pos).isAir(), "the nodate parasol root was left behind");
        for (NodateGasaPartBlock.PartSlot slot : NodateGasaPartBlock.PartSlot.values()) {
            BlockPos partPos = pos.offset(slot.dx, slot.dy, slot.dz);
            check(helper, helper.getBlockState(partPos).isAir(),
                    "a nodate parasol part was left behind at " + partPos);
        }
    }

    private static int countDroppedParasols(GameTestHelper helper, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(helper.absolutePos(pos));
        List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(center, center).inflate(4.0D));
        int count = 0;
        for (ItemEntity item : items) {
            if (item.getItem().is(ModItems.NODATE_GASA.get())) {
                count += item.getItem().getCount();
            }
        }
        return count;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tatamiSneakShearsRightClickEventTogglesBorderlessPreservingSeam(GameTestHelper helper) {
        for (Block block : List.of(ModBlocks.TATAMI_BLOCK.get(), ModBlocks.TATAMI.get())) {
            BlockPos pos = new BlockPos(1, 1, 1);
            BlockPos abs = helper.absolutePos(pos);
            helper.setBlock(pos, block.defaultBlockState()
                    .setValue(TatamiBlock.AXIS, Direction.Axis.X)
                    .setValue(TatamiBlock.BORDERLESS, false)
                    .setValue(TatamiBlock.SEAM, TatamiBlock.Seam.END));

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack shears = new ItemStack(Items.SHEARS);
            player.setItemInHand(InteractionHand.MAIN_HAND, shears);
            player.setShiftKeyDown(true);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

            // 保護プラグインがブロック操作を拒否している時は切り替えない。
            PlayerInteractEvent.RightClickBlock denied = new PlayerInteractEvent.RightClickBlock(
                    player, InteractionHand.MAIN_HAND, abs, hit);
            denied.setUseBlock(TriState.FALSE);
            NeoForge.EVENT_BUS.post(denied);
            check(helper, !denied.isCanceled() && !helper.getBlockState(pos).getValue(TatamiBlock.BORDERLESS),
                    "denied RightClickBlock still toggled tatami borderless: " + block);

            // 1回目: false -> true（既存 seam 保持・耐久消費 0）
            PlayerInteractEvent.RightClickBlock first = NeoForge.EVENT_BUS.post(
                    new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, abs, hit));
            check(helper, first.isCanceled() && first.getCancellationResult() == InteractionResult.SUCCESS,
                    "1st sneak+shears RightClickBlock was not handled: " + block);
            check(helper, helper.getBlockState(pos).getValue(TatamiBlock.BORDERLESS)
                            && helper.getBlockState(pos).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END,
                    "1st sneak+shears did not set borderless=true while keeping SEAM=END: " + block);
            check(helper, shears.getDamageValue() == 0, "sneak+shears damaged shears: " + block);

            // 2回目: true -> false（既存 seam 保持・耐久消費 0）
            PlayerInteractEvent.RightClickBlock second = NeoForge.EVENT_BUS.post(
                    new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, abs, hit));
            check(helper, second.isCanceled() && second.getCancellationResult() == InteractionResult.SUCCESS,
                    "2nd sneak+shears RightClickBlock was not handled: " + block);
            check(helper, !helper.getBlockState(pos).getValue(TatamiBlock.BORDERLESS)
                            && helper.getBlockState(pos).getValue(TatamiBlock.SEAM) == TatamiBlock.Seam.END,
                    "2nd sneak+shears did not reset borderless=false while keeping SEAM=END: " + block);
            check(helper, shears.getDamageValue() == 0, "2nd sneak+shears damaged shears: " + block);
        }
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }
}
