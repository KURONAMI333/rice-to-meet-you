package com.kuronami.ricetomeetyou.fish;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class FishBucketItem extends Item {

    private final Supplier<? extends EntityType<? extends RiceFish>> type;
    private final FishSpecies species;

    public FishBucketItem(Supplier<? extends EntityType<? extends RiceFish>> type, FishSpecies species) {
        super(new Item.Properties().stacksTo(1));
        this.type = type;
        this.species = species;
    }

    public FishSpecies species() {
        return this.species;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(Blocks.WATER) && !level.getFluidState(pos).is(net.minecraft.world.level.material.Fluids.WATER)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.PASS;
        }
        ItemStack bucket = context.getItemInHand();
        FishSizeData data = FishBucket.stored(bucket);
        RiceFish fish = this.type.get().spawn(server,
                //? if <1.21 {
                /*new net.minecraft.nbt.CompoundTag(),
                *///?}
                //? if >=1.21.11 {
                /* entity -> entity.setSizeData(data), pos, EntitySpawnReason.BUCKET, true, false);
                *///?} else {
                entity -> entity.setSizeData(data), pos, MobSpawnType.BUCKET, true, false);
                //?}
        if (fish == null) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player != null && !player.getAbilities().instabuild) {
            player.setItemInHand(context.getHand(), new ItemStack(Items.BUCKET));
        }
        return InteractionResult.SUCCESS;
    }
}
