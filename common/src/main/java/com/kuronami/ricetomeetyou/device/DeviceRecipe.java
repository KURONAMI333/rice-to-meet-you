package com.kuronami.ricetomeetyou.device;

import java.util.ArrayList;
import java.util.List;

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
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*// Container は上の else ブランチで import する。
*///?}
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21.11 {
/*import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
*///?}
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

//? if >=1.21 {
public final class DeviceRecipe implements Recipe<CraftingInput> {
//?} else {
/*public final class DeviceRecipe implements Recipe<Container> {
*///?}

    //? if <1.21 {
    /*private net.minecraft.resources.ResourceLocation id =
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "device");

    @Override
    public net.minecraft.resources.ResourceLocation getId() {
        return this.id;
    }

    void setId(net.minecraft.resources.ResourceLocation id) {
        this.id = id;
    }
    *///?}

    private Boolean onlyItemIngredients;

    public static final int MAX_INGREDIENTS = 3;
    //? if >=1.21.11 {
    /*public static final Identifier DEFAULT_FLUID =
    *///?} else {
    public static final ResourceLocation DEFAULT_FLUID =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("minecraft", "water");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water");
            //?}

    private final RecipeType<DeviceRecipe> type;
    private final RecipeSerializer<?> serializer;
    private final List<Ingredient> ingredients;
    private final int water;
    //? if >=1.21.11 {
    /*private final Identifier fluid;
    *///?} else {
    private final ResourceLocation fluid;
    //?}
    private final ItemStack result;
    private final ItemStack poorResult;
    private final ItemStack byproduct;
    private final int durationTicks;
    private final boolean requiresHandWork;
    private final boolean resultCarriesQuality;

    public DeviceRecipe(RecipeType<DeviceRecipe> type, RecipeSerializer<?> serializer,
                        List<Ingredient> ingredients, int water, ItemStack result,
                        int durationTicks, boolean requiresHandWork, boolean resultCarriesQuality) {
        this(type, serializer, ingredients, water, DEFAULT_FLUID, result,
                durationTicks, requiresHandWork, resultCarriesQuality);
    }

    public DeviceRecipe(RecipeType<DeviceRecipe> type, RecipeSerializer<?> serializer,
                        //? if >=1.21.11 {
                        /*List<Ingredient> ingredients, int water, Identifier fluid,
                        *///?} else {
                        List<Ingredient> ingredients, int water, ResourceLocation fluid,
                        //?}
                        ItemStack result, int durationTicks,
                        boolean requiresHandWork, boolean resultCarriesQuality) {
        this(type, serializer, ingredients, water, fluid, result, ItemStack.EMPTY, ItemStack.EMPTY,
                durationTicks, requiresHandWork, resultCarriesQuality);
    }

    public DeviceRecipe(RecipeType<DeviceRecipe> type, RecipeSerializer<?> serializer,
                        //? if >=1.21.11 {
                        /*List<Ingredient> ingredients, int water, Identifier fluid,
                        *///?} else {
                        List<Ingredient> ingredients, int water, ResourceLocation fluid,
                        //?}
                        ItemStack result, ItemStack poorResult, ItemStack byproduct, int durationTicks,
                        boolean requiresHandWork, boolean resultCarriesQuality) {
        if (ingredients == null) {
            throw new IllegalArgumentException("device recipe has no ingredient list");
        }
        List<Ingredient> cleaned = new ArrayList<>();
        // Keep empty ingredients. A tag that resolves to nothing (a datapack emptied it) arrives on
        // the client as an empty ingredient; dropping it would make the recipe need fewer items and,
        // for a liquid-free recipe, throw while decoding the recipe sync and disconnect the player.
        // An empty ingredient matches no stack, so the recipe simply never completes.
        for (Ingredient ingredient : ingredients) {
            if (ingredient != null) {
                cleaned.add(ingredient);
            }
        }
        if (cleaned.size() > MAX_INGREDIENTS) {
            throw new IllegalArgumentException("device recipe has more than " + MAX_INGREDIENTS + " ingredients");
        }
        if (cleaned.isEmpty() && water < 1) {
            throw new IllegalArgumentException("device recipe has neither ingredients nor liquid");
        }
        this.type = type;
        this.serializer = serializer;
        this.ingredients = List.copyOf(cleaned);
        this.water = Math.max(0, water);
        this.fluid = fluid == null ? DEFAULT_FLUID : fluid;
        this.result = result;
        this.poorResult = poorResult == null ? ItemStack.EMPTY : poorResult;
        this.byproduct = byproduct == null ? ItemStack.EMPTY : byproduct;
        this.durationTicks = Math.max(1, durationTicks);
        this.requiresHandWork = requiresHandWork;
        this.resultCarriesQuality = resultCarriesQuality;
    }

    public List<Ingredient> ingredients() {
        return this.ingredients;
    }

    /** 材料がすべて1品だけを受け付けるか。タグ指定のレシピより先に選ぶために使う。器具の毎 tick から呼ばれるので一度だけ数える。 */
    public boolean usesOnlyItemIngredients() {
        if (this.onlyItemIngredients == null) {
            boolean only = true;
            for (Ingredient ingredient : this.ingredients) {
                //? if >=1.21.11 {
                /*if (ingredient.items().count() > 1) {
                *///?} else {
                if (ingredient.getItems().length > 1) {
                //?}
                    only = false;
                    break;
                }
            }
            this.onlyItemIngredients = only;
        }
        return this.onlyItemIngredients;
    }

    public int water() {
        return this.water;
    }

    //? if >=1.21.11 {
    /*public Identifier fluid() {
    *///?} else {
    public ResourceLocation fluid() {
    //?}
        return this.fluid;
    }

    public ItemStack result() {
        return this.result;
    }

    public ItemStack poorResult() {
        return this.poorResult;
    }

    public boolean hasPoorResult() {
        return !this.poorResult.isEmpty();
    }

    public ItemStack byproduct() {
        return this.byproduct;
    }

    public int durationTicks() {
        return this.durationTicks;
    }

    public boolean requiresHandWork() {
        return this.requiresHandWork;
    }

    public boolean resultCarriesQuality() {
        return this.resultCarriesQuality;
    }

    private int flags() {
        return (this.requiresHandWork ? 1 : 0) | (this.resultCarriesQuality ? 2 : 0);
    }

    //? if >=1.21 {
    private Serializer.FluidSpec fluidSpec() {
        return new Serializer.FluidSpec(this.water, this.fluid);
    }
    //?} else {
    /*// 1.20.1 は water / fluid をそのまま FriendlyByteBuf へ書く。
    *///?}

    //? if >=1.21 {
    public boolean matches(CraftingInput input, Level level) {
        List<ItemStack> available = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                available.add(stack);
            }
        }
        if (available.size() != this.ingredients.size()) {
            return false;
        }
        boolean[] used = new boolean[available.size()];
        for (Ingredient ingredient : this.ingredients) {
            int match = -1;
            for (int i = 0; i < available.size(); i++) {
                if (!used[i] && ingredient.test(available.get(i))) {
                    match = i;
                    break;
                }
            }
            if (match < 0) {
                return false;
            }
            used[match] = true;
        }
        return true;
    }
    //?} else {
    /*@Override
    public boolean matches(Container input, Level level) {
        List<ItemStack> available = new ArrayList<>();
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                available.add(stack);
            }
        }
        if (available.size() != this.ingredients.size()) {
            return false;
        }
        boolean[] used = new boolean[available.size()];
        for (Ingredient ingredient : this.ingredients) {
            int match = -1;
            for (int i = 0; i < available.size(); i++) {
                if (!used[i] && ingredient.test(available.get(i))) {
                    match = i;
                    break;
                }
            }
            if (match < 0) {
                return false;
            }
            used[match] = true;
        }
        return true;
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

    @SuppressWarnings("unchecked")
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return (RecipeSerializer<? extends Recipe<CraftingInput>>) this.serializer;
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
        return width >= 1 && height >= 1;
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
        return width >= 1 && height >= 1;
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
    /* public static RecipeSerializer<DeviceRecipe> createSerializer(RecipeType<DeviceRecipe> type) {
        Serializer helper = new Serializer(type);
        RecipeSerializer<DeviceRecipe> serializer = new RecipeSerializer<>(helper.codec(), helper.streamCodec());
        helper.setSerializer(serializer);
        return serializer;
    }
    *///?}

    public static final class Serializer
            //? if >=1.21.11 {
            /* {
            private RecipeSerializer<DeviceRecipe> serializer;

            void setSerializer(RecipeSerializer<DeviceRecipe> serializer) {
                this.serializer = serializer;
            }

            *///?} else {
            implements RecipeSerializer<DeviceRecipe> {
            //?}

        //? if >=1.21 {
        //? if >=1.21.11 {
        /*private static final StreamCodec<RegistryFriendlyByteBuf, Identifier> FLUID_STREAM =
        *///?} else {
        private static final StreamCodec<RegistryFriendlyByteBuf, ResourceLocation> FLUID_STREAM =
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

        private static final StreamCodec<RegistryFriendlyByteBuf, List<Ingredient>> INGREDIENTS_STREAM =
                new StreamCodec<>() {
                    public List<Ingredient> decode(RegistryFriendlyByteBuf buf) {
                        int count = buf.readVarInt();
                        if (count < 0 || count > MAX_INGREDIENTS) {
                            throw new IllegalArgumentException("invalid device ingredient count: " + count);
                        }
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

        //? if >=1.21.11 {
        /*private record FluidSpec(int amount, Identifier id) {
        *///?} else {
        private record FluidSpec(int amount, ResourceLocation id) {
        //?}
        }

        private record OutcomeSpec(ItemStack result, ItemStack poorResult, ItemStack byproduct) {
        }

        private static final StreamCodec<RegistryFriendlyByteBuf, OutcomeSpec> OUTCOME_STREAM =
                StreamCodec.composite(
                        ItemStack.STREAM_CODEC, OutcomeSpec::result,
                        // poor_result と byproduct は空でよい欄。空を送れる OPTIONAL で送る
                        // （STREAM_CODEC は空で例外になり、ログイン時のレシピ同期で切断される）。
                        ItemStack.OPTIONAL_STREAM_CODEC, OutcomeSpec::poorResult,
                        ItemStack.OPTIONAL_STREAM_CODEC, OutcomeSpec::byproduct,
                        OutcomeSpec::new);

        private static final StreamCodec<RegistryFriendlyByteBuf, FluidSpec> FLUID_SPEC_STREAM =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, FluidSpec::amount,
                        FLUID_STREAM, FluidSpec::id,
                        FluidSpec::new);
        //?} else {
        /*// 1.20.1 は下の fromNetwork/toNetwork で同じ順に読み書きする。
        *///?}

        private final RecipeType<DeviceRecipe> type;
        private final MapCodec<DeviceRecipe> codec;
        //? if >=1.21 {
        private final StreamCodec<RegistryFriendlyByteBuf, DeviceRecipe> streamCodec;
        //?} else {
        /*// 1.20.1 は streamCodec を持たない。
        *///?}

        public Serializer(RecipeType<DeviceRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    com.kuronami.ricetomeetyou.compat.IngredientCodecs.CODEC.listOf().fieldOf("ingredients").forGetter(DeviceRecipe::ingredients),
                    Codec.INT.fieldOf("water").forGetter(DeviceRecipe::water),
                    //? if >=1.21.11 {
                    /*Identifier.CODEC.optionalFieldOf("fluid", DeviceRecipe.DEFAULT_FLUID)
                    *///?} else {
                    ResourceLocation.CODEC.optionalFieldOf("fluid", DeviceRecipe.DEFAULT_FLUID)
                    //?}
                            .forGetter(DeviceRecipe::fluid),
                    RecipeStackCodec.CODEC.fieldOf("result").forGetter(DeviceRecipe::result),
                    RecipeStackCodec.CODEC.optionalFieldOf("poor_result", ItemStack.EMPTY)
                            .forGetter(DeviceRecipe::poorResult),
                    RecipeStackCodec.CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY)
                            .forGetter(DeviceRecipe::byproduct),
                    Codec.INT.fieldOf("duration").forGetter(DeviceRecipe::durationTicks),
                    Codec.BOOL.optionalFieldOf("requires_hand_work", false)
                            .forGetter(DeviceRecipe::requiresHandWork),
                    Codec.BOOL.optionalFieldOf("result_carries_quality", false)
                            .forGetter(DeviceRecipe::resultCarriesQuality)
            ).apply(instance, (ingredients, water, fluid, result, poorResult, byproduct,
                               duration, handWork, quality) ->
                    //? if >=1.21.11 {
                    /*new DeviceRecipe(type, this.serializer, ingredients, water, fluid, result, poorResult, byproduct,
                            duration, handWork, quality)
                    *///?} else {
                    new DeviceRecipe(type, this, ingredients, water, fluid, result, poorResult, byproduct,
                            duration, handWork, quality)
                    //?}
                    ));
            //? if >=1.21 {
            this.streamCodec = StreamCodec.composite(
                    INGREDIENTS_STREAM, DeviceRecipe::ingredients,
                    FLUID_SPEC_STREAM, DeviceRecipe::fluidSpec,
                    OUTCOME_STREAM, recipe -> new OutcomeSpec(recipe.result(), recipe.poorResult(),
                            recipe.byproduct()),
                    ByteBufCodecs.VAR_INT, DeviceRecipe::durationTicks,
                    ByteBufCodecs.VAR_INT, DeviceRecipe::flags,
                    (ingredients, fluidSpec, outcome, duration, flags) ->
                            //? if >=1.21.11 {
                            /*new DeviceRecipe(type, this.serializer, ingredients,
                                    fluidSpec.amount(), fluidSpec.id(), outcome.result(),
                                    outcome.poorResult(), outcome.byproduct(),
                                    duration, (flags & 1) != 0, (flags & 2) != 0)
                            *///?} else {
                            new DeviceRecipe(type, this, ingredients,
                                    fluidSpec.amount(), fluidSpec.id(), outcome.result(),
                                    outcome.poorResult(), outcome.byproduct(),
                                    duration, (flags & 1) != 0, (flags & 2) != 0)
                            //?}
                            );
            //?} else {
            /*// 1.20.1 は下の fromNetwork/toNetwork で同じ順に読み書きする。
            *///?}
        }

        //? if <1.21.11 {
        //?}
        public MapCodec<DeviceRecipe> codec() {
            return this.codec;
        }

        //? if >=1.21 {
        //? if <1.21.11 {
        //?}
        public StreamCodec<RegistryFriendlyByteBuf, DeviceRecipe> streamCodec() {
            return this.streamCodec;
        }
        //?} else {
        /*@Override
        public DeviceRecipe fromJson(ResourceLocation id, JsonObject json) {
            DeviceRecipe recipe = this.codec.codec().parse(JsonOps.INSTANCE, json).result()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid device recipe: " + id));
            recipe.setId(id);
            return recipe;
        }

        public DeviceRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            if (count < 0 || count > MAX_INGREDIENTS) {
                throw new IllegalArgumentException("invalid device ingredient count: " + count);
            }
            List<Ingredient> ingredients = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                ingredients.add(Ingredient.fromNetwork(buf));
            }
            int water = buf.readVarInt();
            ResourceLocation fluid = buf.readResourceLocation();
            ItemStack result = buf.readItem();
            ItemStack poorResult = buf.readItem();
            ItemStack byproduct = buf.readItem();
            int duration = buf.readVarInt();
            int flags = buf.readVarInt();
            DeviceRecipe recipe = new DeviceRecipe(type, this, ingredients, water, fluid, result, poorResult, byproduct,
                    duration, (flags & 1) != 0, (flags & 2) != 0);
            recipe.setId(id);
            return recipe;
        }

        public void toNetwork(FriendlyByteBuf buf, DeviceRecipe recipe) {
            buf.writeVarInt(recipe.ingredients().size());
            for (Ingredient ingredient : recipe.ingredients()) {
                ingredient.toNetwork(buf);
            }
            buf.writeVarInt(recipe.water());
            buf.writeResourceLocation(recipe.fluid());
            buf.writeItem(recipe.result());
            buf.writeItem(recipe.poorResult());
            buf.writeItem(recipe.byproduct());
            buf.writeVarInt(recipe.durationTicks());
            buf.writeVarInt(recipe.flags());
        }
        *///?}
    }
}
