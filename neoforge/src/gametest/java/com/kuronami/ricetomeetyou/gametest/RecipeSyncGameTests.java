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
}
