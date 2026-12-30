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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * 器に盛る高さ（serveY）が器ブロックモデルの底面の上面と一致し、器の上に置く料理モデル
 * （{@code models/placed/*.json}）が浮いたり沈んだりしないことを確かめる。
 */
class VesselServeHeightAuditTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Pattern ELEMENT = Pattern.compile(
            "\"from\"\\s*:\\s*\\[\\s*[-\\d.]+\\s*,\\s*([-\\d.]+)\\s*,\\s*[-\\d.]+\\s*\\]\\s*,\\s*\"to\"\\s*:\\s*\\[\\s*[-\\d.]+\\s*,\\s*([-\\d.]+)\\s*,\\s*[-\\d.]+\\s*\\]");

    @Test
    void plateServeYMatchesPlateBlockSurface() throws IOException {
        assertEquals(2.0D / 16.0D, VesselCatalog.PLATE.shape().serveY(), 1e-9D,
                "plate serveY must sit on the plate floor top (2.0/16), not the rim top (3.0/16)");
        String plateModel = Files.readString(
                commonRoot().resolve("src/main/resources/assets/" + MODID + "/models/block/plate.json"),
                StandardCharsets.UTF_8);
        List<double[]> elements = new ArrayList<>();
        Matcher matcher = ELEMENT.matcher(plateModel);
        List<Integer> starts = new ArrayList<>();
        while (matcher.find()) {
            elements.add(new double[]{Double.parseDouble(matcher.group(1)), Double.parseDouble(matcher.group(2))});
            starts.add(matcher.end());
        }
        boolean hasFloorAtServeHeight = false;
        for (int i = 0; i < elements.size(); i++) {
            int end = i + 1 < starts.size() ? starts.get(i + 1) : plateModel.length();
            String body = plateModel.substring(starts.get(i), end);
            double fromY = elements.get(i)[0];
            double toY = elements.get(i)[1];
            if (toY >= 2.0D - 1e-6D && fromY < 2.0D - 1e-6D && body.contains("\"up\"")) {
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
                String text = Files.readString(model, StandardCharsets.UTF_8);
                Matcher matcher = ELEMENT.matcher(text);
                double minY = Double.POSITIVE_INFINITY;
                while (matcher.find()) {
                    minY = Math.min(minY, Double.parseDouble(matcher.group(1)));
                    minY = Math.min(minY, Double.parseDouble(matcher.group(2)));
                }
                if (!Double.isFinite(minY)) {
                    missingModel.add(model.getFileName().toString());
                    continue;
                }
                checked++;
                if (Math.abs(minY) > 1e-6D) {
                    floating.add(model.getFileName() + " min_y=" + minY);
                }
            }
        }
        assertTrue(missingModel.isEmpty(), () -> "placed models without elements: " + missingModel);
        assertTrue(checked >= 100, "expected at least 100 placed dish models, checked " + checked);
        assertTrue(floating.isEmpty(), () -> "placed dish models floating/sinking off y=0: " + floating);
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
