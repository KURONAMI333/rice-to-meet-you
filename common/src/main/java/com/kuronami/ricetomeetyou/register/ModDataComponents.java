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
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
//? if >=1.21 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.world.item.ItemStack;

public final class ModDataComponents {

    //? if >=1.21 {
    public static final RegistrationProvider<DataComponentType<?>> DATA_COMPONENTS =
            RegistrationProvider.get(Registries.DATA_COMPONENT_TYPE, RiceToMeetYou.MODID);
    //?} else {
    /*// 1.20.1 はレジストリが無く、同名の NBT キーへ直接書くため登録は不要。
    *///?}

    public static final ComponentKey<QualityData> QUALITY = ComponentKey.of(
            RiceToMeetYou.MODID + ":quality", QualityData.CODEC,
            //? if >=1.21 {
            DataComponentType.<QualityData>builder()
                    .persistent(QualityData.CODEC)
                    .networkSynchronized(QualityData.STREAM_CODEC)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<IngredientListData> INGREDIENTS = ComponentKey.of(
            RiceToMeetYou.MODID + ":ingredients", IngredientListData.CODEC,
            //? if >=1.21 {
            DataComponentType.<IngredientListData>builder()
                    .persistent(IngredientListData.CODEC)
                    .networkSynchronized(IngredientListData.STREAM_CODEC)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<FishSizeData> FISH_SIZE = ComponentKey.of(
            RiceToMeetYou.MODID + ":fish_size", FishSizeData.CODEC,
            //? if >=1.21 {
            DataComponentType.<FishSizeData>builder()
                    .persistent(FishSizeData.CODEC)
                    .networkSynchronized(FishSizeData.STREAM_CODEC)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<PoisonMark> POISON = ComponentKey.of(
            RiceToMeetYou.MODID + ":poison", PoisonMark.CODEC,
            //? if >=1.21 {
            DataComponentType.<PoisonMark>builder()
                    .persistent(PoisonMark.CODEC)
                    .networkSynchronized(PoisonMark.STREAM_CODEC)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Boolean> IKEJIME = ComponentKey.of(
            RiceToMeetYou.MODID + ":ikejime", Codec.BOOL,
            //? if >=1.21 {
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL))
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Boolean> LIVE_FISH = ComponentKey.of(
            RiceToMeetYou.MODID + ":live_fish", Codec.BOOL,
            //? if >=1.21 {
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL))
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Integer> PREP_STROKES = ComponentKey.of(
            RiceToMeetYou.MODID + ":prep_strokes", Codec.INT,
            //? if >=1.21 {
            DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<RamenOrderData> RAMEN_ORDER = ComponentKey.of(
            RiceToMeetYou.MODID + ":ramen_order", RamenOrderData.CODEC,
            //? if >=1.21 {
            DataComponentType.<RamenOrderData>builder()
                    .persistent(RamenOrderData.CODEC)
                    .networkSynchronized(RamenOrderData.STREAM_CODEC)
                    .build()
            //?} else {
            /*null
            *///?}
    );

    private ModDataComponents() {
    }

    public static void init() {
        //? if >=1.21 {
        DATA_COMPONENTS.register("quality", () -> QUALITY.type);
        DATA_COMPONENTS.register("ingredients", () -> INGREDIENTS.type);
        DATA_COMPONENTS.register("fish_size", () -> FISH_SIZE.type);
        DATA_COMPONENTS.register("poison", () -> POISON.type);
        DATA_COMPONENTS.register("ikejime", () -> IKEJIME.type);
        DATA_COMPONENTS.register("live_fish", () -> LIVE_FISH.type);
        DATA_COMPONENTS.register("prep_strokes", () -> PREP_STROKES.type);
        DATA_COMPONENTS.register("ramen_order", () -> RAMEN_ORDER.type);
        //?} else {
        /*// 1.20.1 はレジストリが無く、同名の NBT キーへ直接書くため登録は不要。
        *///?}
    }

    /** 1.21+ の DataComponentType と同じ読み書きの口。1.20.1 は components 複合タグの同名キーを使う。 */
    public static <T> T get(ItemStack stack, ComponentKey<T> key) {
        //? if >=1.21 {
        return stack.get(key.type);
        //?} else {
        /*if (stack.isEmpty()) {
            return null;
        }
        CompoundTag root = stack.getTag();
        if (root == null) {
            return null;
        }
        CompoundTag components = root.getCompound("components");
        if (!components.contains(key.id)) {
            return null;
        }
        DataResult<T> parsed = key.codec.parse(NbtOps.INSTANCE, components.get(key.id));
        return parsed.result().orElse(null);
        *///?}
    }

    public static <T> void set(ItemStack stack, ComponentKey<T> key, T value) {
        //? if >=1.21 {
        stack.set(key.type, value);
        //?} else {
        /*if (stack.isEmpty()) {
            return;
        }
        if (value == null) {
            remove(stack, key);
            return;
        }
        DataResult<Tag> encoded = key.codec.encodeStart(NbtOps.INSTANCE, value);
        Tag tag = encoded.result().orElse(null);
        if (tag == null) {
            return;
        }
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag components = root.getCompound("components");
        components.put(key.id, tag);
        root.put("components", components);
        *///?}
    }

    public static <T> void remove(ItemStack stack, ComponentKey<T> key) {
        //? if >=1.21 {
        stack.remove(key.type);
        //?} else {
        /*CompoundTag root = stack.getTag();
        if (root == null) {
            return;
        }
        CompoundTag components = root.getCompound("components");
        components.remove(key.id);
        root.put("components", components);
        *///?}
    }

    public static <T> boolean has(ItemStack stack, ComponentKey<T> key) {
        //? if >=1.21 {
        return stack.has(key.type);
        //?} else {
        /*CompoundTag root = stack.getTag();
        return root != null && root.getCompound("components").contains(key.id);
        *///?}
    }

    public static <T> T getOrDefault(ItemStack stack, ComponentKey<T> key, T fallback) {
        //? if >=1.21 {
        return stack.getOrDefault(key.type, fallback);
        //?} else {
        /*T value = get(stack, key);
        return value == null ? fallback : value;
        *///?}
    }

    public static void setQuality(ItemStack stack, Quality quality) {
        set(stack, QUALITY, new QualityData(quality));
        QualityStyles.applyTo(stack, quality);
    }

    public static Quality getQuality(ItemStack stack) {
        QualityData data = get(stack, QUALITY);
        return data == null ? Quality.REGULAR : data.quality();
    }

    public static Quality peekQuality(ItemStack stack) {
        QualityData data = get(stack, QUALITY);
        return data == null ? null : data.quality();
    }

    public static java.util.List<Ingredient> getIngredients(ItemStack stack) {
        IngredientListData data = get(stack, INGREDIENTS);
        return data == null ? IngredientListData.DEFAULT.ingredients() : data.ingredients();
    }

    public static RamenOrderData getRamenOrder(ItemStack stack) {
        return get(stack, RAMEN_ORDER);
    }

    public static void setRamenOrder(ItemStack stack, RamenOrderData order) {
        if (order == null) {
            remove(stack, RAMEN_ORDER);
        } else {
            set(stack, RAMEN_ORDER, order);
        }
    }
}
