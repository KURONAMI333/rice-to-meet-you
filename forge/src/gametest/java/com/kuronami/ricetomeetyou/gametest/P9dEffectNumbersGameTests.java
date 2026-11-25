package com.kuronami.ricetomeetyou.gametest;

import java.util.Locale;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * P9-4b 群 G: 1.20.1 Forge の効果の前後の値を 1 行ずつ出力し、1.21.1 の属性値と突き合わせられるようにする。
 * 値そのものは既存テストと同じ経路で測り、ここでは数値の記録だけを目的にする。
 */
@GameTestHolder("rice_to_meet_you")
public class P9dEffectNumbersGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void p9dEffectNumbersMatch1211(GameTestHelper helper) {
        fallNumbers(helper);
        explosionNumbers(helper);
        oxygenNumbers(helper);
        miningNumbers(helper);
        helper.succeed();
    }

    private static void fallNumbers(GameTestHelper helper) {
        ServerPlayer fluffy = ForgeTestSupport.mockServerPlayerInLevel(helper);
        fluffy.addEffect(Effects.instance(ModMobEffects.fluffy(), 400));
        LivingFallEvent halved = new LivingFallEvent(fluffy, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(halved);
        float fluffyMultiplier = halved.getDamageMultiplier();

        ServerPlayer purupuu = ForgeTestSupport.mockServerPlayerInLevel(helper);
        purupuu.addEffect(Effects.instance(ModMobEffects.purupuu(), 400));
        LivingFallEvent cancelled = new LivingFallEvent(purupuu, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(cancelled);
        float purupuuMultiplier = cancelled.getDamageMultiplier();

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        LivingFallEvent control = new LivingFallEvent(plain, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(control);
        float plainMultiplier = control.getDamageMultiplier();

        System.out.println("[p9-4b-numbers] fall fluffy_multiplier=" + fmt(fluffyMultiplier)
                + " fluffy_damage=" + fmt(10.0F * fluffyMultiplier)
                + " purupuu_multiplier=" + fmt(purupuuMultiplier)
                + " purupuu_damage=" + fmt(10.0F * purupuuMultiplier)
                + " plain_multiplier=" + fmt(plainMultiplier));

        check(helper, Math.abs(fluffyMultiplier - 0.5F) < 1.0E-6F, "fluffy did not halve fall damage");
        check(helper, Math.abs(purupuuMultiplier) < 1.0E-6F, "purupuu did not cancel fall damage");
        check(helper, Math.abs(plainMultiplier - 1.0F) < 1.0E-6F, "control fall damage changed");
    }

    private static void explosionNumbers(GameTestHelper helper) {
        ServerPlayer steady = ForgeTestSupport.mockServerPlayerInLevel(helper);
        steady.addEffect(Effects.instance(ModMobEffects.steadyLiver(), 400));
        double steadyKnockback = ProtectionEnchantment.getExplosionKnockbackAfterDampener(steady, 10.0D);

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double plainKnockback = ProtectionEnchantment.getExplosionKnockbackAfterDampener(plain, 10.0D);

        System.out.println("[p9-4b-numbers] explosion steady_liver_knockback=" + fmt(steadyKnockback)
                + " plain_knockback=" + fmt(plainKnockback)
                + " resistance=" + fmt(EffectRules.STEADY_LIVER_KNOCKBACK_RESISTANCE));

        check(helper, Math.abs(steadyKnockback) < 1.0E-9D, "steady liver did not remove explosion knockback");
        check(helper, Math.abs(plainKnockback - 10.0D) < 1.0E-9D, "control explosion knockback changed");
    }

    private static void oxygenNumbers(GameTestHelper helper) {
        ServerPlayer wakame = ForgeTestSupport.mockServerPlayerInLevel(helper);
        wakame.addEffect(Effects.instance(ModMobEffects.wakame(), 400));
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);

        int trials = 2000;
        int saved = 0;
        int plainSaved = 0;
        for (int i = 0; i < trials; i++) {
            LivingBreatheEvent event = new LivingBreatheEvent(wakame, false, 1, 0);
            EffectEvents.onLivingBreathe(event);
            if (event.getConsumeAirAmount() == 0) {
                saved++;
            }
            LivingBreatheEvent control = new LivingBreatheEvent(plain, false, 1, 0);
            EffectEvents.onLivingBreathe(control);
            if (control.getConsumeAirAmount() == 0) {
                plainSaved++;
            }
        }

        double rate = (double) saved / (double) trials;
        System.out.println("[p9-4b-numbers] oxygen trials=" + trials + " saved=" + saved
                + " save_rate=" + fmt(rate)
                + " expected_rate=" + fmt(1.0D - 1.0D / (EffectRules.WAKAME_OXYGEN_BONUS + 1.0D))
                + " air_multiplier=" + fmt(EffectRules.WAKAME_OXYGEN_BONUS + 1.0D)
                + " plain_saved=" + plainSaved);

        check(helper, rate > 0.75D && rate < 0.85D, "wakame did not save air about four times in five: " + rate);
        check(helper, plainSaved == 0, "a plain player saved air");
    }

    private static void miningNumbers(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, Blocks.WATER.defaultBlockState());
        helper.setBlock(pos.above(), Blocks.WATER.defaultBlockState());
        ServerPlayer miner = ForgeTestSupport.mockServerPlayerInLevel(helper);
        miner.moveTo(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        miner.baseTick();
        check(helper, miner.isEyeInFluid(FluidTags.WATER), "the miner is not underwater");
        miner.addEffect(Effects.instance(ModMobEffects.isobe(), 400));

        PlayerEvent.BreakSpeed bare = new PlayerEvent.BreakSpeed(miner,
                Blocks.STONE.defaultBlockState(), 0.2F, abs);
        MinecraftForge.EVENT_BUS.post(bare);
        float bareSpeed = bare.getNewSpeed();

        ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
        helmet.enchant(Enchantments.AQUA_AFFINITY, 1);
        miner.setItemSlot(EquipmentSlot.HEAD, helmet);
        PlayerEvent.BreakSpeed enchanted = new PlayerEvent.BreakSpeed(miner,
                Blocks.STONE.defaultBlockState(), 1.0F, abs);
        MinecraftForge.EVENT_BUS.post(enchanted);
        float enchantedSpeed = enchanted.getNewSpeed();

        System.out.println("[p9-4b-numbers] mining base=0.2 isobe_speed=" + fmt(bareSpeed)
                + " multiplier=" + fmt(bareSpeed / 0.2F)
                + " base=1.0 aqua_affinity_speed=" + fmt(enchantedSpeed));

        check(helper, Math.abs(bareSpeed - 1.0F) < 1.0E-6F,
                "isobe must make underwater mining exactly as fast as on land");
        // 1.21.1: (0.2 + 0.8 ADD) × (1 + 4 add_multiplied_total) = 5.0。エンチャントだけの 1.0 から ×5
        check(helper, Math.abs(enchantedSpeed - 5.0F) < 1.0E-6F,
                "aqua affinity and isobe together must match the 1.21.1 value (5.0)");
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.4f", value);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
