package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.prep.PoisonMark;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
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

    private ModDataComponents() {
    }

    public static void init() {
        DATA_COMPONENTS.register("quality", () -> QUALITY);
        DATA_COMPONENTS.register("ingredients", () -> INGREDIENTS);
        DATA_COMPONENTS.register("fish_size", () -> FISH_SIZE);
        DATA_COMPONENTS.register("poison", () -> POISON);
    }

    public static Quality getQuality(ItemStack stack) {
        QualityData data = stack.get(QUALITY);
        return data == null ? Quality.REGULAR : data.quality();
    }

    public static java.util.List<Ingredient> getIngredients(ItemStack stack) {
        IngredientListData data = stack.get(INGREDIENTS);
        return data == null ? IngredientListData.DEFAULT.ingredients() : data.ingredients();
    }
}
