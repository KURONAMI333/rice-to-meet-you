package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

//? if >=1.21.11 {
/* import java.util.ArrayList;
import java.util.List;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
//? if >=1.21.11 {
/* import net.minecraftforge.capabilities.Capabilities;
import net.minecraftforge.capabilities.RegisterCapabilitiesEvent;
*///?}

//? if >=1.21.11 {
/* import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.transfer.ResourceHandler;
import net.minecraftforge.transfer.fluid.FluidResource;
import net.minecraftforge.transfer.item.ItemResource;
import net.minecraftforge.transfer.transaction.SnapshotJournal;
import net.minecraftforge.transfer.transaction.TransactionContext;

public final class DeviceCapabilities {

    private DeviceCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> item(be));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> be.holdsFluid() ? fluid(be) : null);
    }

    public static ResourceHandler<ItemResource> item(DeviceBlockEntity be) {
        return new ItemAdapter(be);
    }

    public static ResourceHandler<FluidResource> fluid(DeviceBlockEntity be) {
        return new FluidAdapter(be);
    }

    private static Identifier idOf(FluidResource resource) {
        return resource.isEmpty() ? null : BuiltInRegistries.FLUID.getKey(resource.getFluid());
    }

    private static FluidStack stackOf(Identifier id, int amount) {
        if (id == null || amount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.get(id).map(holder -> holder.value()).orElse(null);
        if (fluid == null || fluid == Fluids.EMPTY) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(fluid, amount);
    }

    private static final class ItemAdapter extends SnapshotJournal<ItemAdapter.Snapshot> implements ResourceHandler<ItemResource> {
        private final DeviceBlockEntity be;

        private ItemAdapter(DeviceBlockEntity be) {
            this.be = be;
        }

        @Override
        public int size() {
            return this.be.slotCount();
        }

        @Override
        public ItemResource getResource(int index) {
            return ItemResource.of(this.be.stackInSlot(index));
        }

        @Override
        public long getAmountAsLong(int index) {
            return this.be.stackInSlot(index).getCount();
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return resource.isEmpty() || isValid(index, resource) ? 64 : 0;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return !resource.isEmpty() && index >= 0 && index < DeviceBlockEntity.OUTPUT;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (amount <= 0 || resource.isEmpty() || index < 0 || index >= DeviceBlockEntity.OUTPUT) {
                return 0;
            }
            ItemStack remainder = this.be.insertItem(index, resource.toStack(amount), true);
            int inserted = amount - remainder.getCount();
            if (inserted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            this.be.insertItem(index, resource.toStack(amount), false);
            return inserted;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            // 搬入出の口から抜けるのは出来上がりだけ。材料を引き出せるとホッパーが仕込み中の材料を抜く。
            if (amount <= 0 || resource.isEmpty() || index != DeviceBlockEntity.OUTPUT
                    || !getResource(index).equals(resource)) {
                return 0;
            }
            ItemStack simulated = this.be.extractItem(index, amount, true);
            int extracted = simulated.getCount();
            if (extracted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            this.be.extractItem(index, amount, false);
            return extracted;
        }

        @Override
        protected Snapshot createSnapshot() {
            List<ItemStack> stacks = new ArrayList<>();
            for (int slot = 0; slot < this.be.slotCount(); slot++) {
                stacks.add(this.be.stackInSlot(slot).copy());
            }
            return new Snapshot(stacks);
        }

        @Override
        protected void revertToSnapshot(Snapshot snapshot) {
            for (int slot = 0; slot < this.be.slotCount(); slot++) {
                this.be.setStackInSlot(slot, snapshot.stacks().get(slot).copy());
            }
        }

        private record Snapshot(List<ItemStack> stacks) {
        }
    }

    private static final class FluidAdapter extends SnapshotJournal<FluidAdapter.Snapshot> implements ResourceHandler<FluidResource> {
        private final DeviceBlockEntity be;

        private FluidAdapter(DeviceBlockEntity be) {
            this.be = be;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public FluidResource getResource(int index) {
            return FluidResource.of(stackOf(this.be.fluidId(), this.be.fluidAmount()));
        }

        @Override
        public long getAmountAsLong(int index) {
            return this.be.fluidAmount();
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return resource.isEmpty() || isValid(index, resource) ? this.be.waterCapacity() : 0;
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            Identifier id = idOf(resource);
            if (id == null || !id.equals(this.be.acceptedFluid())) {
                return false;
            }
            return this.be.fluidAmount() <= 0 || id.equals(this.be.fluidId());
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            Identifier id = idOf(resource);
            if (amount <= 0 || id == null) {
                return 0;
            }
            int inserted = this.be.fillFluid(id, amount, true);
            if (inserted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            this.be.fillFluid(id, amount, false);
            return inserted;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            // 求められた種類と中身が違えば何も抜かない（水を油として渡さない）。
            if (amount <= 0 || !resource.equals(getResource(0))) {
                return 0;
            }
            int extracted = this.be.drainFluid(amount, true);
            if (extracted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            this.be.drainFluid(amount, false);
            return extracted;
        }

        @Override
        protected Snapshot createSnapshot() {
            return new Snapshot(getResource(0), this.be.fluidAmount());
        }

        @Override
        protected void revertToSnapshot(Snapshot snapshot) {
            int current = this.be.fluidAmount();
            if (current > 0) {
                this.be.drainFluid(current, false);
            }
            if (snapshot.amount() > 0 && !snapshot.resource().isEmpty()) {
                this.be.fillFluid(BuiltInRegistries.FLUID.getKey(snapshot.resource().getFluid()),
                        snapshot.amount(), false);
            }
        }

        private record Snapshot(FluidResource resource, int amount) {
        }
    }
}
*///?} else {
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

