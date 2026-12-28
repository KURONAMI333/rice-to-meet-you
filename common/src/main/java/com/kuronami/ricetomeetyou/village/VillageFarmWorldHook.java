package com.kuronami.ricetomeetyou.village;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.world.ModCrops;
import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 村構造物と交差する未訪問チャンクが読み込まれた際、バニラ4作物の畑区画を約50%だけ
 * バイオームに合う和食作物へ変換するサーバー側フック。
 *
 * <p>他チャンクの読み込み・ブロック更新を一切発生させず、チャンク自身のセクションと
 * バイオームパレットのみを参照して安全に書き換える。
 */
public final class VillageFarmWorldHook {

    private static final long MAX_UNVISITED_INHABITED_TICKS = 20L;

    private VillageFarmWorldHook() {
    }

    public static void onChunkLoaded(ServerLevel level, LevelChunk chunk) {
        if (level == null || chunk == null) {
            return;
        }
        if (!hasVillageStructureReference(level, chunk)) {
            return;
        }
        //? if >=26.3 {
        /*long chunkKey = chunk.getPos().pack();
        *///?} else {
        long chunkKey = chunk.getPos().toLong();
        //?}
        VillageFarmSavedData saved = VillageFarmSavedData.get(level);
        if (!saved.markProcessedIfAbsent(chunkKey)) {
            return;
        }
        if (chunk.getInhabitedTime() > MAX_UNVISITED_INHABITED_TICKS) {
            return;
        }
        convertChunkVanillaFarms(level, chunk);
    }

    /**
     * テストや直接検証からも呼べるチャンク内変換本体。変換したセル数を返す。
     */
    public static int convertChunkVanillaFarms(ServerLevel level, LevelChunk chunk) {
        ChunkPos cpos = chunk.getPos();
        int baseX = cpos.getMinBlockX();
        int baseZ = cpos.getMinBlockZ();
        //? if >=1.21.11 {
        /*int minSectionY = chunk.getMinSectionY();
        *///?} else {
        int minSectionY = chunk.getMinSection();
        //?}
        LevelChunkSection[] sections = chunk.getSections();

        List<VillageFarmPlotConverter.PlotCrop> found = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos belowCheck = new BlockPos.MutableBlockPos();

        for (int sIdx = 0; sIdx < sections.length; sIdx++) {
            LevelChunkSection section = sections[sIdx];
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            if (!section.maybeHas(VillageFarmWorldHook::isVanillaVillageCrop)) {
                continue;
            }
            int secMinY = (minSectionY + sIdx) << 4;
            for (int ly = 0; ly < 16; ly++) {
                int y = secMinY + ly;
                for (int lz = 0; lz < 16; lz++) {
                    int z = baseZ + lz;
                    for (int lx = 0; lx < 16; lx++) {
                        BlockState state = section.getBlockState(lx, ly, lz);
                        if (!isVanillaVillageCrop(state)) {
                            continue;
                        }
                        int x = baseX + lx;
                        CropBlock crop = (CropBlock) state.getBlock();
                        int age = crop.getAge(state);
                        int maxAge = crop.getMaxAge();
                        boolean nearWater = hasWaterNearFarmlandInChunk(chunk, baseX, baseZ, x, y, z, belowCheck);
                        found.add(new VillageFarmPlotConverter.PlotCrop(x, y, z, age, maxAge, nearWater));
                    }
                }
            }
        }
        if (found.isEmpty()) {
            return 0;
        }

        List<VillageFarmPlotConverter.CropPlot> plots = VillageFarmPlotConverter.groupPlots(found);
        long worldSeed = level.getSeed();
        int converted = 0;

        for (VillageFarmPlotConverter.CropPlot plot : plots) {
            if (!VillageFarmPlotConverter.shouldConvertPlot(worldSeed, plot.minX(), plot.minY(), plot.minZ())) {
                continue;
            }
            //? if >=26.4 {
            /*float baseTemp = chunk.getBiome(
                    QuartPos.fromBlock(plot.centerX()),
                    QuartPos.fromBlock(plot.centerY()),
                    QuartPos.fromBlock(plot.centerZ())).value().getBaseTemperature();
            *///?} else {
            float baseTemp = chunk.getNoiseBiome(
                    QuartPos.fromBlock(plot.centerX()),
                    QuartPos.fromBlock(plot.centerY()),
                    QuartPos.fromBlock(plot.centerZ())).value().getBaseTemperature();
            //?}
            VillageFarmPlotConverter.BiomeClimate climate =
                    VillageFarmPlotConverter.BiomeClimate.fromBaseTemperature(baseTemp);
            String cropId = VillageFarmPlotConverter.pickCropForPlot(
                    worldSeed, plot.minX(), plot.minY(), plot.minZ(), climate, plot.allNearWater());
            RegistryHolder<Block> holder = ModCrops.BLOCKS.get(cropId);
            if (holder == null) {
                continue;
            }
            Block targetBlock = holder.get();
            if (!(targetBlock instanceof CropBlock targetCrop)) {
                continue;
            }
            int targetMaxAge = targetCrop.getMaxAge();
            for (VillageFarmPlotConverter.PlotCrop cell : plot.cells()) {
                cursor.set(cell.x(), cell.y(), cell.z());
                int mappedAge = VillageFarmPlotConverter.mapAge(cell.age(), cell.maxAge(), targetMaxAge);
                BlockState replacement = targetCrop.getStateForAge(mappedAge);
                //? if >=26.1 {
                /*chunk.setBlockState(cursor, replacement, 0);
                *///?} else {
                chunk.setBlockState(cursor, replacement, false);
                //?}
                converted++;
            }
        }
        if (converted > 0) {
            //? if >=26.1 {
            /*chunk.markUnsaved();
            *///?} else {
            chunk.setUnsaved(true);
            //?}
        }
        return converted;
    }

    public static boolean isVanillaVillageCrop(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.WHEAT
                || block == Blocks.CARROTS
                || block == Blocks.POTATOES
                || block == Blocks.BEETROOTS;
    }

    private static boolean hasWaterNearFarmlandInChunk(
            LevelChunk chunk, int baseX, int baseZ, int x, int y, int z,
            BlockPos.MutableBlockPos tmp) {
        int fy = y - 1;
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        for (int[] d : dirs) {
            int nx = x + d[0];
            int nz = z + d[1];
            if (nx < baseX || nx >= baseX + 16 || nz < baseZ || nz >= baseZ + 16) {
                continue;
            }
            tmp.set(nx, fy, nz);
            if (chunk.getFluidState(tmp).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasVillageStructureReference(ServerLevel level, LevelChunk chunk) {
        Map<Structure, LongSet> refs = chunk.getAllReferences();
        if (refs.isEmpty()) {
            return false;
        }
        //? if >=1.21.11 {
        /*Registry<Structure> reg = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        *///?} else {
        Registry<Structure> reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        //?}
        for (Map.Entry<Structure, LongSet> entry : refs.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isEmpty()) {
                continue;
            }
            Structure structure = entry.getKey();
            //? if >=1.21.11 {
            /*Optional<Holder.Reference<Structure>> holder = reg.getResourceKey(structure).flatMap(reg::get);
            *///?} else {
            Optional<Holder.Reference<Structure>> holder = reg.getResourceKey(structure).flatMap(reg::getHolder);
            //?}
            if (holder.isPresent() && holder.get().is(StructureTags.VILLAGE)) {
                return true;
            }
        }
        return false;
    }
}
