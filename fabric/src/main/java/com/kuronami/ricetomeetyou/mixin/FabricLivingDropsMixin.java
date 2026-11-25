package com.kuronami.ricetomeetyou.mixin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;
import com.kuronami.ricetomeetyou.platform.fabric.FabricDropCapture;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

/** NeoForge の LivingDropsEvent を、ドロップ生成の前後で同じ一覧に当てる。 */
@Mixin(LivingEntity.class)
public abstract class FabricLivingDropsMixin {

    //? if >=1.21 {
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void riceToMeetYouBeginDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        FabricDropCapture.begin(null);
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void riceToMeetYouFinishDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        riceToMeetYouApplyDrops(level, source);
    }
    //?} else {
    /*@Inject(method = "dropAllDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
    private void riceToMeetYouBeginDrops(DamageSource source, CallbackInfo ci) {
        FabricDropCapture.begin(null);
    }

    @Inject(method = "dropAllDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("RETURN"))
    private void riceToMeetYouFinishDrops(DamageSource source, CallbackInfo ci) {
        riceToMeetYouApplyDrops((ServerLevel) ((LivingEntity) (Object) this).level(), source);
    }
    *///?}

    private void riceToMeetYouApplyDrops(ServerLevel level, DamageSource source) {
        List<ItemEntity> drops = new ArrayList<>(FabricDropCapture.end());
        Set<ItemEntity> spawned = new HashSet<>(drops);
        EventAdapters.LivingDropsEvent event = new EventAdapters.LivingDropsEvent(
                (LivingEntity) (Object) this, source, drops);
        P2_7EffectEvents.onLivingDrops(event);
        P4fEffectEvents.onLivingDrops(event);
        P5EffectEvents.onLivingDrops(event);
        for (ItemEntity drop : drops) {
            if (!spawned.contains(drop)) {
                level.addFreshEntity(drop);
            }
        }
        for (ItemEntity drop : spawned) {
            if (!drops.contains(drop)) {
                drop.remove(Entity.RemovalReason.DISCARDED);
            }
        }
    }
}
