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
//? if >=1.21.11 {
/*import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
*///?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*// Container は上の else ブランチで import する。
*///?}
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** 握る型の料理をデータで表すレシピ型。出来はスキルチェックと、部品の出来（任意）から付く。 */
//? if >=1.21 {
public final class GripRecipe implements Recipe<CraftingInput> {
//?} else {
/*public final class GripRecipe implements Recipe<Container> {
*///?}

    //? if <1.21 {
    /*private net.minecraft.resources.ResourceLocation id =
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "grip");

    @Override
    public net.minecraft.resources.ResourceLocation getId() {
        return this.id;
    }

    void setId(net.minecraft.resources.ResourceLocation id) {
        this.id = id;
    }
    *///?}

    private final Ingredient input;
    private final Ingredient second;
    private final int materialCount;
    private final ItemStack result;
    private final boolean partQuality;
    //? if >=1.21.11 {
    /*private final Identifier tool;
    *///?} else {
    private final ResourceLocation tool;
    //?}
    private final RecipeType<GripRecipe> type;
    private final RecipeSerializer<?> serializer;

    public GripRecipe(RecipeType<GripRecipe> type, RecipeSerializer<?> serializer, Ingredient input,
                      Ingredient second, int materialCount, ItemStack result, boolean partQuality) {
        this(type, serializer, input, second, materialCount, result, partQuality, null);
    }

    public GripRecipe(RecipeType<GripRecipe> type, RecipeSerializer<?> serializer, Ingredient input,
                      Ingredient second, int materialCount, ItemStack result, boolean partQuality,
                      //? if >=1.21.11 {
                      /*Identifier tool) {
                      *///?} else {
                      ResourceLocation tool) {
                      //?}
        this.type = type;
        this.serializer = serializer;
        this.input = input == null ? Ingredients.empty() : input;
        this.second = second == null ? Ingredients.empty() : second;
        this.materialCount = Math.max(1, materialCount);
        this.result = result;
        this.partQuality = partQuality;
        this.tool = tool;
    }

    public Ingredient input() {
        return this.input;
    }

    public Ingredient second() {
        return this.second;
    }

    public int materialCount() {
        return this.materialCount;
    }

    public ItemStack result() {
        return this.result;
    }

    public boolean partQuality() {
        return this.partQuality;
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

    public boolean matches(ItemStack material, ItemStack second) {
        if (this.second.isEmpty()) {
            return second.isEmpty()
                    && this.input.test(material)
                    && material.getCount() >= this.materialCount;
        }
        boolean direct = this.input.test(material)
                && material.getCount() >= this.materialCount
                && this.second.test(second);
        if (direct) {
            return true;
        }
        return this.materialCount == 1
                && this.input.test(second)
                && this.second.test(material);
    }

    public boolean matches(ItemStack material, ItemStack second, ItemStack held, ItemStack tableTool) {
        if (!matches(material, second)) {
            return false;
        }
        if (!needsTool()) {
            return true;
        }
        var tag = toolTag();
        return (!held.isEmpty() && held.is(tag)) || (!tableTool.isEmpty() && tableTool.is(tag));
    }

    //? if >=1.21 {
    public boolean matches(CraftingInput input, Level level) {
        return false;
    }
    //?} else {
    /*@Override
    public boolean matches(Container input, Level level) {
        return false;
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
        return PlacementInfo.NOT_PLACEABLE;
    }

    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return registeredSerializer;
    }

    public RecipeType<? extends Recipe<CraftingInput>> getType() {
        return this.type;
    }
    *///?} else {
    //? if >=1.21 {
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return RecipeStackCodec.materialize(this.result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }
    //?} else {
    /*@Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        return RecipeStackCodec.materialize(this.result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    public ItemStack getResultItem(RegistryAccess registries) {
        return this.result;
    }
    *///?}

    public RecipeSerializer<?> getSerializer() {
        return this.serializer;
    }

    public RecipeType<?> getType() {
        return this.type;
    }
    //?}

    //? if >=1.21.11 {
    /*private static RecipeSerializer<GripRecipe> registeredSerializer;

    static void registerSerializer(RecipeSerializer<GripRecipe> serializer) {
        registeredSerializer = serializer;
    }

    public static RecipeSerializer<GripRecipe> createSerializer(RecipeType<GripRecipe> type) {
        Serializer helper = new Serializer(type);
        RecipeSerializer<GripRecipe> serializer = new RecipeSerializer<>(helper.codec(), helper.streamCodec());
        registerSerializer(serializer);
        return serializer;
    }
    *///?}

    public static final class Serializer
            //? if >=1.21.11 {
            /* {
            *///?} else {
            implements RecipeSerializer<GripRecipe> {
            //?}

        private final RecipeType<GripRecipe> type;
        private final MapCodec<GripRecipe> codec;
        //? if >=1.21 {
        private final StreamCodec<RegistryFriendlyByteBuf, GripRecipe> streamCodec;
        //?} else {
        /*// 1.20.1 は streamCodec を持たない。
        *///?}

        public Serializer(RecipeType<GripRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    com.kuronami.ricetomeetyou.compat.IngredientCodecs.CODEC.fieldOf("input").forGetter(GripRecipe::input),
                    com.kuronami.ricetomeetyou.compat.IngredientCodecs.CODEC.optionalFieldOf("second", Ingredients.empty()).forGetter(GripRecipe::second),
                    Codec.INT.optionalFieldOf("material_count", 1).forGetter(GripRecipe::materialCount),
                    RecipeStackCodec.CODEC.fieldOf("result").forGetter(GripRecipe::result),
                    Codec.BOOL.optionalFieldOf("part_quality", false).forGetter(GripRecipe::partQuality),
                    //? if >=1.21.11 {
                    /*Identifier.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    *///?} else {
                    ResourceLocation.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    //?}
                            recipe.tool() == null ? java.util.Optional.empty() : java.util.Optional.of(recipe.tool()))
            ).apply(instance, (input, second, count, result, partQuality, tool) ->
                    //? if >=1.21.11 {
                    /*new GripRecipe(type, registeredSerializer, input, second, count, result, partQuality, tool.orElse(null))
                    *///?} else {
                    new GripRecipe(type, this, input, second, count, result, partQuality, tool.orElse(null))
                    //?}
                    ));
            //? if >=1.21 {
            this.streamCodec = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, GripRecipe::input,
                //? if >=1.21.11 {
                /*Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC,
                        recipe -> recipe.second().isEmpty() ? java.util.Optional.empty()
                                : java.util.Optional.of(recipe.second()),
                *///?} else {
                Ingredient.CONTENTS_STREAM_CODEC, GripRecipe::second,
                //?}
                ByteBufCodecs.VAR_INT, GripRecipe::materialCount,
                    ItemStack.STREAM_CODEC, GripRecipe::result,
                    ByteBufCodecs.BOOL, GripRecipe::partQuality,
                    //? if >=1.21.11 {
                    /*new StreamCodec<RegistryFriendlyByteBuf, Identifier>() {
                    *///?} else {
                    new StreamCodec<RegistryFriendlyByteBuf, ResourceLocation>() {
                    //?}
                        //? if >=1.21.11 {
                        /*public Identifier decode(RegistryFriendlyByteBuf buf) {
                        *///?} else {
                        public ResourceLocation decode(RegistryFriendlyByteBuf buf) {
                        //?}
                            //? if >=1.21.11 {
                            /*Identifier id = buf.readIdentifier();
                            *///?} else {
                            ResourceLocation id = buf.readResourceLocation();
                            //?}
                            //? if >=1.21.11 {
                            /*return id.equals(Identifier.fromNamespaceAndPath("minecraft", "empty"))
                            *///?} else {
                            return id.equals(com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "empty"))
                            //?}
                                    ? null : id;
                        }

