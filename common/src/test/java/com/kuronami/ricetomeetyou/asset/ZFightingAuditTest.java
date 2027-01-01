package com.kuronami.ricetomeetyou.asset;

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
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * {@code models/placed/**} と {@code models/block/**} の全 JSON モデルについて、
 * 同一平面上で重なり合う要素ペア（Z-fighting）が存在しないことを検証する。
 */
class ZFightingAuditTest {

    private static final String MODID = "rice_to_meet_you";
    private static final double PLANE_TOLERANCE = 0.005D;
    private static final double OVERLAP_TOLERANCE = 0.02D;
    private static final double AREA_TOLERANCE = 0.0004D;
    private static final double ROT_EPS = 1e-6D;

    @Test
    void allPlacedAndBlockModelsAreFreeOfZFighting() throws IOException {
        Path modelsRoot = commonRoot().resolve("src/main/resources/assets/" + MODID + "/models");
        List<Path> modelFiles = new ArrayList<>();
        for (String subDir : List.of("placed", "block")) {
            Path dir = modelsRoot.resolve(subDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().endsWith(".json"))
                        .forEach(modelFiles::add);
            }
        }
        Collections.sort(modelFiles);

        List<String> violations = new ArrayList<>();
        int checkedModels = 0;

        for (Path file : modelFiles) {
            JsonObject json = parse(file);
            checkedModels++;
            if (!json.has("elements") || !json.get("elements").isJsonArray()) {
                continue;
            }
            JsonArray elements = json.getAsJsonArray("elements");
            List<ElementBox> boxes = new ArrayList<>(elements.size());
            for (int i = 0; i < elements.size(); i++) {
                boxes.add(parseElement(elements.get(i).getAsJsonObject()));
            }
            String relPath = modelsRoot.relativize(file).toString().replace('\\', '/');
            for (int i = 0; i < boxes.size(); i++) {
                ElementBox a = boxes.get(i);
                for (int j = i + 1; j < boxes.size(); j++) {
                    ElementBox b = boxes.get(j);
                    checkPair(relPath, i, a, j, b, violations);
                }
            }
        }

        int totalChecked = checkedModels;
        assertTrue(totalChecked >= 1000,
                () -> "Expected at least 1000 placed/block models, checked " + totalChecked);
        assertTrue(violations.isEmpty(),
                () -> "Detected " + violations.size() + " Z-fighting face pair(s):\n"
                        + String.join("\n", violations));
    }

    private static void checkPair(
            String relPath,
            int idxA,
            ElementBox a,
            int idxB,
            ElementBox b,
            List<String> out) {
        if (sameRotation(a.rotation, b.rotation)) {
            checkSameRotationFace(relPath, idxA, a, idxB, b, "west", a.from[0], b.from[0], 1, 2, out);
            checkSameRotationFace(relPath, idxA, a, idxB, b, "east", a.to[0], b.to[0], 1, 2, out);
            checkSameRotationFace(relPath, idxA, a, idxB, b, "down", a.from[1], b.from[1], 0, 2, out);
            checkSameRotationFace(relPath, idxA, a, idxB, b, "up", a.to[1], b.to[1], 0, 2, out);
            checkSameRotationFace(relPath, idxA, a, idxB, b, "north", a.from[2], b.from[2], 0, 1, out);
            checkSameRotationFace(relPath, idxA, a, idxB, b, "south", a.to[2], b.to[2], 0, 1, out);
            return;
        }

        boolean aYOk = a.rotation == null || "y".equals(a.rotation.axis);
        boolean bYOk = b.rotation == null || "y".equals(b.rotation.axis);
        if (!aYOk || !bYOk) {
            return;
        }

        checkYRotatedHorizontalFace(relPath, idxA, a, idxB, b, "up", a.to[1], b.to[1], out);
        checkYRotatedHorizontalFace(relPath, idxA, a, idxB, b, "down", a.from[1], b.from[1], out);
    }

    private static void checkSameRotationFace(
            String relPath,
            int idxA,
            ElementBox a,
            int idxB,
            ElementBox b,
            String faceName,
            double planeA,
            double planeB,
            int uAxis,
            int vAxis,
            List<String> out) {
        if (!a.faces.has(faceName) || !b.faces.has(faceName)) {
            return;
        }
        if (Math.abs(planeA - planeB) >= PLANE_TOLERANCE) {
            return;
        }
        double overlapU = intervalOverlap(a.from[uAxis], a.to[uAxis], b.from[uAxis], b.to[uAxis]);
        double overlapV = intervalOverlap(a.from[vAxis], a.to[vAxis], b.from[vAxis], b.to[vAxis]);
        if (overlapU > OVERLAP_TOLERANCE && overlapV > OVERLAP_TOLERANCE) {
            out.add(String.format(
                    Locale.ROOT,
                    "%s [%d] vs [%d] %s (plane %.4f vs %.4f, overlap=%.3fx%.3f)",
                    relPath, idxA, idxB, faceName, planeA, planeB, overlapU, overlapV));
        }
    }

    private static void checkYRotatedHorizontalFace(
            String relPath,
            int idxA,
            ElementBox a,
            int idxB,
            ElementBox b,
            String faceName,
            double planeA,
            double planeB,
            List<String> out) {
        if (!a.faces.has(faceName) || !b.faces.has(faceName)) {
            return;
        }
        if (Math.abs(planeA - planeB) >= PLANE_TOLERANCE) {
            return;
        }
        List<double[]> polyA = rectCornersXZ(a);
        List<double[]> polyB = rectCornersXZ(b);
        List<double[]> clipped = clipConvex(polyA, polyB);
        double area = Math.abs(polygonArea(clipped));
        if (area > AREA_TOLERANCE) {
            out.add(String.format(
                    Locale.ROOT,
                    "%s [%d] vs [%d] %s (y-rot plane %.4f vs %.4f, area=%.4f)",
                    relPath, idxA, idxB, faceName, planeA, planeB, area));
        }
    }

    private static double intervalOverlap(double a0, double a1, double b0, double b1) {
        double lo = Math.max(Math.min(a0, a1), Math.min(b0, b1));
        double hi = Math.min(Math.max(a0, a1), Math.max(b0, b1));
        return hi - lo;
    }

    private static boolean sameRotation(RotationSpec a, RotationSpec b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.axis.equals(b.axis)
                && Math.abs(a.angle - b.angle) < ROT_EPS
                && Math.abs(a.origin[0] - b.origin[0]) < ROT_EPS
                && Math.abs(a.origin[1] - b.origin[1]) < ROT_EPS
                && Math.abs(a.origin[2] - b.origin[2]) < ROT_EPS;
    }

    private static List<double[]> rectCornersXZ(ElementBox box) {
        double fx = box.from[0];
        double fz = box.from[2];
        double tx = box.to[0];
        double tz = box.to[2];
        double[][] raw = {{fx, fz}, {tx, fz}, {tx, tz}, {fx, tz}};
        List<double[]> corners = new ArrayList<>(4);
        if (box.rotation == null) {
            Collections.addAll(corners, raw);
            return corners;
        }
        double ox = box.rotation.origin[0];
        double oz = box.rotation.origin[2];
        double rad = Math.toRadians(box.rotation.angle);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        for (double[] p : raw) {
            double dx = p[0] - ox;
            double dz = p[1] - oz;
            corners.add(new double[]{
                    ox + dx * cos + dz * sin,
                    oz - dx * sin + dz * cos
            });
        }
        return corners;
    }

    private static List<double[]> clipConvex(List<double[]> subject, List<double[]> clip) {
        List<double[]> clipPoly = new ArrayList<>(clip);
        if (polygonArea(clipPoly) < 0.0D) {
            Collections.reverse(clipPoly);
        }
        List<double[]> output = new ArrayList<>(subject);
        int n = clipPoly.size();
        for (int i = 0; i < n; i++) {
            double[] a = clipPoly.get(i);
            double[] b = clipPoly.get((i + 1) % n);
            double ex = b[0] - a[0];
            double ey = b[1] - a[1];
            List<double[]> input = output;
            output = new ArrayList<>();
            if (input.isEmpty()) {
                break;
            }
            double[] prev = input.get(input.size() - 1);
            double prevSide = ex * (prev[1] - a[1]) - ey * (prev[0] - a[0]);
            for (double[] cur : input) {
                double curSide = ex * (cur[1] - a[1]) - ey * (cur[0] - a[0]);
                if (curSide >= -1e-12D) {
                    if (prevSide < -1e-12D) {
                        output.add(segmentIntersect(prev, cur, a, ex, ey));
                    }
                    output.add(cur);
                } else if (prevSide >= -1e-12D) {
                    output.add(segmentIntersect(prev, cur, a, ex, ey));
                }
                prev = cur;
                prevSide = curSide;
            }
        }
        return output;
    }

    private static double[] segmentIntersect(double[] p, double[] q, double[] origin, double ex, double ey) {
        double rx = q[0] - p[0];
        double ry = q[1] - p[1];
        double denom = rx * ey - ry * ex;
        if (Math.abs(denom) < 1e-12D) {
            return q;
        }
        double t = ((origin[0] - p[0]) * ey - (origin[1] - p[1]) * ex) / denom;
        return new double[]{p[0] + t * rx, p[1] + t * ry};
    }

    private static double polygonArea(List<double[]> poly) {
        if (poly.size() < 3) {
            return 0.0D;
        }
        double sum = 0.0D;
        int n = poly.size();
        for (int i = 0; i < n; i++) {
            double[] p1 = poly.get(i);
            double[] p2 = poly.get((i + 1) % n);
            sum += p1[0] * p2[1] - p2[0] * p1[1];
        }
        return 0.5D * sum;
    }

    private static ElementBox parseElement(JsonObject obj) {
        double[] from = vec3(obj.getAsJsonArray("from"));
        double[] to = vec3(obj.getAsJsonArray("to"));
        JsonObject faces = obj.has("faces") && obj.get("faces").isJsonObject()
                ? obj.getAsJsonObject("faces")
                : new JsonObject();
        RotationSpec rotation = null;
        if (obj.has("rotation") && obj.get("rotation").isJsonObject()) {
            JsonObject rotObj = obj.getAsJsonObject("rotation");
            double angle = rotObj.has("angle") ? rotObj.get("angle").getAsDouble() : 0.0D;
            if (Math.abs(angle) >= 1e-9D) {
                String axis = rotObj.has("axis") ? rotObj.get("axis").getAsString() : "";
                double[] origin = rotObj.has("origin")
                        ? vec3(rotObj.getAsJsonArray("origin"))
                        : new double[]{8.0D, 8.0D, 8.0D};
                rotation = new RotationSpec(axis, angle, origin);
            }
        }
        return new ElementBox(from, to, faces, rotation);
    }

    private static double[] vec3(JsonArray arr) {
        return new double[]{
                arr.get(0).getAsDouble(),
                arr.get(1).getAsDouble(),
                arr.get(2).getAsDouble()
        };
    }

    private static JsonObject parse(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            return parsed.getAsJsonObject();
        }
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(base.resolve("src/main/resources/assets/" + MODID))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }

    private static final class ElementBox {
        final double[] from;
        final double[] to;
        final JsonObject faces;
        final RotationSpec rotation;

        ElementBox(double[] from, double[] to, JsonObject faces, RotationSpec rotation) {
            this.from = from;
            this.to = to;
            this.faces = faces;
            this.rotation = rotation;
        }
    }

    private static final class RotationSpec {
        final String axis;
        final double angle;
        final double[] origin;

        RotationSpec(String axis, double angle, double[] origin) {
            this.axis = axis;
            this.angle = angle;
            this.origin = origin;
        }
    }
}
