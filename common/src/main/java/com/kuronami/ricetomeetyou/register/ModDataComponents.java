package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.prep.PoisonMark;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityStyles;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;

public final class ModDataComponents {

    public static final RegistrationProvider<DataComponentType<?>> DATA_COMPONENTS =
            RegistrationProvider.get(Registries.DATA_COMPONENT_TYPE, RiceToMeetYou.MODID);

    public static final DataComponentType<QualityData> QUALITY = DataComponentType.<QualityData>builder()
            .persistent(QualityData.CODEC)
            .networkSynchronized(QualityData.STREAM_CODEC)
            .build();

    public static final DataComponentType<IngredientListData> INGREDIENTS =
            DataComponentType.<IngredientListData>builder()
                    .persistent(IngredientListData.CODEC)
                    .networkSynchronized(IngredientListData.STREAM_CODEC)
                    .build();

    public static final DataComponentType<FishSizeData> FISH_SIZE = DataComponentType.<FishSizeData>builder()
            .persistent(FishSizeData.CODEC)
            .networkSynchronized(FishSizeData.STREAM_CODEC)
            .build();

    public static final DataComponentType<PoisonMark> POISON = DataComponentType.<PoisonMark>builder()
            .persistent(PoisonMark.CODEC)
            .networkSynchronized(PoisonMark.STREAM_CODEC)
            .build();

    public static final DataComponentType<Boolean> IKEJIME = DataComponentType.<Boolean>builder()
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL))
            .build();

    public static final DataComponentType<Boolean> LIVE_FISH = DataComponentType.<Boolean>builder()
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL))
            .build();

    public static final DataComponentType<Integer> PREP_STROKES = DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build();

    public static final DataComponentType<RamenOrderData> RAMEN_ORDER =
            DataComponentType.<RamenOrderData>builder()
                    .persistent(RamenOrderData.CODEC)
                    .networkSynchronized(RamenOrderData.STREAM_CODEC)
                    .build();

    private ModDataComponents() {
    }

    public static void init() {
        DATA_COMPONENTS.register("quality", () -> QUALITY);
        DATA_COMPONENTS.register("ingredients", () -> INGREDIENTS);
        DATA_COMPONENTS.register("fish_size", () -> FISH_SIZE);
        DATA_COMPONENTS.register("poison", () -> POISON);
        DATA_COMPONENTS.register("ikejime", () -> IKEJIME);
        DATA_COMPONENTS.register("live_fish", () -> LIVE_FISH);
        DATA_COMPONENTS.register("prep_strokes", () -> PREP_STROKES);
        DATA_COMPONENTS.register("ramen_order", () -> RAMEN_ORDER);
    }

    public static void setQuality(ItemStack stack, Quality quality) {
        stack.set(QUALITY, new QualityData(quality));
        QualityStyles.applyTo(stack, quality);
    }

    public static Quality getQuality(ItemStack stack) {
        QualityData data = stack.get(QUALITY);
        return data == null ? Quality.REGULAR : data.quality();
    }

    public static Quality peekQuality(ItemStack stack) {
        QualityData data = stack.get(QUALITY);
        return data == null ? null : data.quality();
    }

    public static java.util.List<Ingredient> getIngredients(ItemStack stack) {
        IngredientListData data = stack.get(INGREDIENTS);
        return data == null ? IngredientListData.DEFAULT.ingredients() : data.ingredients();
    }

    public static RamenOrderData getRamenOrder(ItemStack stack) {
        return stack.get(RAMEN_ORDER);
    }

    public static void setRamenOrder(ItemStack stack, RamenOrderData order) {
        if (order == null) {
            stack.remove(RAMEN_ORDER);
        } else {
            stack.set(RAMEN_ORDER, order);
        }
    }
}
