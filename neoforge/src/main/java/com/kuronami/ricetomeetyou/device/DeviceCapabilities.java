package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public final class DeviceCapabilities {

    private DeviceCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> item(be));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> be.holdsWater() ? fluid(be) : null);
    }

    public static IItemHandler item(DeviceBlockEntity be) {
        return new ItemAdapter(be);
    }

    public static IFluidHandler fluid(DeviceBlockEntity be) {
        return new FluidAdapter(be);
    }

    private static FluidStack water(int amount) {
        return amount <= 0 ? FluidStack.EMPTY
                : new FluidStack(net.minecraft.world.level.material.Fluids.WATER, amount);
    }

    private record ItemAdapter(DeviceBlockEntity be) implements IItemHandler {

        @Override
        public int getSlots() {
            return this.be.slotCount();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return this.be.stackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return this.be.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return this.be.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.be.isItemValid(slot);
        }
    }

    private record FluidAdapter(DeviceBlockEntity be) implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return water(this.be.waterAmount());
        }

        @Override
        public int getTankCapacity(int tank) {
            return this.be.waterCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return this.be.holdsWater() && stack.is(net.minecraft.world.level.material.Fluids.WATER);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            if (!stack.is(net.minecraft.world.level.material.Fluids.WATER)) {
                return 0;
            }
            return this.be.fillWater(stack.getAmount(), action.simulate());
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            int amount = this.be.drainWater(stack.getAmount(), action.simulate());
            return water(amount);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            int amount = this.be.drainWater(maxDrain, action.simulate());
            return water(amount);
        }
    }
}
