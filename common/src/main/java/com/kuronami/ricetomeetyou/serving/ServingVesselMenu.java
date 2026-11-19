package com.kuronami.ricetomeetyou.serving;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class ServingVesselMenu extends AbstractContainerMenu {

    private final VesselDefinition definition;

    public ServingVesselMenu(MenuType<?> type, int containerId, Inventory inventory,
                             VesselDefinition definition) {
        super(type, containerId);
        this.definition = definition;
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
