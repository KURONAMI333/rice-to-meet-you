package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMenus;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselShape;
import com.kuronami.ricetomeetyou.serving.VesselContents;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class VesselGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allVesselsHaveBlockItems(GameTestHelper helper) {
        assertBlockItem(helper, ModBlocks.SUSHI_GETA.get(), ModItems.SUSHI_GETA.get());
        assertBlockItem(helper, ModBlocks.PLATE.get(), ModItems.PLATE.get());
        assertBlockItem(helper, ModBlocks.DONBURI.get(), ModItems.DONBURI.get());
        assertBlockItem(helper, ModBlocks.CHAWAN.get(), ModItems.CHAWAN.get());
        assertBlockItem(helper, ModBlocks.ISSHOBIN.get(), ModItems.ISSHOBIN.get());
        check(helper, ModBlocks.SUSHI_GETA.get().getLootTable() != null, "sushi geta has no loot table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselShapesFollowTheirModels(GameTestHelper helper) {
        assertShape(helper, ModBlocks.PLATE.get(), new AABB(1, 0, 2, 15, 3, 14), "plate");
        assertShape(helper, ModBlocks.SUSHI_GETA.get(), new AABB(1, 0, 4, 15, 3, 12), "sushi geta");
        assertShape(helper, ModBlocks.DONBURI.get(), new AABB(2, 0, 2, 14, 7, 14), "donburi");
        assertShape(helper, ModBlocks.CHAWAN.get(), new AABB(4, 0, 4, 12, 6, 12), "chawan");
        assertShape(helper, ModBlocks.ISSHOBIN.get(), new AABB(6, 0, 3, 10, 16, 7), "isshobin");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselServingHeightsMatchTheirSurfaces(GameTestHelper helper) {
        check(helper, near(VesselCatalog.PLATE.shape().serveY(), 2.0D / 16.0D), "plate serving height");
        check(helper, near(VesselCatalog.SUSHI_GETA.shape().serveY(), 3.0D / 16.0D), "geta serving height");
        check(helper, near(VesselCatalog.DONBURI.shape().serveY(), 2.0D / 16.0D), "donburi serving height");
        check(helper, near(VesselCatalog.CHAWAN.shape().serveY(), 2.0D / 16.0D), "chawan serving height");
        check(helper, near(VesselCatalog.SANPOU.shape().serveY(), 2.0D / 16.0D), "sanpou serving height");
        check(helper, near(VesselCatalog.DONABE.shape().serveY(), 2.2D / 16.0D), "donabe serving height");
        check(helper, near(VesselCatalog.ISSHOBIN.shape().serveY(), 0.0D), "isshobin serving height");
        float[] sake = VesselCatalog.ISSHOBIN.shape().cell(0, 1, 1);
        check(helper, near(sake[0], 0.5D) && near(sake[1], 0.75D),
                "isshobin sake sits on the ground in front of the bottle");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void servedDishesStayInsideTheirVessel(GameTestHelper helper) {
        for (VesselDefinition vessel : VesselCatalog.ALL) {
            if (vessel == VesselCatalog.ISSHOBIN) {
                continue; // 酒は瓶の手前の地面に置く
            }
            VesselShape shape = vessel.shape();
            var grid = vessel.grid();
            for (int cell = 0; cell < grid.columns() * grid.rows(); cell++) {
                float[] at = shape.cell(cell, grid.columns(), grid.rows());
                check(helper, at[0] * 16 >= shape.minX() && at[0] * 16 <= shape.maxX()
                                && at[1] * 16 >= shape.minZ() && at[1] * 16 <= shape.maxZ(),
                        vessel.id() + " cell " + cell + " lies outside the vessel");
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselsDoNotOccludeTheirNeighbours(GameTestHelper helper) {
        check(helper, !ModBlocks.PLATE.get().defaultBlockState().canOcclude(),
                "plate still occludes neighbouring block faces");
        check(helper, !ModBlocks.ISSHOBIN.get().defaultBlockState().canOcclude(),
                "isshobin still occludes neighbouring block faces");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isshobinLeavesTheGroundInFrontOfTheBottleEmpty(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.ISSHOBIN.get().defaultBlockState());
        VoxelShape shape = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos));
        check(helper, !shape.bounds().intersects(new AABB(0.4D, 0.0D, 0.7D, 0.6D, 0.2D, 0.8D)),
                "isshobin occupies the ground where the sake image belongs");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sushiGetaPlaceEatAndReturn(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.SUSHI_GETA, ModBlocks.SUSHI_GETA.get(),
                ModItems.SALMON_NIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void platePlaceEatAndReturn(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.PLATE, ModBlocks.PLATE.get(), ModItems.SALT_ONIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donburiPlaceEatAndReturn(GameTestHelper helper) {
        placeOneAndEat(helper, VesselCatalog.DONBURI, ModBlocks.DONBURI.get(), ModItems.GYUDON.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chawanPlaceEatAndReturn(GameTestHelper helper) {
        placeOneAndEat(helper, VesselCatalog.CHAWAN, ModBlocks.CHAWAN.get(), ModItems.MATCHA.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isshobinSakeDrinkReturnsBottle(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.ISSHOBIN, ModBlocks.ISSHOBIN.get(), ModItems.SAKE.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void rightClickRejectsBeyondCapacity(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockState state = helper.getBlockState(pos);
        for (int i = 0; i < VesselCatalog.SUSHI_GETA.capacity(); i++) {
            float[] uv = uv(i, VesselCatalog.SUSHI_GETA);
            Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),uv)) == ItemInteractionResult.SUCCESS,
                    "sushi geta refused a dish within capacity");
        }
        float[] extra = uv(VesselCatalog.SUSHI_GETA.capacity(), VesselCatalog.SUSHI_GETA);
        Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),extra))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "sushi geta accepted a dish beyond capacity");
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel.contents().count() == VesselCatalog.SUSHI_GETA.capacity(),
                "capacity changed after a refused placement");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void updateTagContainsPlacedDishesForEveryVessel(GameTestHelper helper) {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            Block block = blockFor(definition);
            BlockPos pos = new BlockPos(1, 2, 1);
            helper.setBlock(pos, block.defaultBlockState());
            BlockState state = helper.getBlockState(pos);
            Item dish = dishFor(definition);
            Player player = mockPlayer(helper, new ItemStack(dish), false);
            float[] uv = uv(0, definition);
            check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),uv)) == ItemInteractionResult.SUCCESS,
                    definition.id() + " refused a dish");
            VesselBlockEntity vessel = helper.getBlockEntity(pos);
            var tag = vessel.getUpdateTag(helper.getLevel().registryAccess());
            check(helper, tag.getCompound("cells").contains("cell0"),
                    definition.id() + " update tag has no placed dish");
            check(helper, !vessel.getUpdatePacket().toString().isEmpty(),
                    definition.id() + " has no update packet");
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void strictVesselsRejectCrossVesselDishesAndEmptyClickPasses(GameTestHelper helper) {
        rejectDish(helper, ModBlocks.SUSHI_GETA.get(), ModItems.ZENZAI.get(), "sushi geta");
        rejectDish(helper, ModBlocks.PLATE.get(), ModItems.ZENZAI.get(), "plate");
        rejectDish(helper, ModBlocks.PLATE.get(), ModItems.TUNA_TORO_NIGIRI.get(), "plate");
        rejectDish(helper, ModBlocks.PLATE.get(), Items.COBBLESTONE, "plate");
        rejectDish(helper, ModBlocks.DONBURI.get(), ModItems.ZENZAI.get(), "donburi");

        for (Block emptyVessel : new Block[]{ ModBlocks.PLATE.get(), ModBlocks.DONBURI.get(),
                ModBlocks.CHAWAN.get() }) {
            BlockPos pos = new BlockPos(1, 2, 1);
            helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
            helper.setBlock(pos, emptyVessel.defaultBlockState());
            BlockState state = helper.getBlockState(pos);
            Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
            check(helper, state.useWithoutItem(helper.getLevel(), bare,
                    hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == InteractionResult.PASS,
                    "an empty " + emptyVessel.getName().getString() + " answered a bare hand");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bowlDishesUpgradeByAddingToppingsWithoutMenu(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        VesselBlockEntity donburi = freshVessel(helper, pos, ModBlocks.DONBURI.get());
        place(helper, pos, ModItems.BOILED_UDON.get());
        check(helper, donburi.contents().count() == 1
                        && donburi.contents().placedItems().get(0).getItem() == ModItems.KAMAAGE_UDON.get(),
                "boiled udon did not become kamaage udon");
        place(helper, pos, Items.EGG);
        check(helper, donburi.contents().count() == 1
                        && donburi.contents().placedItems().get(0).getItem() == ModItems.KAMATAMA_UDON.get(),
                "adding an egg to kamaage udon did not become kamatama udon");
        place(helper, pos, ModItems.TSUYU.get());
        check(helper, donburi.contents().count() == 1
                        && donburi.contents().placedItems().get(0).getItem() == ModItems.TSUKIMI_UDON.get(),
                "adding tsuyu to kamatama udon did not become tsukimi udon");

        VesselBlockEntity plate = freshVessel(helper, pos, ModBlocks.PLATE.get());
        place(helper, pos, ModItems.BOILED_SOBA.get());
        place(helper, pos, ModItems.NORI.get());
        check(helper, plate.contents().count() == 1
                        && plate.contents().placedItems().get(0).getItem() == ModItems.ZARU_SOBA.get(),
                "boiled soba and nori did not become zaru soba");
        place(helper, pos, ModItems.SHRIMP_TEMPURA.get());
        check(helper, plate.contents().count() == 1
                        && plate.contents().placedItems().get(0).getItem() == ModItems.TEN_ZARU.get(),
                "adding shrimp tempura to zaru soba did not become ten zaru");

        VesselBlockEntity chawan = freshVessel(helper, pos, ModBlocks.CHAWAN.get());
        place(helper, pos, ModItems.HOT_WATER.get());
        place(helper, pos, ModItems.SENCHA_LEAVES.get());
        check(helper, chawan.contents().count() == 1
                        && chawan.contents().placedItems().get(0).getItem() == ModItems.GREEN_TEA.get(),
                "hot water and sencha leaves did not become green tea");
        place(helper, pos, ModItems.ROASTED_RICE.get());
        check(helper, chawan.contents().count() == 1
                        && chawan.contents().placedItems().get(0).getItem() == ModItems.GENMAICHA.get(),
                "adding roasted rice to green tea did not become genmaicha");
        helper.succeed();
    }

    private static void rejectDish(GameTestHelper helper, Block vesselBlock, Item item, String label) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
        helper.setBlock(pos, vesselBlock.defaultBlockState());
        BlockState state = helper.getBlockState(pos);
        ItemStack stack = new ItemStack(item);
        Player player = mockPlayer(helper, stack, false);
        String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
        ItemInteractionResult expected = VesselCatalog.preferredVesselIdForDish(itemId) != null
                ? ItemInteractionResult.CONSUME
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        check(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F}))
                == expected,
                label + " accepted " + item);
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel.contents().isEmpty(), label + " kept " + item);
        check(helper, stack.getCount() == 1, label + " consumed " + item);
    }

    private static void place(GameTestHelper helper, BlockPos pos, Item item) {
        BlockState state = helper.getBlockState(pos);
        ItemStack stack = new ItemStack(item);
        Player player = mockPlayer(helper, stack, false);
        check(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == ItemInteractionResult.SUCCESS,
                "the vessel refused " + item);
    }

    private static VesselBlockEntity freshVessel(GameTestHelper helper, BlockPos pos, Block block) {
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static void placeOneAndEat(GameTestHelper helper, VesselDefinition definition,
                                       Block block, Item dish) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel != null, definition.id() + " has no block entity");
        BlockState state = helper.getBlockState(pos);
        Player first = mockPlayer(helper, new ItemStack(dish), false);
        check(helper, state.useItemOn(first.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                first, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv(0, definition)))
                == ItemInteractionResult.SUCCESS, definition.id() + " refused a dish");
        check(helper, vessel.contents().count() == 1, definition.id() + " did not hold one dish");
        Player second = mockPlayer(helper, new ItemStack(dish), false);
        check(helper, state.useItemOn(second.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                second, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv(1, definition)))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                definition.id() + " accepted a second dish");
        check(helper, vessel.contents().count() == 1, definition.id() + " changed count after a refused dish");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        int bites = com.kuronami.ricetomeetyou.dish.DishPortions.maxPortionsOn(
                definition.id(), new ItemStack(dish));
        for (int b = 0; b < bites; b++) {
            check(helper, state.useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                    definition.id() + " refused to serve its dish on bite " + (b + 1));
        }
        check(helper, vessel.contents().isEmpty(), definition.id() + " is not empty after eating");
        check(helper, helper.getBlockState(pos).is(block), definition.id() + " removed the vessel after eating");
        check(helper, !hasItem(eater, block.asItem()), definition.id() + " duplicated the empty vessel into the hand");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sushiGetaMenuSelectionMatchesShadow(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        var menuType = ModMenus.menuType(VesselCatalog.SUSHI_GETA);
        check(helper, menuType != null, "sushi geta MenuType is not registered");
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        ServingVesselMenu menu = new ServingVesselMenu(menuType, 1, player.getInventory(),
                VesselCatalog.SUSHI_GETA, vessel);
        check(helper, menu.choices().contains("rice_to_meet_you:salmon_nigiri"), "menu has no salmon nigiri");
        check(helper, menu.choices().contains("rice_to_meet_you:pufferfish_nigiri"),
                "menu has no slice pufferfish nigiri");
        menu.clickMenuButton(player, menu.choices().indexOf("rice_to_meet_you:salmon_nigiri"));
        check(helper, vessel.selectedDish().equals("rice_to_meet_you:salmon_nigiri"), "selection did not reach the vessel");
        check(helper, menu.shadowItems().equals(java.util.List.of("rice_to_meet_you:salmon_nigiri")),
                "shadow does not show the chosen dish");
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        BlockState state = helper.getBlockState(pos);
        float[] uv = uv(0, VesselCatalog.SUSHI_GETA);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                serving, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),uv)) == ItemInteractionResult.SUCCESS,
                "the shadowed dish was not placed");
        check(helper, vessel.contents().matchesShadow(menu.shadowItems()), "placed dish does not match the shadow");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptySushiGetaOpensMenuAndSneakingTakesDish(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockState state = helper.getBlockState(pos);
        Player empty = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), empty, hitAt(helper.absolutePos(pos),new float[]{0.5F, 0.5F}))
                == InteractionResult.PASS, "empty sushi geta opened the menu from a bare hand");
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                serving, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),new float[]{0.5F, 0.5F}));
        Player sneaking = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, state.useWithoutItem(helper.getLevel(), sneaking, hitAt(helper.absolutePos(pos),new float[]{0.5F, 0.5F}))
                == InteractionResult.SUCCESS, "sneaking did not take the dish");
        check(helper, hasItem(sneaking, ModItems.SALMON_NIGIRI.get()), "the dish did not return to the hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plateMenuSelectionMatchesShadow(GameTestHelper helper) {
        assertVesselMenu(helper, ModBlocks.PLATE.get(), VesselCatalog.PLATE,
                "rice_to_meet_you:salt_onigiri", ModItems.SALT_ONIGIRI.get());
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chawanMenuSelectionMatchesShadow(GameTestHelper helper) {
        assertVesselMenu(helper, ModBlocks.CHAWAN.get(), VesselCatalog.CHAWAN,
                "rice_to_meet_you:matcha", ModItems.MATCHA.get());
    }

    private static void assertVesselMenu(GameTestHelper helper, Block block, VesselDefinition definition,
            String dishId, Item dishItem) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        var menuType = ModMenus.menuType(definition);
        check(helper, menuType != null, definition.id() + " MenuType is not registered");
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        ServingVesselMenu menu = new ServingVesselMenu(menuType, 1, player.getInventory(), definition, vessel);
        check(helper, !menu.choices().isEmpty(), definition.id() + " menu has no dishes");
        check(helper, menu.choices().equals(VesselCatalog.menuFor(definition)),
                definition.id() + " menu does not match its dishes");
        check(helper, menu.choices().contains(dishId), definition.id() + " menu has no " + dishId);
        menu.clickMenuButton(player, menu.choices().indexOf(dishId));
        check(helper, vessel.selectedDish().equals(dishId), "selection did not reach the " + definition.id());
        check(helper, menu.shadowItems().equals(java.util.List.of(dishId)),
                "shadow does not show the chosen dish on the " + definition.id());
        Player serving = mockPlayer(helper, new ItemStack(dishItem), false);
        BlockState state = helper.getBlockState(pos);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                serving, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv(0, definition)))
                == ItemInteractionResult.SUCCESS,
                "the " + definition.id() + " refused the shadowed dish");
        check(helper, vessel.contents().matchesShadow(menu.shadowItems()),
                "placed dish does not match the shadow on the " + definition.id());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableVesselHitServesAndEats(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = new BlockPos(1, 2, 1);
        helper.setBlock(tablePos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(com.kuronami.ricetomeetyou.prep.PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockState state = helper.getBlockState(tablePos);
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        BlockPos absoluteVessel = helper.absolutePos(vesselPos);
        BlockHitResult hit = new BlockHitResult(new Vec3(absoluteVessel.getX() + 0.5D,
                absoluteVessel.getY() + 1.0D, absoluteVessel.getZ() + 0.625D),
                Direction.UP, helper.absolutePos(tablePos), false);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "prep table did not forward the dish to the vessel");
        VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
        check(helper, vessel.contents().count() == 1, "the vessel above the table has no dish");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "prep table did not forward eating to the vessel");
        check(helper, helper.getBlockState(vesselPos).is(ModBlocks.SUSHI_GETA.get()),
                "the empty vessel was removed after eating");
        check(helper, !hasItem(eater, ModItems.SUSHI_GETA.get()), "the vessel was duplicated into the hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingSushiGetaDropsVesselAndDishes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockState state = helper.getBlockState(pos);
        for (int i = 0; i < 2; i++) {
            Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            float[] uv = uv(i, VesselCatalog.SUSHI_GETA);
            state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),uv));
        }
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        int vessels = 0;
        int dishes = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.SUSHI_GETA.get()) {
                vessels++;
            }
            if (drop.getItem().getItem() == ModItems.SALMON_NIGIRI.get()) {
                dishes += drop.getItem().getCount();
            }
        }
        check(helper, vessels == 1, "breaking the geta did not drop exactly one vessel");
        check(helper, dishes == 2, "breaking the geta lost or duplicated its dishes");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sushiGetaEatsTheTargetedCellAndKeepsTheBlock(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockState state = helper.getBlockState(pos);
        for (int i = 0; i < 3; i++) {
            Player server = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, state.useItemOn(server.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    server, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv(i, VesselCatalog.SUSHI_GETA)))
                    == ItemInteractionResult.SUCCESS, "the geta refused dish " + i);
        }
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(pos), uv(1, VesselCatalog.SUSHI_GETA))) == InteractionResult.SUCCESS,
                "the geta refused to serve the middle dish");
        check(helper, !vessel.contents().cellsForPersistence().containsKey(1), "the middle cell was not eaten");
        check(helper, vessel.contents().cellsForPersistence().containsKey(0)
                && vessel.contents().cellsForPersistence().containsKey(2),
                "eating the middle removed another cell");
        for (int i = 0; i < 2; i++) {
            check(helper, state.useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(pos), uv(i, VesselCatalog.SUSHI_GETA))) == InteractionResult.SUCCESS,
                    "the geta refused the remaining dish");
        }
        check(helper, vessel.contents().isEmpty(), "the geta is not empty after eating everything");
        check(helper, helper.getBlockState(pos).is(ModBlocks.SUSHI_GETA.get()),
                "the geta block was destroyed after the last dish");
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare,
                hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == InteractionResult.PASS,
                "the empty geta opened a menu from a bare hand");
        helper.succeed();
    }

    private static void placeEatAndReturn(GameTestHelper helper, VesselDefinition definition,
                                          Block block, Item dish) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel != null, definition.id() + " has no block entity");
        check(helper, vessel.contents().definition().id().equals(definition.id()),
                definition.id() + " block entity carries the wrong definition");
        BlockState state = helper.getBlockState(pos);
        for (int i = 0; i < definition.capacity(); i++) {
            float[] uv = uv(i, definition);
            Player player = mockPlayer(helper, new ItemStack(dish), false);
            check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos),uv)) == ItemInteractionResult.SUCCESS,
                    definition.id() + " refused a dish within capacity");
        }
        check(helper, vessel.contents().count() == definition.capacity(),
                definition.id() + " did not hold its full capacity");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        for (int i = 0; i < definition.capacity(); i++) {
            check(helper, state.useWithoutItem(helper.getLevel(), eater, hitAt(helper.absolutePos(pos),new float[]{0.5F, 0.5F}))
                    == InteractionResult.SUCCESS, definition.id() + " refused to serve a dish");
        }
        check(helper, vessel.contents().isEmpty(), definition.id() + " is not empty after eating everything");
        check(helper, !hasItem(eater, block.asItem()), definition.id() + " duplicated the empty vessel into the hand");
    }

    private static void assertShape(GameTestHelper helper, Block block, AABB sixteenths, String label) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VoxelShape shape = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos));
        AABB expected = new AABB(sixteenths.minX / 16.0D, sixteenths.minY / 16.0D, sixteenths.minZ / 16.0D,
                sixteenths.maxX / 16.0D, sixteenths.maxY / 16.0D, sixteenths.maxZ / 16.0D);
        AABB actual = shape.bounds();
        check(helper, near(actual.minX, expected.minX) && near(actual.minY, expected.minY)
                        && near(actual.minZ, expected.minZ) && near(actual.maxX, expected.maxX)
                        && near(actual.maxY, expected.maxY) && near(actual.maxZ, expected.maxZ),
                label + " shape is " + actual + " expected " + expected);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static Block blockFor(VesselDefinition definition) {
        return switch (definition.id()) {
            case "sushi_geta" -> ModBlocks.SUSHI_GETA.get();
            case "plate" -> ModBlocks.PLATE.get();
            case "donburi" -> ModBlocks.DONBURI.get();
            case "chawan" -> ModBlocks.CHAWAN.get();
            case "sanpou" -> ModBlocks.SANPOU.get();
            default -> ModBlocks.ISSHOBIN.get();
        };
    }

    private static Item dishFor(VesselDefinition definition) {
        return switch (definition.id()) {
            case "sushi_geta" -> ModItems.SALMON_NIGIRI.get();
            case "plate" -> ModItems.SALT_ONIGIRI.get();
            case "donburi" -> ModItems.GYUDON.get();
            case "chawan" -> ModItems.MATCHA.get();
            case "sanpou" -> ModItems.TSUKIMI_DANGO.get();
            default -> ModItems.SAKE.get();
        };
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static void assertBlockItem(GameTestHelper helper, Block block, Item item) {
        check(helper, item instanceof BlockItem, "vessel item is not a BlockItem");
        check(helper, ((BlockItem) item).getBlock() == block, "vessel item points to the wrong block");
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
        return new BlockHitResult(new Vec3(pos.getX() + (double) uv[0], pos.getY() + 1.0D,
                pos.getZ() + (double) uv[1]), Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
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
