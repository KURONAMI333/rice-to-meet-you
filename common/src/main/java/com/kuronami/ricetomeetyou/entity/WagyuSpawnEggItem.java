package com.kuronami.ricetomeetyou.entity;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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

public class WagyuSpawnEggItem extends Item {

    private final Supplier<? extends EntityType<? extends Mob>> type;

    public WagyuSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type) {
        super(new Item.Properties());
        this.type = type;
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
        //? if >=1.21.11 {
        /*Mob mob = this.type.get().spawn(server, null, pos, EntitySpawnReason.SPAWN_ITEM_USE, true, false);
        *///?} else if >=1.21 {
        Mob mob = this.type.get().spawn(server, null, pos, MobSpawnType.SPAWN_EGG, true, false);
        //?} else {
        /*Mob mob = this.type.get().spawn(server, new net.minecraft.nbt.CompoundTag(), null, pos,
                MobSpawnType.SPAWN_EGG, true, false);
        *///?}
        if (mob == null) {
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
