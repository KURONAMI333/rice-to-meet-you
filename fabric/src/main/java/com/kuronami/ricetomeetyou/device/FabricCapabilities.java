package com.kuronami.ricetomeetyou.device;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.storage.ItemPort;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

/** NeoForge の capability と同じ面・同じ出し入れ規則を Fabric Transfer API で作る。 */
public final class FabricCapabilities {

    private FabricCapabilities() {
    }

    public static void register() {
        ItemStorage.SIDED.registerForBlockEntity(
                (be, side) -> itemStorage(be.slotCount(), be::stackInSlot, be::insertItem, be::extractItem,
                        (slot, stack) -> be.isItemValid(slot, stack), DeviceBlockEntity.OUTPUT, be::setStackInSlot),
                ModBlockEntities.DEVICE_TYPE.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.holdsFluid() ? new DeviceFluidStorage(be) : null,
                ModBlockEntities.DEVICE_TYPE.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> new FishTankFluidStorage(be),
                ModBlockEntities.FISH_TANK_TYPE.get());

        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.FOOD_STORAGE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.TOOL_RACK.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.FISH_TANK_TYPE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.TRAP.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.ISO_TUB.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.VESSEL_TYPE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ofPort(be.itemPort()),
                ModBlockEntities.PREP_TABLE.get());
    }

    private static Storage<ItemVariant> ofPort(ItemPort port) {
        return itemStorage(port.getSlots(), port::getStackInSlot, port::insertItem, port::extractItem,
                port::isItemValid, -1, null);
    }

    private static Storage<ItemVariant> itemStorage(int slots, SlotReader reader, Inserter inserter,
                                                     Extractor extractor, Validator validator, int outputSlot) {
        return itemStorage(slots, reader, inserter, extractor, validator, outputSlot, null);
    }

    private static Storage<ItemVariant> itemStorage(int slots, SlotReader reader, Inserter inserter,
                                                     Extractor extractor, Validator validator, int outputSlot,
                                                     SlotWriter writer) {
        return new ItemStorageImpl(slots, reader, inserter, extractor, validator, outputSlot, writer);
    }

    @FunctionalInterface
    private interface SlotReader {
        ItemStack read(int slot);
    }

    @FunctionalInterface
    private interface Inserter {
        ItemStack insert(int slot, ItemStack stack, boolean simulate);
    }

    @FunctionalInterface
    private interface Extractor {
        ItemStack extract(int slot, int amount, boolean simulate);
    }

    @FunctionalInterface
    private interface Validator {
        boolean valid(int slot, ItemStack stack);
    }

    @FunctionalInterface
    private interface SlotWriter {
        void write(int slot, ItemStack stack);
    }

    private record Change(int slot, ItemVariant resource, long amount, boolean insertion, ItemStack previous) {

    }

    private static final class ItemStorageImpl implements Storage<ItemVariant> {

        private final int slots;
        private final SlotReader reader;
        private final Inserter inserter;
        private final Extractor extractor;
        private final Validator validator;
        private final int outputSlot;
        private final SlotWriter writer;

        private ItemStorageImpl(int slots, SlotReader reader, Inserter inserter, Extractor extractor,
                                Validator validator, int outputSlot, SlotWriter writer) {

            this.slots = slots;
            this.reader = reader;
            this.inserter = inserter;
            this.extractor = extractor;
            this.validator = validator;
            this.outputSlot = outputSlot;
            this.writer = writer;

        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0) {
                return 0;
            }
            List<Change> changes = new ArrayList<>();
            long inserted = 0;
            for (int slot = 0; slot < this.slots && inserted < maxAmount; slot++) {
                int count = (int) Math.min(maxAmount - inserted, Integer.MAX_VALUE);
                ItemStack stack = resource.toStack(count);
                if (!this.validator.valid(slot, stack)) {
                    continue;
                }
                ItemStack remaining = this.inserter.insert(slot, stack, false);
                long moved = count - remaining.getCount();
                if (moved > 0) {
                    changes.add(new Change(slot, resource, moved, true, ItemStack.EMPTY));
                    inserted += moved;
                }
            }
            if (!changes.isEmpty()) {
                transaction.addCloseCallback((context, result) -> {
                    if (result.wasAborted()) {
                        for (Change change : changes) {
                            this.extractor.extract(change.slot(), (int) change.amount(), false);
                        }
                    }
                });
            }
            return inserted;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0) {
                return 0;
            }
            int first = this.outputSlot >= 0 ? this.outputSlot : 0;
            int last = this.outputSlot >= 0 ? this.outputSlot + 1 : this.slots;
            List<Change> changes = new ArrayList<>();
            long extracted = 0;
            for (int slot = first; slot < last && extracted < maxAmount; slot++) {
                ItemStack current = this.reader.read(slot);
                if (current.isEmpty() || !resource.matches(current)) {
                    continue;
                }
                int count = (int) Math.min(maxAmount - extracted, Integer.MAX_VALUE);
                ItemStack previous = current.copy();
                ItemStack result = this.extractor.extract(slot, count, false);
                if (result.isEmpty()) {
                    continue;
                }
                changes.add(new Change(slot, ItemVariant.of(result), result.getCount(), false, previous));
                extracted += result.getCount();
            }
            if (!changes.isEmpty()) {
                transaction.addCloseCallback((context, result) -> {
                    if (result.wasAborted()) {
                        //? if >=26.1 {
                        /*for (Change change : changes) {
                            ItemStack restored = change.resource().toStack((int) change.amount());
                            if (this.writer != null) {
                                this.writer.write(change.slot(), restored);
                            } else {
                                this.inserter.insert(change.slot(), restored, false);
                            }
                        }
                        *///?} else {
                        if (this.writer != null) {
                            for (int i = changes.size() - 1; i >= 0; i--) {
                                Change change = changes.get(i);
                                this.writer.write(change.slot(), change.previous().copy());
                            }
                        } else {
                            for (Change change : changes) {
                                this.inserter.insert(change.slot(), change.resource().toStack((int) change.amount()), false);
                            }
                        }
                        //?}
                    }
                });
            }
            return extracted;
        }

        @Override
        public Iterator<StorageView<ItemVariant>> iterator() {
            List<StorageView<ItemVariant>> views = new ArrayList<>();
            for (int slot = 0; slot < this.slots; slot++) {
                ItemStack stack = this.reader.read(slot);
                if (!stack.isEmpty()) {
                    views.add(new View(slot, ItemVariant.of(stack), stack.getCount()));
                }
            }
            return views.iterator();
        }

        private final class View implements StorageView<ItemVariant> {

            private final int slot;
            private final ItemVariant resource;
            private final long amount;

            private View(int slot, ItemVariant resource, long amount) {
                this.slot = slot;
                this.resource = resource;
                this.amount = amount;
            }

            @Override
            public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
                if (!resource.equals(this.resource)) {
                    return 0;
                }
                return ItemStorageImpl.this.extract(resource, Math.min(maxAmount, this.amount), transaction);
            }

            @Override
            public boolean isResourceBlank() {
                return this.resource.isBlank();
            }

            @Override
            public ItemVariant getResource() {
                return this.resource;
            }

            @Override
            public long getAmount() {
                return this.amount;
            }

            @Override
            public long getCapacity() {
                return 64;
            }
        }
    }

    /** Fabric Transfer API の 1 mB あたりの droplet 数（1 バケツ = 81000 droplet = 1000 mB）。 */
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;

    private static final Map<DeviceBlockEntity, DeviceFluidSnapshot> DEVICE_FLUID_SNAPSHOTS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<FishTankBlockEntity, FishTankWaterSnapshot> FISH_TANK_SNAPSHOTS =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static Storage<FluidVariant> fishTankFluid(FishTankBlockEntity be) {
        return new FishTankFluidStorage(be);
    }

    static long fishTankAmountDroplets(FishTankBlockEntity be) {
        List<FishTankBlockEntity> cluster = be.getLevel() == null ? List.of(be)
                : FishTankBlockEntity.cluster(be.getLevel(), be.getBlockPos());
        return FishTankBlockEntity.totalWaterMb(cluster) * DROPLETS_PER_MB;
    }

    static long fishTankCapacityDroplets(FishTankBlockEntity be) {
        List<FishTankBlockEntity> cluster = be.getLevel() == null ? List.of(be)
                : FishTankBlockEntity.cluster(be.getLevel(), be.getBlockPos());
        return FishTankBlockEntity.capacityMb(cluster) * DROPLETS_PER_MB;
    }

    private static final class DeviceFluidSnapshot extends SnapshotParticipant<DeviceFluidSnapshot.State> {
        private final WeakReference<DeviceBlockEntity> beRef;

        private DeviceFluidSnapshot(DeviceBlockEntity be) {
            this.beRef = new WeakReference<>(be);
        }

        //? if >=1.21.11 {
        /*private record State(Identifier fluidId, int amountMb) {}
        *///?} else {
        private record State(ResourceLocation fluidId, int amountMb) {}
        //?}

        @Override
        protected State createSnapshot() {
            DeviceBlockEntity be = this.beRef.get();
            return be == null ? new State(null, 0) : new State(be.fluidId(), be.fluidAmount());
        }

        @Override
        protected void readSnapshot(State snapshot) {
            DeviceBlockEntity be = this.beRef.get();
            if (be == null) {
                return;
            }
            int current = be.fluidAmount();
            if (current > 0) {
                be.drainFluid(current, false);
            }
            if (snapshot.amountMb() > 0 && snapshot.fluidId() != null) {
                be.fillFluid(snapshot.fluidId(), snapshot.amountMb(), false);
            }
        }
    }

    private static final class DeviceFluidStorage implements Storage<FluidVariant> {

        private final DeviceBlockEntity be;

        private DeviceFluidStorage(DeviceBlockEntity be) {
            this.be = be;
        }

        private DeviceFluidSnapshot snapshot() {
            return DEVICE_FLUID_SNAPSHOTS.computeIfAbsent(this.be, DeviceFluidSnapshot::new);
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount < DROPLETS_PER_MB) {
                return 0;
            }
            //? if >=1.21.11 {
            /*Identifier id = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            *///?} else {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            //?}
            if (!id.equals(this.be.acceptedFluid())) {
                return 0;
            }
            int requestMb = (int) Math.min(maxAmount / DROPLETS_PER_MB, Integer.MAX_VALUE);
            int acceptedMb = this.be.fillFluid(id, requestMb, true);
            if (acceptedMb <= 0) {
                return 0;
            }
            snapshot().updateSnapshots(transaction);
            int moved = this.be.fillFluid(id, acceptedMb, false);
            return moved * DROPLETS_PER_MB;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount < DROPLETS_PER_MB) {
                return 0;
            }
            //? if >=1.21.11 {
            /*Identifier id = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            *///?} else {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            //?}
            if (!id.equals(this.be.fluidId())) {
                return 0;
            }
            int requestMb = (int) Math.min(maxAmount / DROPLETS_PER_MB, Integer.MAX_VALUE);
            int drainableMb = this.be.drainFluid(requestMb, true);
            if (drainableMb <= 0) {
                return 0;
            }
            snapshot().updateSnapshots(transaction);
            int moved = this.be.drainFluid(drainableMb, false);
            return moved * DROPLETS_PER_MB;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            if (this.be.fluidAmount() <= 0) {
                return List.<StorageView<FluidVariant>>of().iterator();
            }
            var fluid = BuiltInRegistries.FLUID.get(this.be.fluidId());
            //? if >=26.1 {
            /*FluidVariant resource = FluidVariant.of(fluid.map(h -> h.value()).orElse(net.minecraft.world.level.material.Fluids.EMPTY));
            *///?} else {
            FluidVariant resource = FluidVariant.of(fluid);
            //?}
            long amountDroplets = this.be.fluidAmount() * DROPLETS_PER_MB;
            return List.<StorageView<FluidVariant>>of(new StorageView<>() {
                @Override
                public long extract(FluidVariant target, long maxAmount, TransactionContext transaction) {
                    if (!target.equals(resource)) {
                        return 0;
                    }
                    return DeviceFluidStorage.this.extract(target, Math.min(maxAmount, amountDroplets), transaction);
                }

                @Override
                public boolean isResourceBlank() {
                    return resource.isBlank();
                }

                @Override
                public FluidVariant getResource() {
                    return resource;
                }

                @Override
                public long getAmount() {
                    return amountDroplets;
                }

                @Override
                public long getCapacity() {
                    return DeviceFluidStorage.this.be.waterCapacity() * DROPLETS_PER_MB;
                }
            }).iterator();
        }
    }

    private static final class FishTankWaterSnapshot extends SnapshotParticipant<Integer> {
        private final WeakReference<FishTankBlockEntity> anchorRef;

        private FishTankWaterSnapshot(FishTankBlockEntity anchor) {
            this.anchorRef = new WeakReference<>(anchor);
        }

        private List<FishTankBlockEntity> cluster() {
            FishTankBlockEntity anchor = this.anchorRef.get();
            if (anchor == null) {
                return List.of();
            }
            return anchor.getLevel() == null ? List.of(anchor)
                    : FishTankBlockEntity.cluster(anchor.getLevel(), anchor.getBlockPos());
        }

        @Override
        protected Integer createSnapshot() {
            List<FishTankBlockEntity> cluster = cluster();
            return cluster.isEmpty() ? 0 : FishTankBlockEntity.totalWaterMb(cluster);
        }

        @Override
        protected void readSnapshot(Integer snapshot) {
            List<FishTankBlockEntity> cluster = cluster();
            if (!cluster.isEmpty()) {
                FishTankBlockEntity.distributeWaterMb(cluster, snapshot);
            }
        }

        @Override
        protected void onFinalCommit() {
            List<FishTankBlockEntity> cluster = cluster();
            if (!cluster.isEmpty()) {
                FishTankBlockEntity.sync(cluster);
            }
        }
    }

    private static final class FishTankFluidStorage implements Storage<FluidVariant> {

        private final FishTankBlockEntity be;

        private FishTankFluidStorage(FishTankBlockEntity be) {
            this.be = be;
        }

        private List<FishTankBlockEntity> cluster() {
            return this.be.getLevel() == null ? List.of(this.be)
                    : FishTankBlockEntity.cluster(this.be.getLevel(), this.be.getBlockPos());
        }

        private FishTankWaterSnapshot snapshot(List<FishTankBlockEntity> cluster) {
            FishTankBlockEntity anchor = FishTankBlockEntity.canonicalAnchor(cluster);
            if (anchor == null) {
                anchor = this.be;
            }
            return FISH_TANK_SNAPSHOTS.computeIfAbsent(anchor, FishTankWaterSnapshot::new);
        }

        private static boolean isWater(FluidVariant resource) {
            return !resource.isBlank() && resource.getFluid() == Fluids.WATER;
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (maxAmount < DROPLETS_PER_MB || !isWater(resource)) {
                return 0;
            }
            List<FishTankBlockEntity> cluster = cluster();
            int requestMb = (int) Math.min(maxAmount / DROPLETS_PER_MB, Integer.MAX_VALUE);
            int acceptedMb = FishTankBlockEntity.addWaterMb(cluster, requestMb, true);
            if (acceptedMb <= 0) {
                return 0;
            }
            snapshot(cluster).updateSnapshots(transaction);
            FishTankBlockEntity.addWaterMb(cluster, acceptedMb, false);
            return acceptedMb * DROPLETS_PER_MB;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (maxAmount < DROPLETS_PER_MB || !isWater(resource)) {
                return 0;
            }
            List<FishTankBlockEntity> cluster = cluster();
            int requestMb = (int) Math.min(maxAmount / DROPLETS_PER_MB, Integer.MAX_VALUE);
            int drainedMb = FishTankBlockEntity.drainWaterMb(cluster, requestMb, true);
            if (drainedMb <= 0) {
                return 0;
            }
            snapshot(cluster).updateSnapshots(transaction);
            FishTankBlockEntity.drainWaterMb(cluster, drainedMb, false);
            return drainedMb * DROPLETS_PER_MB;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            List<FishTankBlockEntity> cluster = cluster();
            long amountDroplets = FishTankBlockEntity.totalWaterMb(cluster) * DROPLETS_PER_MB;
            if (amountDroplets <= 0) {
                return List.<StorageView<FluidVariant>>of().iterator();
            }
            long capacityDroplets = FishTankBlockEntity.capacityMb(cluster) * DROPLETS_PER_MB;
            FluidVariant resource = FluidVariant.of(Fluids.WATER);
            return List.<StorageView<FluidVariant>>of(new StorageView<>() {
                @Override
                public long extract(FluidVariant target, long maxAmount, TransactionContext transaction) {
                    if (!target.equals(resource)) {
                        return 0;
                    }
                    return FishTankFluidStorage.this.extract(target, Math.min(maxAmount, amountDroplets), transaction);
                }

                @Override
                public boolean isResourceBlank() {
                    return resource.isBlank();
                }

                @Override
                public FluidVariant getResource() {
                    return resource;
                }

                @Override
                public long getAmount() {
                    return amountDroplets;
                }

                @Override
                public long getCapacity() {
                    return capacityDroplets;
                }
            }).iterator();
        }
    }
}
