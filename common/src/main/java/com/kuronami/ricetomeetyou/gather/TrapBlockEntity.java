package com.kuronami.ricetomeetyou.gather;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.VanillaFish;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.storage.ItemPort;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** タコ壺と仕掛けの網の中身。読み込まれている間の tick だけ待ちを進める。 */
public final class TrapBlockEntity extends BlockEntity {

    private final List<ItemStack> catches = new ArrayList<>();
    private int timer;
    private final ItemPort port;

    public TrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRAP.get(), pos, state);
        this.port = new ItemPort(1, 1, stack -> false,
                slot -> this.catches.isEmpty() ? ItemStack.EMPTY : this.catches.get(0).copy(),
                (slot, stack, simulate) -> stack,
                this::extractThroughPort);
    }

    public ItemPort itemPort() {
        return this.port;
    }

    private ItemStack extractThroughPort(int slot, int amount, boolean simulate) {
        if (amount <= 0 || this.catches.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack fish = this.catches.get(0);
        if (!simulate) {
            this.catches.remove(0);
            this.timer = 0;
            this.setChanged();
            this.updateFilledState();
        }
        return fish.copy();
    }

    public TrapBlock.TrapKind kind() {
        return this.getBlockState().getBlock() instanceof TrapBlock block
                ? block.kind() : TrapBlock.TrapKind.OCTOPUS_POT;
    }

    public int capacity() {
        return this.kind() == TrapBlock.TrapKind.OCTOPUS_POT
                ? GatherRules.OCTOPUS_POT_CAPACITY : GatherRules.FISHING_NET_CAPACITY;
    }

    public int catchCount() {
        return this.catches.size();
    }

    /** 仕掛けを上げる。捕えた生きた魚をすべて取り出す。 */
    public List<ItemStack> drain() {
        List<ItemStack> result = this.takeCatches();
        this.updateFilledState();
        return result;
    }

    public void dropContents() {
        for (ItemStack fish : takeCatchesForRemoval()) {
            if (this.level != null && !this.level.isClientSide()) {
                net.minecraft.world.Containers.dropItemStack(this.level, this.worldPosition.getX(),
                        this.worldPosition.getY(), this.worldPosition.getZ(), fish);
            }
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}

    /**
     * 壊される途中の仕掛けから魚を取り出す。ブロックの状態は書き換えない
     * （削除中の同じマスへ setBlock すると、外側の削除が止まって仕掛けがアイテムと二重に残る）。
     */
    public List<ItemStack> takeCatchesForRemoval() {
        return this.takeCatches();
    }

    private List<ItemStack> takeCatches() {
        List<ItemStack> result = new ArrayList<>(this.catches);
        this.catches.clear();
        this.timer = 0;
        this.setChanged();
        return result;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TrapBlockEntity entity) {
        entity.serverTick();
    }

    public void serverTick() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        if (!this.getBlockState().getValue(TrapBlock.WATERLOGGED)
                || this.catches.size() >= this.capacity()) {
            return;
        }
        if (this.kind() == TrapBlock.TrapKind.OCTOPUS_POT
                && !isWarmOcean(this.level, this.worldPosition)) {
            return;
        }
        if (++this.timer < GatherRules.TRAP_INTERVAL_TICKS) {
            return;
        }
        this.timer = 0;
        ItemStack fish = rollFish(this.level, this.worldPosition, this.kind(), this.level.getRandom());
        if (!fish.isEmpty()) {
            this.catches.add(fish);
            this.updateFilledState();
            this.setChanged();
        }
    }

    /**
     * 仕掛けを置いたマスのバイオーム。{@code level.getBiome} は境目で隣のマスへずらして選ぶ（見た目の境目をぼかすため）ので、
     * 仕掛けの判定には使わない。置いた位置のマスをそのまま読む。
     */
    public static net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biomeAt(Level level, BlockPos pos) {
        //? if >=26.4 {
        /*return level.getBiome(net.minecraft.core.QuartPos.fromBlock(pos.getX()),
                net.minecraft.core.QuartPos.fromBlock(pos.getY()), net.minecraft.core.QuartPos.fromBlock(pos.getZ()));
        *///?} else {
        return level.getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(pos.getX()),
                net.minecraft.core.QuartPos.fromBlock(pos.getY()), net.minecraft.core.QuartPos.fromBlock(pos.getZ()));
        //?}
    }

    /** タコ壺はタコが湧く暖かい海だけ機能する（DESIGN l.829）。 */
    public static boolean isWarmOcean(Level level, BlockPos pos) {
        return biomeAt(level, pos).is(FishTags.SPAWNS_OCTOPUS);
    }

    /**
     * 1匹分の生きた魚を作る。網は大きさが大物の個体を掛けない（銛で獲る分として残す）。
     * 魚の種はそのバイオームの湧きタグから選ぶ。
     */
    public static ItemStack rollFish(Level level, BlockPos pos, TrapBlock.TrapKind kind, RandomSource random) {
        FishSpecies species;
        if (kind == TrapBlock.TrapKind.OCTOPUS_POT) {
            species = FishSpecies.OCTOPUS;
        } else {
            List<FishSpecies> pool = new ArrayList<>();
            var biome = biomeAt(level, pos);
            for (FishSpecies candidate : FishSpecies.values()) {
                if (biome.is(tagFor(candidate))) {
                    pool.add(candidate);
                }
            }
            List<Item> vanilla = VanillaFish.candidates(biome);
            if (pool.isEmpty() && vanilla.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int pick = random.nextInt(pool.size() + vanilla.size());
            if (pick >= pool.size()) {
                return VanillaFish.live(vanilla.get(pick - pool.size()));
            }
            species = pool.get(pick);
        }
        FishSizeData size = species.rollSize(random);
        if (kind == TrapBlock.TrapKind.FISHING_NET
                && FishSizeRules.tierFor(size.size(), FishParams.get()) == FishTier.LARGE) {
            return ItemStack.EMPTY;
        }
        ItemStack fish = species.fishStack(size);
        ModDataComponents.set(fish, ModDataComponents.LIVE_FISH, true);
        return fish;
    }

    private static net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> tagFor(FishSpecies species) {
        return switch (species) {
            case TUNA -> FishTags.SPAWNS_TUNA;
            case SHRIMP -> FishTags.SPAWNS_SHRIMP;
            case BONITO -> FishTags.SPAWNS_BONITO;
            case SEA_BREAM -> FishTags.SPAWNS_SEA_BREAM;
            case MACKEREL -> FishTags.SPAWNS_MACKEREL;
            case YELLOWTAIL -> FishTags.SPAWNS_YELLOWTAIL;
            case OCTOPUS -> FishTags.SPAWNS_OCTOPUS;
            case EEL -> FishTags.SPAWNS_EEL;
        };
    }

    private void updateFilledState() {
        if (this.level == null) {
            return;
        }
        BlockState state = this.getBlockState();
        this.level.setBlock(this.worldPosition,
                state.setValue(TrapBlock.FILLED, !this.catches.isEmpty()), 3);
    }

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("timer", this.timer);
        ValueOutput.TypedOutputList<ItemStack> list = output.list("Catches", ItemStack.OPTIONAL_CODEC);
        for (ItemStack fish : this.catches) {
            list.add(fish);
        }
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("timer", this.timer);
        ListTag list = new ListTag();
        for (ItemStack fish : this.catches) {
            list.add(fish.save(registries));
        }
        tag.put("Catches", list);
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("timer", this.timer);
        ListTag list = new ListTag();
        for (ItemStack fish : this.catches) {
            list.add(com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(fish));
        }
        tag.put("Catches", list);
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.timer = input.getIntOr("timer", 0);
        this.catches.clear();
        for (ItemStack fish : input.listOrEmpty("Catches", ItemStack.OPTIONAL_CODEC)) {
            if (!fish.isEmpty()) {
                this.catches.add(fish);
            }
        }
    }
    *///?} else if >=1.21 {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.timer = tag.getInt("timer");
        this.catches.clear();
        for (Tag entry : tag.getList("Catches", Tag.TAG_COMPOUND)) {
            ItemStack fish = ItemStack.parseOptional(registries, (CompoundTag) entry);
            if (!fish.isEmpty()) {
                this.catches.add(fish);
            }
        }
    }

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        this.timer = tag.getInt("timer");
        this.catches.clear();
        for (Tag entry : tag.getList("Catches", Tag.TAG_COMPOUND)) {
            ItemStack fish = com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201((CompoundTag) entry);
            if (!fish.isEmpty()) {
                this.catches.add(fish);
            }
        }
    }
    *///?}
}
