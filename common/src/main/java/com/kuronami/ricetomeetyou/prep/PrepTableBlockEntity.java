package com.kuronami.ricetomeetyou.prep;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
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

    private ItemStack material = ItemStack.EMPTY;
    private ItemStack tool = ItemStack.EMPTY;

    public PrepTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PREP_TABLE.get(), pos, state);
    }

    public ItemStack material() {
        return this.material;
    }

    public ItemStack tool() {
        return this.tool;
    }

    public void setMaterial(ItemStack stack) {
        this.material = stack.copy();
        changed();
    }

    public void setTool(ItemStack stack) {
        this.tool = stack.copy();
        changed();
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

    private void changed() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide) {
            if (!this.material.isEmpty()) {
                Block.popResource(this.level, this.worldPosition, this.material.copy());
            }
            if (!this.tool.isEmpty()) {
                Block.popResource(this.level, this.worldPosition, this.tool.copy());
            }
        }
        this.material = ItemStack.EMPTY;
        this.tool = ItemStack.EMPTY;
        changed();
    }

    public boolean canCutHere() {
        return canCutHere(ItemStack.EMPTY);
    }

    public boolean canCutHere(ItemStack held) {
        if (this.level == null || !(PrepTags.isKnife(this.tool) || PrepTags.isKnife(held))
                || !PrepTags.isFish(this.material)) {
            return false;
        }
        FishTier tier = FishSizes.effectiveTier(this.material);
        int length = PrepTableRun.connectedLength(this.level, this.worldPosition,
                this.getBlockState().getBlock());
        return PrepTableRun.canCut(length, tier, FishParams.get());
    }

    @Override
    public List<ItemStack> currentMaterials() {
        return this.material.isEmpty() ? List.of() : List.of(this.material);
    }

    @Override
    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return workerPosition.distanceTo(Vec3.atCenterOf(this.worldPosition)) <= 4.0;
    }

    @Override
    public void finish(Quality quality) {
        if (this.material.isEmpty()) {
            return;
        }
        FishTier tier = FishSizes.effectiveTier(this.material);
        boolean toxic = this.material.getItem() == Items.PUFFERFISH;
        CuttingRules.Result result = CuttingRules.cut(tier, quality, toxic, FishParams.get());
        ItemStack fillets = FilletRegistry.produce(this.material.getItem(), result);
        this.material = ItemStack.EMPTY;
        changed();
        if (!fillets.isEmpty() && this.level != null && !this.level.isClientSide) {
            Block.popResource(this.level, this.worldPosition, fillets);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.material.isEmpty()) {
            tag.put("material", this.material.save(registries));
        }
        if (!this.tool.isEmpty()) {
            tag.put("tool", this.tool.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("material")) {
            this.material = ItemStack.parse(registries, tag.get("material")).orElse(ItemStack.EMPTY);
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
