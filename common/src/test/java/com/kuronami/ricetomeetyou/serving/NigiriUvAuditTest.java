package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Wave 9 視覚品質回帰ガード（KURA-038 / KURA-039 案A 全料理モデル / KURA-040 / KURA-042 / KURA-048）。
 */
class NigiriUvAuditTest {

    private static final double MAX_UV_ASPECT_DISTORTION = 1.50D;
    private static final Set<String> NON_DISH_SUBDIRS = Set.of("device", "tool", "part");
    private static final List<String> SUSHI_GETA_CELL_MODELS = List.of(
            "ikura_gunkan", "uni_gunkan", "tarako_gunkan", "tunamayo_gunkan", "negitoro_gunkan",
            "tekka_maki", "futomaki", "temaki", "inari");

    @Test
    void allPlacedDishModelsUsingSlTexturesHaveSquarePixelUvs() throws IOException {
        Path placedDir = placedModelsDir();
        List<String> violations = new ArrayList<>();
        int checkedModels = 0;

        try (Stream<Path> walk = Files.walk(placedDir)) {
            List<Path> files = walk
                    .filter(p -> p.toString().endsWith(".json"))
                    .sorted()
                    .toList();
            for (Path file : files) {
                Path rel = placedDir.relativize(file);
                if (rel.getNameCount() > 1 && NON_DISH_SUBDIRS.contains(rel.getName(0).toString())) {
                    continue;
                }
                JsonObject model = parse(file);
                if (!usesSlTexture(model)) {
                    continue;
                }
                checkedModels++;
                JsonArray elements = model.getAsJsonArray("elements");
                if (elements == null) {
                    continue;
                }
                for (int i = 0; i < elements.size(); i++) {
                    JsonObject el = elements.get(i).getAsJsonObject();
                    double[] fr = vec3(el.getAsJsonArray("from"));
                    double[] to = vec3(el.getAsJsonArray("to"));
                    JsonObject faces = el.getAsJsonObject("faces");
                    if (faces == null) {
                        continue;
                    }
                    for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
                        String face = entry.getKey();
                        JsonObject faceObj = entry.getValue().getAsJsonObject();
                        JsonArray uv = faceObj.getAsJsonArray("uv");
                        if (uv == null || uv.size() != 4) {
                            continue;
                        }
                        double[] dims = faceDims(fr, to, face);
                        if (Math.min(dims[0], dims[1]) < 0.2D) {
                            continue;
                        }
                        int rot = faceObj.has("rotation") ? faceObj.get("rotation").getAsInt() : 0;
                        double w = (rot == 90 || rot == 270) ? dims[1] : dims[0];
                        double h = (rot == 90 || rot == 270) ? dims[0] : dims[1];
                        double du = Math.abs(uv.get(2).getAsDouble() - uv.get(0).getAsDouble());
                        double dv = Math.abs(uv.get(3).getAsDouble() - uv.get(1).getAsDouble());
                        if (du < 0.01D || dv < 0.01D) {
                            continue;
                        }
                        double ratio = Math.max((du / w) / (dv / h), (dv / h) / (du / w));
                        if (ratio > MAX_UV_ASPECT_DISTORTION) {
                            violations.add(String.format("%s#%d.%s ratio=%.3f (w=%.2f h=%.2f du=%.2f dv=%.2f)",
                                    rel, i, face, ratio, w, h, du, dv));
                        }
                    }
                }
            }
        }

