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
            QualityData.STREAM_CODEC
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<IngredientListData> INGREDIENTS = ComponentKey.of(
            RiceToMeetYou.MODID + ":ingredients", IngredientListData.CODEC,
            //? if >=1.21 {
            IngredientListData.STREAM_CODEC
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<FishSizeData> FISH_SIZE = ComponentKey.of(
            RiceToMeetYou.MODID + ":fish_size", FishSizeData.CODEC,
            //? if >=1.21 {
            FishSizeData.STREAM_CODEC
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<PoisonMark> POISON = ComponentKey.of(
            RiceToMeetYou.MODID + ":poison", PoisonMark.CODEC,
            //? if >=1.21 {
            PoisonMark.STREAM_CODEC
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Boolean> IKEJIME = ComponentKey.of(
            RiceToMeetYou.MODID + ":ikejime", Codec.BOOL,
            //? if >=1.21 {
            ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL)
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Boolean> LIVE_FISH = ComponentKey.of(
            RiceToMeetYou.MODID + ":live_fish", Codec.BOOL,
            //? if >=1.21 {
            ByteBufCodecs.fromCodecWithRegistries(Codec.BOOL)
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<Integer> PREP_STROKES = ComponentKey.of(
            RiceToMeetYou.MODID + ":prep_strokes", Codec.INT,
            //? if >=1.21 {
            ByteBufCodecs.VAR_INT
            //?} else {
            /*null
            *///?}
    );

    public static final ComponentKey<RamenOrderData> RAMEN_ORDER = ComponentKey.of(
            RiceToMeetYou.MODID + ":ramen_order", RamenOrderData.CODEC,
            //? if >=1.21 {
            RamenOrderData.STREAM_CODEC
            //?} else {
            /*null
            *///?}
    );

    /** 染め直せる家具アイテムの色（DyeColor の serializedName）。既定色のアイテムは持たない。 */
    public static final ComponentKey<String> FURNITURE_COLOR = ComponentKey.of(
            RiceToMeetYou.MODID + ":furniture_color", Codec.STRING,
            //? if >=1.21 {
            ByteBufCodecs.STRING_UTF8
            //?} else {
            /*null
            *///?}
    );

    /** 主要 5 器の見た目バリエーション（VesselStyle の serializedName）。DEFAULT 時は持たない。 */
    public static final ComponentKey<String> VESSEL_STYLE = ComponentKey.of(
            RiceToMeetYou.MODID + ":vessel_style", Codec.STRING,
            //? if >=1.21 {
            ByteBufCodecs.STRING_UTF8
            //?} else {
            /*null
            *///?}
    );

    private ModDataComponents() {
    }

    public static void init() {
        //? if >=1.21 {
        DATA_COMPONENTS.register("quality", () -> QUALITY);
        DATA_COMPONENTS.register("ingredients", () -> INGREDIENTS);
        DATA_COMPONENTS.register("fish_size", () -> FISH_SIZE);
        DATA_COMPONENTS.register("poison", () -> POISON);
        DATA_COMPONENTS.register("ikejime", () -> IKEJIME);
        DATA_COMPONENTS.register("live_fish", () -> LIVE_FISH);
        DATA_COMPONENTS.register("prep_strokes", () -> PREP_STROKES);
        DATA_COMPONENTS.register("ramen_order", () -> RAMEN_ORDER);
        DATA_COMPONENTS.register("furniture_color", () -> FURNITURE_COLOR);
        DATA_COMPONENTS.register("vessel_style", () -> VESSEL_STYLE);
        //?} else {
        /*// 1.20.1 はレジストリが無く、同名の NBT キーへ直接書くため登録は不要。
        *///?}
    }

    /** 1.21+ の DataComponentType と同じ読み書きの口。1.20.1 は components 複合タグの同名キーを使う。 */
    public static <T> T get(ItemStack stack, ComponentKey<T> key) {
        //? if >=1.21 {
        return stack.get(key);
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
        stack.set(key, value);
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
        stack.remove(key);
        //?} else {
        /*CompoundTag root = stack.getTag();
        if (root == null) {
            return;
        }
        CompoundTag components = root.getCompound("components");
        if (!components.contains(key.id)) {
            return;
        }
        components.remove(key.id);
        if (components.isEmpty()) {
            root.remove("components");
            if (root.isEmpty()) {
                stack.setTag(null);
            }
        } else {
            root.put("components", components);
        }
        *///?}
    }

    public static <T> boolean has(ItemStack stack, ComponentKey<T> key) {
        //? if >=1.21 {
        return stack.has(key);
        //?} else {
        /*CompoundTag root = stack.getTag();
        return root != null && root.getCompound("components").contains(key.id);
        *///?}
    }

    public static <T> T getOrDefault(ItemStack stack, ComponentKey<T> key, T fallback) {
        //? if >=1.21 {
        return stack.getOrDefault(key, fallback);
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
