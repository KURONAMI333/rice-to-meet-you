package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.entity.Wagyu;
import com.kuronami.ricetomeetyou.loot.MeatCutsLootModifier;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.world.ModCrops;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class P4aGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final List<String> RECIPES = List.of(
            "pot/sauce_base", "pot/okonomi_sauce", "fermentation/mentaiko", "fermentation/cheese",
            "grinding/panko", "pot/kombu_tsukudani", "pot/soy_milk", "pot/yuba");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP4aDeviceRecipesLoad(GameTestHelper helper) {
        for (String path : RECIPES) {
            DeviceRecipe recipe = recipe(helper, path);
            check(helper, recipe.result().getItem() != Items.AIR, "recipe has no result: " + path);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersSauceBase(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModCrops.produce("onion").asItem(), Items.CARROT, Items.APPLE);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.SAUCE_BASE.get()),
                    "pot did not simmer onion, carrot and apple into sauce base");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersOkonomiSauce(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.SAUCE_BASE.get(), ModItems.VINEGAR.get(), Items.SUGAR);
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.OKONOMI_SAUCE.get()),
                    "pot did not simmer sauce base with vinegar and sugar");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void barrelPicklesMentaiko(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.TARAKO.get(), ModCrops.produce("chili").asItem());
        try {
            tick(device, 100);
            check(helper, output(device).is(ModItems.MENTAIKO.get()),
                    "barrel did not pickle tarako into mentaiko");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void barrelMakesCheeseAndReturnsBucket(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, Items.MILK_BUCKET, ModItems.SALT.get());
        try {
            tick(device, 130);
            check(helper, output(device).is(ModItems.CHEESE.get()), "barrel did not curdle milk into cheese");
            helper.assertItemEntityPresent(Items.BUCKET, POS, 2.0);
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillGrindsPanko(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.STONE_MILL.get(), false);
        insert(helper, Items.BREAD);
        Player player = player(helper);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                    .consumesAction(), "stone mill did not start the grind");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.PANKO.get()), "stone mill did not grind bread into panko");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersKombuTsukudani(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, Items.DRIED_KELP, ModItems.SOY_SAUCE.get(), Items.SUGAR);
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.KOMBU_TSUKUDANI.get()),
                    "pot did not simmer kombu with soy sauce and sugar");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potMakesSoyMilk(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.DRIED_SOYBEAN.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.SOY_MILK.get()),
                    "pot did not simmer dried soybeans with water into soy milk");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSkimsYubaWithLiftWork(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.SOY_MILK.get());
        Player player = player(helper);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NOODLE_STRAINER.get()));
            helper.getBlockState(POS).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    helper.getLevel(), player, InteractionHand.MAIN_HAND, hit(helper));
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.YUBA.get()), "pot did not skim soy milk into yuba");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chickenAlwaysDropsSkinAndLiver(GameTestHelper helper) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        MeatCutsLootModifier.addParts(loot, new Chicken(EntityType.CHICKEN, helper.getLevel()), () -> 1.0F, 0);
        check(helper, count(loot, ModItems.CHICKEN_SKIN.get()) == 1
                && count(loot, ModItems.CHICKEN_LIVER.get()) == 1,
                "chicken did not drop one skin and one liver");
        check(helper, loot.size() == 2, "a chicken dropped rare parts when every roll missed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chickenRarePartsDropWhenRolledLow(GameTestHelper helper) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        MeatCutsLootModifier.addParts(loot, new Chicken(EntityType.CHICKEN, helper.getLevel()), () -> 0.0F, 0);
        check(helper, count(loot, ModItems.CHICKEN_SKIN.get()) == 1
                && count(loot, ModItems.CHICKEN_LIVER.get()) == 1
                && count(loot, ModItems.CHICKEN_BONJIRI.get()) == 1
                && count(loot, ModItems.CHICKEN_GIZZARD.get()) == 1
                && count(loot, ModItems.CHICKEN_HEART.get()) == 1,
                "chicken did not drop all five parts when every roll succeeded");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cowAndWagyuDropBeefTongue(GameTestHelper helper) {
        ObjectArrayList<ItemStack> cow = new ObjectArrayList<>();
        MeatCutsLootModifier.addParts(cow, new Cow(EntityType.COW, helper.getLevel()), () -> 0.0F, 0);
        ObjectArrayList<ItemStack> wagyu = new ObjectArrayList<>();
        MeatCutsLootModifier.addParts(wagyu, new Wagyu(ModEntities.WAGYU.get(), helper.getLevel()),
                () -> 0.0F, 0);
        check(helper, count(cow, ModItems.BEEF_TONGUE.get()) == 1,
                "vanilla cow did not drop beef tongue");
        check(helper, count(wagyu, ModItems.BEEF_TONGUE.get()) == 1,
                "wagyu did not drop beef tongue");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void lootingRaisesBeefTongueChance(GameTestHelper helper) {
        ObjectArrayList<ItemStack> plain = new ObjectArrayList<>();
        MeatCutsLootModifier.addBeefTongue(plain, () -> 0.12F, 0);
        ObjectArrayList<ItemStack> enchanted = new ObjectArrayList<>();
        MeatCutsLootModifier.addBeefTongue(enchanted, () -> 0.12F, 2);
        check(helper, plain.isEmpty(), "beef tongue dropped above the 10 percent base chance");
        check(helper, count(enchanted, ModItems.BEEF_TONGUE.get()) == 1,
                "looting did not raise the beef tongue chance");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otherMobsDropNoMeatCuts(GameTestHelper helper) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        MeatCutsLootModifier.addParts(loot, new Pig(EntityType.PIG, helper.getLevel()), () -> 0.0F, 3);
        check(helper, loot.isEmpty(), "a pig dropped chicken parts or beef tongue");
        helper.succeed();
    }

    private static int count(ObjectArrayList<ItemStack> loot, Item item) {
        int total = 0;
        for (ItemStack stack : loot) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static DeviceBlockEntity place(GameTestHelper helper, Block block, boolean heat) {
        helper.setBlock(POS, block.defaultBlockState());
        if (heat) {
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        }
        WaitTime.setSpeedMultiplierOverride(20.0D);
        return helper.getBlockEntity(POS);
    }

    private static void insert(GameTestHelper helper, Item... items) {
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, port != null, "no item port on the device");
        for (int i = 0; i < items.length; i++) {
            port.insertItem(DeviceBlockEntity.INPUT_A + i, new ItemStack(items[i]), false);
        }
    }

    private static ItemStack output(DeviceBlockEntity device) {
        return device.stackInSlot(DeviceBlockEntity.OUTPUT);
    }

    private static DeviceRecipe recipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        return new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(POS)), Direction.UP,
                helper.absolutePos(POS), false);
    }

    private static void finish(DeviceBlockEntity device, Player player, CheckOutcome... outcomes) {
        com.kuronami.ricetomeetyou.work.WorkRecordManager.complete(player.getUUID(),
                Vec3.atCenterOf(device.getBlockPos()), device.getBlockPos(), List.of(outcomes), device);
        tick(device, 60);
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void reset() {
        WaitTime.setSpeedMultiplierOverride(null);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
