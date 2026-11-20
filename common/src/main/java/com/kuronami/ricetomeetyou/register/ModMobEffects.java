package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.AttributeMobEffect;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModMobEffects {

    public static final RegistrationProvider<MobEffect> MOB_EFFECTS =
            RegistrationProvider.get(Registries.MOB_EFFECT, RiceToMeetYou.MODID);

    public static final RegistryHolder<MobEffect> UPSTREAM =
            MOB_EFFECTS.register("upstream", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4A90D9));

    public static final RegistryHolder<MobEffect> MIGRATION =
            MOB_EFFECTS.register("migration", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2E8B57));
    public static final RegistryHolder<MobEffect> MARBLED =
            MOB_EFFECTS.register("marbled", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE8C8A0));
    public static final RegistryHolder<MobEffect> STOUT =
            MOB_EFFECTS.register("stout", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x8B7D6B,
                    Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "stout_armor"),
                    EffectRules.STOUT_ARMOR, AttributeModifier.Operation.ADD_VALUE));
    public static final RegistryHolder<MobEffect> BOUNTIFUL =
            MOB_EFFECTS.register("bountiful", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFD700));
    public static final RegistryHolder<MobEffect> AVIAN =
            MOB_EFFECTS.register("avian", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x87CEEB));
    public static final RegistryHolder<MobEffect> DAIFUKU =
            MOB_EFFECTS.register("daifuku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFB6C1));
    public static final RegistryHolder<MobEffect> TIPSY =
            MOB_EFFECTS.register("tipsy", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xCD5C5C,
                    Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "tipsy_attack"),
                    EffectRules.TIPSY_ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE));
    public static final RegistryHolder<MobEffect> INK =
            MOB_EFFECTS.register("ink", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2F4F4F));
    public static final RegistryHolder<MobEffect> CLEANSING =
            MOB_EFFECTS.register("cleansing", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF5F5DC));
    public static final RegistryHolder<MobEffect> HANAMI =
            MOB_EFFECTS.register("hanami", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF69B4));
    public static final RegistryHolder<MobEffect> SNOWLAND =
            MOB_EFFECTS.register("snowland", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xADD8E6));
    public static final RegistryHolder<MobEffect> SOLSTICE =
            MOB_EFFECTS.register("solstice", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4682B4));
    public static final RegistryHolder<MobEffect> TEAHOUSE =
            MOB_EFFECTS.register("teahouse", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6B8E23));
    public static final RegistryHolder<MobEffect> POISON_BINDER =
            MOB_EFFECTS.register("poison_binder",
                    () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7BC86C));

    private static Holder<MobEffect> upstreamHolder;

    private ModMobEffects() {
    }

    public static void init() {
    }

    public static Holder<MobEffect> upstream() {
        if (upstreamHolder == null) {
            upstreamHolder = BuiltInRegistries.MOB_EFFECT.getHolder(UPSTREAM.getId()).orElseThrow();
        }
        return upstreamHolder;
    }

    public static Holder<MobEffect> holder(RegistryHolder<MobEffect> registered) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(registered.getId()).orElseThrow();
    }

    public static Holder<MobEffect> migration() {
        return holder(MIGRATION);
    }

    public static Holder<MobEffect> marbled() {
        return holder(MARBLED);
    }

    public static Holder<MobEffect> stout() {
        return holder(STOUT);
    }

    public static Holder<MobEffect> bountiful() {
        return holder(BOUNTIFUL);
    }

    public static Holder<MobEffect> avian() {
        return holder(AVIAN);
    }

    public static Holder<MobEffect> daifuku() {
        return holder(DAIFUKU);
    }

    public static Holder<MobEffect> tipsy() {
        return holder(TIPSY);
    }

    public static Holder<MobEffect> ink() {
        return holder(INK);
    }

    public static Holder<MobEffect> cleansing() {
        return holder(CLEANSING);
    }

    public static Holder<MobEffect> hanami() {
        return holder(HANAMI);
    }

    public static Holder<MobEffect> snowland() {
        return holder(SNOWLAND);
    }

    public static Holder<MobEffect> solstice() {
        return holder(SOLSTICE);
    }

    public static Holder<MobEffect> teahouse() {
        return holder(TEAHOUSE);
    }

    public static Holder<MobEffect> poisonBinder() {
        return holder(POISON_BINDER);
    }
}
