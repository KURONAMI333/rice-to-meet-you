package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 土鍋蓋の開蓋ヒットボックス（4方位・sink=0/8・蓋 vs 鍋/料理）を検証する。 */
class DonabeLidHitboxTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void closedShapeMatchesExpectedBounds() {
        AABB bounds = DonabeLidHitbox.closedShape().bounds();
        assertEquals(2.0D / 16.0D, bounds.minX, 1.0E-6D);
        assertEquals(0.0D, bounds.minY, 1.0E-6D);
        assertEquals(2.0D / 16.0D, bounds.minZ, 1.0E-6D);
        assertEquals(14.0D / 16.0D, bounds.maxX, 1.0E-6D);
        assertEquals(10.5D / 16.0D, bounds.maxY, 1.0E-6D);
        assertEquals(14.0D / 16.0D, bounds.maxZ, 1.0E-6D);
    }

    @Test
    void openLidShapeFollowsFacingRotationWithinOnePixel() {
        AABB north = DonabeLidHitbox.openLidShape(Direction.NORTH).bounds();
        assertEquals(2.5D / 16.0D, north.minX, 1.0E-6D);
        assertEquals(13.5D / 16.0D, north.maxX, 1.0E-6D);
        assertEquals(5.5D / 16.0D, north.minY, 1.0E-6D);
        assertTrue(north.maxY > 14.5D / 16.0D && north.maxY <= 15.2D / 16.0D);
        assertTrue(north.minZ >= 6.0D / 16.0D && north.maxZ <= 15.5D / 16.0D);

        AABB east = DonabeLidHitbox.openLidShape(Direction.EAST).bounds();
        assertTrue(east.minX >= 0.5D / 16.0D && east.maxX <= 10.0D / 16.0D);
        assertEquals(2.5D / 16.0D, east.minZ, 1.0E-6D);
        assertEquals(13.5D / 16.0D, east.maxZ, 1.0E-6D);

        AABB south = DonabeLidHitbox.openLidShape(Direction.SOUTH).bounds();
        assertEquals(2.5D / 16.0D, south.minX, 1.0E-6D);
        assertEquals(13.5D / 16.0D, south.maxX, 1.0E-6D);
        assertTrue(south.minZ >= 0.5D / 16.0D && south.maxZ <= 10.0D / 16.0D);

        AABB west = DonabeLidHitbox.openLidShape(Direction.WEST).bounds();
        assertTrue(west.minX >= 6.0D / 16.0D && west.maxX <= 15.5D / 16.0D);
        assertEquals(2.5D / 16.0D, west.minZ, 1.0E-6D);
        assertEquals(13.5D / 16.0D, west.maxZ, 1.0E-6D);
    }

    @Test
    void detectsOpenLidVsPotAndDishAcrossAllFourFacingsAndSinkZeroAndEight() {
        BlockPos pos = new BlockPos(10, 64, -5);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (int sink : new int[]{0, 8}) {
                // 蓋（フランジ中央・つまみ・ヒンジ近傍）-> true
                assertTrue(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 10.0D, 11.0D)),
                        facing + " sink=" + sink + " lid flange must hit");
                assertTrue(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 13.0D, 13.5D)),
                        facing + " sink=" + sink + " lid knob must hit");
                assertTrue(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 14.0D, 7.5D)),
                        facing + " sink=" + sink + " lid top edge must hit");
                assertTrue(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 6.2D, 13.5D)),
                        facing + " sink=" + sink + " lid hinge slope must hit");

                // 鍋本体・料理・縁・手前空間 -> false
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 4.5D, 8.0D)),
                        facing + " sink=" + sink + " dish inside pot must not hit lid");
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 2.2D, 8.0D)),
                        facing + " sink=" + sink + " pot floor must not hit lid");
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 5.5D, 2.5D)),
                        facing + " sink=" + sink + " pot front rim must not hit lid");
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 5.5D, 13.5D)),
                        facing + " sink=" + sink + " pot back rim seam must not hit lid");
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 10.0D, 4.0D)),
                        facing + " sink=" + sink + " empty air in front of lid must not hit");
                assertFalse(DonabeLidHitbox.isLidHit(facing, sink, pos,
                                worldHit(pos, facing, sink, 8.0D, 7.0D, 8.0D)),
                        facing + " sink=" + sink + " empty air below tilted lid must not hit");
            }
        }
    }

    private static Vec3 worldHit(BlockPos pos, Direction facing, int sink,
                                 double northPxX, double pxY, double northPxZ) {
        double rx;
        double rz;
        switch (facing) {
            case EAST -> {
                rx = 16.0D - northPxZ;
                rz = northPxX;
            }
            case SOUTH -> {
                rx = 16.0D - northPxX;
                rz = 16.0D - northPxZ;
            }
            case WEST -> {
                rx = northPxZ;
                rz = 16.0D - northPxX;
            }
            default -> {
                rx = northPxX;
                rz = northPxZ;
            }
        }
        return new Vec3(
                pos.getX() + rx / 16.0D,
                pos.getY() + (pxY - sink) / 16.0D,
                pos.getZ() + rz / 16.0D);
    }
}
