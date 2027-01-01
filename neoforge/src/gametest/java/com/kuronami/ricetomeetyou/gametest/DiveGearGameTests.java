package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.gather.IsoTubBlock;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class DiveGearGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wetsuitCollectsUnderwaterDrops(GameTestHelper helper) {
        Player player = submergedPlayer(helper);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.OAK_LOG);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true, player, 1);
        helper.assertTrue(count(player, Items.OAK_LOG) == 1, "wetsuit did not put the drop into the inventory");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wetsuitCollectsTallSeaweedColumnWithoutFloating(GameTestHelper helper) {
        Player player = submergedPlayer(helper);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        BlockPos bottom = new BlockPos(1, 1, 1);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
        var wakame = ModBlocks.WAKAME.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        helper.setBlock(bottom, wakame);
        helper.setBlock(bottom.above(), wakame);
        helper.getLevel().destroyBlock(helper.absolutePos(bottom), true, player, 1);
        for (int i = 0; i < 5; i++) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        }
        helper.assertTrue(count(player, ModItems.WAKAME.get()) == 2,
                "the wetsuit should collect both wakame layers (got " + count(player, ModItems.WAKAME.get()) + ")");
        long floating = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(helper.absolutePos(bottom)).inflate(12.0D))
                .stream().filter(entity -> entity.getItem().is(ModItems.WAKAME.get())).count();
        helper.assertTrue(floating == 0,
                "the wetsuit should not leave wakame floating in the water (found " + floating + ")");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wetsuitDropsOverflowAtFeet(GameTestHelper helper) {
        Player player = submergedPlayer(helper);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
        }
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.OAK_LOG);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true, player, 1);
        helper.assertTrue(count(player, Items.OAK_LOG) == 0, "full inventory still received the drop");
        long dropped = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(12.0D))
                .stream().filter(entity -> entity.getItem().is(Items.OAK_LOG)).count();
        helper.assertTrue(dropped > 0, "full inventory did not drop the overflow at the player's feet");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wetsuitOnLandLeavesDropsOnGround(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.OAK_LOG);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true, player, 1);
        helper.assertTrue(count(player, Items.OAK_LOG) == 0, "wetsuit collected drops on land");
        helper.assertItemEntityPresent(Items.OAK_LOG);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bothPiecesBoostAirAndSwimSpeed(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ISO_GOGGLES.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        helper.assertTrue(player.getMaxAirSupply() == DiveGearRules.BOOSTED_AIR_TICKS,
                "both pieces did not extend the air supply");
        var speed = player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED);
        helper.assertTrue(speed != null, "player has no swim speed attribute");
        double before = speed.getValue();
        var walk = player.getAttribute(Attributes.MOVEMENT_SPEED);
        double walkBefore = walk.getValue();
        player.setAirSupply(100);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        helper.assertTrue(player.getAirSupply() == 100 + DiveGearRules.AIR_RECOVERY_BONUS_PER_TICK,
                "both pieces did not recover air above water");
        helper.assertTrue(speed.getValue() > before * 1.2D, "both pieces did not boost swim speed");
        helper.assertTrue(Math.abs(walk.getValue() - walkBefore) < 1.0E-6D, "both pieces changed walking speed on land");
        helper.assertTrue(player.getAirSupply() < DiveGearRules.BOOSTED_AIR_TICKS, "air refilled instantly on land");
        player.setAirSupply(895);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        helper.assertTrue(player.getAirSupply() == DiveGearRules.BOOSTED_AIR_TICKS,
                "air recovery was not clamped to the boosted cap");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void equippingBothPiecesOnLandKeepsAirFullWithoutBubbles(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setAirSupply(DiveGearRules.VANILLA_AIR_TICKS);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ISO_GOGGLES.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        helper.assertTrue(player.getMaxAirSupply() == DiveGearRules.BOOSTED_AIR_TICKS,
                "max air supply was not expanded");
        helper.assertTrue(player.getAirSupply() == DiveGearRules.BOOSTED_AIR_TICKS,
                "equipping both pieces on land should fill air to boosted max immediately (got "
                        + player.getAirSupply() + ")");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void singlePieceDoesNotBoostAirOrSpeed(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ISO_GOGGLES.get()));
        helper.assertTrue(player.getMaxAirSupply() == DiveGearRules.VANILLA_AIR_TICKS,
                "goggles alone extended the air supply");
        var speed = player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED);
        helper.assertTrue(speed != null, "player has no swim speed attribute");
        double before = speed.getValue();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        helper.assertTrue(Math.abs(speed.getValue() - before) < 1.0E-6D, "goggles alone boosted swim speed");

        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ISO_WETSUIT.get()));
        helper.assertTrue(player.getMaxAirSupply() == DiveGearRules.VANILLA_AIR_TICKS,
                "wetsuit alone extended the air supply");
        before = speed.getValue();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
        helper.assertTrue(Math.abs(speed.getValue() - before) < 1.0E-6D, "wetsuit alone boosted swim speed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shellfishTagPredicateOnlyMatchesTheModTag(GameTestHelper helper) {
        helper.assertTrue(DiveGearRules.isShellfishTag(DiveGearRules.SHELLFISH),
                "the shellfish tag itself was not recognized");
        helper.assertTrue(!DiveGearRules.isShellfishTag(net.minecraft.tags.BlockTags.LOGS),
                "an unrelated tag was recognized as shellfish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isoGearUsesItsOwnArmorMaterial(GameTestHelper helper) {
        ResourceLocation materialId =
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "iso");
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
                "rice_to_meet_you", "textures/models/armor/iso_layer_1.png");

        for (Item item : new Item[] { ModItems.ISO_WETSUIT.get(), ModItems.ISO_GOGGLES.get() }) {
            helper.assertTrue(item instanceof ArmorItem, item + " is not armor");
            var holder = ((ArmorItem) item).getMaterial();
            helper.assertTrue(holder.is(materialId),
                    item + " used material " + holder.getKey() + " instead of " + materialId);
            var layers = holder.value().layers();
            helper.assertTrue(layers.size() == 1, "expected exactly one armor layer on " + item);
            helper.assertTrue(texture.equals(layers.get(0).texture(false)),
                    "armor texture was " + layers.get(0).texture(false) + " instead of " + texture);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tubPlacesOnlyOnWaterSurfaceAndDropsContents(GameTestHelper helper) {
        BlockPos stone = new BlockPos(0, 0, 0);
        helper.setBlock(stone, Blocks.STONE);
        helper.assertTrue(!IsoTubBlock.canPlaceAt(helper.getLevel(), helper.absolutePos(stone)),
                "tub was placeable on stone");

        BlockPos surface = new BlockPos(1, 0, 1);
        helper.setBlock(surface, Blocks.WATER);
        helper.assertTrue(IsoTubBlock.canPlaceAt(helper.getLevel(), helper.absolutePos(surface)),
                "tub was not placeable on the water surface");

        BlockPos deep = new BlockPos(2, 0, 2);
        helper.setBlock(deep, Blocks.WATER);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        helper.assertTrue(!IsoTubBlock.canPlaceAt(helper.getLevel(), helper.absolutePos(deep)),
                "tub was placeable below the water surface");

        helper.setBlock(surface, ModBlocks.ISO_TUB.get());
        if (!(helper.getBlockEntity(surface) instanceof IsoTubBlockEntity tub)) {
            helper.fail("tub has no block entity");
            return;
        }
        helper.assertTrue(tub.contents().getContainerSize() == 9, "tub does not have nine slots");
        tub.contents().setItem(0, new ItemStack(Items.SALMON, 3));
        helper.getLevel().destroyBlock(helper.absolutePos(surface), true);
        helper.assertItemEntityPresent(Items.SALMON, surface, 2.0);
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
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos center = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(center.getX() + 0.5D, center.getY() - 0.5D, center.getZ() + 0.5D);
        helper.assertTrue(player.level().getFluidState(BlockPos.containing(player.getEyePosition()))
                .is(FluidTags.WATER), "mock player eye was not underwater");
        return player;
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
