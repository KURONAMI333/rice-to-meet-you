package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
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

    private ModDataComponents() {
    }

    public static void init() {
        DATA_COMPONENTS.register("quality", () -> QUALITY);
    }

    public static Quality getQuality(ItemStack stack) {
        QualityData data = stack.get(QUALITY);
        return data == null ? Quality.REGULAR : data.quality();
    }
}
