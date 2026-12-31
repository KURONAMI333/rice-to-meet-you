package com.kuronami.ricetomeetyou.gametest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModCreativeTab;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Kaleidoscope Cookery + Farmer's Delight + Candlelight 3 MOD 実 JAR 同居での相互運用＆動的隠し料理解禁 GameTest。
 * {@code runGameTestServerCompat}（{@code rice_to_meet_you_compat} 名前空間）で実行する。
 */
@GameTestHolder("rice_to_meet_you_compat")
public class KaleidoscopeAndCompatGameTests {

    private static final BlockPos DEVICE = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final TagKey<Block> FD_HEAT_SOURCES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("farmersdelight", "heat_sources"));
    private static final TagKey<Item> KC_KITCHEN_KNIFE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "kitchen_knife"));
    private static final TagKey<Item> KC_OIL = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "oil"));

    /** (1) 和食 kamado が FD 調理鍋・Kaleidoscope pot/stockpot 双方の熱源として動作（LIT=true 加熱 / LIT=false 非加熱）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void washokuKamadoHeatsFdPotAndKaleidoscopeCookware(GameTestHelper helper) {
        BlockState litKamado = ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true);
        BlockState unlitKamado = ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, false);
        verify(helper, litKamado.is(FD_HEAT_SOURCES),
                "rice_to_meet_you:kamado is not in #farmersdelight:heat_sources");

        // FD cooking_pot above lit / unlit kamado
        Block fdPot = requireBlock(helper, "farmersdelight", "cooking_pot");
        helper.setBlock(DEVICE.below(), litKamado);
        helper.setBlock(DEVICE, fdPot.defaultBlockState());
        BlockEntity fdBe = helper.getBlockEntity(DEVICE);
        verify(helper, fdBe != null, "no FD cooking_pot BlockEntity");
        verify(helper, invokeBoolean(helper, fdBe, "isHeated"),
                "FD cooking_pot above lit kamado reported isHeated=false");

        helper.setBlock(DEVICE.below(), unlitKamado);
        verify(helper, !invokeBoolean(helper, fdBe, "isHeated"),
                "FD cooking_pot above unlit kamado reported isHeated=true");

        // Kaleidoscope pot above lit / unlit kamado
        Block kcPot = requireBlock(helper, "kaleidoscope_cookery", "pot");
        helper.setBlock(DEVICE.below(), litKamado);
        helper.setBlock(DEVICE, kcPot.defaultBlockState());
        BlockEntity kcPotBe = helper.getBlockEntity(DEVICE);
        verify(helper, kcPotBe != null, "no Kaleidoscope pot BlockEntity");
        verify(helper, invokeHasHeatSource(helper, kcPotBe, helper.getLevel()),
                "Kaleidoscope pot above lit kamado reported hasHeatSource=false");

        helper.setBlock(DEVICE.below(), unlitKamado);
        verify(helper, !invokeHasHeatSource(helper, kcPotBe, helper.getLevel()),
                "Kaleidoscope pot above unlit kamado reported hasHeatSource=true");

        // Kaleidoscope stockpot above lit kamado
        Block kcStockpot = requireBlock(helper, "kaleidoscope_cookery", "stockpot");
        helper.setBlock(DEVICE.below(), litKamado);
        helper.setBlock(DEVICE, kcStockpot.defaultBlockState());
        BlockEntity kcStockBe = helper.getBlockEntity(DEVICE);
        verify(helper, kcStockBe != null, "no Kaleidoscope stockpot BlockEntity");
        verify(helper, invokeHasHeatSource(helper, kcStockBe, helper.getLevel()),
                "Kaleidoscope stockpot above lit kamado reported hasHeatSource=false");

        helper.succeed();
    }

    /** (2) Kaleidoscope Cookery の stove の上で和食 kama が炊飯完了する。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kaleidoscopeStoveHeatsWashokuKama(GameTestHelper helper) {
        Block kcStove = requireBlock(helper, "kaleidoscope_cookery", "stove");
        verify(helper, kcStove.defaultBlockState().is(DeviceTags.HEAT_SOURCES),
                "kaleidoscope_cookery:stove is not in rice_to_meet_you:heat_sources");

        BlockState litStove = kcStove.defaultBlockState().setValue(BlockStateProperties.LIT, true);
        helper.setBlock(DEVICE.below(), litStove);
        helper.setBlock(DEVICE, ModBlocks.KAMA.get().defaultBlockState());
        DeviceBlockEntity kama = helper.getBlockEntity(DEVICE);
        BlockPos abs = helper.absolutePos(DEVICE);
        verify(helper, kama.hasHeatSource(), "kama did not detect lit kaleidoscope_cookery:stove as heat");

        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        IFluidHandler fluids = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, items != null && fluids != null, "missing capabilities on kama");
        items.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("rice").asItem(), 2), false);
        fluids.fill(new FluidStack(Fluids.WATER, DeviceBlockEntity.BUCKET_AMOUNT), IFluidHandler.FluidAction.EXECUTE);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                kama.serverTick();
            }
            verify(helper, kama.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.COOKED_RICE.get()),
                    "kama on Kaleidoscope stove did not cook rice, out=" + kama.stackInSlot(DeviceBlockEntity.OUTPUT));
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (3) 包丁双方向: 和食 knife で Kaleidoscope chopping_board 切断、Kaleidoscope iron_kitchen_knife で和食 prep_table 切断。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void knivesWorkBidirectionallyWithKaleidoscope(GameTestHelper helper) {
        Item washokuKnife = ModItems.KNIFE.get();
        Item kcKnife = requireItem(helper, "kaleidoscope_cookery", "iron_kitchen_knife");
        verify(helper, new ItemStack(washokuKnife).is(KC_KITCHEN_KNIFE),
                "rice_to_meet_you:knife is not in #kaleidoscope_cookery:kitchen_knife");
        verify(helper, new ItemStack(kcKnife).is(PrepTags.KNIVES),
                "kaleidoscope_cookery:iron_kitchen_knife is not in #rice_to_meet_you:knives");

        // (3a) Washoku knife cuts cooked_cod into bones on Kaleidoscope chopping_board
        Block kcBoard = requireBlock(helper, "kaleidoscope_cookery", "chopping_board");
        helper.setBlock(TABLE, kcBoard.defaultBlockState());
        BlockPos boardAbs = helper.absolutePos(TABLE);
        BlockState boardState = helper.getBlockState(TABLE);

        ItemStack cod = new ItemStack(Items.COOKED_COD);
        Player placer = mockPlayer(helper, cod, false);
        boardState.useItemOn(cod, helper.getLevel(), placer, InteractionHand.MAIN_HAND, hitTop(boardAbs));

        ItemStack wKnifeStack = new ItemStack(washokuKnife);
        Player cutter = mockPlayer(helper, wKnifeStack, false);
        for (int i = 0; i < 6; i++) {
            boardState.useItemOn(wKnifeStack, helper.getLevel(), cutter, InteractionHand.MAIN_HAND, hitTop(boardAbs));
        }
        boolean boneDropped = helper.getEntities(EntityType.ITEM).stream()
                .anyMatch(e -> e.getItem().is(Items.BONE));
        verify(helper, boneDropped,
                "washoku knife did not cut cooked_cod into bone on Kaleidoscope chopping_board; dropped="
                        + droppedItemNames(helper));

        // (3b) Kaleidoscope iron_kitchen_knife cuts raw_tuna on Washoku prep_table
        for (BlockPos pos : TABLE_RUN) {
            helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
        BlockPos prepAbs = helper.absolutePos(TABLE);
        BlockState prepState = helper.getBlockState(TABLE);
        placeOnPrep(helper, prepState, prepAbs, new ItemStack(kcKnife), 0.125D, 1.0D);
        placeOnPrep(helper, prepState, prepAbs, new ItemStack(ModItems.RAW_TUNA.get()), 0.625D, 0.5D);

        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, prepState.useWithoutItem(helper.getLevel(), bare, hit(prepAbs, 0.625D))
                        == net.minecraft.world.InteractionResult.SUCCESS,
                "prep_table cut did not start with Kaleidoscope iron_kitchen_knife");
        PrepTableBlockEntity tableBe = helper.getBlockEntity(TABLE);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(prepAbs), prepAbs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), tableBe);
        verify(helper, outcome.result() == WorkResult.COMPLETED, "prep_table cut with Kaleidoscope knife failed");

        boolean gotFillet = helper.getEntities(EntityType.ITEM).stream()
                .anyMatch(e -> e.getItem().is(ModItems.TUNA_AKAMI_FILLET.get())
                        || e.getItem().is(ModItems.TUNA_TORO_FILLET.get()));
        verify(helper, gotFillet, "Kaleidoscope knife produced no tuna fillet on prep_table");
        helper.succeed();
    }

    /** (4) 揚げ油双方向: 和食 soybean_oil が Kaleidoscope pot へ入り、Kaleidoscope oil で和食 fryer に注油＆揚げ物成功。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void oilsWorkBidirectionallyWithKaleidoscope(GameTestHelper helper) {
        Item kcOil = requireItem(helper, "kaleidoscope_cookery", "oil");
        verify(helper, new ItemStack(ModItems.SOYBEAN_OIL.get()).is(KC_OIL),
                "rice_to_meet_you:soybean_oil is not in #kaleidoscope_cookery:oil");
        verify(helper, new ItemStack(kcOil).is(DeviceTags.FRYER_OILS),
                "kaleidoscope_cookery:oil is not in #rice_to_meet_you:fryer_oils");

        // (4a) Washoku soybean_oil enters Kaleidoscope pot above lit kamado
        Block kcPot = requireBlock(helper, "kaleidoscope_cookery", "pot");
        helper.setBlock(DEVICE.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(DEVICE, kcPot.defaultBlockState());
        BlockPos potAbs = helper.absolutePos(DEVICE);
        ItemStack soyOil = new ItemStack(ModItems.SOYBEAN_OIL.get());
        Player oilPourer = mockPlayer(helper, soyOil, false);
        helper.getBlockState(DEVICE).useItemOn(soyOil, helper.getLevel(), oilPourer,
                InteractionHand.MAIN_HAND, hitTop(potAbs));
        BlockEntity kcPotBe = helper.getBlockEntity(DEVICE);
        verify(helper, invokeBoolean(helper, kcPotBe, "hasOil"),
                "Kaleidoscope pot did not accept rice_to_meet_you:soybean_oil");

        // (4b) Kaleidoscope oil pours 1000mB into Washoku fryer and fries karaage
        helper.setBlock(DEVICE.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(DEVICE, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity fryer = helper.getBlockEntity(DEVICE);
        BlockPos fryerAbs = helper.absolutePos(DEVICE);

        ItemStack kcOilStack = new ItemStack(kcOil);
        Player fryerPourer = mockPlayer(helper, kcOilStack, false);
        ItemInteractionResult res = helper.getBlockState(DEVICE).useItemOn(kcOilStack, helper.getLevel(), fryerPourer,
                InteractionHand.MAIN_HAND, hitTop(fryerAbs));
        verify(helper, res == ItemInteractionResult.SUCCESS,
                "fryer refused kaleidoscope_cookery:oil: result=" + res);
        verify(helper, fryer.waterAmount() == DeviceBlockEntity.BUCKET_AMOUNT
                        && DeviceBlockEntity.OIL_ID.equals(fryer.fluidId()),
                "fryer did not receive 1000mB oil from kaleidoscope_cookery:oil: amount="
                        + fryer.waterAmount() + ", fluid=" + fryer.fluidId());

        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, fryerAbs, Direction.NORTH);
        verify(helper, items != null, "no item capability on fryer");
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SEASONED_CHICKEN.get()), false);
        items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.KATAKURIKO.get()), false);
        verify(helper, fryer.autoWork(), "fryer autoWork did not start after Kaleidoscope oil pour");
        WaitTime.setSpeedMultiplierOverride(40.0D);
        try {
            for (int i = 0; i < 40; i++) {
                fryer.serverTick();
            }
            verify(helper, fryer.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.KARAAGE.get()),
                    "fryer oiled with Kaleidoscope oil did not fry karaage; out="
                            + fryer.stackInSlot(DeviceBlockEntity.OUTPUT));
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (5) Kaleidoscope table_oak 上の和食 plate がテーブル転送で盛り付け＆食事できる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kaleidoscopeTableForwardsToVesselAbove(GameTestHelper helper) {
        Block kcTable = requireBlock(helper, "kaleidoscope_cookery", "table_oak");
        verify(helper, kcTable.defaultBlockState().is(TableSurface.TABLE_SURFACES),
                "kaleidoscope_cookery:table_oak is not in #rice_to_meet_you:table_surfaces");

        helper.setBlock(TABLE, kcTable.defaultBlockState());
        helper.setBlock(TABLE.above(), ModBlocks.PLATE.get().defaultBlockState());

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALT_ONIGIRI.get()), false);
        PlayerInteractEvent.RightClickBlock served = rightClick(helper, serving, TABLE);
        verify(helper, served.isCanceled(), "Kaleidoscope table_oak did not forward serve click to plate");
        VesselBlockEntity vessel = helper.getBlockEntity(TABLE.above());
        verify(helper, vessel != null && vessel.contents().count() == 1,
                "dish did not reach plate above Kaleidoscope table_oak");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        PlayerInteractEvent.RightClickBlock eaten = rightClick(helper, eater, TABLE);
        verify(helper, eaten.isCanceled(), "Kaleidoscope table_oak did not forward eat click");
        verify(helper, vessel.contents().isEmpty(), "dish on plate above Kaleidoscope table_oak was not eaten");
        verify(helper, helper.getBlockState(TABLE.above()).is(ModBlocks.PLATE.get()),
                "empty plate should stay on Kaleidoscope table_oak after eating");
        helper.succeed();
    }

    /** (6) FD+Candlelight+Kaleidoscope 導入環境で該当 6 品だけ自動 unlocked、未導入 5 品は依然 100% locked。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void compatDishGateUnlocksOnlyInstalledModArchetypes(GameTestHelper helper) {
        HolderLookup.Provider holders = helper.getLevel().registryAccess();
        Set<Item> tabSet = ModCreativeTab.orderedItems(holders).stream().collect(Collectors.toSet());

        // FD + Candlelight + Farm & Charm (corn) + Kaleidoscope Cookery 導入時の 7 品解禁 / 4 品未解禁
        List<String> expectedUnlocked = List.of(
                "wafu_omurice",
                "botan_nabe",
                "cheese_katsudon",
                "salad_udon",
                "wagyu_wine_doteni",
                "choco_matcha_taiyaki",
                "butter_corn_miso_ramen");
        List<String> expectedLocked = List.of(
                "dragon_stone_grill",
                "crab_hamayaki",
                "fruit_daifuku_platter",
                "arcane_starlight_yokan");

        for (String path : expectedUnlocked) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", path));
            verify(helper, CompatDishGate.isUnlocked(item, holders),
                    "expected compat dish to be UNLOCKED with FD+Candlelight+Kaleidoscope: " + path);
            verify(helper, tabSet.contains(item),
                    "unlocked compat dish missing from CreativeTab: " + path);
        }
        for (String path : expectedLocked) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", path));
            verify(helper, !CompatDishGate.isUnlocked(item, holders),
                    "expected compat dish to stay LOCKED without its source mods: " + path);
            verify(helper, !tabSet.contains(item),
                    "still-locked compat dish leaked into CreativeTab: " + path);
        }
        helper.succeed();
    }

    /** (7) Candlelight の mozzarella（#rice_to_meet_you:cheese）を皿へ載せてチーズ明太たこ焼きが組み上がる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void candlelightMozzarellaAssemblesCheeseMentaikoTakoyakiOnPlate(GameTestHelper helper) {
        Item mozzarella = requireItem(helper, "candlelight", "mozzarella");
        helper.setBlock(TABLE, ModBlocks.PLATE.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);

        ItemStack[] parts = {
                new ItemStack(ModItems.GRILLED_TAKOYAKI.get()),
                new ItemStack(ModItems.MENTAIKO.get()),
                new ItemStack(mozzarella)
        };
        for (int i = 0; i < parts.length; i++) {
            Player player = mockPlayer(helper, parts[i], false);
            BlockHitResult click = new BlockHitResult(
                    new Vec3(abs.getX() + (i + 0.5D) / 3.0D, abs.getY() + 0.125D, abs.getZ() + 0.5D),
                    Direction.UP, abs, false);
            ItemInteractionResult res = state.useItemOn(parts[i], helper.getLevel(), player,
                    InteractionHand.MAIN_HAND, click);
            verify(helper, res == ItemInteractionResult.SUCCESS,
                    "plate refused part " + i + " (" + parts[i].getItem() + "): result=" + res);
        }

        VesselBlockEntity vessel = helper.getBlockEntity(TABLE);
        verify(helper, vessel != null && vessel.contents().count() == 1,
                "expected 1 assembled dish on plate, got " + (vessel == null ? "null" : vessel.contents().count()));
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.is(ModItems.CHEESE_MENTAIKO_TAKOYAKI.get()),
                "expected cheese_mentaiko_takoyaki from candlelight:mozzarella, got " + dish);
        helper.succeed();
    }

    private static boolean invokeBoolean(GameTestHelper helper, Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return Boolean.TRUE.equals(m.invoke(target));
        } catch (ReflectiveOperationException e) {
            helper.fail("failed to call " + methodName + " on " + target.getClass().getName() + ": " + e);
            return false;
        }
    }

    private static boolean invokeHasHeatSource(GameTestHelper helper, Object target, Level level) {
        try {
            Method m = target.getClass().getMethod("hasHeatSource", Level.class);
            return Boolean.TRUE.equals(m.invoke(target, level));
        } catch (ReflectiveOperationException e) {
            helper.fail("failed to call hasHeatSource(Level) on " + target.getClass().getName() + ": " + e);
            return false;
        }
    }

    private static Block requireBlock(GameTestHelper helper, String ns, String path) {
        Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(ns, path));
        verify(helper, b != Blocks.AIR, ns + ":" + path + " is not registered");
        return b;
    }

    private static Item requireItem(GameTestHelper helper, String ns, String path) {
        Item i = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ns, path));
        verify(helper, i != Items.AIR, ns + ":" + path + " is not registered");
        return i;
    }

    private static PlayerInteractEvent.RightClickBlock rightClick(GameTestHelper helper, Player player, BlockPos local) {
        BlockPos abs = helper.absolutePos(local);
        BlockHitResult hit = new BlockHitResult(
                new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
        PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(
                player, InteractionHand.MAIN_HAND, abs, hit);
        event.setUseBlock(TriState.DEFAULT);
        return NeoForge.EVENT_BUS.post(event);
    }

    private static void placeOnPrep(GameTestHelper helper, BlockState state, BlockPos abs, ItemStack stack,
                                    double z, double y) {
        Player player = mockPlayer(helper, stack, true);
        verify(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS, "material was not placed on prep");
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitTop(BlockPos abs) {
        return new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5D, 0), Direction.UP, abs, false);
    }

    private static BlockHitResult hit(BlockPos pos, double z) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static String droppedItemNames(GameTestHelper helper) {
        List<String> names = new ArrayList<>();
        for (var e : helper.getEntities(EntityType.ITEM)) {
            names.add(String.valueOf(BuiltInRegistries.ITEM.getKey(e.getItem().getItem())));
        }
        return names.toString();
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
