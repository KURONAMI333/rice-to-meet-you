package com.kuronami.ricetomeetyou.shape;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * ブロックモデルの要素（from/to）から当たり判定を作る。
 * 座標はモデル空間（0〜16）へ収め、1軸だけ厚み0の平面（ホタテ等）は最小厚みを持たせる。
 * 構築した VoxelShape は (modelName, facing) ごとに optimize() 済みでキャッシュし、
 * 読み込みに失敗した場合は空形状でクリック不能にならないようフルブロックへ退避する。
 */
public final class BlockModelVoxelShapes {

    private static final double MIN_PLANE_THICKNESS = 1.0D;
    private static final Map<String, List<double[]>> BOX_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, VoxelShape> SHAPE_CACHE = new ConcurrentHashMap<>();

    private BlockModelVoxelShapes() {
    }

    public static VoxelShape forModel(String modelName) {
        return forModel(modelName, Direction.NORTH);
    }

    public static VoxelShape forModel(String modelName, Direction facing) {
        Direction direction = facing == null ? Direction.NORTH : facing;
        String cacheKey = modelName + ":" + direction.getName();
        return SHAPE_CACHE.computeIfAbsent(cacheKey, ignored -> buildShape(modelName, direction));
    }

    /** モデルに要素が1つでもあるか（検査用）。 */
    public static boolean hasElements(String modelName) {
        return !BOX_CACHE.computeIfAbsent(modelName, BlockModelVoxelShapes::load).isEmpty();
    }

    private static VoxelShape buildShape(String modelName, Direction direction) {
        List<double[]> boxes = BOX_CACHE.computeIfAbsent(modelName, BlockModelVoxelShapes::load);
        if (boxes.isEmpty()) {
            RiceToMeetYou.LOGGER.warn("BlockModelVoxelShapes fallback to full block for missing/empty model: {}",
                    modelName);
            return Shapes.block();
        }
        VoxelShape shape = Shapes.empty();
        for (double[] box : boxes) {
            double[] rotated = rotate(box, direction);
            shape = Shapes.or(shape, Block.box(rotated[0], rotated[1], rotated[2],
                    rotated[3], rotated[4], rotated[5]));
        }
        return shape.optimize();
    }

    private static double[] rotate(double[] box, Direction facing) {
        double x1 = box[0];
        double z1 = box[2];
        double x2 = box[3];
        double z2 = box[5];
        double rx1;
        double rz1;
        double rx2;
        double rz2;
        switch (facing) {
            case EAST -> {
                rx1 = 16.0D - z1;
                rz1 = x1;
                rx2 = 16.0D - z2;
                rz2 = x2;
            }
            case SOUTH -> {
                rx1 = 16.0D - x1;
                rz1 = 16.0D - z1;
                rx2 = 16.0D - x2;
                rz2 = 16.0D - z2;
            }
            case WEST -> {
                rx1 = z1;
                rz1 = 16.0D - x1;
                rx2 = z2;
                rz2 = 16.0D - x2;
            }
            default -> {
                rx1 = x1;
                rz1 = z1;
                rx2 = x2;
                rz2 = z2;
            }
        }
        return new double[]{Math.min(rx1, rx2), box[1], Math.min(rz1, rz2),
                Math.max(rx1, rx2), box[4], Math.max(rz1, rz2)};
    }

    private static List<double[]> load(String modelName) {
        String path = "/assets/" + RiceToMeetYou.MODID + "/models/block/" + modelName + ".json";
        try (InputStream in = BlockModelVoxelShapes.class.getResourceAsStream(path)) {
            if (in == null) {
                return List.of();
            }
            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray elements = root.has("elements") ? root.getAsJsonArray("elements") : null;
            if (elements == null) {
                return List.of();
            }
            List<double[]> boxes = new ArrayList<>();
            List<double[]> flatPlanes = new ArrayList<>();
            for (JsonElement element : elements) {
                JsonArray from = element.getAsJsonObject().getAsJsonArray("from");
                JsonArray to = element.getAsJsonObject().getAsJsonArray("to");
                if (from == null || to == null || from.size() != 3 || to.size() != 3) {
                    continue;
                }
                double x1 = clamp(from.get(0).getAsDouble());
                double y1 = clamp(from.get(1).getAsDouble());
                double z1 = clamp(from.get(2).getAsDouble());
                double x2 = clamp(to.get(0).getAsDouble());
                double y2 = clamp(to.get(1).getAsDouble());
                double z2 = clamp(to.get(2).getAsDouble());
                if (x2 > x1 && y2 > y1 && z2 > z1) {
                    boxes.add(new double[]{x1, y1, z1, x2, y2, z2});
                } else if (x2 > x1 && z2 > z1 && y2 == y1) {
                    flatPlanes.add(new double[]{x1, y1, z1, x2, Math.min(16.0D, y1 + MIN_PLANE_THICKNESS), z2});
                }
            }
            return List.copyOf(boxes.isEmpty() ? flatPlanes : boxes);
        } catch (RuntimeException | java.io.IOException e) {
            return List.of();
        }
    }

    private static double clamp(double value) {
        return Math.max(0.0D, Math.min(16.0D, value));
    }
}
