package com.kuronami.ricetomeetyou.gather;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.storage.ItemPort;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 生け簀の1ブロック。つながったブロックは毎回の操作で塊として扱う（DESIGN l.838-839）。 */
public class FishTankBlockEntity extends BlockEntity {

    private static final Direction[] NEIGHBORS = Direction.values();
    private static final String WATER_KEY = "water";
    private static final String WATER_MB_KEY = "waterMb";
    private static final String FISH_KEY = "fish";

    /** 1 ブロックあたりの水の容量（mB）。 */
    public static final int CAPACITY_PER_BLOCK = FishTankWaterLayout.MB_PER_BLOCK;

    private int waterMb;
    private final List<ItemStack> fish = new ArrayList<>();
    private final ItemPort port;

    public FishTankBlockEntity(BlockPos pos, BlockState state) {
        this(com.kuronami.ricetomeetyou.register.ModBlockEntities.FISH_TANK_TYPE.get(), pos, state);
    }

    protected FishTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.port = new ItemPort(1, 1, LiveFish::isLiveFish,
                slot -> this.extractThroughPort(0, 1, true),
                this::insertThroughPort,
                this::extractThroughPort);
    }

    public ItemPort itemPort() {
        return this.port;
    }

    private ItemStack insertThroughPort(int slot, ItemStack stack, boolean simulate) {
        if (this.level == null || stack.isEmpty() || !LiveFish.isLiveFish(stack)) {
            return stack;
        }
        List<FishTankBlockEntity> cluster = cluster(this.level, this.getBlockPos());
        int moved = 0;
        // simulate では魚を足さないので、足したつもりの数を数に含めて実行と同じ残りを返す。
        while (moved < stack.getCount() && canHold(cluster, stack, simulate ? moved : 0)) {
            moved++;
            if (!simulate) {
                cluster.get(0).addFish(stack);
            }
        }
        if (moved > 0 && !simulate) {
            sync(cluster);
        }
        return moved == 0 ? stack : stack.copyWithCount(stack.getCount() - moved);
    }

    private ItemStack extractThroughPort(int slot, int amount, boolean simulate) {
        if (amount <= 0 || this.level == null) {
            return ItemStack.EMPTY;
        }
        List<FishTankBlockEntity> cluster = cluster(this.level, this.getBlockPos());
        for (FishTankBlockEntity tank : cluster) {
            if (tank.fish.isEmpty()) {
                continue;
            }
            ItemStack fish = tank.fish.get(tank.fish.size() - 1);
            if (!simulate) {
                ItemStack taken = tank.takeFish();
                sync(cluster);
                return taken;
            }
            return fish.copy();
        }
        return ItemStack.EMPTY;
    }

    public int waterMb() {
        return this.waterMb;
    }

    public void setWaterMb(int waterMb) {
        this.waterMb = Math.max(0, Math.min(CAPACITY_PER_BLOCK, waterMb));
    }

    public boolean hasWater() {
        return this.waterMb > 0;
    }

    public void setWater(boolean water) {
        this.waterMb = water ? CAPACITY_PER_BLOCK : 0;
    }

    public List<ItemStack> fish() {
        return this.fish;
    }

    public void addFish(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.fish.add(stack.copyWithCount(1));
        }
    }

    public ItemStack takeFish() {
        return this.fish.isEmpty() ? ItemStack.EMPTY : this.fish.remove(this.fish.size() - 1);
    }

    public void clearFish() {
        this.fish.clear();
    }

    /** ここから同じ生け簀をたどる。直方体にならない置き方も、ひとまず1つの塊に含める。 */
    public static List<FishTankBlockEntity> cluster(Level level, BlockPos start) {
        List<FishTankBlockEntity> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        seen.add(start.immutable());
        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            FishTankBlockEntity tank = at(level, pos);
            if (tank == null) {
                continue;
            }
            found.add(tank);
            for (Direction direction : NEIGHBORS) {
                BlockPos next = pos.relative(direction).immutable();
                if (seen.add(next) && level.getBlockState(next).getBlock() instanceof FishTankBlock) {
                    queue.add(next);
                }
            }
        }
        return found;
    }

    private static FishTankBlockEntity at(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FishTankBlockEntity tank) {
            return tank;
        }
        BlockEntity raw = level.getChunkAt(pos).getBlockEntity(pos,
                net.minecraft.world.level.chunk.LevelChunk.EntityCreationType.CHECK);
        return raw instanceof FishTankBlockEntity tank ? tank : null;
    }

    /** 指定した位置を外した後に残る塊を、つながっている塊ごとに分けて集める（壊すと2つ以上に割れることがある）。 */
    public static List<List<FishTankBlockEntity>> piecesAfterRemoving(Level level, BlockPos removed) {
        List<List<FishTankBlockEntity>> pieces = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        seen.add(removed.immutable());
        for (Direction start : NEIGHBORS) {
            BlockPos first = removed.relative(start).immutable();
            if (!seen.add(first) || !(level.getBlockState(first).getBlock() instanceof FishTankBlock)) {
                continue;
            }
            List<FishTankBlockEntity> piece = new ArrayList<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            queue.add(first);
            while (!queue.isEmpty()) {
                BlockPos pos = queue.removeFirst();
                FishTankBlockEntity tank = at(level, pos);
                if (tank == null) {
                    continue;
                }
                piece.add(tank);
                for (Direction direction : NEIGHBORS) {
                    BlockPos next = pos.relative(direction).immutable();
                    if (seen.add(next) && level.getBlockState(next).getBlock() instanceof FishTankBlock) {
                        queue.add(next);
                    }
                }
            }
            if (!piece.isEmpty()) {
                pieces.add(piece);
            }
        }
        return pieces;
    }

    /** 壊された生け簀から魚を配り直し、入りきらない分を落とす（26.x は preRemoveSideEffects からも呼ぶ）。 */
    public static void dropOnRemoval(Level level, BlockPos pos) {
        List<FishTankBlockEntity> oldCluster = cluster(level, pos);
        List<ItemStack> fish = allFish(oldCluster);
        int water = totalWaterMb(oldCluster);
        for (FishTankBlockEntity tank : oldCluster) {
            tank.clearFish();
        }
        // 1ブロックを壊すと塊が2つ以上に割れることがある。割れた塊ごとに、容量と体の収まりを確かめて振り分ける。
        List<List<FishTankBlockEntity>> pieces = piecesAfterRemoving(level, pos);
        distributeWaterAcrossPieces(pieces, water);
        List<Integer> counts = new ArrayList<>();
        for (int i = 0; i < pieces.size(); i++) {
            counts.add(0);
        }
        for (ItemStack stack : fish) {
            boolean kept = false;
            for (int i = 0; i < pieces.size() && !kept; i++) {
                List<FishTankBlockEntity> piece = pieces.get(i);
                if (canKeepOneMore(piece, counts.get(i), stack)) {
                    piece.get(0).addFish(stack);
                    counts.set(i, counts.get(i) + 1);
                    kept = true;
                }
            }
            if (!kept) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        for (List<FishTankBlockEntity> piece : pieces) {
            sync(piece);
        }
    }

    private static boolean canKeepOneMore(List<FishTankBlockEntity> piece, int alreadyKept, ItemStack stack) {
        FishTankRules.Shape shape = shape(piece);
        return shape.withinLimit()
                && alreadyKept < FishTankRules.capacityForWaterMb(totalWaterMb(piece))
                && FishTankRules.fits(FishSizes.data(stack), shape.width(), shape.height(), shape.depth());
    }

    private static void distributeWaterAcrossPieces(List<List<FishTankBlockEntity>> pieces, int waterMb) {
        int remainingCapacity = 0;
        for (List<FishTankBlockEntity> piece : pieces) {
            remainingCapacity += capacityMb(piece);
        }
        int kept = Math.max(0, Math.min(waterMb, remainingCapacity));
        int handed = 0;
        for (int i = 0; i < pieces.size(); i++) {
            List<FishTankBlockEntity> piece = pieces.get(i);
            int share;
            if (i == pieces.size() - 1) {
                share = kept - handed;
            } else {
                share = remainingCapacity <= 0 ? 0
                        : (int) ((long) kept * capacityMb(piece) / remainingCapacity);
            }
            distributeWaterMb(piece, share);
            handed += share;
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) {
            dropOnRemoval(this.level, pos);
        }
    }
    *///?}

    public static FishTankRules.Shape shape(List<FishTankBlockEntity> cluster) {
        FishTankRules.Shape shape = new FishTankRules.Shape(
                cluster.get(0).getBlockPos(), cluster.get(0).getBlockPos());
        for (FishTankBlockEntity tank : cluster) {
            shape = shape.grow(tank.getBlockPos());
        }
        return shape;
    }

    public static int totalWaterMb(List<FishTankBlockEntity> cluster) {
        int total = 0;
        for (FishTankBlockEntity tank : cluster) {
            total += tank.waterMb;
        }
        return total;
    }

    public static int capacityMb(List<FishTankBlockEntity> cluster) {
        return cluster.size() * CAPACITY_PER_BLOCK;
    }

    /** クラスター内で最小座標（BlockPos.compareTo）の正規アンカー BE を返す。 */
    public static FishTankBlockEntity canonicalAnchor(List<FishTankBlockEntity> cluster) {
        if (cluster == null || cluster.isEmpty()) {
            return null;
        }
        FishTankBlockEntity best = cluster.get(0);
        for (int i = 1; i < cluster.size(); i++) {
            FishTankBlockEntity candidate = cluster.get(i);
            if (candidate.getBlockPos().compareTo(best.getBlockPos()) < 0) {
                best = candidate;
            }
        }
        return best;
    }

    /** クラスターの水で養える魚の数（1 尾 = 250 mB）。 */
    public static int minRequiredWaterMb(List<FishTankBlockEntity> cluster) {
        return fishCount(cluster) * FishTankRules.WATER_MB_PER_FISH;
    }

    /** 現在の合計水量を満たすブロック数（端数は切り捨て）。 */
    public static int waterBlocks(List<FishTankBlockEntity> cluster) {
        return totalWaterMb(cluster) / CAPACITY_PER_BLOCK;
    }

    /** 追加できる分だけを下段優先で均等に配り、実際に受け入れた量を返す。 */
    public static int addWaterMb(List<FishTankBlockEntity> cluster, int amount, boolean simulate) {
        if (cluster.isEmpty() || amount <= 0) {
            return 0;
        }
        int space = capacityMb(cluster) - totalWaterMb(cluster);
        int accepted = Math.min(amount, space);
        if (accepted <= 0) {
            return 0;
        }
        if (!simulate) {
            distributeWaterMb(cluster, totalWaterMb(cluster) + accepted);
        }
        return accepted;
    }

    /** 魚に必要な最低水量は残して、抜ける分だけを上段から減らす。 */
    public static int drainWaterMb(List<FishTankBlockEntity> cluster, int amount, boolean simulate) {
        if (cluster.isEmpty() || amount <= 0) {
            return 0;
        }
        int drainable = Math.max(0, totalWaterMb(cluster) - minRequiredWaterMb(cluster));
        int drained = Math.min(amount, drainable);
        if (drained <= 0) {
            return 0;
        }
        if (!simulate) {
            distributeWaterMb(cluster, totalWaterMb(cluster) - drained);
        }
        return drained;
    }

    /** 合計水量を、下段（y の小さい順、同じ段は z→x 順）から 1 ブロック 1000mB ずつ配る。 */
    public static void distributeWaterMb(List<FishTankBlockEntity> cluster, int totalMb) {
        List<FishTankBlockEntity> ordered = new ArrayList<>(cluster);
        ordered.sort((a, b) -> {
            BlockPos pa = a.getBlockPos();
            BlockPos pb = b.getBlockPos();
            if (pa.getY() != pb.getY()) return Integer.compare(pa.getY(), pb.getY());
            if (pa.getZ() != pb.getZ()) return Integer.compare(pa.getZ(), pb.getZ());
            return Integer.compare(pa.getX(), pb.getX());
        });
        int remaining = Math.max(0, Math.min(capacityMb(ordered), totalMb));
        for (FishTankBlockEntity tank : ordered) {
            int share = Math.min(CAPACITY_PER_BLOCK, remaining);
            tank.waterMb = share;
            remaining -= share;
        }
    }

    public static int fishCount(List<FishTankBlockEntity> cluster) {
        int count = 0;
        for (FishTankBlockEntity tank : cluster) {
            count += tank.fish.size();
        }
        return count;
    }

    public static List<ItemStack> allFish(List<FishTankBlockEntity> cluster) {
        List<ItemStack> all = new ArrayList<>();
        for (FishTankBlockEntity tank : cluster) {
            all.addAll(tank.fish);
        }
        return all;
    }

    public static boolean canHold(List<FishTankBlockEntity> cluster, ItemStack stack) {
        return canHold(cluster, stack, 0);
    }

    private static boolean canHold(List<FishTankBlockEntity> cluster, ItemStack stack, int pending) {
        FishTankRules.Shape shape = shape(cluster);
        if (!shape.withinLimit()) {
            return false;
        }
        FishSizeData size = FishSizes.data(stack);
        return fishCount(cluster) + pending < FishTankRules.capacityForWaterMb(totalWaterMb(cluster))
                && FishTankRules.fits(size, shape.width(), shape.height(), shape.depth());
    }

    public static void sync(List<FishTankBlockEntity> cluster) {
        for (FishTankBlockEntity tank : cluster) {
            tank.setChanged();
            BlockState state = tank.getBlockState();
            if (tank.getLevel() != null && !tank.getLevel().isClientSide()) {
                tank.getLevel().sendBlockUpdated(tank.getBlockPos(), state, state, 3);
            }
        }
    }

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean(WATER_KEY, this.waterMb > 0);
        output.putInt(WATER_MB_KEY, this.waterMb);
        ValueOutput.TypedOutputList<ItemStack> list = output.list(FISH_KEY, ItemStack.OPTIONAL_CODEC);
        for (ItemStack stack : this.fish) {
            list.add(stack);
        }
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(WATER_KEY, this.waterMb > 0);
        tag.putInt(WATER_MB_KEY, this.waterMb);
        ListTag list = new ListTag();
        for (ItemStack stack : this.fish) {
            list.add(stack.save(registries));
        }
        tag.put(FISH_KEY, list);
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean(WATER_KEY, this.waterMb > 0);
        tag.putInt(WATER_MB_KEY, this.waterMb);
        ListTag list = new ListTag();
        for (ItemStack stack : this.fish) {
            list.add(com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(stack));
        }
        tag.put(FISH_KEY, list);
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.waterMb = clampLoadedWaterMb(input.getIntOr(WATER_MB_KEY, -1), input.getBooleanOr(WATER_KEY, false));
        this.fish.clear();
        for (ItemStack stack : input.listOrEmpty(FISH_KEY, ItemStack.OPTIONAL_CODEC)) {
            if (!stack.isEmpty()) {
                this.fish.add(stack);
            }
        }
    }
    *///?} else if >=1.21 {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.waterMb = clampLoadedWaterMb(tag.contains(WATER_MB_KEY) ? tag.getInt(WATER_MB_KEY) : -1,
                tag.getBoolean(WATER_KEY));
        this.fish.clear();
        ListTag list = tag.getList(FISH_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.parse(registries, list.getCompound(i)).orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                this.fish.add(stack);
            }
        }
    }

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        this.waterMb = clampLoadedWaterMb(tag.contains(WATER_MB_KEY) ? tag.getInt(WATER_MB_KEY) : -1,
                tag.getBoolean(WATER_KEY));
        this.fish.clear();
        ListTag list = tag.getList(FISH_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(list.getCompound(i));
            if (!stack.isEmpty()) {
                this.fish.add(stack);
            }
        }
    }
    *///?}
    private static int clampLoadedWaterMb(int storedMb, boolean legacyWater) {
        int value = storedMb >= 0 ? storedMb : (legacyWater ? CAPACITY_PER_BLOCK : 0);
        return Math.max(0, Math.min(CAPACITY_PER_BLOCK, value));
    }

    /** これが無いと sendBlockUpdated が何も送らず、水を入れても魚を放しても入り直すまで見えなかった。 */
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean(WATER_KEY, this.waterMb > 0);
        tag.putInt(WATER_MB_KEY, this.waterMb);
        ListTag list = new ListTag();
        for (ItemStack stack : this.fish) {
            list.add(((net.minecraft.nbt.CompoundTag) ItemStack.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, stack).result().orElseGet(net.minecraft.nbt.CompoundTag::new)));
        }
        tag.put(FISH_KEY, list);
        return tag;
    }
    //?} else {
    /*public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        tag.putBoolean(WATER_KEY, this.waterMb > 0);
        tag.putInt(WATER_MB_KEY, this.waterMb);
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (ItemStack stack : this.fish) {
            list.add(com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(stack));
        }
        tag.put(FISH_KEY, list);
        return tag;
    }
    *///?}

    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(this.worldPosition).inflate(8.0D);
    }
}
