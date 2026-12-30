package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 器に盛る高さ（serveY）が器ブロックモデルの底面の上面と一致し、器の上に置く料理モデル
 * （{@code models/placed/*.json}）が浮いたり沈んだりしないことを確かめる。
 * 要素の回転（{@code rotation}）は8頂点へ適用してから最低 Y を取る。
 */
class VesselServeHeightAuditTest {

    private static final String MODID = "rice_to_meet_you";
    private static final double EPS = 1e-4D;

    @Test
    void plateServeYMatchesPlateBlockSurface() throws IOException {
        assertEquals(2.0D / 16.0D, VesselCatalog.PLATE.shape().serveY(), 1e-9D,
                "plate serveY must sit on the plate floor top (2.0/16), not the rim top (3.0/16)");
        JsonObject plateModel = readModel(commonRoot().resolve(
                "src/main/resources/assets/" + MODID + "/models/block/plate.json"));
        boolean hasFloorAtServeHeight = false;
        for (JsonObject element : elements(plateModel)) {
            double fromY = coord(element.getAsJsonArray("from"), 1);
            double toY = coord(element.getAsJsonArray("to"), 1);
            boolean hasUp = element.has("faces")
                    && element.getAsJsonObject("faces").has("up");
            if (toY >= 2.0D - 1e-6D && fromY < 2.0D - 1e-6D && hasUp) {
                hasFloorAtServeHeight = true;
            }
        }
        assertTrue(hasFloorAtServeHeight,
                "plate.json must have an upward-facing floor element whose top is at y=2.0 (1/16 units)");
    }

    @Test
    void everyPlacedDishModelSitsOnTheVesselFloor() throws IOException {
        Path placed = commonRoot().resolve(
                "src/main/resources/assets/" + MODID + "/models/placed");
        List<String> floating = new ArrayList<>();
        List<String> missingModel = new ArrayList<>();
        int checked = 0;
        try (Stream<Path> files = Files.list(placed)) {
            List<Path> models = files.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted().toList();
            for (Path model : models) {
                JsonObject json = readModel(model);
                List<JsonObject> elements = elements(json);
                if (elements.isEmpty()) {
                    missingModel.add(model.getFileName().toString());
                    continue;
                }
                checked++;
                double minY = Double.POSITIVE_INFINITY;
                boolean minIsGroundFlat = false;
                for (JsonObject element : elements) {
                    double elementMinY = trueMinY(element);
                    if (elementMinY < minY) {
                        minY = elementMinY;
                        minIsGroundFlat = isGroundFlat(element);
                    }
                }
                if (minIsGroundFlat) {
                    if (minY < 0.01D - EPS || minY > 0.02D + EPS) {
                        floating.add(model.getFileName() + " flat min_y=" + minY);
                    }
                } else if (minY < -EPS || minY > EPS) {
                    floating.add(model.getFileName() + " min_y=" + minY);
                }
            }
        }
        assertTrue(missingModel.isEmpty(), () -> "placed models without elements: " + missingModel);
        assertTrue(checked >= 100, "expected at least 100 placed dish models, checked " + checked);
        assertTrue(floating.isEmpty(), () -> "placed dish models floating/sinking off y=0: " + floating);
    }

    @Test
    void panLiquidModelsSitAboveThePanBottom() throws IOException {
        Path pan = commonRoot().resolve(
                "src/main/resources/assets/" + MODID + "/models/placed/device/pan");
        List<String> sunk = new ArrayList<>();
        int checked = 0;
        try (Stream<Path> files = Files.list(pan)) {
            List<Path> models = files.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted().toList();
            for (Path model : models) {
                List<JsonObject> elements = elements(readModel(model));
                checked++;
                double minY = Double.POSITIVE_INFINITY;
                for (JsonObject element : elements) {
                    minY = Math.min(minY, trueMinY(element));
                }
                if (minY < 1.0D - 1e-6D) {
                    sunk.add(model.getFileName() + " min_y=" + minY);
                }
            }
        }
        assertTrue(checked >= 1, "expected at least one pan liquid model");
        assertTrue(sunk.isEmpty(), () -> "pan liquid models sunk into the pan bottom: " + sunk);
    }

    private static JsonObject readModel(Path path) throws IOException {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        return JsonParser.parseString(text).getAsJsonObject();
    }

    private static List<JsonObject> elements(JsonObject model) {
        List<JsonObject> result = new ArrayList<>();
        if (model.has("elements")) {
            for (JsonElement element : model.getAsJsonArray("elements")) {
                result.add(element.getAsJsonObject());
            }
        }
        return result;
    }

    private static boolean isGroundFlat(JsonObject element) {
        JsonArray from = element.getAsJsonArray("from");
        JsonArray to = element.getAsJsonArray("to");
        if (Math.abs(coord(from, 1) - coord(to, 1)) >= 1e-9D) {
            return false;
        }
        if (!element.has("rotation")) {
            return true;
        }
        return "y".equals(element.getAsJsonObject("rotation").get("axis").getAsString());
    }

    private static double trueMinY(JsonObject element) {
        JsonArray from = element.getAsJsonArray("from");
        JsonArray to = element.getAsJsonArray("to");
        double minY = Double.POSITIVE_INFINITY;
        for (int xi = 0; xi < 2; xi++) {
            for (int yi = 0; yi < 2; yi++) {
                for (int zi = 0; zi < 2; zi++) {
                    double x = coord(xi == 0 ? from : to, 0);
                    double y = coord(yi == 0 ? from : to, 1);
                    double z = coord(zi == 0 ? from : to, 2);
                    double[] rotated = rotate(element, x, y, z);
                    minY = Math.min(minY, rotated[1]);
                }
            }
        }
        return minY;
    }

    private static double[] rotate(JsonObject element, double x, double y, double z) {
        if (!element.has("rotation")) {
            return new double[]{x, y, z};
        }
        JsonObject rotation = element.getAsJsonObject("rotation");
        String axis = rotation.get("axis").getAsString();
        double angle = Math.toRadians(rotation.has("angle") ? rotation.get("angle").getAsDouble() : 0.0D);
        JsonArray originArray = rotation.getAsJsonArray("origin");
        double ox = coord(originArray, 0);
        double oy = coord(originArray, 1);
        double oz = coord(originArray, 2);
        double dx = x - ox;
        double dy = y - oy;
        double dz = z - oz;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return switch (axis) {
            case "x" -> new double[]{ox + dx, oy + cos * dy - sin * dz, oz + sin * dy + cos * dz};
            case "y" -> new double[]{ox + cos * dx + sin * dz, oy + dy, oz - sin * dx + cos * dz};
            case "z" -> new double[]{ox + cos * dx - sin * dy, oy + sin * dx + cos * dy, oz + dz};
            default -> throw new IllegalArgumentException("unknown rotation axis: " + axis);
        };
    }

    private static double coord(JsonArray array, int index) {
        return array.get(index).getAsDouble();
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path basePath = dir.resolve(prefix);
                if (Files.isRegularFile(basePath.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(basePath.resolve("src/main/resources/assets/" + MODID))) {
                    return basePath;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
