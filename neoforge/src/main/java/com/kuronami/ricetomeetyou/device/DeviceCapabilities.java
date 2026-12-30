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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

//? if >=1.21.11 {
/* import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class DeviceCapabilities {

    private DeviceCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> item(be));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.DEVICE_TYPE.get(),
                (be, side) -> be.holdsFluid() ? fluid(be) : null);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.FISH_TANK_TYPE.get(),
                (be, side) -> fishTankFluid(be));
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
            return !resource.isEmpty() && index >= 0 && index < DeviceBlockEntity.OUTPUT
                    && this.be.isItemValid(index, resource.toStack());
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

    private static final java.util.Map<FishTankBlockEntity, FishTankWaterJournal> FISH_TANK_JOURNALS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    public static ResourceHandler<FluidResource> fishTankFluid(FishTankBlockEntity be) {
        return new FishTankFluidAdapter(be);
    }

    private static java.util.List<FishTankBlockEntity> fishTankCluster(FishTankBlockEntity be) {
        return be.getLevel() == null ? java.util.List.of(be)
                : FishTankBlockEntity.cluster(be.getLevel(), be.getBlockPos());
    }

    private static FishTankWaterJournal fishTankJournal(java.util.List<FishTankBlockEntity> cluster,
                                                        FishTankBlockEntity fallback) {
        FishTankBlockEntity anchor = FishTankBlockEntity.canonicalAnchor(cluster);
        if (anchor == null) {
            anchor = fallback;
        }
        return FISH_TANK_JOURNALS.computeIfAbsent(anchor, FishTankWaterJournal::new);
    }

    private static final class FishTankWaterJournal extends SnapshotJournal<Integer> {
        private final java.lang.ref.WeakReference<FishTankBlockEntity> anchorRef;

        private FishTankWaterJournal(FishTankBlockEntity anchor) {
            this.anchorRef = new java.lang.ref.WeakReference<>(anchor);
        }

        @Override
        protected Integer createSnapshot() {
            FishTankBlockEntity anchor = this.anchorRef.get();
            return anchor == null ? 0 : FishTankBlockEntity.totalWaterMb(fishTankCluster(anchor));
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            FishTankBlockEntity anchor = this.anchorRef.get();
            if (anchor == null) {
                return;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(anchor);
            FishTankBlockEntity.distributeWaterMb(cluster, snapshot);
            FishTankBlockEntity.sync(cluster);
        }
    }

    private static final class FishTankFluidAdapter implements ResourceHandler<FluidResource> {
        private final FishTankBlockEntity be;

        private FishTankFluidAdapter(FishTankBlockEntity be) {
            this.be = be;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public FluidResource getResource(int index) {
            int amount = FishTankBlockEntity.totalWaterMb(fishTankCluster(this.be));
            return amount <= 0 ? FluidResource.of(FluidStack.EMPTY)
                    : FluidResource.of(new FluidStack(Fluids.WATER, amount));
        }

        @Override
        public long getAmountAsLong(int index) {
            return FishTankBlockEntity.totalWaterMb(fishTankCluster(this.be));
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return FishTankBlockEntity.capacityMb(fishTankCluster(this.be));
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            Identifier id = idOf(resource);
            return id != null && id.equals(BuiltInRegistries.FLUID.getKey(Fluids.WATER));
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (amount <= 0 || !isValid(index, resource)) {
                return 0;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(this.be);
            int inserted = FishTankBlockEntity.addWaterMb(cluster, amount, true);
            if (inserted <= 0) {
                return 0;
            }
            fishTankJournal(cluster, this.be).updateSnapshots(transaction);
            FishTankBlockEntity.addWaterMb(cluster, inserted, false);
            FishTankBlockEntity.sync(cluster);
            return inserted;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (amount <= 0 || !resource.equals(getResource(0))) {
                return 0;
            }
            java.util.List<FishTankBlockEntity> cluster = fishTankCluster(this.be);
            int extracted = FishTankBlockEntity.drainWaterMb(cluster, amount, true);
            if (extracted <= 0) {
                return 0;
            }
            fishTankJournal(cluster, this.be).updateSnapshots(transaction);
            FishTankBlockEntity.drainWaterMb(cluster, extracted, false);
            FishTankBlockEntity.sync(cluster);
            return extracted;
        }
    }
}
*///?} else {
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
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.FISH_TANK_TYPE.get(),
                (be, side) -> fishTankFluid(be));
    }

    public static IItemHandler item(DeviceBlockEntity be) {
        return new ItemAdapter(be);
    }

    public static IFluidHandler fluid(DeviceBlockEntity be) {
        return new FluidAdapter(be);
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

    public static IFluidHandler fishTankFluid(FishTankBlockEntity be) {
        return new FishTankFluidHandler(be);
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
}
//?}
