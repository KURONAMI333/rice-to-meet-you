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
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.storage.ItemPort;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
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
    // 口が出来上がりを一部だけ抜いた時、台に残した残りの印（1個分の写し）。台の物がこれと同じ間は、口は残りをそのまま出す。
    private ItemStack materialLeftover = ItemStack.EMPTY;
    private ItemStack secondLeftover = ItemStack.EMPTY;
    private final ItemPort port;

    public PrepTableBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.PREP_TABLE.get(), pos, state);
    }

    protected PrepTableBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                   BlockPos pos, BlockState state) {
        super(type, pos, state);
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

    /**
     * 口が見せる物。出来上がった物（右クリックで取る時と同じ出来）だけを返す。加工前の材料・2つ目・道具は
     * 口から出さない（パイプが入れた物を別のパイプがすぐ抜き返して、加工が始まらなくなるため。器具が出力の欄
     * からしか出さないのと同じ）。
     */
    private ItemStack portShown(int slot) {
        if (this.level == null || (slot != MATERIAL_SLOT && slot != SECOND_SLOT)) {
            return ItemStack.EMPTY;
        }
        ItemStack onTable = slotStack(slot);
        if (onTable.isEmpty() || LiveFish.isLiveFish(onTable)) {
            return ItemStack.EMPTY;
        }
        if (isLeftover(slot, onTable)) {
            return onTable.copy();
        }
        return PrepTableBlock.preparedResult(this.level, onTable,
                slot == MATERIAL_SLOT ? this.second : ItemStack.EMPTY);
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
            boolean leftover = isLeftover(slot, onTable);
            if (!leftover && this.level != null && (slot == MATERIAL_SLOT || slot == SECOND_SLOT)) {
                // 右クリックと同じ経路で出来を決め、副産物も同じく落とす。
                PrepTableBlock.prepTake(this.level, this.worldPosition, onTable,
                        slot == MATERIAL_SLOT ? this.second : ItemStack.EMPTY);
            }
            int rest = shown.getCount() - toTake;
            if (rest > 0) {
                // ホッパーは1個ずつ抜く。出来上がりが複数個の時は残りを台に置き、次からはそれを出す。
                setSlot(slot, shown.copyWithCount(rest));
                setLeftover(slot, shown.copyWithCount(1));
            } else {
                clearSlot(slot);
                setLeftover(slot, ItemStack.EMPTY);
            }
        }
        return taken;
    }

    private boolean isLeftover(int slot, ItemStack onTable) {
        ItemStack mark = slot == MATERIAL_SLOT ? this.materialLeftover
                : slot == SECOND_SLOT ? this.secondLeftover : ItemStack.EMPTY;
        return !mark.isEmpty() && com.kuronami.ricetomeetyou.compat.ItemStacks.same(onTable, mark);
    }

    private void setLeftover(int slot, ItemStack mark) {
        if (slot == MATERIAL_SLOT) {
            this.materialLeftover = mark;
        } else if (slot == SECOND_SLOT) {
            this.secondLeftover = mark;
        }
        changed();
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
        promoteSecondIfMaterialEmpty();
        changed();
        return taken;
    }

    public void clearMaterial() {
        this.material = ItemStack.EMPTY;
        promoteSecondIfMaterialEmpty();
        changed();
    }

    /**
     * 1枠目が空になり2枠目に材料が残った場合、自動で1枠目へ繰り上げる。
     * これにより2枠目の魚・タコ等が「見た目上は中央にあるのに包丁で切れない」状態を防ぎ、
     * 続けてそのまま捌けるようにする。
     */
    private void promoteSecondIfMaterialEmpty() {
        if (this.material.isEmpty() && !this.second.isEmpty()) {
            this.material = this.second;
            this.second = ItemStack.EMPTY;
            this.materialLeftover = this.secondLeftover;
            this.secondLeftover = ItemStack.EMPTY;
        }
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
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide()) {
            if (!this.material.isEmpty()) {
                // 置いた時点で空バケツは手元へ返しているため、破壊時に魚入りバケツを落とすとバケツが増殖する。
                // 台上の内部印（LIVE_FISH / PREP_STROKES）を外して素のアイテムとして落とす。
                ItemStack dropped = sanitizeForReturn(this.material);
                if (!dropped.isEmpty()) {
                    Block.popResource(this.level, this.worldPosition, dropped);
                }
            }
            if (!this.second.isEmpty()) {
                ItemStack dropped = sanitizeForReturn(this.second);
                if (!dropped.isEmpty()) {
                    Block.popResource(this.level, this.worldPosition, dropped);
                }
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

    /** 調理台から未完成のまま外す・壊す時に、台専用の内部フラグを外して通常アイテムへ戻す。 */
    public static ItemStack sanitizeForReturn(ItemStack stack) {
        ItemStack copy = stack.copy();
        ModDataComponents.remove(copy, ModDataComponents.LIVE_FISH);
        ModDataComponents.remove(copy, ModDataComponents.PREP_STROKES);
        return copy;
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

    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return WorkSite.withinBlockReach(workerPosition, this.worldPosition);
    }

    public void finish(Quality quality) {
        playFinishFeedback(quality);
        if (LiveFish.isLiveFish(this.material)) {
            this.material = LiveFish.ikejime(this.material, quality != Quality.POOR);
            changed();
            return;
        }
        var gripHolder = GripRecipes.find(this.level, this.material, this.second,
                ItemStack.EMPTY, this.tool);
        if (gripHolder == null && hasRiceAndFillet()) {
            ItemStack nigiri = NigiriRecipes.create(filletStack(), quality);
            this.material = ItemStack.EMPTY;
            this.second = ItemStack.EMPTY;
            changed();
            if (!nigiri.isEmpty() && this.level != null && !this.level.isClientSide()) {
                TableItemDrop.popTowardFront(this.level, this.worldPosition, getBlockState(), nigiri);
            }
            return;
        }
        if (gripHolder != null) {
            GripRecipe grip = gripHolder.value();
            ItemStack partStack;
            if (PrepTags.isMochi(this.material)) {
                partStack = this.material;
            } else if (PrepTags.isMochi(this.second)) {
                partStack = this.second;
            } else if (!grip.second().isEmpty()
                    && !grip.second().test(this.second) && grip.second().test(this.material)) {
                partStack = this.material;
            } else {
                partStack = this.second;
            }
            com.kuronami.ricetomeetyou.quality.Quality part =
                    grip.partQuality()
                            ? com.kuronami.ricetomeetyou.register.ModDataComponents.peekQuality(partStack)
                            : null;
            boolean ikejime = LiveFish.hasIkejime(this.material) || LiveFish.hasIkejime(this.second);
            com.kuronami.ricetomeetyou.quality.Quality resultQuality =
                    com.kuronami.ricetomeetyou.quality.QualityRules.dishQuality(quality, ikejime, part);
            if (!grip.partQuality()) {
                resultQuality = com.kuronami.ricetomeetyou.quality.QualityRules.applyIngredientBonus(
                        resultQuality,
                        ModDataComponents.peekQuality(this.material),
                        ModDataComponents.peekQuality(this.second));
            }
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
            if (!dish.isEmpty() && this.level != null && !this.level.isClientSide()) {
                TableItemDrop.popTowardFront(this.level, this.worldPosition, getBlockState(), dish);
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
            promoteSecondIfMaterialEmpty();
            changed();
            if (!piece.isEmpty() && this.level != null && !this.level.isClientSide()) {
                TableItemDrop.popTowardFront(this.level, this.worldPosition, getBlockState(), piece);
            }
            return;
        }
        FishTier tier = FishSizes.effectiveTier(this.material);
        boolean toxic = this.material.getItem() == Items.PUFFERFISH;
        CuttingRules.Result result = CuttingRules.cut(tier, quality, toxic, FishParams.get());
        List<ItemStack> fillets = FilletRegistry.produceAll(this.material.getItem(), result);
        String source = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this.material.getItem()).toString();
        Quality filletQuality = com.kuronami.ricetomeetyou.quality.QualityRules.dishQuality(
                quality, LiveFish.hasIkejime(this.material));
        for (ItemStack fillet : fillets) {
            if (!ModDataComponents.has(fillet, com.kuronami.ricetomeetyou.register.ModDataComponents.INGREDIENTS)) {
                ModDataComponents.set(fillet, com.kuronami.ricetomeetyou.register.ModDataComponents.INGREDIENTS,
                        new com.kuronami.ricetomeetyou.dish.IngredientListData(
                                List.of(new com.kuronami.ricetomeetyou.dish.Ingredient(source))));
            }
            if (SashimiRules.isPiece(fillet)) {
                // 未知魚と鱈はここで直接刺身片になる。捌きの出来を刺身の品質へ反映し、活け締めの印は切り身用なので付けない。
                if (ModDataComponents.peekQuality(fillet) == null) {
                    ModDataComponents.setQuality(fillet, filletQuality);
                }
            } else {
                if (LiveFish.hasIkejime(this.material)) {
                    LiveFish.markFillet(fillet);
                }
                if (PrepTags.isFillet(fillet) && filletQuality != Quality.REGULAR
                        && ModDataComponents.peekQuality(fillet) == null) {
                    ModDataComponents.setQuality(fillet, filletQuality);
                }
            }
        }
        this.material = ItemStack.EMPTY;
        promoteSecondIfMaterialEmpty();
        changed();
        if (this.level != null && !this.level.isClientSide()) {
            for (ItemStack fillet : fillets) {
                TableItemDrop.popTowardFront(this.level, this.worldPosition, getBlockState(), fillet);
            }
        }
    }

    /** 調理の手応え。活け締めは水しぶき、その他は刃の音と湯気（特上はさらに輝き）。 */
    private void playFinishFeedback(Quality quality) {
        if (!(this.level instanceof ServerLevel server)) {
            return;
        }
        double x = this.worldPosition.getX() + 0.5D;
        double y = this.worldPosition.getY() + 1.05D;
        double z = this.worldPosition.getZ() + 0.5D;
        if (LiveFish.isLiveFish(this.material)) {
            server.playSound(null, this.worldPosition, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS,
                    0.55F, 1.3F);
            server.sendParticles(ParticleTypes.SPLASH, x, y, z, 8, 0.25D, 0.15D, 0.25D, 0.02D);
            server.sendParticles(ParticleTypes.CRIT, x, y, z, 4, 0.25D, 0.15D, 0.25D, 0.05D);
        } else {
            server.playSound(null, this.worldPosition, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS,
                    0.45F, 1.25F);
            server.sendParticles(ParticleTypes.CLOUD, x, y, z, 4, 0.25D, 0.1D, 0.25D, 0.02D);
            if (quality == Quality.SUPERB) {
                SoundKit.play(server, this.worldPosition, ModSounds.HYOSHIGI_SUPERB.get(),
                        SoundSource.BLOCKS, 0.7F, 1.0F, SoundKit.SPREAD_UI);
                server.sendParticles(ModParticles.WASHOKU_SUPERB_GLINT.get(), x, y, z,
                        4, 0.25D, 0.15D, 0.25D, 0.02D);
            }
        }
    }

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.material.isEmpty()) {
            output.store("material", ItemStack.CODEC, this.material);
        }
        if (!this.second.isEmpty()) {
            output.store("second", ItemStack.CODEC, this.second);
        }
        if (!this.tool.isEmpty()) {
            output.store("tool", ItemStack.CODEC, this.tool);
        }
        if (!this.materialLeftover.isEmpty()) {
            output.store("materialLeftover", ItemStack.CODEC, this.materialLeftover);
        }
        if (!this.secondLeftover.isEmpty()) {
            output.store("secondLeftover", ItemStack.CODEC, this.secondLeftover);
        }
    }
    *///?} else if >=1.21 {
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
        if (!this.materialLeftover.isEmpty()) {
            tag.put("materialLeftover", this.materialLeftover.save(registries));
        }
        if (!this.secondLeftover.isEmpty()) {
            tag.put("secondLeftover", this.secondLeftover.save(registries));
        }
    }
    //?} else if <1.21 {
    /*protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!this.material.isEmpty()) {
            tag.put("material", com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(this.material));
        }
        if (!this.second.isEmpty()) {
            tag.put("second", com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(this.second));
        }
        if (!this.tool.isEmpty()) {
            tag.put("tool", com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(this.tool));
        }
        if (!this.materialLeftover.isEmpty()) {
            tag.put("materialLeftover", com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(this.materialLeftover));
        }
        if (!this.secondLeftover.isEmpty()) {
            tag.put("secondLeftover", com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(this.secondLeftover));
        }
    }
    *///?}

    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // 空の欄は保存されないので、読む前に空へ戻す（更新パケットで取り除いた物がクライアントに残らないように）。
        this.material = input.read("material", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.second = input.read("second", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.tool = input.read("tool", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.materialLeftover = input.read("materialLeftover", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.secondLeftover = input.read("secondLeftover", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }
    *///?} else if >=1.21 {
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
        this.materialLeftover = tag.contains("materialLeftover")
                ? ItemStack.parse(registries, tag.get("materialLeftover")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        this.secondLeftover = tag.contains("secondLeftover")
                ? ItemStack.parse(registries, tag.get("secondLeftover")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
    }
    //?} else if <1.21 {
    /*public void load(CompoundTag tag) {
        super.load(tag);
        this.material = tag.contains("material")
                ? com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(tag.get("material")) : ItemStack.EMPTY;
        this.second = tag.contains("second")
                ? com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(tag.get("second")) : ItemStack.EMPTY;
        this.tool = tag.contains("tool")
                ? com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(tag.get("tool")) : ItemStack.EMPTY;
        this.materialLeftover = tag.contains("materialLeftover")
                ? com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(tag.get("materialLeftover")) : ItemStack.EMPTY;
        this.secondLeftover = tag.contains("secondLeftover")
                ? com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(tag.get("secondLeftover")) : ItemStack.EMPTY;
    }
    *///?}

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21.11 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveCustomOnly(registries);
        tag.putBoolean("synced", true);
        return tag;
    }
    *///?} else if >=1.21 {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        // 空の CompoundTag はクライアントの onDataPacket で無視されるため、空状態を確実に同期する印を付ける。
        tag.putBoolean("synced", true);
        return tag;
    }
    //?} else if <1.21 {
    /*public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        this.saveAdditional(tag);
        tag.putBoolean("synced", true);
        return tag;
    }
    *///?}
}
