package com.kuronami.ricetomeetyou.furniture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kuronami.ricetomeetyou.furniture.TatamiBlock.Seam;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

/** 畳の任意位置区切り（{@link TatamiBlock.Seam}）の端判定・方向・回転・鏡映を 4 MC 版で検証する。 */
class TatamiBlockSeamTest {

    @Test
    void seamBitOperationsToggleStartAndEndIndependently() {
        assertEquals(Seam.START, Seam.NONE.withSide(false, true));
        assertEquals(Seam.END, Seam.NONE.withSide(true, true));
        assertEquals(Seam.BOTH, Seam.START.withSide(true, true));
        assertEquals(Seam.BOTH, Seam.END.withSide(false, true));
        assertEquals(Seam.END, Seam.BOTH.withSide(false, false));
        assertEquals(Seam.START, Seam.BOTH.withSide(true, false));
        assertEquals(Seam.NONE, Seam.START.withSide(false, false));
        assertEquals(Seam.NONE, Seam.END.withSide(true, false));
        assertEquals(Seam.END, Seam.START.flipped());
        assertEquals(Seam.START, Seam.END.flipped());
        assertEquals(Seam.BOTH, Seam.BOTH.flipped());
        assertEquals(Seam.NONE, Seam.NONE.flipped());
    }

    @Test
    void hitLocationSelectsStartOrEndHalfAcrossPositiveAndNegativeCoords() {
        BlockPos pos = new BlockPos(10, 64, -5);
        assertFalse(TatamiBlock.isEndHalf(Direction.Axis.X, pos, new Vec3(10.15, 65.0, -4.5)));
        assertFalse(TatamiBlock.isEndHalf(Direction.Axis.X, pos, new Vec3(10.49, 65.0, -4.5)));
        assertTrue(TatamiBlock.isEndHalf(Direction.Axis.X, pos, new Vec3(10.50, 65.0, -4.5)));
        assertTrue(TatamiBlock.isEndHalf(Direction.Axis.X, pos, new Vec3(10.85, 65.0, -4.5)));

        assertFalse(TatamiBlock.isEndHalf(Direction.Axis.Z, pos, new Vec3(10.5, 65.0, -4.85)));
        assertFalse(TatamiBlock.isEndHalf(Direction.Axis.Z, pos, new Vec3(10.5, 65.0, -4.51)));
        assertTrue(TatamiBlock.isEndHalf(Direction.Axis.Z, pos, new Vec3(10.5, 65.0, -4.50)));
        assertTrue(TatamiBlock.isEndHalf(Direction.Axis.Z, pos, new Vec3(10.5, 65.0, -4.15)));
    }

    @Test
    void edgeDirectionMatchesAxisAndSide() {
        assertEquals(Direction.WEST, TatamiBlock.edgeDirection(Direction.Axis.X, false));
        assertEquals(Direction.EAST, TatamiBlock.edgeDirection(Direction.Axis.X, true));
        assertEquals(Direction.NORTH, TatamiBlock.edgeDirection(Direction.Axis.Z, false));
        assertEquals(Direction.SOUTH, TatamiBlock.edgeDirection(Direction.Axis.Z, true));
    }

    @Test
    void rotationTransformsAxisAndSeamGeometrically() {
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.START, Rotation.CLOCKWISE_90));
        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.END, Rotation.CLOCKWISE_90));
        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.START, Rotation.CLOCKWISE_90));
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.END, Rotation.CLOCKWISE_90));

        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.START, Rotation.CLOCKWISE_180));
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.END, Rotation.CLOCKWISE_180));
        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.START, Rotation.CLOCKWISE_180));
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.END, Rotation.CLOCKWISE_180));

        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.START, Rotation.COUNTERCLOCKWISE_90));
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.X, Seam.END, Rotation.COUNTERCLOCKWISE_90));
        assertEquals(Seam.START, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.START, Rotation.COUNTERCLOCKWISE_90));
        assertEquals(Seam.END, TatamiBlock.rotateSeam(Direction.Axis.Z, Seam.END, Rotation.COUNTERCLOCKWISE_90));

        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            for (Rotation rotation : Rotation.values()) {
                assertEquals(Seam.NONE, TatamiBlock.rotateSeam(axis, Seam.NONE, rotation));
                assertEquals(Seam.BOTH, TatamiBlock.rotateSeam(axis, Seam.BOTH, rotation));
            }
        }
    }

    @Test
    void mirrorFlipsOnlyMatchingAxisSeam() {
        // LEFT_RIGHT は Z 反転なので Z 軸のみ start <-> end
        assertEquals(Seam.START, TatamiBlock.mirrorSeam(Direction.Axis.X, Seam.START, Mirror.LEFT_RIGHT));
        assertEquals(Seam.END, TatamiBlock.mirrorSeam(Direction.Axis.X, Seam.END, Mirror.LEFT_RIGHT));
        assertEquals(Seam.END, TatamiBlock.mirrorSeam(Direction.Axis.Z, Seam.START, Mirror.LEFT_RIGHT));
        assertEquals(Seam.START, TatamiBlock.mirrorSeam(Direction.Axis.Z, Seam.END, Mirror.LEFT_RIGHT));

        // FRONT_BACK は X 反転なので X 軸のみ start <-> end
        assertEquals(Seam.END, TatamiBlock.mirrorSeam(Direction.Axis.X, Seam.START, Mirror.FRONT_BACK));
        assertEquals(Seam.START, TatamiBlock.mirrorSeam(Direction.Axis.X, Seam.END, Mirror.FRONT_BACK));
        assertEquals(Seam.START, TatamiBlock.mirrorSeam(Direction.Axis.Z, Seam.START, Mirror.FRONT_BACK));
        assertEquals(Seam.END, TatamiBlock.mirrorSeam(Direction.Axis.Z, Seam.END, Mirror.FRONT_BACK));

        // NONE は不変
        assertEquals(Seam.START, TatamiBlock.mirrorSeam(Direction.Axis.X, Seam.START, Mirror.NONE));
        assertEquals(Seam.END, TatamiBlock.mirrorSeam(Direction.Axis.Z, Seam.END, Mirror.NONE));
    }
}
