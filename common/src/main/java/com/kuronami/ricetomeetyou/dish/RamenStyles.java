package com.kuronami.ricetomeetyou.dish;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RamenStyles {

    public static final String ICHIRAN = "rice_to_meet_you:ichiran_ramen";
    public static final String TONKOTSU = "rice_to_meet_you:tonkotsu_ramen";
    public static final String SHOYU = "rice_to_meet_you:shoyu_ramen";
    public static final String SHIO = "rice_to_meet_you:shio_ramen";
    public static final String MISO = "rice_to_meet_you:miso_ramen";
    public static final String TSUKEMEN = "rice_to_meet_you:tsukemen";
    public static final String JIRO = "rice_to_meet_you:jiro_ramen";

    public static final String THIN = "thin";
    public static final String MEDIUM = "medium";
    public static final String THICK = "thick";

    public static final List<String> ALL = List.of(
            ICHIRAN, TONKOTSU, SHOYU, SHIO, MISO, TSUKEMEN, JIRO);

    public static final Set<String> IDS = Set.copyOf(ALL);

    private static final Map<String, String> WIDTH_BY_DISH = Map.of(
            ICHIRAN, THIN,
            TONKOTSU, THIN,
            SHOYU, MEDIUM,
            SHIO, MEDIUM,
            MISO, THICK,
            TSUKEMEN, THICK,
            JIRO, THICK);

    private RamenStyles() {
    }

    public static boolean isRamen(String dishId) {
        return dishId != null && IDS.contains(dishId);
    }

    public static String widthOfNoodle(String noodleId) {
        if (noodleId == null) {
            return "";
        }
        String base = noodleId.endsWith("_stretched")
                ? noodleId.substring(0, noodleId.length() - "_stretched".length())
                : noodleId;
        return switch (base) {
            case "rice_to_meet_you:boiled_noodles_thin" -> THIN;
            case "rice_to_meet_you:boiled_noodles_medium" -> MEDIUM;
            case "rice_to_meet_you:boiled_noodles_thick" -> THICK;
            default -> "";
        };
    }

    public static boolean matches(String dishId, String noodleId) {
        String expected = WIDTH_BY_DISH.get(dishId);
        return expected != null && expected.equals(widthOfNoodle(noodleId));
    }

    public static String dishIdForWidth(String width) {
        return switch (width == null ? "" : width) {
            case THIN -> TONKOTSU;
            case THICK -> MISO;
            default -> "";
        };
    }

    public static String dishIdForNoodles(String noodleId) {
        return dishIdForWidth(widthOfNoodle(noodleId));
    }
}
