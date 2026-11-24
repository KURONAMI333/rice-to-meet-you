package com.kuronami.ricetomeetyou.fish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;

/** バニラの鮭・タラは個体ごとの大きさを持たないので、仕掛けと生け簀では決め打ちの大きさを使う。 */
public final class VanillaFish {

    /** 生け簀の収まり判定に使う固定の体長（ブロック）。 */
    public static final float BODY_SIZE = 1.0F;

    private VanillaFish() {
    }

    public static boolean isNetCatch(Item item) {
        return item == Items.SALMON || item == Items.COD;
    }

    public static FishSizeData size() {
        return new FishSizeData(BODY_SIZE, FishSizeRules.tierFor(BODY_SIZE, FishParams.get()));
    }

    /** 冷たい海・川の湧きタグから、この網に掛かるバニラの魚を取る。 */
    public static List<Item> candidates(Holder<Biome> biome) {
        List<Item> result = new ArrayList<>();
        if (biome.is(FishTags.SPAWNS_SALMON)) {
            result.add(Items.SALMON);
        }
        if (biome.is(FishTags.SPAWNS_COD)) {
            result.add(Items.COD);
        }
        return result;
    }

    public static ItemStack live(Item fish) {
        if (!isNetCatch(fish)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(fish);
        FishSizes.attach(stack, size());
        ModDataComponents.set(stack, ModDataComponents.LIVE_FISH, true);
        return stack;
    }
}
