package com.kuronami.ricetomeetyou.device;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DeviceBlockEntity extends BlockEntity implements WorkSite {

    public static final int SLOTS = 3;
    public static final int INPUT_A = 0;
    public static final int INPUT_B = 1;
    public static final int OUTPUT = 2;
    public static final int WATER_CAPACITY = 2000;
    public static final int BUCKET_AMOUNT = 1000;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int water;
    private int progress;
    private ResourceLocation activeRecipe;

    public DeviceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEVICE_TYPE.get(), pos, state);
    }

    public DeviceKind deviceKind() {
        return this.getBlockState().getBlock() instanceof DeviceBlock block ? block.kind() : null;
    }

    public boolean hasHeatSource() {
        return this.level != null && this.level.getBlockState(this.worldPosition.below()).is(DeviceTags.HEAT_SOURCES);
    }

    public void serverTick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        DeviceKind kind = this.deviceKind();
        if (kind == null || kind.usesHandWork()) {
            return;
        }
        if (kind == DeviceKind.KAMA && !this.hasHeatSource()) {
            this.progress = 0;
            this.activeRecipe = null;
            return;
        }
        DeviceRecipe recipe = this.currentRecipe();
        if (recipe == null || !this.items.get(OUTPUT).isEmpty()) {
            this.progress = 0;
            this.activeRecipe = null;
            return;
        }
        if (this.water < recipe.water()) {
            this.progress = 0;
            this.activeRecipe = null;
            return;
        }
        this.activeRecipe = kind.recipeTypeId();
        this.progress++;
        if (this.progress >= WaitTime.requiredTicks(recipe.durationTicks())) {
            this.finishWaiting(recipe);
        }
    }

    private void finishWaiting(DeviceRecipe recipe) {
        this.items.get(INPUT_A).shrink(1);
        this.water = Math.max(0, this.water - recipe.water());
        this.items.set(OUTPUT, recipe.result().copy());
        this.progress = 0;
        this.activeRecipe = null;
        this.setChanged();
    }

    public DeviceRecipe currentRecipe() {
        if (this.level == null) {
            return null;
        }
        DeviceKind kind = this.deviceKind();
        if (kind == null) {
            return null;
        }
        RecipeType<DeviceRecipe> type = this.recipeType(kind);
        if (type == null) {
            return null;
        }
        CraftingInput input = CraftingInput.of(2, 1,
                List.of(this.items.get(INPUT_A), this.items.get(INPUT_B)));
        RecipeManager manager = this.level.getRecipeManager();
        Optional<net.minecraft.world.item.crafting.RecipeHolder<DeviceRecipe>> found =
                manager.getRecipeFor(type, input, this.level);
        return found.map(net.minecraft.world.item.crafting.RecipeHolder::value).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private RecipeType<DeviceRecipe> recipeType(DeviceKind kind) {
        Object raw = BuiltInRegistries.RECIPE_TYPE.get(kind.recipeTypeId());
        return raw instanceof RecipeType<?> type ? (RecipeType<DeviceRecipe>) type : null;
    }

    public boolean startHandWork(UUID worker) {
        DeviceKind kind = this.deviceKind();
        if (kind == null || !kind.usesHandWork() || this.currentRecipe() == null) {
            return false;
        }
        WorkRecordManager.start(worker, this.worldPosition, kind.recipeTypeId(),
                this.currentMaterials(), HandWorkType.MIX);
        return true;
    }

    @Override
    public List<ItemStack> currentMaterials() {
        return List.of(this.items.get(INPUT_A), this.items.get(INPUT_B));
    }

    @Override
    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return workerPosition.distanceToSqr(Vec3.atCenterOf(pos)) <= 16.0D;
    }

    @Override
    public void finish(Quality quality) {
        DeviceKind kind = this.deviceKind();
        if (kind == null || !kind.usesHandWork()) {
            return;
        }
        if (this.items.get(INPUT_A).isEmpty() || this.items.get(INPUT_B).isEmpty()) {
            return;
        }
        DeviceRecipe recipe = this.currentRecipe();
        if (recipe == null) {
            return;
        }
        this.items.get(INPUT_A).shrink(1);
        this.items.get(INPUT_B).shrink(1);
        this.items.set(OUTPUT, recipe.result().copy());
        this.setChanged();
    }

    public int slotCount() {
        return SLOTS;
    }

    public ItemStack stackInSlot(int slot) {
        return this.items.get(slot);
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= SLOTS) {
            return stack;
        }
        ItemStack current = this.items.get(slot);
        int limit = 64;
        if (current.isEmpty()) {
            int move = Math.min(stack.getCount(), limit);
            if (!simulate) {
                this.items.set(slot, stack.copyWithCount(move));
                this.setChanged();
            }
            return simulate ? stack : stack.copyWithCount(stack.getCount() - move);
        }
        if (!ItemStack.isSameItemSameComponents(current, stack)) {
            return stack;
        }
        int move = Math.min(limit - current.getCount(), stack.getCount());
        if (!simulate && move > 0) {
            current.grow(move);
            this.setChanged();
        }
        return simulate ? stack : stack.copyWithCount(stack.getCount() - move);
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || slot < 0 || slot >= SLOTS) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.items.get(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int take = Math.min(amount, current.getCount());
        ItemStack result = current.copy();
        result.setCount(take);
        if (!simulate) {
            current.shrink(take);
            this.setChanged();
        }
        return result;
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot >= 0 && slot < SLOTS) {
            this.items.set(slot, stack);
            this.setChanged();
        }
    }

    public boolean isItemValid(int slot) {
        return slot >= 0 && slot < OUTPUT;
    }

    public boolean holdsWater() {
        DeviceKind kind = this.deviceKind();
        return kind != null && kind.holdsWater();
    }

    public int waterAmount() {
        return this.water;
    }

    public int waterCapacity() {
        return WATER_CAPACITY;
    }

    public boolean fillFromBucket() {
        if (!this.holdsWater() || this.water + BUCKET_AMOUNT > WATER_CAPACITY) {
            return false;
        }
        this.water += BUCKET_AMOUNT;
        this.setChanged();
        return true;
    }

    public int fillWater(int amount, boolean simulate) {
        if (!this.holdsWater() || amount <= 0) {
            return 0;
        }
        int added = Math.min(amount, WATER_CAPACITY - this.water);
        if (!simulate && added > 0) {
            this.water += added;
            this.setChanged();
        }
        return added;
    }

    public int drainWater(int amount, boolean simulate) {
        int drained = Math.min(Math.max(0, amount), this.water);
        if (!simulate && drained > 0) {
            this.water -= drained;
            this.setChanged();
        }
        return drained;
    }

    public int progress() {
        return this.progress;
    }

    public ResourceLocation activeRecipeId() {
        return this.activeRecipe;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("water", this.water);
        tag.putInt("progress", this.progress);
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            CompoundTag entry = stack.isEmpty() ? new CompoundTag() : (CompoundTag) stack.save(registries);
            list.add(entry);
        }
        tag.put("Items", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water = tag.getInt("water");
        this.progress = tag.getInt("progress");
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(SLOTS, list.size()); i++) {
            CompoundTag entry = list.getCompound(i);
            this.items.set(i, entry.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(registries, entry));
        }
    }
}
