package com.kuronami.ricetomeetyou.gametest;

import java.util.HashSet;
import java.util.Set;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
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
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * サバイバル序盤の導線（W1-A）: 器具と手の道具をクラフトできること、作るべき器具に
 * 入手経路が無い物が無いこと、素手から作った竈と羽釜で米を炊けること。
 *
 * <p>許可リスト: スポーンエッグ（クリエイティブ専用）と魚の桶（生きている魚を桶で掬う）は
 * クラフト対象外。料理・切り身・中間素材は既存の器具レシピと盛り付け・下ごしらえで作るため
 * ここでは対象にしない。
 */
@GameTestHolder("rice_to_meet_you")
public class SurvivalStartGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    /** path -> 期待する結果アイテム id。包丁だけ鉄と石の2レシピがある。 */
    private static final String[][] CRAFTED = {
            {"kamado", "kamado"}, {"kama", "kama"}, {"pot", "pot"}, {"pan", "pan"},
            {"fryer", "fryer"}, {"grill", "grill"}, {"stone_mill", "stone_mill"},
            {"drying_basket", "drying_basket"}, {"steamer", "steamer"}, {"mortar", "mortar"},
            {"shikomi_daru", "shikomi_daru"}, {"sushi_oke", "sushi_oke"},
            {"prep_table", "prep_table"}, {"takoyaki_plate", "takoyaki_plate"},
            {"knife", "knife"}, {"knife_from_flint", "knife"},
            {"noodle_strainer", "noodle_strainer"}, {"makisu", "makisu"}, {"harpoon", "harpoon"},
            {"nerikiri_mold_sakura", "nerikiri_mold_sakura"},
            {"nerikiri_mold_asagao", "nerikiri_mold_asagao"},
            {"nerikiri_mold_momiji", "nerikiri_mold_momiji"},
            {"nerikiri_mold_tsubaki", "nerikiri_mold_tsubaki"},
            {"taiyaki_mold", "taiyaki_mold"}, {"fishing_net", "fishing_net"},
            {"octopus_pot", "octopus_pot"}, {"plate", "plate"}, {"chawan", "chawan"},
            {"donburi", "donburi"}, {"isshobin", "isshobin"}, {"sanpou", "sanpou"},
            {"sushi_geta", "sushi_geta"}, {"tool_rack", "tool_rack"}, {"basket", "basket"},
            {"rice_bin", "rice_bin"}, {"jar", "jar"}, {"fish_box", "fish_box"},
            {"hanging", "hanging"}
    };

    /** プレイヤーが作るべき器具・道具・器・収納（入手経路の洗い出し一覧）。 */
    private static final String[] GEAR = {
            "kamado", "kama", "pot", "pan", "fryer", "grill", "stone_mill", "drying_basket",
            "steamer", "mortar", "shikomi_daru", "sushi_oke", "prep_table", "takoyaki_plate",
            "knife", "noodle_strainer", "makisu", "harpoon",
            "nerikiri_mold_sakura", "nerikiri_mold_asagao", "nerikiri_mold_momiji",
            "nerikiri_mold_tsubaki", "taiyaki_mold", "fishing_net", "octopus_pot",
            "plate", "chawan", "donburi", "isshobin", "sanpou", "sushi_geta",
            "tool_rack", "basket", "rice_bin", "jar", "fish_box", "hanging"
    };

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everySurvivalRecipeLoadsAndYieldsItsGear(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        for (String[] pair : CRAFTED) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD, pair[0]);
            var found = helper.getLevel().getRecipeManager().byKey(id);
            check(helper, found.isPresent(), "crafting recipe is missing: " + id);
            Item result = found.get().value().getResultItem(access).getItem();
            check(helper, BuiltInRegistries.ITEM.getKey(result).getPath().equals(pair[1]),
                    "recipe " + id + " yields " + BuiltInRegistries.ITEM.getKey(result)
                            + " instead of " + pair[1]);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void noPlayerGearLacksACraftingRoute(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        Set<Item> crafted = new HashSet<>();
        for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager()
                .getAllRecipesFor(RecipeType.CRAFTING)) {
            crafted.add(holder.value().getResultItem(access).getItem());
        }
        for (String gear : GEAR) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MOD, gear));
            check(helper, item != Items.AIR, "gear is not registered: " + gear);
            check(helper, crafted.contains(item), "no crafting recipe makes: " + gear);
        }
        // 許可リストの存在確認（スポーンエッグと生き魚の桶はクラフト対象外）。
        for (String egg : new String[]{"tuna_spawn_egg", "wagyu_spawn_egg"}) {
            check(helper, BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(MOD, egg)) != Items.AIR,
                    "allowlisted spawn egg vanished: " + egg);
        }
        check(helper, BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath(MOD, "tuna_bucket")) != Items.AIR,
                "allowlisted fish bucket vanished: tuna_bucket");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void craftedKamadoAndKamaCookRice(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        // 素手の状態から: 竈と羽釜のレシピを引き、結果が置けるブロック品であることを確かめる。
        Item kamadoItem = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "kamado")).orElseThrow()
                .value().getResultItem(access).getItem();
        Item kamaItem = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "kama")).orElseThrow()
                .value().getResultItem(access).getItem();
        check(helper, kamadoItem == ModItems.KAMADO.get(), "kamado recipe does not yield the kamado");
        check(helper, kamaItem == ModItems.KAMA.get(), "kama recipe does not yield the kama");

        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        DeviceBlockEntity device = place(helper, POS, ModBlocks.KAMA.get());
        check(helper, device.hasHeatSource(), "kamado below the kama is not a heat source");

        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, "no item capability on the kama");
        items.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModCrops.produce("rice").asItem(), 2), false);
        fillByBucket(helper, abs);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                            == ModItems.COOKED_RICE.get(),
                    "kama on the crafted kamado did not cook rice (water=" + device.waterAmount()
                            + ", heat=" + device.hasHeatSource()
                            + ", recipe=" + (device.currentRecipe() == null ? "none"
                                    : device.currentRecipe().result().getItem())
                            + ", progress=" + device.progress() + ")");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandRetrievesOutputAndSneakingRetrievesInput(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        DeviceBlockEntity device = place(helper, POS, ModBlocks.KAMA.get());
        Item rice = ModCrops.produce("rice").asItem();
        device.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(rice, 2), false);
        fillByBucket(helper, abs);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.COOKED_RICE.get(),
                "kama did not cook rice for the retrieval test");

        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, state.useWithoutItem(helper.getLevel(), player, hit) == InteractionResult.SUCCESS,
                "bare hand did not retrieve the finished rice");
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "finished rice stayed in the kama after bare-hand retrieval");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.COOKED_RICE.get(),
                "finished rice did not reach the bare hand");

        device.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(rice, 1), false);
        check(helper, !device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "rice was not inserted for the sneaking retrieval test");
        Player sneaking = helper.makeMockPlayer(GameType.SURVIVAL);
        sneaking.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sneaking.setPose(Pose.CROUCHING);
        check(helper, state.useWithoutItem(helper.getLevel(), sneaking, hit) == InteractionResult.SUCCESS,
                "sneaking bare hand did not retrieve the inserted rice");
        check(helper, device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "inserted rice stayed in the kama after sneaking retrieval");
        check(helper, sneaking.getItemInHand(InteractionHand.MAIN_HAND).getItem() == rice,
                "inserted rice did not return to the sneaking hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unlitKamadoGivesNoHeatUntilFuelIgnitesIt(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState());
        DeviceBlockEntity device = place(helper, POS, ModBlocks.KAMA.get());
        check(helper, !device.hasHeatSource(), "unlit kamado below the kama already gave heat");
        device.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModCrops.produce("rice").asItem(), 2), false);
        fillByBucket(helper, abs);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "kama cooked rice on an unlit kamado");

            BlockPos kamadoAbs = helper.absolutePos(POS.below());
            BlockState kamadoState = helper.getLevel().getBlockState(kamadoAbs);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(kamadoAbs), Direction.UP, kamadoAbs, false);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack coal = new ItemStack(Items.COAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, coal);
            check(helper, kamadoState.useItemOn(coal, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                            == ItemInteractionResult.SUCCESS,
                    "coal did not ignite the kamado");
            check(helper, helper.getLevel().getBlockState(kamadoAbs).getValue(KamadoBlock.LIT),
                    "kamado is not lit after fuel use");
            check(helper, device.hasHeatSource(), "lit kamado below the kama is not a heat source");
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.COOKED_RICE.get(),
                    "kama on the lit kamado did not cook rice");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    private static DeviceBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static void fillByBucket(GameTestHelper helper, BlockPos abs) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        check(helper, state.useItemOn(bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "water bucket was not accepted by the kama");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                "empty bucket was not returned after pouring water");
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
