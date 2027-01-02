package com.kuronami.ricetomeetyou.serving;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishPortions;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;

public final class VesselContents {

    public record BiteResult(ItemStack eaten, int maxPortions, int remainingAfter, boolean finished) {
        public static final BiteResult EMPTY = new BiteResult(ItemStack.EMPTY, 0, 0, false);

        public boolean isEmpty() {
            return this.eaten.isEmpty();
        }
    }

    private final VesselDefinition definition;
    private final Function<ItemStack, String> idResolver;
    private final ToIntFunction<ItemStack> portionResolver;
    private final Map<Integer, ItemStack> placed = new HashMap<>();
    private final Map<Integer, Integer> bitesLeft = new HashMap<>();

    public VesselContents(VesselDefinition definition) {
        this(definition, VesselContents::idOf, stack -> DishPortions.maxPortionsOn(definition.id(), stack));
    }

    VesselContents(VesselDefinition definition, Function<ItemStack, String> idResolver) {
        this(definition, idResolver, stack -> DishPortions.maxPortionsOn(definition.id(), idResolver.apply(stack)));
    }

    VesselContents(VesselDefinition definition, Function<ItemStack, String> idResolver,
                   ToIntFunction<ItemStack> portionResolver) {
        this.definition = definition;
        this.idResolver = idResolver;
        this.portionResolver = portionResolver;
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
            cell = "donabe".equals(this.definition.id()) ? 0 : grid.cellFor(u, v);
            if (this.placed.containsKey(cell)) {
                if (isSingleBowlVessel()
                        || BowlAssembly.canExtendFinishedDish(this.definition.id(), placedItems(), stack)
                        || canExtendSashimiOnPlate(stack)) {
                    cell = firstFreeCell(grid);
                    if (cell < 0) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        this.bitesLeft.remove(cell);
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
     * 土鍋は 1 品（4 杯分）で満杯、丼・茶碗は 1 杯分の器（追い具・刺身追加のみ許可）、
     * 皿などの複数セル器は {@code maxPortions > 1}（大皿主菜）を空の時だけ許可し、
     * {@code maxPortions == 1} の小品同士のみ複数載せを許す。
     */
    private boolean allowsWithCurrent(ItemStack candidate) {
        if ("donabe".equals(this.definition.id())) {
            return this.placed.isEmpty();
        }
        if (!isSingleBowlVessel()) {
            if (this.placed.isEmpty()) {
                return true;
            }
            if (hasAnyPartiallyEaten()) {
                return false;
            }
            if ("plate".equals(this.definition.id())
                    && (BowlAssembly.canExtendFinishedDish("plate", placedItems(), candidate)
                            || canExtendSashimiOnPlate(candidate))) {
                return true;
            }
            int candidatePortions = Math.max(1, this.portionResolver.applyAsInt(candidate));
            if (candidatePortions > 1) {
                return false;
            }
            for (int cell : this.placed.keySet()) {
                if (maxPortions(cell) > 1) {
                    return false;
                }
            }
            return true;
        }
        if (this.placed.isEmpty()) {
            return true;
        }
        if (hasAnyPartiallyEaten()) {
            return false;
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

    private boolean canExtendSashimiOnPlate(ItemStack candidate) {
        return "plate".equals(this.definition.id())
                && "rice_to_meet_you:sashimi_piece".equals(resolveId(candidate))
                && !this.placed.isEmpty()
                && this.placed.values().stream().allMatch(stack -> {
                    String id = resolveId(stack);
                    return "rice_to_meet_you:sashimi".equals(id)
                            || "rice_to_meet_you:sashimi_piece".equals(id);
                });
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
        return BowlAssembly.canonicalPartId(stack);
    }

    public int maxPortions(int cell) {
        ItemStack stack = this.placed.get(cell);
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        return Math.max(1, this.portionResolver.applyAsInt(stack));
    }

    public int bitesRemaining(int cell) {
        ItemStack stack = this.placed.get(cell);
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        int max = maxPortions(cell);
        Integer recorded = this.bitesLeft.get(cell);
        if (recorded == null) {
            return max;
        }
        return Math.max(1, Math.min(max, recorded));
    }

    public boolean isPartiallyEaten(int cell) {
        ItemStack stack = this.placed.get(cell);
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return bitesRemaining(cell) < maxPortions(cell);
    }

    public boolean hasAnyPartiallyEaten() {
        for (int cell : this.placed.keySet()) {
            if (isPartiallyEaten(cell)) {
                return true;
            }
        }
        return false;
    }

    public Map<Integer, Integer> bitesForPersistence() {
        return this.bitesLeft;
    }

    public void setBitesRemaining(int cell, int remaining) {
        if (!this.placed.containsKey(cell)) {
            return;
        }
        int max = maxPortions(cell);
        if (remaining >= max) {
            this.bitesLeft.remove(cell);
        } else {
            this.bitesLeft.put(cell, Math.max(1, remaining));
        }
    }

    public ItemStack take(int cell) {
        if (isPartiallyEaten(cell)) {
            return ItemStack.EMPTY;
        }
        this.bitesLeft.remove(cell);
        ItemStack stack = this.placed.remove(cell);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public boolean canTakeAt(int cell) {
        int target = targetCellFor(cell);
        return target >= 0 && !isPartiallyEaten(target) && this.placed.containsKey(target);
    }

    public ItemStack takeAt(int cell) {
        int target = targetCellFor(cell);
        return target < 0 ? ItemStack.EMPTY : take(target);
    }

    public ItemStack peekNext() {
        int cell = nextCell();
        return cell < 0 ? ItemStack.EMPTY : this.placed.get(cell);
    }

    public ItemStack peekAt(int cell) {
        int target = targetCellFor(cell);
        return target < 0 ? ItemStack.EMPTY : this.placed.get(target);
    }

    public BiteResult biteNext() {
        int cell = nextCell();
        return cell < 0 ? BiteResult.EMPTY : biteCell(cell);
    }

    public BiteResult biteAt(int cell) {
        int target = targetCellFor(cell);
        return target < 0 ? BiteResult.EMPTY : biteCell(target);
    }

    private BiteResult biteCell(int cell) {
        ItemStack stack = this.placed.get(cell);
        if (stack == null || stack.isEmpty()) {
            return BiteResult.EMPTY;
        }
        int max = maxPortions(cell);
        int remaining = bitesRemaining(cell);
        if (remaining <= 1) {
            this.placed.remove(cell);
            this.bitesLeft.remove(cell);
            return new BiteResult(stack, max, 0, true);
        }
        int nextRemaining = remaining - 1;
        this.bitesLeft.put(cell, nextRemaining);
        return new BiteResult(stack.copy(), max, nextRemaining, false);
    }

    public ItemStack eatNext() {
        int cell = nextCell();
        if (cell < 0) {
            return ItemStack.EMPTY;
        }
        this.bitesLeft.remove(cell);
        return this.placed.remove(cell);
    }

    /**
     * 指定の升目を狙って1つ食べる。その升目に料理があればそれを取り、
     * 空なら置かれている升目のうちグリッド上の距離が一番近いもの（同距離は小さい升番号）を取る。
     */
    public ItemStack eatAt(int cell) {
        int target = targetCellFor(cell);
        if (target < 0) {
            return ItemStack.EMPTY;
        }
        this.bitesLeft.remove(target);
        return this.placed.remove(target);
    }

    private int nextCell() {
        if (this.placed.isEmpty()) {
            return -1;
        }
        if (this.definition.isStacking()) {
            int highest = Integer.MIN_VALUE;
            for (int cell : this.placed.keySet()) {
                highest = Math.max(highest, cell);
            }
            return highest;
        }
        int lowest = Integer.MAX_VALUE;
        for (int cell : this.placed.keySet()) {
            lowest = Math.min(lowest, cell);
        }
        return lowest;
    }

    private int targetCellFor(int cell) {
        if (this.placed.isEmpty()) {
            return -1;
        }
        if (this.definition.isStacking()) {
            return nextCell();
        }
        if (this.placed.containsKey(cell)) {
            return cell;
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
        return nearest;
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
        this.bitesLeft.clear();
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
