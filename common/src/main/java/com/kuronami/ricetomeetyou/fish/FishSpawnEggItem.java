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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class FishSpawnEggItem extends Item {

    private final Supplier<? extends EntityType<? extends RiceFish>> type;
    private final FishSpecies species;

    public FishSpawnEggItem(Supplier<? extends EntityType<? extends RiceFish>> type, FishSpecies species) {
        super(new Item.Properties());
        this.type = type;
        this.species = species;
    }

    public FishSpecies species() {
        return this.species;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        RiceFish fish = this.type.get().spawn(server,
                //? if <1.21 {
                /*new net.minecraft.nbt.CompoundTag(),
                *///?}
                //? if >=1.21.11 {
                /* entity -> entity.rollSize(server.getRandom()), pos, EntitySpawnReason.SPAWN_ITEM_USE, true, false);
                *///?} else {
                entity -> entity.rollSize(server.getRandom()), pos, MobSpawnType.SPAWN_EGG, true, false);
                //?}
        if (fish == null) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
