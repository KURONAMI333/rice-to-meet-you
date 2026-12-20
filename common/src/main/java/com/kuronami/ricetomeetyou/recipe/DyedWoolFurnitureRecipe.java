package com.kuronami.ricetomeetyou.recipe;

import java.util.List;

import com.kuronami.ricetomeetyou.furniture.FurnitureColors;

//? if >=1.21 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//?} else {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
*///?}
//? if >=1.21 && <1.21.11 {
import net.minecraft.core.HolderLookup;
//?}
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
*///?}
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}
import net.minecraft.world.item.crafting.CraftingBookCategory;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?}
//? if >=1.21.11 {
/*import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
*///?}
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
//? if >=1.21 {
import net.minecraft.world.item.crafting.ShapedRecipePattern;
//?}
import net.minecraft.world.level.Level;

/**
 * 羊毛で作る家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）のクラフト。
 *
 * <p>形と材料はバニラの定形レシピ（{@link ShapedRecipe}）そのまま。グリッド上の羊毛がすべて同じ色の時だけ
 * 成立し、その色を完成品へ刻む（{@link FurnitureColors#setColor}）。{@code excluded_colors} に挙げた色の羊毛は
 * 成立させない（無地のれんが、同じ形の柄入りのれん=赤・青・桃と衝突しないように）。
 *
 * <p>バニラの定形レシピを継ぐので、JEI・EMI・レシピブックには定形レシピ（材料は羊毛タグ）として出る。
 */
public class DyedWoolFurnitureRecipe extends ShapedRecipe {

    public static final String NAME = "dyed_wool_furniture";

    private final List<DyeColor> excluded;
    //? if >=1.21.11 {
    /*private final ItemStackTemplate template;
    *///?}
    //? if >=1.21 {
    // 素のバニラ（NeoForm）では ShapedRecipe#pattern が非公開なので、シリアライザ用に自分でも持つ。
    private final ShapedRecipePattern shape;
    //?}

