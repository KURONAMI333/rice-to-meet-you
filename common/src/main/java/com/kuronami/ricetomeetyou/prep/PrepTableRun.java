package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;

import net.minecraft.core.BlockPos;

/** 調理台のつながりの長さだけを数える純粋ロジック。 */
public final class PrepTableRun {

    private PrepTableRun() {
    }

    /** 指定位置から水平に隣り合う調理台だけをたどり、そのかたまりのブロック数を返す。 */
    public static int connectedLength(Set<BlockPos> tablePositions, BlockPos origin) {
        BlockPos start = origin.immutable();
        if (!tablePositions.contains(start)) {
            return 0;
        }
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos current = queue.pollFirst();
            for (BlockPos next : horizontalNeighbors(current)) {
                if (tablePositions.contains(next) && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }
        return visited.size();
    }

    public static int connectedLength(net.minecraft.world.level.Level level, BlockPos origin,
                                      net.minecraft.world.level.block.Block block) {
        BlockPos start = origin.immutable();
        if (!level.getBlockState(start).is(block)) {
            return 0;
        }
        Set<BlockPos> positions = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        positions.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos current = queue.pollFirst();
            for (BlockPos next : horizontalNeighbors(current)) {
                if (level.getBlockState(next).is(block) && positions.add(next)) {
                    queue.addLast(next);
                }
            }
        }
        return connectedLength(positions, start);
    }

    /** 魚の段に必要な台の長さが、つながりの長さで足りるか。 */
    public static boolean canCut(int runLength, FishTier tier, FishSizeRules.Params params) {
        if (runLength <= 0) {
            return false;
        }
        return runLength >= FishSizeRules.boardLength(tier, params);
    }

    private static List<BlockPos> horizontalNeighbors(BlockPos pos) {
        List<BlockPos> result = new ArrayList<>(4);
        result.add(pos.north());
        result.add(pos.south());
        result.add(pos.east());
        result.add(pos.west());
        return result;
    }
}
