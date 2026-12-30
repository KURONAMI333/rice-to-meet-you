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
    private static final String FISH_KEY = "fish";

    private boolean water;
    private final List<ItemStack> fish = new ArrayList<>();
    private final ItemPort port;

    public FishTankBlockEntity(BlockPos pos, BlockState state) {
        super(com.kuronami.ricetomeetyou.register.ModBlockEntities.FISH_TANK_TYPE.get(), pos, state);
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

    public boolean hasWater() {
        return this.water;
    }

    public void setWater(boolean water) {
        this.water = water;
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
        for (FishTankBlockEntity tank : oldCluster) {
            tank.clearFish();
        }
        // 1ブロックを壊すと塊が2つ以上に割れることがある。割れた塊ごとに、容量と体の収まりを確かめて振り分ける。
        List<List<FishTankBlockEntity>> pieces = piecesAfterRemoving(level, pos);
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
                && alreadyKept < FishTankRules.capacity(waterBlocks(piece))
                && FishTankRules.fits(FishSizes.data(stack), shape.width(), shape.height(), shape.depth());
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

    public static int waterBlocks(List<FishTankBlockEntity> cluster) {
        int count = 0;
        for (FishTankBlockEntity tank : cluster) {
            if (tank.hasWater()) {
                count++;
            }
        }
        return count;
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
        return fishCount(cluster) + pending < FishTankRules.capacity(waterBlocks(cluster))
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
        output.putBoolean(WATER_KEY, this.water);
        ValueOutput.TypedOutputList<ItemStack> list = output.list(FISH_KEY, ItemStack.OPTIONAL_CODEC);
        for (ItemStack stack : this.fish) {
            list.add(stack);
        }
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(WATER_KEY, this.water);
        ListTag list = new ListTag();
        for (ItemStack stack : this.fish) {
            list.add(stack.save(registries));
        }
        tag.put(FISH_KEY, list);
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean(WATER_KEY, this.water);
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
        this.water = input.getBooleanOr(WATER_KEY, false);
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
        this.water = tag.getBoolean(WATER_KEY);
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
        this.water = tag.getBoolean(WATER_KEY);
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
    /** これが無いと sendBlockUpdated が何も送らず、水を入れても魚を放しても入り直すまで見えなかった。 */
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean(WATER_KEY, this.water);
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
        tag.putBoolean(WATER_KEY, this.water);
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
