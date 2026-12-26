package com.kuronami.ricetomeetyou.village;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

//? if >=26.3 {
/*import java.util.ArrayList;
import java.util.List;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedDataType;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
//?}
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 村の畑変換を既に判定したチャンク座標（村構造物と交差したものだけ）を永続記録する SavedData。
 * 再読込やプレイヤーが後から植えたバニラ畑を二度と上書きしないために使う。
 */
public final class VillageFarmSavedData extends SavedData {

    private static final String DATA_NAME = "rice_to_meet_you_village_farms";

    //? if >=26.3 {
    /*private static final Codec<VillageFarmSavedData> CODEC = Codec.LONG.listOf()
            .optionalFieldOf("chunks", List.of())
            .codec()
            .xmap(VillageFarmSavedData::fromList, VillageFarmSavedData::toList);

    private static final SavedDataType<VillageFarmSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "village_farms"),
            VillageFarmSavedData::new,
            CODEC,
            null);
    *///?} else if >=1.21 {
    private static final SavedData.Factory<VillageFarmSavedData> FACTORY = new SavedData.Factory<>(
            VillageFarmSavedData::new,
            VillageFarmSavedData::load,
            null);
    //?}

    private final LongSet processedChunks = new LongOpenHashSet();

    public VillageFarmSavedData() {
    }

    public static VillageFarmSavedData get(ServerLevel level) {
        //? if >=26.3 {
        /*return level.getDataStorage().computeIfAbsent(TYPE);
        *///?} else if >=1.21 {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
        //?} else {
        /*return level.getDataStorage().computeIfAbsent(
                VillageFarmSavedData::load1201,
                VillageFarmSavedData::new,
                DATA_NAME);
        *///?}
    }

    public boolean markProcessedIfAbsent(long chunkKey) {
        if (this.processedChunks.add(chunkKey)) {
            this.setDirty();
            return true;
        }
        return false;
    }

    public boolean isProcessed(long chunkKey) {
        return this.processedChunks.contains(chunkKey);
    }

    //? if >=26.3 {
    /*private static VillageFarmSavedData fromList(List<Long> list) {
        VillageFarmSavedData data = new VillageFarmSavedData();
        for (Long v : list) {
            if (v != null) {
                data.processedChunks.add(v.longValue());
            }
        }
        return data;
    }

    private List<Long> toList() {
        List<Long> out = new ArrayList<>(this.processedChunks.size());
        this.processedChunks.forEach(out::add);
        return out;
    }
    *///?} else {
    private static VillageFarmSavedData loadFromTag(CompoundTag tag) {
        VillageFarmSavedData data = new VillageFarmSavedData();
        long[] arr = tag.getLongArray("chunks");
        for (long v : arr) {
            data.processedChunks.add(v);
        }
        return data;
    }

    //? if >=1.21 {
    private static VillageFarmSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        return loadFromTag(tag);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("chunks", this.processedChunks.toLongArray());
        return tag;
    }
    //?} else {
    /*private static VillageFarmSavedData load1201(CompoundTag tag) {
        return loadFromTag(tag);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("chunks", this.processedChunks.toLongArray());
        return tag;
    }
    *///?}
    //?}
}
