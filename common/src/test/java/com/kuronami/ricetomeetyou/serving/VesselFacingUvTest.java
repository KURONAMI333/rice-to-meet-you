package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;

public class VesselFacingUvTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    public void testUvTransform() {
        double wx = 0.2D;
        double wz = 0.8D;

        // NORTH
        assertUv(0.2f, 0.8f, VesselBlock.transformUv(wx, wz, Direction.NORTH));

        // EAST
        assertUv(0.8f, 0.8f, VesselBlock.transformUv(wx, wz, Direction.EAST));

        // SOUTH
        assertUv(0.8f, 0.2f, VesselBlock.transformUv(wx, wz, Direction.SOUTH));

        // WEST
        assertUv(0.2f, 0.2f, VesselBlock.transformUv(wx, wz, Direction.WEST));
    }

    /** blockstate の y 回転でモデル座標 (u,v) を world 座標へ写すと、transformUv は元の (u,v) に戻す。 */
    @Test
    public void worldUvIsTheInverseOfTheBlockstateRotation() {
        double[][] modelPoints = {
                {0.13D, 0.37D}, {0.2D, 0.8D}, {0.0D, 0.0D}, {1.0D, 1.0D}, {0.75D, 0.1D}};
        for (Direction facing : new Direction[]{
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            for (double[] point : modelPoints) {
                double[] world = rotateModelToWorld(point[0], point[1], facing);
                assertUv((float) point[0], (float) point[1],
                        VesselBlock.transformUv(world[0], world[1], facing));
            }
        }
    }

    /** VesselRenderer の Axis.YP(facingDegrees) 回転が、blockstate の y 回転と transformUv の逆写像に一致する。 */
    @Test
    public void rendererRotationMatchesTheBlockstateRotationAndUv() {
        double[][] modelPoints = {{0.13D, 0.37D}, {0.2D, 0.8D}, {0.77D, 0.42D}};
        for (Direction facing : new Direction[]{
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            double degrees = rendererFacingDegrees(facing);
            for (double[] point : modelPoints) {
                double[] blockstate = rotateModelToWorld(point[0], point[1], facing);
                double[] renderer = rotateAroundCenterByY(point[0], point[1], degrees);
                assertEquals(blockstate[0], renderer[0], 1e-5D, facing + " renderer x");
                assertEquals(blockstate[1], renderer[1], 1e-5D, facing + " renderer z");
                assertUv((float) point[0], (float) point[1],
                        VesselBlock.transformUv(renderer[0], renderer[1], facing));
            }
        }
    }

    /** 上の rendererFacingDegrees の値が、3ローダーの実装（private なので単体テストから呼べない）とずれていないか確かめる。 */
    @Test
    public void rendererSourcesKeepTheVerifiedFacingDegrees() throws IOException {
        Pattern pattern = Pattern.compile(
                "case EAST -> -90\\.0F;\\s+case SOUTH -> 180\\.0F;\\s+case WEST -> 90\\.0F;\\s+default -> 0\\.0F;");
        for (String loader : new String[]{"neoforge", "forge", "fabric"}) {
            Path source = modRoot().resolve(loader)
                    .resolve("src/main/java/com/kuronami/ricetomeetyou/client/VesselRenderer.java");
            String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            assertTrue(pattern.matcher(text).find(),
                    source + " no longer uses the verified facingDegrees");
        }
    }

    private static void assertUv(float expectedU, float expectedV, float[] actual) {
        assertEquals(expectedU, actual[0], 1e-5f, "u");
        assertEquals(expectedV, actual[1], 1e-5f, "v");
    }

    /** blockstate の y 回転（EAST=90: (u,v)→(1−v,u)、SOUTH=180: (1−u,1−v)、WEST=270: (v,1−u)）。 */
    private static double[] rotateModelToWorld(double u, double v, Direction facing) {
        return switch (facing) {
            case EAST -> new double[]{1.0D - v, u};
            case SOUTH -> new double[]{1.0D - u, 1.0D - v};
            case WEST -> new double[]{v, 1.0D - u};
            default -> new double[]{u, v};
        };
    }

    private static double rendererFacingDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0D;
            case SOUTH -> 180.0D;
            case WEST -> 90.0D;
            default -> 0.0D;
        };
    }

    /** VesselRenderer と同じく (0.5,0.5) を中心に Y 軸まわりで deg 度回す（Axis.YP.rotationDegrees の式）。 */
    private static double[] rotateAroundCenterByY(double u, double v, double degrees) {
        double dx = u - 0.5D;
        double dz = v - 0.5D;
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new double[]{0.5D + cos * dx + sin * dz, 0.5D - sin * dx + cos * dz};
    }

    private static Path modRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            if (Files.isRegularFile(dir.resolve(
                    "common/src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IOException("mod root not found from " + Paths.get("").toAbsolutePath());
    }
}