public final class DeviceCapabilities {

    private DeviceCapabilities() {
    }

    public static DeviceProvider create(DeviceBlockEntity be) {
        return new DeviceProvider(be);
    }

    public static IItemHandler item(DeviceBlockEntity be) {
        return new ItemAdapter(be);
    }

    public static IFluidHandler fluid(DeviceBlockEntity be) {
        return new FluidAdapter(be);
    }

    public static FishTankFluidProvider fishTankFluid(FishTankBlockEntity be) {
        return new FishTankFluidProvider(be);
    }

    public static final class FishTankFluidProvider implements ICapabilityProvider {
        private final LazyOptional<IFluidHandler> fluid;

        private FishTankFluidProvider(FishTankBlockEntity be) {
            this.fluid = LazyOptional.of(() -> new FishTankFluidHandler(be));
        }

        /** BE の invalidateCaps から呼ぶ。 */
        public void invalidate() {
            this.fluid.invalidate();
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                return this.fluid.cast();
            }
            return LazyOptional.empty();
        }
    }

    private static java.util.List<FishTankBlockEntity> fishTankCluster(FishTankBlockEntity be) {
        return be.getLevel() == null ? java.util.List.of(be)
                : FishTankBlockEntity.cluster(be.getLevel(), be.getBlockPos());
    }

    private record FishTankFluidHandler(FishTankBlockEntity be) implements IFluidHandler {
        private boolean isWater(FluidStack stack) {
            return !stack.isEmpty() && stack.getFluid() == Fluids.WATER;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            int amount = FishTankBlockEntity.totalWaterMb(fishTankCluster(this.be));
            return amount <= 0 ? FluidStack.EMPTY : new FluidStack(Fluids.WATER, amount);
        }

        @Override
        public int getTankCapacity(int tank) {
            return FishTankBlockEntity.capacityMb(fishTankCluster(this.be));
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isWater(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            if (!isWater(stack)) {
                return 0;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(this.be);
            int accepted = FishTankBlockEntity.addWaterMb(cluster, stack.getAmount(), action.simulate());
            if (accepted > 0 && !action.simulate()) {
                FishTankBlockEntity.sync(cluster);
            }
            return accepted;
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            if (!isWater(stack)) {
                return FluidStack.EMPTY;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(this.be);
            int drained = FishTankBlockEntity.drainWaterMb(cluster, stack.getAmount(), action.simulate());
            if (drained <= 0) {
                return FluidStack.EMPTY;
            }
            if (!action.simulate()) {
                FishTankBlockEntity.sync(cluster);
            }
            return new FluidStack(Fluids.WATER, drained);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(this.be);
            int drained = FishTankBlockEntity.drainWaterMb(cluster, maxDrain, action.simulate());
            if (drained <= 0) {
                return FluidStack.EMPTY;
            }
            if (!action.simulate()) {
                FishTankBlockEntity.sync(cluster);
            }
            return new FluidStack(Fluids.WATER, drained);
        }
    }

    public static final class DeviceProvider implements ICapabilityProvider {

        private final LazyOptional<IItemHandler> item;
        private final LazyOptional<IFluidHandler> fluid;

        private DeviceProvider(DeviceBlockEntity be) {
            this.item = LazyOptional.of(() -> item(be));
            this.fluid = be.holdsFluid() ? LazyOptional.of(() -> fluid(be)) : LazyOptional.empty();
        }

        /** BE の invalidateCaps から呼ぶ。 */
        public void invalidate() {
            this.item.invalidate();
            this.fluid.invalidate();
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap == ForgeCapabilities.ITEM_HANDLER) {
                return this.item.cast();
            }
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                return this.fluid.cast();
            }
            return LazyOptional.empty();
        }
    }

    private static ResourceLocation fluidId(FluidStack stack) {
        return stack.isEmpty() ? null : BuiltInRegistries.FLUID.getKey(stack.getFluid());
    }

    private static FluidStack fluidStack(ResourceLocation id, int amount) {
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
            return this.be.isItemValid(slot, stack);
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
            ResourceLocation id = fluidId(stack);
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
//?}
