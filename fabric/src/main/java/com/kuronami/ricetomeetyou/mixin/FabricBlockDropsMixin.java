package com.kuronami.ricetomeetyou.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.GatherEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;
import com.kuronami.ricetomeetyou.platform.fabric.FabricDropCapture;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** NeoForge の BlockDropsEvent を、バニラのドロップ生成直後に同じ一覧へ当てる。 */
@Mixin(Block.class)
public abstract class FabricBlockDropsMixin {

    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;"
            + "Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;"
            + "Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;"
            + "Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private static void riceToMeetYouBeginBlockDrops(BlockState state, Level level, net.minecraft.core.BlockPos pos,
                                                     BlockEntity blockEntity, Entity breaker,
                                                     net.minecraft.world.item.ItemStack tool, CallbackInfo ci) {
        FabricDropCapture.begin(breaker);
    }

    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;"
            + "Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;"
            + "Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;"
            + "Lnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private static void riceToMeetYouFinishBlockDrops(BlockState state, Level level, net.minecraft.core.BlockPos pos,
                                                      BlockEntity blockEntity, Entity breaker,
                                                      net.minecraft.world.item.ItemStack tool, CallbackInfo ci) {
        Object breakerEntity = FabricDropCapture.breaker();
        List<ItemEntity> drops = FabricDropCapture.end();
        EventAdapters.BlockDropsEvent event = new EventAdapters.BlockDropsEvent((net.minecraft.world.entity.Entity) breakerEntity, drops, pos, state);
        GatherEvents.onBlockDrops(event);
    }
}
