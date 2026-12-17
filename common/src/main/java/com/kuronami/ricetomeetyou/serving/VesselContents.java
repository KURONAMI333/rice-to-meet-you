package com.kuronami.ricetomeetyou.serving;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;

public final class VesselContents {

    private final VesselDefinition definition;
    private final Map<Integer, ItemStack> placed = new HashMap<>();

    public VesselContents(VesselDefinition definition) {
        this.definition = definition;
    }

    public boolean place(float u, float v, ItemStack stack) {
        PlacementGrid grid = this.definition.grid();
        if (!grid.accepts(this.placed.size())) {
            return false;
        }
        if (!this.definition.acceptsItem(idOf(stack))) {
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
                return false;
            }
        }
        this.placed.put(cell, stack.copy());
        return true;
    }

    /** 口から部品を1つ入れられるか。置く場所は右クリックと同じ升目なので、空きが無ければ受けない。 */
    public boolean canPlace(ItemStack stack) {
        if (!this.definition.acceptsItem(idOf(stack)) || !this.definition.grid().accepts(this.placed.size())) {
            return false;
        }
        if (this.definition.isStacking()) {
            return true;
        }
        for (int cell = 0; cell < this.definition.grid().totalCells(); cell++) {
            if (!this.placed.containsKey(cell)) {
                return true;
            }
        }
        return false;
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