        assertTrue(checkedModels >= 250, "expected >= 250 sl_* dish models, checked " + checkedModels);
        assertTrue(violations.isEmpty(),
                () -> "Option A UV aspect distortion > " + MAX_UV_ASPECT_DISTORTION + ": " + violations.subList(0, Math.min(20, violations.size())));
    }

    @Test
    void octopusHasNoNoriAndEelNoriWrapsTopCleanly() throws IOException {
        Path placedDir = placedModelsDir();

        JsonObject octopus = parse(placedDir.resolve("octopus_nigiri.json"));
        for (JsonElement el : octopus.getAsJsonArray("elements")) {
            JsonObject faces = el.getAsJsonObject().getAsJsonObject("faces");
            for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
                JsonArray uv = entry.getValue().getAsJsonObject().getAsJsonArray("uv");
                double u0 = uv.get(0).getAsDouble();
                double v0 = uv.get(1).getAsDouble();
                assertFalse(u0 < 8.0D && v0 >= 8.0D,
                        "octopus_nigiri must not have any nori band element (bottom-left quadrant)");
            }
        }

        JsonObject eel = parse(placedDir.resolve("eel_nigiri.json"));
        double maxNetaY = 0.0D;
        double maxNoriY = 0.0D;
        for (JsonElement el : eel.getAsJsonArray("elements")) {
            JsonObject obj = el.getAsJsonObject();
            double toY = obj.getAsJsonArray("to").get(1).getAsDouble();
            JsonArray anyUv = obj.getAsJsonObject("faces").entrySet().iterator().next()
                    .getValue().getAsJsonObject().getAsJsonArray("uv");
            double u0 = anyUv.get(0).getAsDouble();
            double v0 = anyUv.get(1).getAsDouble();
            if (u0 < 8.0D && v0 < 8.0D) {
                maxNetaY = Math.max(maxNetaY, toY);
            } else if (u0 < 8.0D && v0 >= 8.0D) {
                maxNoriY = Math.max(maxNoriY, toY);
            }
        }
        double finalNoriY = maxNoriY;
        double finalNetaY = maxNetaY;
        assertTrue(finalNoriY > finalNetaY,
                () -> "eel_nigiri nori top (" + finalNoriY + ") must wrap above neta ridge (" + finalNetaY + ")");
    }

    @Test
    void sushiGetaModelsFitSlotFootprintAndWholeCenterModelsExist() throws IOException {
        Path placedDir = placedModelsDir();

        // All *_nigiri and sushi_geta cell models fit cleanly inside 3-slot width (<= 3.25) and rest on Y >= 0
        List<Path> sushiFiles = new ArrayList<>();
        try (Stream<Path> list = Files.list(placedDir)) {
            list.filter(p -> p.getFileName().toString().endsWith("_nigiri.json")).sorted().forEach(sushiFiles::add);
        }
        for (String id : SUSHI_GETA_CELL_MODELS) {
            sushiFiles.add(placedDir.resolve(id + ".json"));
        }
        for (Path file : sushiFiles) {
            JsonObject model = parse(file);
            double minX = 16.0D, maxX = 0.0D, minY = 16.0D;
            for (JsonElement elem : model.getAsJsonArray("elements")) {
                JsonObject obj = elem.getAsJsonObject();
                double[] fr = vec3(obj.getAsJsonArray("from"));
                double[] to = vec3(obj.getAsJsonArray("to"));
                minX = Math.min(minX, Math.min(fr[0], to[0]));
                maxX = Math.max(maxX, Math.max(fr[0], to[0]));
                minY = Math.min(minY, Math.min(fr[1], to[1]));
            }
            double width = maxX - minX;
            double finalMinY = minY;
            assertTrue(width <= 3.15D, () -> file.getFileName() + " X width " + width + " exceeds sushi_geta slot");
            assertTrue(finalMinY >= -0.01D && finalMinY <= 0.05D, () -> file.getFileName() + " minY " + finalMinY + " not grounded");
        }

        // KURA-040/042: whole models exist and are centered; old cell tessa.json deleted
        assertFalse(Files.exists(placedDir.resolve("tessa.json")), "old placed/tessa.json must be removed");
        for (String whole : List.of("cooked_rice", "sushi_rice", "tessa", "sashimi",
                "kakigori_ichigo", "kakigori_matcha", "kakigori_azuki")) {
            Path p = placedDir.resolve("whole/" + whole + ".json");
            assertTrue(Files.isRegularFile(p), () -> "missing placed/whole/" + whole + ".json");
            JsonObject model = parse(p);
            double minX = 16.0D, maxX = 0.0D, minZ = 16.0D, maxZ = 0.0D;
            for (JsonElement elem : model.getAsJsonArray("elements")) {
                JsonObject obj = elem.getAsJsonObject();
                double[] fr = vec3(obj.getAsJsonArray("from"));
                double[] to = vec3(obj.getAsJsonArray("to"));
                minX = Math.min(minX, fr[0]);
                maxX = Math.max(maxX, to[0]);
                minZ = Math.min(minZ, fr[2]);
                maxZ = Math.max(maxZ, to[2]);
            }
            double midX = (minX + maxX) * 0.5D;
            double midZ = (minZ + maxZ) * 0.5D;
            assertTrue(Math.abs(midX - 8.0D) <= 0.5D && Math.abs(midZ - 8.0D) <= 0.5D,
                    () -> "whole/" + whole + ".json must be centered near (8,8), got (" + midX + "," + midZ + ")");
        }

        // KURA-048: tsukimi_dango is a compact single mochi ball centered at (8,8)
        JsonObject dango = parse(placedDir.resolve("tsukimi_dango.json"));
        double dMinX = 16.0D, dMaxX = 0.0D, dMinY = 16.0D, dMaxY = 0.0D;
        for (JsonElement elem : dango.getAsJsonArray("elements")) {
            JsonObject obj = elem.getAsJsonObject();
            double[] fr = vec3(obj.getAsJsonArray("from"));
            double[] to = vec3(obj.getAsJsonArray("to"));
            dMinX = Math.min(dMinX, fr[0]);
            dMaxX = Math.max(dMaxX, to[0]);
            dMinY = Math.min(dMinY, fr[1]);
            dMaxY = Math.max(dMaxY, to[1]);
        }
        assertEquals(8.0D, (dMinX + dMaxX) * 0.5D, 0.05D, "tsukimi_dango must be centered at X=8");
        assertTrue(dMaxX - dMinX <= 2.6D, "single tsukimi_dango ball width must be <= 2.6px");
        assertTrue(dMinY >= -0.01D && dMaxY <= 2.4D, "single tsukimi_dango ball height must fit tier step");
    }

    private static boolean usesSlTexture(JsonObject model) {
        JsonObject textures = model.getAsJsonObject("textures");
        if (textures == null) {
            return false;
        }
        for (Map.Entry<String, JsonElement> e : textures.entrySet()) {
            if (e.getValue().isJsonPrimitive() && e.getValue().getAsString().contains("placed/sl_")) {
                return true;
            }
        }
        return false;
    }

    private static double[] faceDims(double[] fr, double[] to, String face) {
        double dx = Math.abs(to[0] - fr[0]);
        double dy = Math.abs(to[1] - fr[1]);
        double dz = Math.abs(to[2] - fr[2]);
        return switch (face) {
            case "up", "down" -> new double[]{dx, dz};
            case "north", "south" -> new double[]{dx, dy};
            default -> new double[]{dz, dy};
        };
    }

    private static double[] vec3(JsonArray arr) {
        return new double[]{arr.get(0).getAsDouble(), arr.get(1).getAsDouble(), arr.get(2).getAsDouble()};
    }

    private static JsonObject parse(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static Path placedModelsDir() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path candidate = dir.resolve(prefix)
                        .resolve("src/main/resources/assets/rice_to_meet_you/models/placed");
                if (Files.isDirectory(candidate)) {
                    return candidate;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("placed models directory not found from " + Paths.get("").toAbsolutePath());
    }
}
