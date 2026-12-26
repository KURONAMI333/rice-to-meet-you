package com.kuronami.ricetomeetyou.fish;

import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum FishSpecies {
    TUNA("tuna", 0.45f, 2.20f, MobCategory.WATER_CREATURE, 2),
    SHRIMP("shrimp", 0.45f, 1.15f, MobCategory.WATER_AMBIENT, 4),
    BONITO("bonito", 0.45f, 1.75f, MobCategory.WATER_AMBIENT, 3),
    SEA_BREAM("sea_bream", 0.45f, 1.70f, MobCategory.WATER_AMBIENT, 2),
    MACKEREL("mackerel", 0.45f, 1.55f, MobCategory.WATER_AMBIENT, 6),
    YELLOWTAIL("yellowtail", 0.45f, 1.85f, MobCategory.WATER_AMBIENT, 2),
    OCTOPUS("octopus", 0.45f, 1.60f, MobCategory.WATER_AMBIENT, 1),
    EEL("eel", 0.45f, 1.90f, MobCategory.WATER_AMBIENT, 2);

    private final String id;
    private final float minSize;
    private final float maxSize;
    private final MobCategory category;
    private final int maxSchoolSize;

    FishSpecies(String id, float minSize, float maxSize, MobCategory category, int maxSchoolSize) {
        this.id = id;
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.category = category;
        this.maxSchoolSize = maxSchoolSize;
    }

    public String id() {
        return this.id;
    }

    public MobCategory category() {
        return this.category;
    }

    public int maxSchoolSize() {
        return this.maxSchoolSize;
    }

    public Item rawItem() {
        return switch (this) {
            case TUNA -> ModItems.RAW_TUNA.get();
            case SHRIMP -> ModItems.RAW_SHRIMP.get();
            case BONITO -> ModItems.RAW_BONITO.get();
            case SEA_BREAM -> ModItems.RAW_SEA_BREAM.get();
            case MACKEREL -> ModItems.RAW_MACKEREL.get();
            case YELLOWTAIL -> ModItems.RAW_YELLOWTAIL.get();
            case OCTOPUS -> ModItems.RAW_OCTOPUS.get();
            case EEL -> ModItems.RAW_EEL.get();
        };
    }

    public Item bucketItem() {
        return switch (this) {
            case TUNA -> ModItems.TUNA_BUCKET.get();
            case SHRIMP -> ModItems.SHRIMP_BUCKET.get();
            case BONITO -> ModItems.BONITO_BUCKET.get();
            case SEA_BREAM -> ModItems.SEA_BREAM_BUCKET.get();
            case MACKEREL -> ModItems.MACKEREL_BUCKET.get();
            case YELLOWTAIL -> ModItems.YELLOWTAIL_BUCKET.get();
            case OCTOPUS -> ModItems.OCTOPUS_BUCKET.get();
            case EEL -> ModItems.EEL_BUCKET.get();
        };
    }

    public FishSizeData rollSize(RandomSource random) {
        float size = this.minSize + random.nextFloat() * (this.maxSize - this.minSize);
        FishTier tier = FishSizeRules.tierFor(size, FishParams.get());
        return new FishSizeData(size, tier);
    }

    public ItemStack fishStack(FishSizeData data) {
        ItemStack stack = new ItemStack(this.rawItem());
        FishTier tier = data == null ? FishTier.MEDIUM : data.tier();
        FishSizes.attach(stack, FishSizeRules.canonical(tier, FishParams.get()));
        return stack;
    }

    public ItemStack bucketStack() {
        return new ItemStack(this.bucketItem());
    }

    public static FishSpecies fromId(String id) {
        for (FishSpecies species : values()) {
            if (species.id.equals(id)) {
                return species;
            }
        }
        return TUNA;
    }

    public static boolean carriesSize(ItemStack stack) {
        return forFishItem(stack.getItem()).isPresent();
    }

    public static boolean isOurBucket(ItemStack stack) {
        return forBucketItem(stack.getItem()).isPresent();
    }

    public static java.util.Optional<FishSpecies> forBucketItem(Item item) {
        for (FishSpecies species : values()) {
            if (item == species.bucketItem()) {
                return java.util.Optional.of(species);
            }
        }
        return java.util.Optional.empty();
    }

    public static java.util.Optional<FishSpecies> forFishItem(Item item) {
        for (FishSpecies species : values()) {
            if (item == species.rawItem()) {
                return java.util.Optional.of(species);
            }
        }
        return java.util.Optional.empty();
    }
}