                        //? if >=1.21.11 {
                        /*public void encode(RegistryFriendlyByteBuf buf, Identifier value) {
                        *///?} else {
                        public void encode(RegistryFriendlyByteBuf buf, ResourceLocation value) {
                        //?}
                            //? if >=1.21.11 {
                            /*buf.writeIdentifier(value == null
                            *///?} else {
                            buf.writeResourceLocation(value == null
                            //?}
                                    //? if >=1.21.11 {
                                    /* ? Identifier.fromNamespaceAndPath("minecraft", "empty") : value);
                                    *///?} else {
                                    ? com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "empty") : value);
                                    //?}
                        }
                    }, GripRecipe::tool,
                    (input, second, count, result, partQuality, tool) ->
                            //? if >=1.21.11 {
                            /*new GripRecipe(type, registeredSerializer, input,
                                    second.orElseGet(com.kuronami.ricetomeetyou.Ingredients::empty),
                                    count, result, partQuality, tool)
                            *///?} else {
                            new GripRecipe(type, this, input, second, count, result, partQuality, tool)
                            //?}
                            );
            //?} else {
            /*// 1.20.1 は下の fromNetwork/toNetwork で同じ順に読み書きする。
            *///?}
        }

        //? if <1.21.11 {
        //?}
        public MapCodec<GripRecipe> codec() {
            return this.codec;
        }

        //? if >=1.21 {
        //? if <1.21.11 {
        //?}
        public StreamCodec<RegistryFriendlyByteBuf, GripRecipe> streamCodec() {
            return this.streamCodec;
        }
        //?} else {
        /*@Override
        public GripRecipe fromJson(ResourceLocation id, JsonObject json) {
            GripRecipe recipe = this.codec.codec().parse(JsonOps.INSTANCE, json).result()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid grip recipe: " + id));
            recipe.setId(id);
            return recipe;
        }

        public GripRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient input = Ingredient.fromNetwork(buf);
            Ingredient second = Ingredient.fromNetwork(buf);
            int count = buf.readVarInt();
            ItemStack result = buf.readItem();
            boolean partQuality = buf.readBoolean();
            boolean hasTool = buf.readBoolean();
            ResourceLocation tool = hasTool ? buf.readResourceLocation() : null;
            GripRecipe recipe = new GripRecipe(type, this, input, second, count, result, partQuality, tool);
            recipe.setId(id);
            return recipe;
        }

        public void toNetwork(FriendlyByteBuf buf, GripRecipe recipe) {
            recipe.input().toNetwork(buf);
            recipe.second().toNetwork(buf);
            buf.writeVarInt(recipe.materialCount());
            buf.writeItem(recipe.result());
            buf.writeBoolean(recipe.partQuality());
            buf.writeBoolean(recipe.tool() != null);
            if (recipe.tool() != null) {
                buf.writeResourceLocation(recipe.tool());
            }
        }
        *///?}
    }
}
