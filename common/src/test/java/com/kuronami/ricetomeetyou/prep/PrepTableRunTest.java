package com.kuronami.ricetomeetyou.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;

import net.minecraft.core.BlockPos;

class PrepTableRunTest {

    @Test
    void countsTheConnectedRun() {
        Set<BlockPos> tables = new HashSet<>();
        tables.add(new BlockPos(0, 0, 0));
        tables.add(new BlockPos(1, 0, 0));
        tables.add(new BlockPos(2, 0, 0));
        tables.add(new BlockPos(2, 0, 1));
        assertEquals(4, PrepTableRun.connectedLength(tables, new BlockPos(0, 0, 0)));
        assertEquals(4, PrepTableRun.connectedLength(tables, new BlockPos(2, 0, 1)));
    }

    @Test
    void separateClusterIsNotCounted() {
        Set<BlockPos> tables = new HashSet<>();
        tables.add(new BlockPos(0, 0, 0));
        tables.add(new BlockPos(1, 0, 0));
        tables.add(new BlockPos(5, 0, 0));
        assertEquals(2, PrepTableRun.connectedLength(tables, new BlockPos(0, 0, 0)));
    }

    @Test
    void originOutsideGivesZero() {
        Set<BlockPos> tables = Set.of(new BlockPos(0, 0, 0));
        assertEquals(0, PrepTableRun.connectedLength(tables, new BlockPos(7, 0, 0)));
    }

    @Test
    void breakingTheMiddleShrinksTheRun() {
        Set<BlockPos> tables = new HashSet<>();
        tables.add(new BlockPos(0, 0, 0));
        tables.add(new BlockPos(1, 0, 0));
        tables.add(new BlockPos(2, 0, 0));
        assertEquals(3, PrepTableRun.connectedLength(tables, new BlockPos(0, 0, 0)));
        tables.remove(new BlockPos(1, 0, 0));
        assertEquals(1, PrepTableRun.connectedLength(tables, new BlockPos(0, 0, 0)));
        assertEquals(1, PrepTableRun.connectedLength(tables, new BlockPos(2, 0, 0)));
    }

    @Test
    void bigFishNeedsALongRun() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertTrue(PrepTableRun.canCut(1, FishTier.SMALL, p));
        assertFalse(PrepTableRun.canCut(1, FishTier.LARGE, p));
        assertTrue(PrepTableRun.canCut(2, FishTier.LARGE, p));
        assertFalse(PrepTableRun.canCut(0, FishTier.MEDIUM, p));
    }
}
