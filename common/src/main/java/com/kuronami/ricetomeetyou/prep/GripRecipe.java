package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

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
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** 握る型の料理をデータで表すレシピ型。出来はスキルチェックと、部品の出来（任意）から付く。 */
public final class GripRecipe implements Recipe<CraftingInput> {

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
        this.input = input == null ? Ingredient.EMPTY : input;
        this.second = second == null ? Ingredient.EMPTY : second;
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
        if (!this.input.test(material)) {
            return false;
        }
        if (material.getCount() < this.materialCount) {
            return false;
        }
        return this.second.isEmpty() ? second.isEmpty() : this.second.test(second);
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

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return this.serializer;
    }

    @Override
    public RecipeType<?> getType() {
        return this.type;
    }

    public static final class Serializer implements RecipeSerializer<GripRecipe> {

        private final RecipeType<GripRecipe> type;
        private final MapCodec<GripRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, GripRecipe> streamCodec;

        public Serializer(RecipeType<GripRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC.fieldOf("input").forGetter(GripRecipe::input),
                    Ingredient.CODEC.optionalFieldOf("second", Ingredient.EMPTY).forGetter(GripRecipe::second),
                    Codec.INT.optionalFieldOf("material_count", 1).forGetter(GripRecipe::materialCount),
                    ItemStack.CODEC.fieldOf("result").forGetter(GripRecipe::result),
                    Codec.BOOL.optionalFieldOf("part_quality", false).forGetter(GripRecipe::partQuality),
                    //? if >=1.21.11 {
                    /*Identifier.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    *///?} else {
                    ResourceLocation.CODEC.optionalFieldOf("tool").forGetter(recipe ->
                    //?}
                            recipe.tool() == null ? java.util.Optional.empty() : java.util.Optional.of(recipe.tool()))
            ).apply(instance, (input, second, count, result, partQuality, tool) ->
                    new GripRecipe(type, this, input, second, count, result, partQuality, tool.orElse(null))));
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, GripRecipe::input,
                    Ingredient.CONTENTS_STREAM_CODEC, GripRecipe::second,
                    ByteBufCodecs.VAR_INT, GripRecipe::materialCount,
                    ItemStack.STREAM_CODEC, GripRecipe::result,
                    ByteBufCodecs.BOOL, GripRecipe::partQuality,
                    //? if >=1.21.11 {
                    /*new StreamCodec<RegistryFriendlyByteBuf, Identifier>() {
                    *///?} else {
                    new StreamCodec<RegistryFriendlyByteBuf, ResourceLocation>() {
                    //?}
                        @Override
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
                            return id.equals(ResourceLocation.fromNamespaceAndPath("minecraft", "empty"))
                            //?}
                                    ? null : id;
                        }

                        @Override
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
                                    ? ResourceLocation.fromNamespaceAndPath("minecraft", "empty") : value);
                                    //?}
                        }
                    }, GripRecipe::tool,
                    (input, second, count, result, partQuality, tool) ->
                            new GripRecipe(type, this, input, second, count, result, partQuality, tool));
        }

        @Override
        public MapCodec<GripRecipe> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GripRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
