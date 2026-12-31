package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link DeviceBlockEntity#isActiveHeatState(BlockState)} across Create-style
 * {@code "blaze"} properties, {@code LIT} properties, and property-less heat sources.
 */
class HeatSourceBlazePropertyTest {

    private enum BlazeLevel implements StringRepresentable {
        NONE,
        SMOULDERING,
        FADING,
        KINDLED,
        SEETHING;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    private static final EnumProperty<BlazeLevel> BLAZE = EnumProperty.create("blaze", BlazeLevel.class);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        ((net.minecraft.core.MappedRegistry<Block>) BuiltInRegistries.BLOCK)
                .prepareTagReload(new net.minecraft.tags.TagLoader.LoadResult<>(
                        net.minecraft.core.registries.Registries.BLOCK,
                        Map.of(DeviceTags.HEAT_SOURCES, List.of(Blocks.MAGMA_BLOCK.builtInRegistryHolder()))))
                .apply();
        *///?} else {
        BuiltInRegistries.BLOCK.bindTags(Map.of(
                DeviceTags.HEAT_SOURCES,
                List.of(Blocks.MAGMA_BLOCK.builtInRegistryHolder())));
        //?}
    }

    @AfterAll
    static void resetTags() {
        //? if >=1.21.11 {
        /*((net.minecraft.core.MappedRegistry<Block>) BuiltInRegistries.BLOCK)
                .prepareTagReload(new net.minecraft.tags.TagLoader.LoadResult<>(
                        net.minecraft.core.registries.Registries.BLOCK, Map.of()))
                .apply();
        *///?} else {
        BuiltInRegistries.BLOCK.resetTags();
        //?}
    }

    @Test
    void blazePropertyHeatsOnlyForFadingKindledAndSeething() {
        StateDefinition<Block, BlockState> definition = new StateDefinition.Builder<Block, BlockState>(Blocks.MAGMA_BLOCK)
                .add(BLAZE)
                .create(Block::defaultBlockState, BlockState::new);
        BlockState base = definition.any();

        assertFalse(DeviceBlockEntity.isActiveHeatState(base.setValue(BLAZE, BlazeLevel.NONE)));
        assertFalse(DeviceBlockEntity.isActiveHeatState(base.setValue(BLAZE, BlazeLevel.SMOULDERING)));
        assertTrue(DeviceBlockEntity.isActiveHeatState(base.setValue(BLAZE, BlazeLevel.FADING)));
        assertTrue(DeviceBlockEntity.isActiveHeatState(base.setValue(BLAZE, BlazeLevel.KINDLED)));
        assertTrue(DeviceBlockEntity.isActiveHeatState(base.setValue(BLAZE, BlazeLevel.SEETHING)));
    }

    @Test
    void litPropertyControlsNonBlazeHeatSources() {
        StateDefinition<Block, BlockState> definition = new StateDefinition.Builder<Block, BlockState>(Blocks.MAGMA_BLOCK)
                .add(BlockStateProperties.LIT)
                .create(Block::defaultBlockState, BlockState::new);
        BlockState base = definition.any();

        assertFalse(DeviceBlockEntity.isActiveHeatState(base.setValue(BlockStateProperties.LIT, false)));
        assertTrue(DeviceBlockEntity.isActiveHeatState(base.setValue(BlockStateProperties.LIT, true)));
    }

    @Test
    void propertylessHeatSourceIsAlwaysActive() {
        assertTrue(DeviceBlockEntity.isActiveHeatState(Blocks.MAGMA_BLOCK.defaultBlockState()));
    }

    @Test
    void nonHeatSourceIsNeverActiveEvenWhenBlazeOrLit() {
        StateDefinition<Block, BlockState> definition = new StateDefinition.Builder<Block, BlockState>(Blocks.STONE)
                .add(BLAZE)
                .create(Block::defaultBlockState, BlockState::new);
        assertFalse(DeviceBlockEntity.isActiveHeatState(definition.any().setValue(BLAZE, BlazeLevel.KINDLED)));
        assertFalse(DeviceBlockEntity.isActiveHeatState(Blocks.STONE.defaultBlockState()));
        assertFalse(DeviceBlockEntity.isActiveHeatState(null));
    }
}
