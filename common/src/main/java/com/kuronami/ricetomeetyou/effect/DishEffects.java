package com.kuronami.ricetomeetyou.effect;

import java.util.List;
import java.util.Optional;

import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.quality.Quality;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 料理を食べ終えた時に効果を付ける。料理アイテムの食べ終わりから呼ぶ。
 * 不出来は効果なし。特上は料理の効果に加えて舌鼓（待ち時間中は出ない）。
 * レジストリに無い効果の ID は飛ばす（他の段の料理が先に入っても落ちない）。
 */
public final class DishEffects {

    private DishEffects() {
    }

    public static void onEaten(LivingEntity eater, Quality quality, List<EffectApplication> effects) {
        if (eater.level().isClientSide() || quality == Quality.POOR) {
            return;
        }
        for (EffectApplication effect : effects) {
            resolve(effect.effectId()).ifPresent(holder ->
                    eater.addEffect(new MobEffectInstance(holder, effect.durationTicks())));
        }
        if (quality == Quality.SUPERB && ShitatsuzumiCooldown.canTrigger(eater, eater.level())) {
            Shitatsuzumi.apply(eater);
            ShitatsuzumiCooldown.mark(eater, eater.level());
        }
    }

    static Optional<Holder.Reference<MobEffect>> resolve(String effectId) {
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        return id == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.getHolder(id);
    }
}
