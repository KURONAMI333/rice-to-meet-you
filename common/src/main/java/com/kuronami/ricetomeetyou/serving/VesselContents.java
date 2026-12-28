package com.kuronami.ricetomeetyou.serving;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;

public final class VesselContents {

    private final VesselDefinition definition;
    private final Function<ItemStack, String> idResolver;
    private final Map<Integer, ItemStack> placed = new HashMap<>();

    public VesselContents(VesselDefinition definition) {
        this(definition, VesselContents::idOf);
    }

    VesselContents(VesselDefinition definition, Function<ItemStack, String> idResolver) {
        this.definition = definition;
        this.idResolver = idResolver;
    }

    public boolean place(float u, float v, ItemStack stack) {
        PlacementGrid grid = this.definition.grid();
        if (!grid.accepts(this.placed.size())) {
            return false;
        }
        if (!this.definition.acceptsItem(resolveId(stack))) {
            return false;
        }
        if (!allowsWithCurrent(stack)) {
            return false;
        }
        int cell;
        if (this.definition.isStacking()) {
            cell = this.placed.size();
            while (this.placed.containsKey(cell)) {
                cell++;
            }
        } else {
            cell = grid.cellFor(u, v);
            if (this.placed.containsKey(cell)) {
                if (isSingleBowlVessel()
                        || "donabe".equals(this.definition.id())
                        || BowlAssembly.canExtendFinishedDish(this.definition.id(), placedItems(), stack)) {
                    cell = firstFreeCell(grid);
                    if (cell < 0) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        this.placed.put(cell, stack.copy());
        return true;
    }

    /** 口から部品を1つ入れられるか。置く場所は右クリックと同じ升目なので、空きが無ければ受けない。 */
    public boolean canPlace(ItemStack stack) {
        if (!this.definition.acceptsItem(resolveId(stack))
                || !this.definition.grid().accepts(this.placed.size())
                || !allowsWithCurrent(stack)) {
            return false;
        }
        if (this.definition.isStacking()) {
            return true;
        }
        return firstFreeCell(this.definition.grid()) >= 0;
    }

    private boolean isSingleBowlVessel() {
        String id = this.definition.id();
        return "donburi".equals(id) || "chawan".equals(id);
    }

    /**
     * 丼・茶碗は1杯分の器。既に完成料理が入っている時は、追い具で上位料理へ変化できる組み合わせか
     * 海鮮丼・ちらしへの刺身追加だけを受け付け、無関係な料理や材料の重ね置きを防ぐ。
     */
    private boolean allowsWithCurrent(ItemStack candidate) {
        if ("donabe".equals(this.definition.id())) {
            if (this.placed.isEmpty()) {
                return true;
            }
            String candidateId = resolveId(candidate);
            for (ItemStack existing : this.placed.values()) {
                if (!candidateId.equals(resolveId(existing))) {
                    return false;
                }
            }
            return true;
        }
        if (!isSingleBowlVessel() || this.placed.isEmpty()) {
            return true;
        }
        boolean hasFinishedDish = false;
        boolean hasVariableBowl = false;
        for (ItemStack existing : this.placed.values()) {
            if (DishEffects.isCatalogDish(existing)) {
                hasFinishedDish = true;
            }
            if (existing.is(ModItems.KAISENDON.get()) || existing.is(ModItems.CHIRASHI.get())) {
                hasVariableBowl = true;
            }
        }
        if (!hasFinishedDish) {
            // 途中材料が入っている丼・茶碗へ無関係な完成料理を重ね置きしない（例: ご飯→博多とんこつ）。
            // ただし緑茶のように別料理の部品になる完成品や、刺身片の上へ海鮮丼/ちらしを合流させる経路は許す。
            if (DishEffects.isCatalogDish(candidate)) {
                if (candidate.is(ModItems.KAISENDON.get()) || candidate.is(ModItems.CHIRASHI.get())) {
                    return this.placed.values().stream().allMatch(SashimiRules::isPiece);
                }
                return BowlAssembly.canExtendFinishedDish(this.definition.id(), placedItems(), candidate);
            }
            return true;
        }
        if (hasVariableBowl) {
            return SashimiRules.isPiece(candidate);
        }
        return BowlAssembly.canExtendFinishedDish(this.definition.id(), placedItems(), candidate);
    }

    private int firstFreeCell(PlacementGrid grid) {
        for (int cell = 0; cell < grid.totalCells(); cell++) {
            if (!this.placed.containsKey(cell)) {
                return cell;
            }
        }
        return -1;
    }

    private String resolveId(ItemStack stack) {
        return this.idResolver.apply(stack);
    }

    private static String idOf(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public ItemStack take(int cell) {
        ItemStack stack = this.placed.remove(cell);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public ItemStack eatNext() {
        if (this.placed.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (this.definition.isStacking()) {
            int highest = Integer.MIN_VALUE;
            for (int cell : this.placed.keySet()) {
                highest = Math.max(highest, cell);
            }
            return this.placed.remove(highest);
        }
        int lowest = Integer.MAX_VALUE;
        for (int cell : this.placed.keySet()) {
            lowest = Math.min(lowest, cell);
        }
        return this.placed.remove(lowest);
    }

    /**
     * 指定の升目を狙って1つ食べる。その升目に料理があればそれを取り、
     * 空なら置かれている升目のうちグリッド上の距離が一番近いもの（同距離は小さい升番号）を取る。
     */
    public ItemStack eatAt(int cell) {
        if (this.placed.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (this.definition.isStacking()) {
            return eatNext();
        }
        ItemStack exact = this.placed.remove(cell);
        if (exact != null) {
            return exact;
        }
        PlacementGrid grid = this.definition.grid();
        int targetColumn = cell % grid.columns();
        int targetRow = cell / grid.columns();
        int nearest = -1;
        int nearestDistance = Integer.MAX_VALUE;
        for (int candidate : this.placed.keySet()) {
            int column = candidate % grid.columns();
            int row = candidate / grid.columns();
            int distance = (column - targetColumn) * (column - targetColumn)
                    + (row - targetRow) * (row - targetRow);
            if (distance < nearestDistance || (distance == nearestDistance && candidate < nearest)) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }
        return nearest < 0 ? ItemStack.EMPTY : this.placed.remove(nearest);
    }

    public boolean isEmpty() {
        return this.placed.isEmpty();
    }

    public int count() {
        return this.placed.size();
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    public List<ItemStack> placedItems() {
        List<ItemStack> result = new ArrayList<>();
        this.placed.values().forEach(stack -> result.add(stack.copy()));
        return result;
    }

    public void replaceAll(ItemStack stack) {
        this.placed.clear();
        if (!stack.isEmpty()) {
            this.placed.put(0, stack.copy());
        }
    }

    public boolean matchesShadow(List<String> shadow) {
        if (shadow == null || shadow.isEmpty() || this.placed.size() != shadow.size()) {
            return false;
        }
        List<String> expected = new ArrayList<>(shadow);
        for (ItemStack stack : this.placed.values()) {
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (!expected.remove(id)) {
                return false;
            }
        }
        return expected.isEmpty();
    }

    public ItemStack returnVessel(ItemStack vessel) {
        return this.placed.isEmpty() ? vessel.copy() : ItemStack.EMPTY;
    }

    public Map<Integer, ItemStack> cellsForPersistence() {
        return this.placed;
    }
}
