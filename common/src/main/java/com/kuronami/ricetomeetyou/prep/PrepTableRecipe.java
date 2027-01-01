package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.Ingredients;
import com.kuronami.ricetomeetyou.RecipeStackCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

//? if >=1.21 {
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.Container;
*///?}
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*// Container は上の else ブランチで import する。
*///?}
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
//? if >=1.21 {
public final class PrepTableRecipe implements Recipe<CraftingInput> {
//?} else {
/*public final class PrepTableRecipe implements Recipe<Container> {
*///?}

    //? if <1.21 {
    /*private net.minecraft.resources.ResourceLocation id = TYPE_ID;

    @Override
    public net.minecraft.resources.ResourceLocation getId() {
        return this.id;
    }

    void setId(net.minecraft.resources.ResourceLocation id) {
        this.id = id;
    }
    *///?}

    //? if >=1.21.11 {
    /*public static final Identifier TYPE_ID =
    *///?} else {
    public static final ResourceLocation TYPE_ID =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "prep_table");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "prep_table");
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

    //? if >=1.21 {
    public boolean matches(CraftingInput input, Level level) {
        if (input.size() < 1) {
            return false;
        }
        return this.input.test(input.getItem(0))
                && (this.second.isEmpty() || (input.size() >= 2 && this.second.test(input.getItem(1))));
    }
    //?} else {
    /*@Override
    public boolean matches(Container input, Level level) {
        if (input.getContainerSize() < 1) {
            return false;
        }
        return this.input.test(input.getItem(0))
                && (this.second.isEmpty() || (input.getContainerSize() >= 2 && this.second.test(input.getItem(1))));
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    public ItemStack assemble(CraftingInput input) {
        return RecipeStackCodec.materialize(this.result);
    }

    public boolean showNotification() {
        return true;
    }

    public String group() {
        return "";
    }

    public PlacementInfo placementInfo() {
        if (!this.second.isEmpty()) {
            return PlacementInfo.create(List.of(this.input, this.second));
        }
        return PlacementInfo.create(this.input);
    }

    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
    *///?} else {
    //? if >=1.21 {
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return RecipeStackCodec.materialize(this.result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public net.minecraft.core.NonNullList<Ingredient> getIngredients() {
        net.minecraft.core.NonNullList<Ingredient> list = net.minecraft.core.NonNullList.create();
        if (!this.input.isEmpty()) {
            list.add(this.input);
        }
        if (!this.second.isEmpty()) {
            list.add(this.second);
        }
        return list;
    }
    //?} else {
    /*@Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        return RecipeStackCodec.materialize(this.result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    public ItemStack getResultItem(RegistryAccess registries) {
        return this.result;
    }

    @Override
    public net.minecraft.core.NonNullList<Ingredient> getIngredients() {
        net.minecraft.core.NonNullList<Ingredient> list = net.minecraft.core.NonNullList.create();
        if (!this.input.isEmpty()) {
            list.add(this.input);
        }
        if (!this.second.isEmpty()) {
            list.add(this.second);
        }
        return list;
    }
    *///?}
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

    public RecipeType<? extends Recipe<CraftingInput>> getType() {
        return this.type;
    }
    *///?} else {
    public RecipeSerializer<?> getSerializer() {
        return this.serializer;
    }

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

        //? if >=1.21 {
        private static final StreamCodec<RegistryFriendlyByteBuf, List<Ingredient>> EMPTY_SECOND_STREAM =
                new StreamCodec<>() {
                    public List<Ingredient> decode(RegistryFriendlyByteBuf buf) {
                        int count = buf.readVarInt();
                        List<Ingredient> ingredients = new ArrayList<>();
                        for (int i = 0; i < count; i++) {
                            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
                        }
                        return ingredients;
                    }

                    public void encode(RegistryFriendlyByteBuf buf, List<Ingredient> ingredients) {
                        buf.writeVarInt(ingredients.size());
                        for (Ingredient ingredient : ingredients) {
                            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
                        }
                    }
                };
        //?} else {
        /*// 1.20.1 は fromNetwork/toNetwork で同じ値を読み書きする。
        *///?}

        //? if >=1.21.11 {
        /*private static final Identifier NO_TOOL =
        *///?} else {
        private static final ResourceLocation NO_TOOL =
        //?}
                //? if >=1.21.11 {
                /*Identifier.fromNamespaceAndPath("minecraft", "empty");
                *///?} else {
                com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "empty");
                //?}

        //? if >=1.21 {
        //? if >=1.21.11 {
        /*private static final StreamCodec<RegistryFriendlyByteBuf, Identifier> TOOL_STREAM =
        *///?} else {
        private static final StreamCodec<RegistryFriendlyByteBuf, ResourceLocation> TOOL_STREAM =
        //?}
                new StreamCodec<>() {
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
        //?} else {
        /*// 1.20.1 は fromNetwork/toNetwork で同じ値を読み書きする。
        *///?}

        private final RecipeType<PrepTableRecipe> type;
        private final MapCodec<PrepTableRecipe> codec;
        //? if >=1.21 {
        private final StreamCodec<RegistryFriendlyByteBuf, PrepTableRecipe> streamCodec;
        //?} else {
        /*// 1.20.1 は streamCodec を持たない。
        *///?}

        public Serializer(RecipeType<PrepTableRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    com.kuronami.ricetomeetyou.compat.IngredientCodecs.CODEC.fieldOf("input").forGetter(PrepTableRecipe::input),
                    //? if >=1.21.11 {
                    /*Identifier.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    *///?} else {
                    ResourceLocation.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    //?}
                            recipe.tool() == null ? java.util.Optional.empty() : java.util.Optional.of(recipe.tool())),
                    com.kuronami.ricetomeetyou.compat.IngredientCodecs.CODEC.optionalFieldOf("second", Ingredients.empty()).forGetter(PrepTableRecipe::second),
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
            //? if >=1.21 {
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, PrepTableRecipe::input,
                    TOOL_STREAM, recipe -> recipe.tool() == null ? NO_TOOL : recipe.tool(),
                    EMPTY_SECOND_STREAM, recipe -> recipe.second().isEmpty()
                        ? List.of() : List.of(recipe.second()),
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
            //?} else {
            /*// 1.20.1 は下の fromNetwork/toNetwork で同じ順に読み書きする。
            *///?}
        }

        //? if <1.21.11 {
        //?}
        public MapCodec<PrepTableRecipe> codec() {
            return this.codec;
        }

        //? if >=1.21 {
        //? if <1.21.11 {
        //?}
        public StreamCodec<RegistryFriendlyByteBuf, PrepTableRecipe> streamCodec() {
            return this.streamCodec;
        }
        //?} else {
        /*@Override
        public PrepTableRecipe fromJson(ResourceLocation id, JsonObject json) {
            PrepTableRecipe recipe = this.codec.codec().parse(JsonOps.INSTANCE, json).result()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid prep table recipe: " + id));
            recipe.setId(id);
            return recipe;
        }

        public PrepTableRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient input = Ingredient.fromNetwork(buf);
            boolean hasTool = buf.readBoolean();
            ResourceLocation tool = hasTool ? buf.readResourceLocation() : null;
            Ingredient second = Ingredient.fromNetwork(buf);
            int strokes = buf.readVarInt();
            ItemStack result = buf.readItem();
            ItemStack byproduct = buf.readItem();
            PrepTableRecipe recipe = new PrepTableRecipe(type, this, input, tool, second, strokes, result, byproduct);
            recipe.setId(id);
            return recipe;
        }

        public void toNetwork(FriendlyByteBuf buf, PrepTableRecipe recipe) {
            recipe.input().toNetwork(buf);
            buf.writeBoolean(recipe.tool() != null);
            if (recipe.tool() != null) {
                buf.writeResourceLocation(recipe.tool());
            }
            recipe.second().toNetwork(buf);
            buf.writeVarInt(recipe.strokes());
            buf.writeItem(recipe.result());
            buf.writeItem(recipe.byproduct());
        }
        *///?}
    }
}