    //? if >=1.21.11 {
    /*public DyedWoolFurnitureRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
            ShapedRecipePattern pattern, ItemStackTemplate result, List<DyeColor> excluded) {
        super(commonInfo, bookInfo, pattern, result);
        this.shape = pattern;
        this.template = result;
        this.excluded = List.copyOf(excluded);
    }
    *///?} elif >=1.21 {
    public DyedWoolFurnitureRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
            ItemStack result, boolean showNotification, List<DyeColor> excluded) {
        super(group, category, pattern, result, showNotification);
        this.shape = pattern;
        this.excluded = List.copyOf(excluded);
    }
    //?} else {
    /*public DyedWoolFurnitureRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width,
            int height, NonNullList<Ingredient> ingredients, ItemStack result, boolean showNotification,
            List<DyeColor> excluded) {
        super(id, group, category, width, height, ingredients, result, showNotification);
        this.excluded = List.copyOf(excluded);
    }
    *///?}

    /** クラフトに使えない羊毛の色。 */
    public List<DyeColor> excludedColors() {
        return this.excluded;
    }

    //? if >=1.21 {
    @Override
    public boolean matches(CraftingInput input, Level level) {
        return super.matches(input, level) && FurnitureColors.uniformWoolColor(input.items(), this.excluded) != null;
    }

    private ItemStack dye(ItemStack stack, CraftingInput input) {
        DyeColor color = FurnitureColors.uniformWoolColor(input.items(), this.excluded);
        DyeColor defaultColor = FurnitureColors.defaultColor(stack.getItem());
        if (color != null && defaultColor != null) {
            FurnitureColors.setColor(stack, color, defaultColor);
        }
        return stack;
    }
    //?} else {
    /*@Override
    public boolean matches(CraftingContainer container, Level level) {
        return super.matches(container, level)
                && FurnitureColors.uniformWoolColor(container.getItems(), this.excluded) != null;
    }

    private ItemStack dye(ItemStack stack, CraftingContainer container) {
        DyeColor color = FurnitureColors.uniformWoolColor(container.getItems(), this.excluded);
        DyeColor defaultColor = FurnitureColors.defaultColor(stack.getItem());
        if (color != null && defaultColor != null) {
            FurnitureColors.setColor(stack, color, defaultColor);
        }
        return stack;
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    public ItemStack assemble(CraftingInput input) {
        return dye(super.assemble(input), input);
    }
    *///?} elif >=1.21 {
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return dye(super.assemble(input, registries), input);
    }
    //?} else {
    /*@Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registries) {
        return dye(super.assemble(container, registries), container);
    }
    *///?}

    //? if >=1.21.11 {
    /*// ShapedRecipe#getSerializer は RecipeSerializer<ShapedRecipe> を返す。RecipeSerializer は record で
    // 継げないため、型消去の上で自分のシリアライザ（読むのはこのクラスのインスタンスだけ）を返す。
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return (RecipeSerializer) SERIALIZER;
    }
    *///?} else {
    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
    //?}

    //? if >=1.21.11 {
    /*private static final MapCodec<DyedWoolFurnitureRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
                    CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.shape),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.template),
                    DyeColor.CODEC.listOf().optionalFieldOf("excluded_colors", List.of())
                            .forGetter(r -> r.excluded)
            ).apply(i, DyedWoolFurnitureRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, DyedWoolFurnitureRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
                    CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfo,
                    ShapedRecipePattern.STREAM_CODEC, r -> r.shape,
                    ItemStackTemplate.STREAM_CODEC, r -> r.template,
                    DyeColor.STREAM_CODEC.apply(ByteBufCodecs.list()), r -> r.excluded,
                    DyedWoolFurnitureRecipe::new);

    public static final RecipeSerializer<DyedWoolFurnitureRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    *///?} else {
    public static final RecipeSerializer<DyedWoolFurnitureRecipe> SERIALIZER = new Serializer();

    /** 定形レシピの JSON に {@code excluded_colors}（色名の配列、省略可）を足した形を読み書きする。 */
    public static final class Serializer implements RecipeSerializer<DyedWoolFurnitureRecipe> {

        //? if >=1.21 {
        private static final MapCodec<DyedWoolFurnitureRecipe> CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(
                        Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.getGroup()),
                        CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC)
                                .forGetter(r -> r.category()),
                        ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.shape),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.getResultItem(null)),
                        Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.showNotification()),
                        DyeColor.CODEC.listOf().optionalFieldOf("excluded_colors", List.of())
                                .forGetter(r -> r.excluded)
                ).apply(i, DyedWoolFurnitureRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, DyedWoolFurnitureRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<DyedWoolFurnitureRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DyedWoolFurnitureRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static DyedWoolFurnitureRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            String group = buf.readUtf();
            CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
            ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
            ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
            boolean showNotification = buf.readBoolean();
            int count = buf.readVarInt();
            List<DyeColor> excluded = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                excluded.add(buf.readEnum(DyeColor.class));
            }
            return new DyedWoolFurnitureRecipe(group, category, pattern, result, showNotification, excluded);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buf, DyedWoolFurnitureRecipe recipe) {
            buf.writeUtf(recipe.getGroup());
            buf.writeEnum(recipe.category());
            ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.shape);
            ItemStack.STREAM_CODEC.encode(buf, recipe.getResultItem(null));
            buf.writeBoolean(recipe.showNotification());
            buf.writeVarInt(recipe.excluded.size());
            for (DyeColor color : recipe.excluded) {
                buf.writeEnum(color);
            }
        }
        //?} else {
        /*private static DyedWoolFurnitureRecipe of(ShapedRecipe base, List<DyeColor> excluded) {
            return new DyedWoolFurnitureRecipe(base.getId(), base.getGroup(), base.category(), base.getWidth(),
                    base.getHeight(), base.getIngredients(), base.getResultItem(null), base.showNotification(),
                    excluded);
        }

        @Override
        public DyedWoolFurnitureRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapedRecipe base = SHAPED_RECIPE.fromJson(id, json);
            List<DyeColor> excluded = new java.util.ArrayList<>();
            if (json.has("excluded_colors")) {
                JsonArray array = json.getAsJsonArray("excluded_colors");
                for (JsonElement element : array) {
                    DyeColor color = DyeColor.byName(element.getAsString(), null);
                    if (color == null) {
                        throw new com.google.gson.JsonSyntaxException(
                                "Unknown excluded color '" + element.getAsString() + "' in recipe " + id);
                    }
                    excluded.add(color);
                }
            }
            return of(base, excluded);
        }

        @Override
        public DyedWoolFurnitureRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            ShapedRecipe base = SHAPED_RECIPE.fromNetwork(id, buf);
            int count = buf.readVarInt();
            List<DyeColor> excluded = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                excluded.add(buf.readEnum(DyeColor.class));
            }
            return of(base, excluded);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, DyedWoolFurnitureRecipe recipe) {
            SHAPED_RECIPE.toNetwork(buf, recipe);
            buf.writeVarInt(recipe.excluded.size());
            for (DyeColor color : recipe.excluded) {
                buf.writeEnum(color);
            }
        }
        *///?}
    }
    //?}
}
