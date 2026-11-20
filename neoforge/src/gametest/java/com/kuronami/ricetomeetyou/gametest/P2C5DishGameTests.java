package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishRules;
import com.kuronami.ricetomeetyou.dish.ExtraDishes;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.prep.CuttingRules;
import com.kuronami.ricetomeetyou.prep.ExtraPrepSetup;
import com.kuronami.ricetomeetyou.prep.PoisonMark;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** P2-5c: 0.2 の料理9品の登録・出来・盛り付け・食べる・器が戻る・毒・命名。 */
@GameTestHolder("rice_to_meet_you")
public class P2C5DishGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allNineDishesRegistered(GameTestHelper helper) {
        check(helper, ExtraDishes.ALL.size() == 9, "P2-5c must register exactly nine dishes");
        for (FixedDish dish : ExtraDishes.ALL) {
            FixedDish found = null;
            for (FixedDish candidate : DishCatalog.FIXED) {
                if (candidate.id().equals(dish.id())) {
                    found = candidate;
                    break;
                }
            }
            check(helper, found != null, dish.id() + " is not in DishCatalog.FIXED");
            check(helper, found.vessel().equals(dish.vessel()), dish.id() + " has the wrong vessel");
            check(helper, found.workType() == dish.workType(), dish.id() + " has the wrong work type");
            check(helper, found.ingredients().equals(dish.ingredients()), dish.id() + " has the wrong ingredients");
            check(helper, found.effects().isEmpty(), dish.id() + " has effects (effects are P2-7)");
            Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(dish.id()));
            check(helper, item != net.minecraft.world.item.Items.AIR, dish.id() + " has no item");
            check(helper, VesselCatalog.byId(dish.vessel()) != null, dish.id() + " uses an unknown vessel");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.UNADON, ModItems.UNADON.get(), ModBlocks.DONBURI.get(),
                VesselCatalog.DONBURI, HandWorkType.LIFT, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chirashiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.CHIRASHI, ModItems.CHIRASHI.get(), ModBlocks.DONBURI.get(),
                VesselCatalog.DONBURI, HandWorkType.LIFT, Quality.SUPERB);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tessaServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.TESSA, ModItems.TESSA.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.CUT, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void araJiruServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ARA_JIRU, ModItems.ARA_JIRU.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chawanmushiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.CHAWANMUSHI, ModItems.CHAWANMUSHI.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.SUPERB);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void asariMisoServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ASARI_MISO, ModItems.ASARI_MISO.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void itawasaServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.ITAWASA, ModItems.ITAWASA.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.CUT, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kimoSuiServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.KIMO_SUI, ModItems.KIMO_SUI.get(), ModBlocks.CHAWAN.get(),
                VesselCatalog.CHAWAN, HandWorkType.MIX, Quality.REGULAR);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikaShiozukeServedAndEaten(GameTestHelper helper) {
        serveAndEat(helper, ExtraDishes.IKA_SHIOZUKE, ModItems.IKA_SHIOZUKE.get(), ModBlocks.PLATE.get(),
                VesselCatalog.PLATE, HandWorkType.MIX, Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorQualityDishesHaveNoEffects(GameTestHelper helper) {
        for (FixedDish dish : ExtraDishes.ALL) {
            Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(dish.id()));
            ItemStack stack = new ItemStack(item);
            stack.set(ModDataComponents.QUALITY, new QualityData(Quality.POOR));
            check(helper, DishEffects.isCatalogDish(stack), dish.id() + " is not a catalog dish");
            check(helper, DishEffects.effectsFor(stack).isEmpty(), dish.id() + " has effects on POOR");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tessaPoisonOnlyWhenCutPoorly(GameTestHelper helper) {
        FishSizeRules.Params params = FishSizeRules.DEFAULT;
        CuttingRules.Result poor = CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, true, params);
        CuttingRules.Result regular = CuttingRules.cut(FishTier.MEDIUM, Quality.REGULAR, true, params);
        check(helper, poor.poison(), "a badly cut pufferfish must keep its poison");
        check(helper, !regular.poison(), "a properly cut pufferfish must not keep its poison");

        ItemStack poisonousFillet = new ItemStack(ModItems.PUFFERFISH_FILLET.get());
        poisonousFillet.set(ModDataComponents.POISON, new PoisonMark(true));
        ItemStack tessa = new ItemStack(ModItems.TESSA.get());
        check(helper, ExtraPrepSetup.carryPoison(poisonousFillet, tessa).get(ModDataComponents.POISON) != null,
                "tessa did not inherit the poison mark");
        check(helper, tessa.get(ModDataComponents.POISON).poisonous(), "tessa's poison mark is not poisonous");

        ItemStack cleanFillet = new ItemStack(ModItems.PUFFERFISH_FILLET.get());
        ItemStack cleanTessa = new ItemStack(ModItems.TESSA.get());
        check(helper, ExtraPrepSetup.carryPoison(cleanFillet, cleanTessa).get(ModDataComponents.POISON) == null,
                "tessa inherited poison from a clean fillet");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonAndChirashiAreNotRenamedByToppings(GameTestHelper helper) {
        String defaultName = DishRules.nameFor(DishCatalog.KAISENDON,
                List.of("rice_to_meet_you:eel_fillet"));
        check(helper, defaultName.equals(DishCatalog.KAISENDON.id()),
                "an eel topping must not rename kaisendon");
        String chirashiName = DishRules.nameFor(DishCatalog.KAISENDON,
                List.of("rice_to_meet_you:sashimi_piece"));
        check(helper, chirashiName.equals(DishCatalog.KAISENDON.id()),
                "a sashimi topping must not rename kaisendon");
        for (FixedDish dish : List.of(ExtraDishes.UNADON, ExtraDishes.CHIRASHI)) {
            boolean variable = false;
            for (var other : DishCatalog.VARIABLE) {
                variable |= other.id().equals(dish.id());
            }
            check(helper, !variable, dish.id() + " is a variable dish and can be renamed");
        }
        helper.succeed();
    }

    private static void serveAndEat(GameTestHelper helper, FixedDish dish, Item dishItem, Block vesselBlock,
                                    VesselDefinition definition, HandWorkType workType, Quality quality) {
        check(helper, dish.workType() == workType, dish.id() + " has the wrong work type");
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, vesselBlock.defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel != null, dish.id() + " vessel has no block entity");
        check(helper, vessel.definition().id().equals(definition.id()),
                dish.id() + " was placed on the wrong vessel");

        ItemStack serving = new ItemStack(dishItem);
        serving.set(ModDataComponents.QUALITY, new QualityData(quality));
        Player player = mockPlayer(helper, serving, false);
        BlockState state = helper.getBlockState(pos);
        float[] uv = uv(0, definition);
        check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(pos), uv)) == ItemInteractionResult.SUCCESS,
                dish.id() + " was refused by its vessel");
        check(helper, vessel.contents().count() == 1, dish.id() + " was not placed on the vessel");

        ItemStack placed = vessel.contents().placedItems().get(0);
        check(helper, itemId(placed).equals(dish.id()), "the vessel holds " + itemId(placed)
                + " instead of " + dish.id());
        check(helper, placed.get(ModDataComponents.QUALITY).quality() == quality,
                dish.id() + " lost its quality on the vessel");
        check(helper, DishEffects.effectsFor(placed).isEmpty(), dish.id() + " has effects (effects are P2-7)");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                dish.id() + " could not be eaten");
        check(helper, helper.getBlockState(pos).isAir(), dish.id() + " did not return the vessel");
        check(helper, hasItem(eater, vesselBlock.asItem()), dish.id() + " did not give the vessel back");
    }

    private static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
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
        return new BlockHitResult(new Vec3(pos.getX() + uv[0], pos.getY() + 1.0D, pos.getZ() + uv[1]),
                Direction.UP, pos, false);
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
