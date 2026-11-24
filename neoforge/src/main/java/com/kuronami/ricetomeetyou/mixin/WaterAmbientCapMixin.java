package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.fish.FishSpawnCap;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.MobCategory;

/**
 * 水の小魚（{@code WATER_AMBIENT}）の枠をバニラの20から28へ広げる。
 *
 * <p>上限は {@code NaturalSpawner.SpawnState#canSpawnForCategory} と
 * {@code LocalMobCapCalculator.MobCounts#canSpawn} の2か所が独立に読むので、共通の getter 1点を変える。
 * 他MODが既に上限を変えている時は、その値を尊重して触らない。
 */
@Mixin(MobCategory.class)
public abstract class WaterAmbientCapMixin {

    @ModifyReturnValue(method = "getMaxInstancesPerChunk", at = @At("RETURN"))
    private int riceToMeetYou$raiseWaterAmbientCap(int original) {
        if ((Object) this != MobCategory.WATER_AMBIENT) {
            return original;
        }
        if (original != FishSpawnCap.VANILLA_WATER_AMBIENT_MAX) {
            return original;
        }
        return FishSpawnCap.WATER_AMBIENT_MAX;
    }
}
