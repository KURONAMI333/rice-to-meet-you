package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
//? if >=26.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?} else {
import net.minecraft.world.level.block.SoundType;
//?}

/** 26.4 でブロックの音が BlockSoundSet の参照に変わり、版で型が異なる。使う定数だけを同じ名前で提供する。 */
public final class BlockSounds {

    //? if >=26.4 {
    /*public static final ResourceKey<BlockSoundSet> WOOD = BlockSoundSets.WOOD;
    public static final ResourceKey<BlockSoundSet> WOOL = BlockSoundSets.WOOL;
    public static final ResourceKey<BlockSoundSet> WET_GRASS = BlockSoundSets.WET_GRASS;
    public static final ResourceKey<BlockSoundSet> CROP = BlockSoundSets.CROP;
    public static final ResourceKey<BlockSoundSet> GRASS = BlockSoundSets.GRASS;
    public static final ResourceKey<BlockSoundSet> METAL = BlockSoundSets.METAL;
    public static final ResourceKey<BlockSoundSet> STONE = BlockSoundSets.STONE;
    *///?} else {
    public static final SoundType WOOD = SoundType.WOOD;
    public static final SoundType WOOL = SoundType.WOOL;
    public static final SoundType WET_GRASS = SoundType.WET_GRASS;
    public static final SoundType CROP = SoundType.CROP;
    public static final SoundType GRASS = SoundType.GRASS;
    public static final SoundType METAL = SoundType.METAL;
    public static final SoundType STONE = SoundType.STONE;
    //?}

    public static void playGrassPlace(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.GRASS.placeSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    public static void playWoolPlace(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.WOOL.placeSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    public static void playPotteryPlace(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.DECORATED_POT.placeSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    public static void playStonePlace(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.STONE.placeSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    public static void playGlassHit(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.GLASS.hitSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    public static void playWoodPlace(Level level, BlockPos pos, float volume, float pitch) {
        //? if >=26.4 {
        /*SoundEvents.WOOD.placeSound().ifPresent(sound ->
                level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
        *///?} else {
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, volume, pitch);
        //?}
    }

    private BlockSounds() {
    }
}
