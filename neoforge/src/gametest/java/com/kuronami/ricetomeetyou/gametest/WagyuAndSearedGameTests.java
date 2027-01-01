package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.entity.Wagyu;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class WagyuAndSearedGameTests {

    private static final String MOD = "rice_to_meet_you";

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wagyuLootTableDropsMarbledBeef(GameTestHelper helper) {
        ServerLevel level = (ServerLevel) helper.getLevel();
        Wagyu wagyu = ModEntities.WAGYU.get().create(level);
        check(helper, wagyu != null, "wagyu entity type does not create an entity");
        check(helper, wagyu.getLootTable().location().equals(
                ResourceLocation.fromNamespaceAndPath(MOD, "entities/wagyu")),
                "wagyu uses the wrong loot table: " + wagyu.getLootTable().location());

        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, wagyu)
                .withParameter(LootContextParams.ORIGIN, wagyu.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(LootContextParamSets.ENTITY);
        List<ItemStack> drops = level.getServer().reloadableRegistries()
                .getLootTable(wagyu.getLootTable()).getRandomItems(params);
        check(helper, drops.stream().anyMatch(stack -> stack.getItem() == ModItems.MARBLED_BEEF.get()),
                "wagyu loot table has no marbled beef (drops=" + drops + ")");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wheatBreedsWagyuAndOffspringIsWagyu(GameTestHelper helper) {
        ServerLevel level = (ServerLevel) helper.getLevel();
        Wagyu parent = ModEntities.WAGYU.get().create(level);
        Wagyu other = ModEntities.WAGYU.get().create(level);
        check(helper, parent != null && other != null, "wagyu entity type does not create entities");
        check(helper, parent.isFood(new ItemStack(Items.WHEAT)), "wagyu does not eat wheat");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        parent.interact(player, InteractionHand.MAIN_HAND);
        check(helper, parent.isInLove(), "feeding wheat did not put wagyu into love mode");
        check(helper, parent.getBreedOffspring(level, other) instanceof Wagyu,
                "two wagyu did not breed a wagyu calf");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wagyuSpawnEggSpawnsWagyu(GameTestHelper helper) {
        ServerLevel level = (ServerLevel) helper.getLevel();
        BlockPos ground = new BlockPos(1, 1, 1);
        helper.setBlock(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        BlockPos abs = helper.absolutePos(ground);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack egg = new ItemStack(ModItems.WAGYU_SPAWN_EGG.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, egg);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        InteractionResult result = ModItems.WAGYU_SPAWN_EGG.get().useOn(
                new UseOnContext(level, player, InteractionHand.MAIN_HAND, egg, hit));
        check(helper, result == InteractionResult.SUCCESS, "wagyu spawn egg did not spawn an entity");
        check(helper, level.getEntitiesOfClass(Wagyu.class, new AABB(abs).inflate(3.0)).stream().findAny().isPresent(),
                "wagyu spawn egg spawned no wagyu");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void searedPartsAreGrillRecipesWithOutputs(GameTestHelper helper) {
        DeviceRecipe salmon = recipe(helper, "grill/seared_salmon_fillet");
        DeviceRecipe beef = recipe(helper, "grill/seared_marbled_beef");
        check(helper, salmon.result().getItem() == ModItems.SEARED_SALMON_FILLET.get(),
                "seared salmon fillet recipe has no output");
        check(helper, beef.result().getItem() == ModItems.SEARED_MARBLED_BEEF.get(),
                "seared marbled beef recipe has no output");
        check(helper, salmon.requiresHandWork() && beef.requiresHandWork(),
                "searing parts must use the grill hand work");
        check(helper, salmon.matches(CraftingInput.of(3, 1,
                List.of(new ItemStack(ModItems.SALMON_FILLET.get()), ItemStack.EMPTY, ItemStack.EMPTY)), helper.getLevel()),
                "seared salmon fillet recipe does not match salmon fillet on the grill");
        check(helper, beef.matches(CraftingInput.of(3, 1,
                List.of(new ItemStack(ModItems.MARBLED_BEEF.get()), ItemStack.EMPTY, ItemStack.EMPTY)),
                helper.getLevel()),
                "seared marbled beef recipe does not match marbled beef on the grill");
        helper.succeed();
    }

    private static DeviceRecipe recipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
