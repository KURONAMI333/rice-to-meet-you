package com.kuronami.ricetomeetyou.prep;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.storage.ItemPort;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PrepTableBlockEntity extends BlockEntity implements WorkSite {

    public static final int PORT_SLOTS = 3;
    public static final int MATERIAL_SLOT = 0;
    public static final int SECOND_SLOT = 1;
    public static final int TOOL_SLOT = 2;

    private ItemStack material = ItemStack.EMPTY;
    private ItemStack second = ItemStack.EMPTY;
    private ItemStack tool = ItemStack.EMPTY;
    private final ItemPort port;

    public PrepTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PREP_TABLE.get(), pos, state);
        this.port = new ItemPort(PORT_SLOTS, 1, stack -> true,
                this::portShown,
                this::insertThroughPort,
                this::extractThroughPort);
    }

    public ItemPort itemPort() {
        return this.port;
    }

    private ItemStack slotStack(int slot) {
        return switch (slot) {
            case MATERIAL_SLOT -> this.material;
            case SECOND_SLOT -> this.second;
            case TOOL_SLOT -> this.tool;
            default -> ItemStack.EMPTY;
        };
    }

    private void setSlot(int slot, ItemStack stack) {
        switch (slot) {
            case MATERIAL_SLOT -> setMaterial(stack);
            case SECOND_SLOT -> setSecond(stack);
            case TOOL_SLOT -> setTool(stack);
            default -> {
            }
        }
    }

    private void clearSlot(int slot) {
        switch (slot) {
            case MATERIAL_SLOT -> takeMaterial();
            case SECOND_SLOT -> takeSecond();
            case TOOL_SLOT -> takeTool();
            default -> {
            }
        }
    }

    /** 口が見せる物。右クリックで取る時と同じ出来（または元の物）を返す。 */
    private ItemStack portShown(int slot) {
        ItemStack onTable = slotStack(slot);
        if (onTable.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (slot == MATERIAL_SLOT && LiveFish.isLiveFish(onTable)) {
            return ItemStack.EMPTY;
        }
        if ((slot == MATERIAL_SLOT || slot == SECOND_SLOT) && this.level != null) {
            ItemStack prepared = PrepTableBlock.preparedResult(this.level, onTable,
                    slot == MATERIAL_SLOT ? this.second : ItemStack.EMPTY);
            if (!prepared.isEmpty()) {
                return prepared;
            }
        }
        return onTable.copy();
    }

    private ItemStack insertThroughPort(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= PORT_SLOTS || !slotStack(slot).isEmpty()) {
            return stack;
        }
        ItemStack remainder = stack.getCount() == 1
                ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
        if (simulate) {
            return remainder;
        }
        setSlot(slot, stack.copyWithCount(1));
        return remainder;
    }

    private ItemStack extractThroughPort(int slot, int amount, boolean simulate) {
        if (amount <= 0 || slot < 0 || slot >= PORT_SLOTS) {
            return ItemStack.EMPTY;
        }
        ItemStack shown = portShown(slot);
        if (shown.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int toTake = Math.min(Math.min(amount, shown.getMaxStackSize()), shown.getCount());
        ItemStack taken = shown.copyWithCount(toTake);
        if (!simulate) {
            ItemStack onTable = slotStack(slot);
            if (this.level != null && (slot == MATERIAL_SLOT || slot == SECOND_SLOT)) {
                // 右クリックと同じ経路で出来を決め、副産物も同じく落とす。
                PrepTableBlock.prepTake(this.level, this.worldPosition, onTable,
                        slot == MATERIAL_SLOT ? this.second : ItemStack.EMPTY);
            }
            clearSlot(slot);
        }
        return taken;
    }

    public ItemStack material() {
        return this.material;
    }

    public ItemStack second() {
        return this.second;
    }

    public ItemStack tool() {
        return this.tool;
    }

    public void setMaterial(ItemStack stack) {
        this.material = stack.copy();
        changed();
    }

    public void setSecond(ItemStack stack) {
        this.second = stack.copy();
        changed();
    }

    public void setTool(ItemStack stack) {
        this.tool = stack.copy();
        changed();
    }

    public ItemStack takeSecond() {
        ItemStack taken = this.second;
        this.second = ItemStack.EMPTY;
        changed();
        return taken;
    }

    public ItemStack takeTool() {
        ItemStack taken = this.tool;
        this.tool = ItemStack.EMPTY;
        changed();
        return taken;
    }

    public ItemStack takeMaterial() {
        ItemStack taken = this.material;
        this.material = ItemStack.EMPTY;
        changed();
        return taken;
    }

    public void clearMaterial() {
        this.material = ItemStack.EMPTY;
        changed();
    }

    public boolean hasRiceAndFillet() {
        boolean pair = (PrepTags.isSushiRice(this.material) && PrepTags.isFillet(this.second))
                || (PrepTags.isFillet(this.material) && PrepTags.isSushiRice(this.second));
        return pair && NigiriRecipes.accepts(filletStack());
    }

    public ItemStack filletStack() {
        if (PrepTags.isFillet(this.material)) {
            return this.material;
        }
        if (PrepTags.isFillet(this.second)) {
            return this.second;
        }
        return ItemStack.EMPTY;
    }

    private void changed() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide) {
            if (!this.material.isEmpty()) {
                ItemStack dropped = LiveFish.isLiveFish(this.material)
                        ? LiveFish.bucketFromFish(this.material) : this.material.copy();
                if (!dropped.isEmpty()) {
                    Block.popResource(this.level, this.worldPosition, dropped);
                }
            }
            if (!this.second.isEmpty()) {
                Block.popResource(this.level, this.worldPosition, this.second.copy());
            }
            if (!this.tool.isEmpty()) {
                Block.popResource(this.level, this.worldPosition, this.tool.copy());
            }
        }
        this.material = ItemStack.EMPTY;
        this.second = ItemStack.EMPTY;
        this.tool = ItemStack.EMPTY;
        changed();
    }

    public boolean canCutHere() {
        return canCutHere(ItemStack.EMPTY);
    }

    public boolean canCutHere(ItemStack held) {
        if (this.level == null || !(PrepTags.isKnife(this.tool) || PrepTags.isKnife(held))
                || !(PrepTags.isFish(this.material) || PrepTags.isFillet(this.material))) {
            return false;
        }
        if (PrepTags.isFillet(this.material)) {
            return true;
        }
        if (!FilletRegistry.canProduce(this.material.getItem())) {
            return false;
        }
        FishTier tier = FishSizes.effectiveTier(this.material);
        int length = PrepTableRun.connectedLength(this.level, this.worldPosition,
                this.getBlockState().getBlock());
        return PrepTableRun.canCut(length, tier, FishParams.get());
    }

    @Override
    public List<ItemStack> currentMaterials() {
        List<ItemStack> result = new java.util.ArrayList<>(2);
        if (!this.material.isEmpty()) {
            result.add(this.material);
        }
        if (!this.second.isEmpty()) {
            result.add(this.second);
        }
        return List.copyOf(result);
    }

    @Override
    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return WorkSite.withinBlockReach(workerPosition, this.worldPosition);
    }

    @Override
    public void finish(Quality quality) {
        if (KakigoriShaving.isIce(this.material)) {
            ItemStack shaved = KakigoriShaving.result(quality);
            this.material = ItemStack.EMPTY;
            changed();
            if (!shaved.isEmpty() && this.level != null && !this.level.isClientSide) {
                Block.popResource(this.level, this.worldPosition, shaved);
            }
            return;
        }
        if (LiveFish.isLiveFish(this.material)) {
            this.material = LiveFish.ikejime(this.material, quality != Quality.POOR);
            changed();
            return;
        }
        if (hasRiceAndFillet()) {
            ItemStack nigiri = NigiriRecipes.create(filletStack(), quality);
            this.material = ItemStack.EMPTY;
            this.second = ItemStack.EMPTY;
            changed();
            if (!nigiri.isEmpty() && this.level != null && !this.level.isClientSide) {
                Block.popResource(this.level, this.worldPosition, nigiri);
            }
            return;
        }
        var gripHolder = GripRecipes.find(this.level, this.material, this.second,
                ItemStack.EMPTY, this.tool);
        if (gripHolder != null) {
            GripRecipe grip = gripHolder.value();
            ItemStack partStack = PrepTags.isMochi(this.material) ? this.material : this.second;
            com.kuronami.ricetomeetyou.quality.Quality part =
                    grip.partQuality()
                            ? com.kuronami.ricetomeetyou.register.ModDataComponents.peekQuality(partStack)
                            : null;
            boolean ikejime = LiveFish.hasIkejime(this.material) || LiveFish.hasIkejime(this.second);
            com.kuronami.ricetomeetyou.quality.Quality resultQuality =
                    com.kuronami.ricetomeetyou.quality.QualityRules.dishQuality(quality, ikejime, part);
            List<com.kuronami.ricetomeetyou.dish.Ingredient> toppings = new java.util.ArrayList<>();
            for (ItemStack input : List.of(this.material, this.second)) {
                if (SashimiRules.isPiece(input)) {
                    toppings.addAll(ModDataComponents.getIngredients(input));
                }
            }
            ItemStack dish = GripRecipes.create(grip, resultQuality, toppings);
            this.material = ItemStack.EMPTY;
            this.second = ItemStack.EMPTY;
            changed();
            if (!dish.isEmpty() && this.level != null && !this.level.isClientSide) {
                Block.popResource(this.level, this.worldPosition, dish);
            }
            return;
        }
        if (this.material.isEmpty()) {
            return;
        }
        if (PrepTags.isFillet(this.material)) {
            boolean pufferfish = this.material.is(ModItems.PUFFERFISH_FILLET.get());
            ItemStack piece = pufferfish
                    ? ExtraPrepSetup.createTessa(this.material, quality)
                    : SashimiRules.create(this.material, quality);
            if (!pufferfish && LiveFish.hasIkejime(this.material)) {
                LiveFish.markFillet(piece);
            }
            this.material = ItemStack.EMPTY;
            changed();
            if (!piece.isEmpty() && this.level != null && !this.level.isClientSide) {
                Block.popResource(this.level, this.worldPosition, piece);
            }
            return;
        }
        FishTier tier = FishSizes.effectiveTier(this.material);
        boolean toxic = this.material.getItem() == Items.PUFFERFISH;
        CuttingRules.Result result = CuttingRules.cut(tier, quality, toxic, FishParams.get());
        List<ItemStack> fillets = FilletRegistry.produceAll(this.material.getItem(), result);
        String source = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this.material.getItem()).toString();
        for (ItemStack fillet : fillets) {
            if (!fillet.has(com.kuronami.ricetomeetyou.register.ModDataComponents.INGREDIENTS)) {
                fillet.set(com.kuronami.ricetomeetyou.register.ModDataComponents.INGREDIENTS,
                        new com.kuronami.ricetomeetyou.dish.IngredientListData(
                                List.of(new com.kuronami.ricetomeetyou.dish.Ingredient(source))));
            }
            if (LiveFish.hasIkejime(this.material)) {
                LiveFish.markFillet(fillet);
            }
        }
        this.material = ItemStack.EMPTY;
        changed();
        if (this.level != null && !this.level.isClientSide) {
            for (ItemStack fillet : fillets) {
                Block.popResource(this.level, this.worldPosition, fillet);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.material.isEmpty()) {
            tag.put("material", this.material.save(registries));
        }
        if (!this.second.isEmpty()) {
            tag.put("second", this.second.save(registries));
        }
        if (!this.tool.isEmpty()) {
            tag.put("tool", this.tool.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        // 空の欄は保存されないので、読む前に空へ戻す（更新パケットで取り除いた物がクライアントに残らないように）。
        this.material = ItemStack.EMPTY;
        this.second = ItemStack.EMPTY;
        this.tool = ItemStack.EMPTY;
        if (tag.contains("material")) {
            this.material = ItemStack.parse(registries, tag.get("material")).orElse(ItemStack.EMPTY);
        }
        if (tag.contains("second")) {
            this.second = ItemStack.parse(registries, tag.get("second")).orElse(ItemStack.EMPTY);
        }
        if (tag.contains("tool")) {
            this.tool = ItemStack.parse(registries, tag.get("tool")).orElse(ItemStack.EMPTY);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        return tag;
    }
}
