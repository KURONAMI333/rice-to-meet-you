package com.kuronami.ricetomeetyou.device;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class DeviceRecipe implements Recipe<CraftingInput> {

    public static final ResourceLocation DEFAULT_FLUID =
            ResourceLocation.fromNamespaceAndPath("minecraft", "water");

    private final RecipeType<DeviceRecipe> type;
    private final RecipeSerializer<?> serializer;
    private final Ingredient ingredient;
    private final Ingredient secondary;
    private final int water;
    private final ResourceLocation fluid;
    private final ItemStack result;
    private final int durationTicks;
    private final boolean requiresHandWork;
    private final boolean resultCarriesQuality;

    public DeviceRecipe(RecipeType<DeviceRecipe> type, RecipeSerializer<?> serializer,
                        Ingredient ingredient, Ingredient secondary, int water,
                        ItemStack result, int durationTicks,
                        boolean requiresHandWork, boolean resultCarriesQuality) {
        this(type, serializer, ingredient, secondary, water, DEFAULT_FLUID, result,
                durationTicks, requiresHandWork, resultCarriesQuality);
    }

    public DeviceRecipe(RecipeType<DeviceRecipe> type, RecipeSerializer<?> serializer,
                        Ingredient ingredient, Ingredient secondary, int water, ResourceLocation fluid,
                        ItemStack result, int durationTicks,
                        boolean requiresHandWork, boolean resultCarriesQuality) {
        this.type = type;
        this.serializer = serializer;
        this.ingredient = ingredient;
        this.secondary = secondary;
        this.water = Math.max(0, water);
        this.fluid = fluid == null ? DEFAULT_FLUID : fluid;
        this.result = result;
        this.durationTicks = Math.max(1, durationTicks);
        this.requiresHandWork = requiresHandWork;
        this.resultCarriesQuality = resultCarriesQuality;
    }

    public Ingredient ingredient() {
        return this.ingredient;
    }

    public Ingredient secondary() {
        return this.secondary;
    }

    public int water() {
        return this.water;
    }

    public ResourceLocation fluid() {
        return this.fluid;
    }

    public ItemStack result() {
        return this.result;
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

    private Serializer.FluidSpec fluidSpec() {
        return new Serializer.FluidSpec(this.water, this.fluid);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.size() < 1 || !this.ingredient.test(input.getItem(0))) {
            return false;
        }
        if (!this.secondary.isEmpty() && (input.size() < 2 || !this.secondary.test(input.getItem(1)))) {
            return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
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

    public static final class Serializer implements RecipeSerializer<DeviceRecipe> {

        private static final StreamCodec<RegistryFriendlyByteBuf, ResourceLocation> FLUID_STREAM =
                new StreamCodec<>() {
                    @Override
                    public ResourceLocation decode(RegistryFriendlyByteBuf buf) {
                        return buf.readResourceLocation();
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf buf, ResourceLocation value) {
                        buf.writeResourceLocation(value);
                    }
                };

        private record FluidSpec(int amount, ResourceLocation id) {
        }

        private static final StreamCodec<RegistryFriendlyByteBuf, FluidSpec> FLUID_SPEC_STREAM =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, FluidSpec::amount,
                        FLUID_STREAM, FluidSpec::id,
                        FluidSpec::new);

        private final RecipeType<DeviceRecipe> type;
        private final MapCodec<DeviceRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, DeviceRecipe> streamCodec;

        public Serializer(RecipeType<DeviceRecipe> type) {
            this.type = type;
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(DeviceRecipe::ingredient),
                    Ingredient.CODEC.optionalFieldOf("secondary", Ingredient.EMPTY)
                            .forGetter(DeviceRecipe::secondary),
                    Codec.INT.fieldOf("water").forGetter(DeviceRecipe::water),
                    ResourceLocation.CODEC.optionalFieldOf("fluid", DeviceRecipe.DEFAULT_FLUID)
                            .forGetter(DeviceRecipe::fluid),
                    ItemStack.CODEC.fieldOf("result").forGetter(DeviceRecipe::result),
                    Codec.INT.fieldOf("duration").forGetter(DeviceRecipe::durationTicks),
                    Codec.BOOL.optionalFieldOf("requires_hand_work", false)
                            .forGetter(DeviceRecipe::requiresHandWork),
                    Codec.BOOL.optionalFieldOf("result_carries_quality", false)
                            .forGetter(DeviceRecipe::resultCarriesQuality)
            ).apply(instance, (ingredient, secondary, water, fluid, result, duration, handWork, quality) ->
                    new DeviceRecipe(type, this, ingredient, secondary, water, fluid, result, duration,
                            handWork, quality)));
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, DeviceRecipe::ingredient,
                    Ingredient.CONTENTS_STREAM_CODEC, DeviceRecipe::secondary,
                    FLUID_SPEC_STREAM, DeviceRecipe::fluidSpec,
                    ItemStack.STREAM_CODEC, DeviceRecipe::result,
                    ByteBufCodecs.VAR_INT, DeviceRecipe::durationTicks,
                    ByteBufCodecs.VAR_INT, DeviceRecipe::flags,
                    (ingredient, secondary, fluidSpec, result, duration, flags) ->
                            new DeviceRecipe(type, this, ingredient, secondary,
                                    fluidSpec.amount(), fluidSpec.id(), result,
                                    duration, (flags & 1) != 0, (flags & 2) != 0));
        }

        @Override
        public MapCodec<DeviceRecipe> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DeviceRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
