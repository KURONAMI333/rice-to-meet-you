package com.kuronami.ricetomeetyou.fish;

import java.util.Optional;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は setHoverName を使う。
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 生きた魚のバケツと、締めた魚・切り身の受け渡しをまとめる。 */
public final class LiveFish {

    private LiveFish() {
    }

    public static boolean isAnyBucket(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == Items.BUCKET || item instanceof BucketItem || item instanceof FishBucketItem;
    }

    public static boolean isLiveFishBucket(ItemStack stack) {
        return !stack.isEmpty() && stack.is(FishTags.LIVE_FISH_BUCKETS) && fishItemFor(stack.getItem()) != null;
    }

    public static boolean isLiveFish(ItemStack stack) {
        return !stack.isEmpty() && Boolean.TRUE.equals(ModDataComponents.get(stack, ModDataComponents.LIVE_FISH));
    }

    public static boolean hasIkejime(ItemStack stack) {
        return !stack.isEmpty() && Boolean.TRUE.equals(ModDataComponents.get(stack, ModDataComponents.IKEJIME));
    }

    /** 締めた魚から作った中間品へ印を渡す。出来は料理を組み立てる時にこの印から決める。 */
    public static void carryIkejime(ItemStack source, ItemStack result) {
        if (!result.isEmpty() && hasIkejime(source)) {
            ModDataComponents.set(result, ModDataComponents.IKEJIME, true);
        }
    }

    public static ItemStack fishFromBucket(ItemStack bucket) {
        if (!isLiveFishBucket(bucket)) {
            return ItemStack.EMPTY;
        }
        Item item = bucket.getItem();
        Optional<FishSpecies> species = FishSpecies.forBucketItem(item);
        Item fishItem = fishItemFor(item);
        if (fishItem == null) {
            return ItemStack.EMPTY;
        }
        ItemStack fish = new ItemStack(fishItem);
        FishSizeData size = species.isPresent() ? FishBucket.stored(bucket) : FishSizeData.DEFAULT;
        FishSizes.attach(fish, size);
        ModDataComponents.set(fish, ModDataComponents.LIVE_FISH, true);
        return fish;
    }

    public static ItemStack bucketFromFish(ItemStack fish) {
        if (!isLiveFish(fish)) {
            return ItemStack.EMPTY;
        }
        Optional<FishSpecies> species = FishSpecies.forFishItem(fish.getItem());
        Item bucketItem = species.isPresent()
                ? species.get().bucketItem()
                : vanillaBucketFor(fish.getItem());
        if (bucketItem == null) {
            return ItemStack.EMPTY;
        }
        ItemStack bucket = new ItemStack(bucketItem);
        if (species.isPresent()) {
            FishBucket.capture(bucket, FishSizes.data(fish));
        }
        return bucket;
    }

    public static ItemStack ikejime(ItemStack liveFish, boolean success) {
        if (!isLiveFish(liveFish)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = liveFish.copy();
        result.setCount(1);
        ModDataComponents.remove(result, ModDataComponents.LIVE_FISH);
        //? if >=1.21 {
        result.remove(DataComponents.CUSTOM_NAME);
        //?} else {
        /*result.setHoverName(null);
        *///?}
        if (success) {
            name(result);
        } else {
            ModDataComponents.remove(result, ModDataComponents.IKEJIME);
        }
        return result;
    }

    public static void markFillet(ItemStack fillet) {
        if (fillet.isEmpty()) {
            return;
        }
        ModDataComponents.set(fillet, ModDataComponents.IKEJIME, true);
        name(fillet);
    }

    private static void name(ItemStack stack) {
        ModDataComponents.set(stack, ModDataComponents.IKEJIME, true);
        Component base = stack.getItem().getName(stack);
        //? if >=1.21 {
        stack.set(DataComponents.CUSTOM_NAME,
                Component.translatable("item.rice_to_meet_you.ikejime_prefix", base));
        //?} else {
        /*stack.setHoverName(Component.translatable("item.rice_to_meet_you.ikejime_prefix", base));
        *///?}
    }

    private static Item fishItemFor(Item bucketItem) {
        Optional<FishSpecies> species = FishSpecies.forBucketItem(bucketItem);
        if (species.isPresent()) {
            return species.get().rawItem();
        }
        if (bucketItem == Items.SALMON_BUCKET) {
            return Items.SALMON;
        }
        if (bucketItem == Items.COD_BUCKET) {
            return Items.COD;
        }
        if (bucketItem == Items.PUFFERFISH_BUCKET) {
            return Items.PUFFERFISH;
        }
        if (bucketItem == Items.TROPICAL_FISH_BUCKET) {
            return Items.TROPICAL_FISH;
        }
        return null;
    }

    private static Item vanillaBucketFor(Item fishItem) {
        if (fishItem == Items.SALMON) {
            return Items.SALMON_BUCKET;
        }
        if (fishItem == Items.COD) {
            return Items.COD_BUCKET;
        }
        if (fishItem == Items.PUFFERFISH) {
            return Items.PUFFERFISH_BUCKET;
        }
        if (fishItem == Items.TROPICAL_FISH) {
            return Items.TROPICAL_FISH_BUCKET;
        }
        return null;
    }
}
