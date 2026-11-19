package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * ログイン時にサーバーが送るレシピ同期パケットを、読み込まれた全レシピで実際に符号化・復号する。
 * 空の ItemStack を STREAM_CODEC で送るなどの誤りは、ここでしか見えない（ワールドに入った瞬間に切断される）。
 */
@GameTestHolder("rice_to_meet_you")
public class RecipeSyncGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyRecipeSurvivesTheLoginSyncPacket(GameTestHelper helper) {
        List<RecipeHolder<?>> recipes = new ArrayList<>(helper.getLevel().getRecipeManager().getRecipes());
        long ours = recipes.stream().filter(r -> r.id().getNamespace().equals("rice_to_meet_you")).count();
        if (ours == 0) {
            throw new IllegalStateException("no rice_to_meet_you recipes loaded");
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            ClientboundUpdateRecipesPacket.STREAM_CODEC.encode(buf, new ClientboundUpdateRecipesPacket(recipes));
            ClientboundUpdateRecipesPacket decoded = ClientboundUpdateRecipesPacket.STREAM_CODEC.decode(buf);
            if (decoded.getRecipes().size() != recipes.size()) {
                throw new IllegalStateException("recipe count changed through sync: "
                        + recipes.size() + " -> " + decoded.getRecipes().size());
            }
        } finally {
            buf.release();
        }
        helper.succeed();
    }

    /**
     * データパックがタグを空にすると、材料が空のまま送られる。水の無いレシピでも復号で例外にならず
     * （ログイン時の切断にならず）、材料の数を保ったまま届くこと。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void recipeWithAnEmptiedTagSurvivesTheLoginSyncPacket(GameTestHelper helper) {
        com.kuronami.ricetomeetyou.device.DeviceRecipe recipe = new com.kuronami.ricetomeetyou.device.DeviceRecipe(
                com.kuronami.ricetomeetyou.register.ModRecipes.KAMADO_TYPE.get(),
                com.kuronami.ricetomeetyou.register.ModRecipes.KAMADO_SERIALIZER.get(),
                List.of(net.minecraft.world.item.crafting.Ingredient.EMPTY), 0,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT), 100, false, false);
        RecipeHolder<?> holder = new RecipeHolder<>(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "test/emptied_tag"),
                recipe);
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            ClientboundUpdateRecipesPacket.STREAM_CODEC.encode(buf, new ClientboundUpdateRecipesPacket(List.of(holder)));
            ClientboundUpdateRecipesPacket decoded = ClientboundUpdateRecipesPacket.STREAM_CODEC.decode(buf);
            var back = (com.kuronami.ricetomeetyou.device.DeviceRecipe) decoded.getRecipes().get(0).value();
            if (back.ingredients().size() != 1) {
                throw new IllegalStateException("emptied ingredient was dropped: " + back.ingredients().size());
            }
        } finally {
            buf.release();
        }
        helper.succeed();
    }
}
