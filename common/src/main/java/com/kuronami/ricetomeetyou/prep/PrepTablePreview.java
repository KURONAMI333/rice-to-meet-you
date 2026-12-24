package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.work.PrepTableWorkMotion.GripMode;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Client-safe preview of what the prep table will produce during a GRIP or CUT work.
 * Reads recipes and item/tag data only, never mutates the table, and returns null when the
 * inputs cannot be resolved (for example when the level is missing) instead of throwing.
 */
public final class PrepTablePreview {

    private static final String MODID = "rice_to_meet_you";
    private static final String PUFFERFISH_FILLET = MODID + ":pufferfish_fillet";
    private static final String SASHIMI_PIECE = MODID + ":sashimi_piece";
    private static final String TESSA = MODID + ":tessa";

    private static final String[] ROLL_TOKENS = {
            "makisu", "maki", "futomaki", "tekka_maki", "temaki"
    };

    //? if >=1.21.11 {
    /*public record Result(Identifier itemId, GripMode mode) {
    }
    *///?} else {
    public record Result(ResourceLocation itemId, GripMode mode) {
    }
    //?}

    private PrepTablePreview() {
    }

    /** Resolved finished dish id and forming mode for a GRIP work, or null when it cannot be resolved. */
    public static Result resolveGrip(Level level, ItemStack material, ItemStack second, ItemStack tool) {
        try {
            if (level == null) {
                return null;
            }
            ItemStack first = safe(material);
            ItemStack extra = safe(second);
            ItemStack tableTool = safe(tool);
            if (first.isEmpty()) {
                return null;
            }
            String resultId = null;
            var holder = GripRecipes.find(level, first, extra, ItemStack.EMPTY, tableTool);
            if (holder != null) {
                ItemStack result = holder.value().result();
                if (result != null && !result.isEmpty()) {
                    resultId = idString(result.getItem());
                }
            }
            if (resultId == null || resultId.isEmpty()) {
                String nigiri = NigiriRecipes.outputId(first.getItem());
                if (nigiri != null && !nigiri.isEmpty()) {
                    resultId = nigiri;
                }
            }
            //? if >=1.21.11 {
            /*Identifier parsed = parseId(resultId);
            *///?} else {
            ResourceLocation parsed = parseId(resultId);
            //?}
            if (parsed == null) {
                return null;
            }
            return new Result(parsed, gripMode(first, extra, tableTool, resultId));
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** Resolved forming mode for a GRIP work. Never returns null. */
    public static GripMode gripMode(ItemStack material, ItemStack second, ItemStack tool, String resultId) {
        String toolPath = pathOf(idStringOfStack(tool));
        String materialPath = pathOf(idStringOfStack(material));
        String resultPath = pathOf(resultId);
        if (containsAny(toolPath, ROLL_TOKENS)
                || containsAny(materialPath, ROLL_TOKENS)
                || containsAny(resultPath, ROLL_TOKENS)) {
            return GripMode.ROLL;
        }
        if (toolPath.contains("nerikiri_mold")) {
            return GripMode.MOLD;
        }
        if (resultPath.endsWith("_nigiri")) {
            return GripMode.NIGIRI;
        }
        return GripMode.SHAPE;
    }

    /**
     * Resolved model item id shown while a CUT work slices the material: fillets become sashimi
     * pieces (pufferfish fillet becomes tessa), whole fish become their representative fillet.
     * Returns null when the material is not a fish/fillet or no cutting result exists.
     */
    public static Result resolveCut(ItemStack material) {
        try {
            ItemStack stack = safe(material);
            if (stack.isEmpty()) {
                return null;
            }
            Item item = stack.getItem();
            String id = idString(item);
            if (PUFFERFISH_FILLET.equals(id)) {
                return cutResult(TESSA);
            }
            if (PrepTags.isFillet(stack)) {
                return cutResult(SASHIMI_PIECE);
            }
            if (!PrepTags.isFish(stack) || LiveFish.isLiveFish(stack)
                    || !FilletRegistry.canProduce(item)) {
                return null;
            }
            if (item == Items.SALMON) {
                return cutResult(MODID + ":salmon_fillet");
            }
            if (item == Items.PUFFERFISH) {
                return cutResult(MODID + ":pufferfish_fillet");
            }
            if (item == Items.COD) {
                return cutResult(SASHIMI_PIECE);
            }
            if (isTuna(stack, id)) {
                return cutResult(MODID + ":tuna_akami_fillet");
            }
            if ((MODID + ":raw_yellowtail").equals(id) || stack.is(FishTags.RAW_YELLOWTAIL)) {
                return cutResult(MODID + ":yellowtail_fillet");
            }
            if ((MODID + ":raw_sea_bream").equals(id) || stack.is(FishTags.RAW_SEA_BREAM)) {
                return cutResult(MODID + ":sea_bream_fillet");
            }
            if ((MODID + ":raw_mackerel").equals(id) || stack.is(FishTags.RAW_MACKEREL)) {
                return cutResult(MODID + ":mackerel_fillet");
            }
            if ((MODID + ":raw_eel").equals(id) || stack.is(FishTags.RAW_EEL)) {
                return cutResult(MODID + ":eel_fillet");
            }
            return cutResult(SASHIMI_PIECE);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static boolean isTuna(ItemStack stack, String id) {
        return (MODID + ":raw_tuna").equals(id) || stack.is(FishTags.RAW_TUNA);
    }

    //? if >=1.21.11 {
    /*private static Result cutResult(String rawId) {
        Identifier id = parseId(rawId);
        return id == null ? null : new Result(id, null);
    }

    private static Identifier parseId(String raw) {
        if (raw == null || raw.isEmpty() || "minecraft:air".equals(raw)) {
            return null;
        }
        try {
            return Identifier.tryParse(raw);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String idString(Item item) {
        return item == null ? "" : BuiltInRegistries.ITEM.getKey(item).toString();
    }
    *///?} else {
    private static Result cutResult(String rawId) {
        ResourceLocation id = parseId(rawId);
        return id == null ? null : new Result(id, null);
    }

    private static ResourceLocation parseId(String raw) {
        if (raw == null || raw.isEmpty() || "minecraft:air".equals(raw)) {
            return null;
        }
        try {
            return ResourceLocation.tryParse(raw);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String idString(Item item) {
        return item == null ? "" : BuiltInRegistries.ITEM.getKey(item).toString();
    }
    //?}

    private static String idStringOfStack(ItemStack stack) {
        ItemStack safe = safe(stack);
        return safe.isEmpty() ? "" : idString(safe.getItem());
    }

    private static ItemStack safe(ItemStack stack) {
        return stack == null ? ItemStack.EMPTY : stack;
    }

    private static String pathOf(String id) {
        if (id == null) {
            return "";
        }
        int colon = id.indexOf(':');
        return colon < 0 ? id : id.substring(colon + 1);
    }

    private static boolean containsAny(String value, String[] tokens) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
    }
}
