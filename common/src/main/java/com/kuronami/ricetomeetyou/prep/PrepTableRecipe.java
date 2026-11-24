package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.Ingredients;
import com.kuronami.ricetomeetyou.RecipeStackCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
//? if >=1.21.11 {
/*import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
*///?}
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 調理台で「材料を置いて道具（または素手）で右クリックする」工程をデータで表すレシピ型。
 * 入力・道具タグ・回数・結果を持つ。回数は台の上の材料のデータ成分に記録する。
 */
public final class PrepTableRecipe implements Recipe<CraftingInput> {

    //? if >=1.21.11 {
    /*public static final Identifier TYPE_ID =
    *///?} else {
    public static final ResourceLocation TYPE_ID =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "prep_table");
            *///?} else {
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "prep_table");
            //?}

    private final Ingredient input;
    //? if >=1.21.11 {
    /*private final Identifier tool;
    *///?} else {
    private final ResourceLocation tool;
    //?}
    private final Ingredient second;
    private final int strokes;
    private final ItemStack result;
    private final ItemStack byproduct;
    private final RecipeType<PrepTableRecipe> type;
    private final RecipeSerializer<?> serializer;

    public PrepTableRecipe(RecipeType<PrepTableRecipe> type, RecipeSerializer<?> serializer,
                           //? if >=1.21.11 {
                           /*Ingredient input, Identifier tool, Ingredient second,
                           *///?} else {
                           Ingredient input, ResourceLocation tool, Ingredient second,
                           //?}
                           int strokes, ItemStack result) {
        this(type, serializer, input, tool, second, strokes, result, ItemStack.EMPTY);
    }

    public PrepTableRecipe(RecipeType<PrepTableRecipe> type, RecipeSerializer<?> serializer,
                           //? if >=1.21.11 {
                           /*Ingredient input, Identifier tool, Ingredient second,
                           *///?} else {
                           Ingredient input, ResourceLocation tool, Ingredient second,
                           //?}
                           int strokes, ItemStack result, ItemStack byproduct) {
        this.type = type;
        this.serializer = serializer;
        this.input = input == null ? Ingredients.empty() : input;
        this.tool = tool;
        this.second = second == null ? Ingredients.empty() : second;
        this.strokes = Math.max(1, strokes);
        this.result = result;
        this.byproduct = byproduct == null ? ItemStack.EMPTY : byproduct;
    }

    public Ingredient input() {
        return this.input;
    }

    //? if >=1.21.11 {
    /*public Identifier tool() {
    *///?} else {
    public ResourceLocation tool() {
    //?}
        return this.tool;
    }

    public TagKey<Item> toolTag() {
        return this.tool == null ? null : TagKey.create(Registries.ITEM, this.tool);
    }

    public boolean needsTool() {
        return this.tool != null;
    }

    public Ingredient second() {
        return this.second;
    }

    public boolean needsSecond() {
        return !this.second.isEmpty();
    }

    public int strokes() {
        return this.strokes;
    }

    public ItemStack result() {
        return this.result;
    }

    public ItemStack byproduct() {
        return this.byproduct;
    }

    public boolean matchesInput(ItemStack stack) {
        return !stack.isEmpty() && this.input.test(stack);
    }

    public boolean matchesSecond(ItemStack stack) {
        return this.second.isEmpty() ? stack.isEmpty() : this.second.test(stack);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.size() < 1) {
            return false;
        }
        return this.input.test(input.getItem(0))
                && (this.second.isEmpty() || (input.size() >= 2 && this.second.test(input.getItem(1))));
    }

    //? if >=1.21.11 {
    /*@Override
    public ItemStack assemble(CraftingInput input) {
        return RecipeStackCodec.materialize(this.result);
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.input);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
    *///?} else {
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return RecipeStackCodec.materialize(this.result);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }
    //?}

    //? if >=1.21.11 {
    /*private static RecipeSerializer<PrepTableRecipe> registeredSerializer;

    static void registerSerializer(RecipeSerializer<PrepTableRecipe> serializer) {
        registeredSerializer = serializer;
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return registeredSerializer;
    }

    @Override
    public RecipeType<? extends Recipe<CraftingInput>> getType() {
        return this.type;
    }
    *///?} else {
    @Override
    public RecipeSerializer<?> getSerializer() {
        return this.serializer;
    }

    @Override
    public RecipeType<?> getType() {
        return this.type;
    }
    //?}

    //? if >=1.21.11 {
    /*public static RecipeSerializer<PrepTableRecipe> createSerializer(RecipeType<PrepTableRecipe> type) {
        Serializer helper = new Serializer(type);
        RecipeSerializer<PrepTableRecipe> serializer =
                new RecipeSerializer<>(helper.codec(), helper.streamCodec());
        registerSerializer(serializer);
        return serializer;
    }
    *///?}

    public static final class Serializer
            //? if >=1.21.11 {
            /* {
            *///?} else {
            implements RecipeSerializer<PrepTableRecipe> {
            //?}

        private static final StreamCodec<RegistryFriendlyByteBuf, List<Ingredient>> EMPTY_SECOND_STREAM =
                new StreamCodec<>() {
                    @Override
                    public List<Ingredient> decode(RegistryFriendlyByteBuf buf) {
                        int count = buf.readVarInt();
                        List<Ingredient> ingredients = new ArrayList<>();
                        for (int i = 0; i < count; i++) {
                            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
                        }
                        return ingredients;
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf buf, List<Ingredient> ingredients) {
                        buf.writeVarInt(ingredients.size());
                        for (Ingredient ingredient : ingredients) {
                            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
                        }
                    }
                };

        //? if >=1.21.11 {
        /*private static final Identifier NO_TOOL =
        *///?} else {
        private static final ResourceLocation NO_TOOL =
        //?}
                //? if >=1.21.11 {
                /*Identifier.fromNamespaceAndPath("minecraft", "empty");
                *///?} else {
                ResourceLocation.fromNamespaceAndPath("minecraft", "empty");
                //?}

        //? if >=1.21.11 {
        /*private static final StreamCodec<RegistryFriendlyByteBuf, Identifier> TOOL_STREAM =
        *///?} else {
        private static final StreamCodec<RegistryFriendlyByteBuf, ResourceLocation> TOOL_STREAM =
        //?}
                new StreamCodec<>() {
                    @Override
                    //? if >=1.21.11 {
                    /*public Identifier decode(RegistryFriendlyByteBuf buf) {
                    *///?} else {
                    public ResourceLocation decode(RegistryFriendlyByteBuf buf) {
                    //?}
                        //? if >=1.21.11 {
                        /*return buf.readIdentifier();
                        *///?} else {
                        return buf.readResourceLocation();
                        //?}
                    }

                    @Override
                    //? if >=1.21.11 {
                    /*public void encode(RegistryFriendlyByteBuf buf, Identifier value) {
                    *///?} else {
                    public void encode(RegistryFriendlyByteBuf buf, ResourceLocation value) {
                    //?}
                        //? if >=1.21.11 {
                        /*buf.writeIdentifier(value);
                        *///?} else {
                        buf.writeResourceLocation(value);
                        //?}
                    }
                };

        private final RecipeType<PrepTableRecipe> type;
        private final MapCodec<PrepTableRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, PrepTableRecipe> streamCodec;

        public Serializer(RecipeType<PrepTableRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC.fieldOf("input").forGetter(PrepTableRecipe::input),
                    //? if >=1.21.11 {
                    /*Identifier.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    *///?} else {
                    ResourceLocation.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    //?}
                            recipe.tool() == null ? java.util.Optional.empty() : java.util.Optional.of(recipe.tool())),
                    Ingredient.CODEC.optionalFieldOf("second", Ingredients.empty()).forGetter(PrepTableRecipe::second),
                    Codec.INT.optionalFieldOf("strokes", 1).forGetter(PrepTableRecipe::strokes),
                    RecipeStackCodec.CODEC.fieldOf("result").forGetter(PrepTableRecipe::result),
                    RecipeStackCodec.CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY)
                            .forGetter(PrepTableRecipe::byproduct)
            ).apply(instance, (input, tool, second, strokes, result, byproduct) ->
                    //? if >=1.21.11 {
                    /*new PrepTableRecipe(type, registeredSerializer, input, tool.orElse(null), second, strokes, result, byproduct)
                    *///?} else {
                    new PrepTableRecipe(type, this, input, tool.orElse(null), second, strokes, result, byproduct)
                    //?}
                    ));
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, PrepTableRecipe::input,
                    TOOL_STREAM, recipe -> recipe.tool() == null ? NO_TOOL : recipe.tool(),
                    EMPTY_SECOND_STREAM, recipe -> List.of(recipe.second()),
                    ByteBufCodecs.VAR_INT, PrepTableRecipe::strokes,
                    ItemStack.STREAM_CODEC, PrepTableRecipe::result,
                    ItemStack.OPTIONAL_STREAM_CODEC, PrepTableRecipe::byproduct,
                    (input, tool, second, strokes, result, byproduct) ->
                            //? if >=1.21.11 {
                            /*new PrepTableRecipe(type, registeredSerializer, input,
                                    tool.equals(NO_TOOL) ? null : tool,
                                    second.isEmpty() ? Ingredients.empty() : second.get(0), strokes, result, byproduct)
                            *///?} else {
                            new PrepTableRecipe(type, this, input,
                                    tool.equals(NO_TOOL) ? null : tool,
                                    second.isEmpty() ? Ingredients.empty() : second.get(0), strokes, result, byproduct)
                            //?}
                            );
        }

        //? if <1.21.11 {
        @Override
        //?}
        public MapCodec<PrepTableRecipe> codec() {
            return this.codec;
        }

        //? if <1.21.11 {
        @Override
        //?}
        public StreamCodec<RegistryFriendlyByteBuf, PrepTableRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
