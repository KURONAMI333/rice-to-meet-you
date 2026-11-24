package com.kuronami.ricetomeetyou.serving;

import java.util.List;

import net.minecraft.core.BlockPos;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class ServingVesselMenu extends AbstractContainerMenu {

    private final VesselDefinition definition;
    private VesselBlockEntity vessel;
    /** 器の位置。サーバーは器から、クライアントは画面を開く時の追加データから受け取る。 */
    private BlockPos pos;
    private final List<String> choices;
    private int selected = -1;

    public ServingVesselMenu(MenuType<?> type, int containerId, Inventory inventory,
                             VesselDefinition definition) {
        this(type, containerId, inventory, definition, null);
    }

    public ServingVesselMenu(MenuType<?> type, int containerId, Inventory inventory,
                             VesselDefinition definition, VesselBlockEntity vessel) {
        super(type, containerId);
        this.definition = definition;
        this.vessel = vessel;
        this.choices = definition.menu();
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    public void attachVessel(VesselBlockEntity vessel) {
        this.vessel = vessel;
        if (vessel != null) {
            this.pos = vessel.getBlockPos();
        }
    }

    /** クライアント側のメニューに器の位置を渡す（器の中身はサーバーだけが持つ）。 */
    public void attachPos(BlockPos pos) {
        this.pos = pos;
    }

    /** 器の位置。まだ渡されていなければ null。 */
    public BlockPos pos() {
        return this.pos;
    }

    public VesselBlockEntity vessel() {
        return this.vessel;
    }

    public List<String> choices() {
        return this.choices;
    }

    public int selected() {
        return this.selected;
    }

    public List<String> shadowItems() {
        if (this.selected < 0 || this.selected >= this.choices.size()) {
            return List.of();
        }
        String chosen = this.choices.get(this.selected);
        for (var dish : com.kuronami.ricetomeetyou.dish.DishCatalog.FIXED) {
            if (dish.id().equals(chosen)) {
                return List.of(dish.id());
            }
        }
        return List.of();
    }

    public void select(int index) {
        if (index < 0 || index >= this.choices.size()) {
            return;
        }
        this.selected = index;
        if (this.vessel != null) {
            this.vessel.select(this.choices.get(index));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        select(id);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.vessel != null && this.vessel.isRemoved()) {
            return false;
        }
        //? if >=1.21.11 {
        /*return this.pos == null || player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(this.pos)) <= MAX_DISTANCE_SQR;
        *///?} else {
        return this.pos == null || player.distanceToSqr(this.pos.getCenter()) <= MAX_DISTANCE_SQR;
        //?}
    }

    /** 器から離れて画面が閉じる距離（バニラの箱と同じ 8 ブロック）の2乗。 */
    public static final double MAX_DISTANCE_SQR = 64.0;
}
