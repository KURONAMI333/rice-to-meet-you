package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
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
                (be, side) -> be.holdsFluid() ? fluid(be) : null);
    }

    public static IItemHandler item(DeviceBlockEntity be) {
        return new ItemAdapter(be);
    }

    public static IFluidHandler fluid(DeviceBlockEntity be) {
        return new FluidAdapter(be);
    }

    //? if >=1.21.11 {
    /* private static Identifier fluidId(FluidStack stack) {
    *///?} else {
    private static ResourceLocation fluidId(FluidStack stack) {
    //?}
        return stack.isEmpty() ? null : BuiltInRegistries.FLUID.getKey(stack.getFluid());
    }

    //? if >=1.21.11 {
    /* private static FluidStack fluidStack(Identifier id, int amount) {
    *///?} else {
    private static FluidStack fluidStack(ResourceLocation id, int amount) {
    //?}
        if (id == null || amount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        if (fluid == null || fluid == Fluids.EMPTY) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(fluid, amount);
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
            // 搬入出の口から抜けるのは出来上がりだけ。材料を引き出せるとホッパーが仕込み中の材料を抜く。
            if (slot != DeviceBlockEntity.OUTPUT) {
                return ItemStack.EMPTY;
            }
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
            return fluidStack(this.be.fluidId(), this.be.fluidAmount());
        }

        @Override
        public int getTankCapacity(int tank) {
            return this.be.waterCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            //? if >=1.21.11 {
            /* Identifier id = fluidId(stack);
            *///?} else {
            ResourceLocation id = fluidId(stack);
            //?}
            if (id == null || !id.equals(this.be.acceptedFluid())) {
                return false;
            }
            return this.be.fluidAmount() <= 0 || id.equals(this.be.fluidId());
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return this.be.fillFluid(fluidId(stack), stack.getAmount(), action.simulate());
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            // 求められた種類と中身が違えば何も抜かない（水を油として渡さない）。
            if (stack.isEmpty() || !fluidId(stack).equals(this.be.fluidId())) {
                return FluidStack.EMPTY;
            }
            int amount = this.be.drainFluid(stack.getAmount(), action.simulate());
            return fluidStack(this.be.fluidId(), amount);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            int amount = this.be.drainFluid(maxDrain, action.simulate());
            return fluidStack(this.be.fluidId(), amount);
        }
    }
}
