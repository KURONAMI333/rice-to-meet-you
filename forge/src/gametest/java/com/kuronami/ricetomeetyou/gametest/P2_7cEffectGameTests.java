package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import net.minecraft.world.entity.animal.Animal;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.event.P2_7cBehaviors;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** P2-7c: 鯛・タコ・ホタテの握りの効果が付き、それぞれ「効く」ことを対照と一緒に見る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7cEffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void medetaiShortensBreedingCooldown(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "sea_bream_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.medetai())), "sea bream nigiri did not give medetai");
        check(helper, breedAndReadCooldown(helper, eater, 1) == EffectRules.MEDETAI_BREED_COOLDOWN_TICKS,
                "medetai did not shorten the breeding cooldown");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, breedAndReadCooldown(helper, plain, 3) == 6000,
                "the cooldown changed without medetai");
        helper.succeed();
    }

    /** バニラの繁殖（spawnChildFromBreeding → finalizeSpawnChildFromBreeding）を通し、親の待ち時間を返す。 */
    private static int breedAndReadCooldown(GameTestHelper helper, ServerPlayer breeder, int x) {
        Animal a = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(x, 1, 1));
        Animal b = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(x, 1, 2));
        a.setInLove(breeder);
        b.setInLove(breeder);
        a.spawnChildFromBreeding(helper.getLevel(), b);
        check(helper, a.getAge() == b.getAge(), "the two parents got different cooldowns");
        return a.getAge();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kyubanClimbsTheWallItTouches(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "octopus_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.kyuban())), "octopus nigiri did not give kyuban");
        eater.horizontalCollision = true;
        check(helper, P2_7cBehaviors.kyubanCanClimb(eater), "kyuban did not notice the wall");
        check(helper, eater.onClimbable(), "kyuban did not let the player cling to the wall");
        eater.horizontalCollision = false;
        check(helper, !eater.onClimbable(), "the player still climbed with no wall");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        net.minecraft.core.BlockPos center = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        plain.setPos(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D);
        plain.horizontalCollision = true;
        check(helper, !P2_7cBehaviors.kyubanCanClimb(plain), "the player climbed without kyuban");
        check(helper, !plain.onClimbable(), "the control player was treated as climbing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hotateMakesTheBoatFaster(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "scallop_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.hotate())), "scallop nigiri did not give hotate");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double boosted = forwardPush(helper, eater, 1.5D);
        double normal = forwardPush(helper, plain, 3.5D);
        check(helper, normal > 0.0D, "the control boat did not move forward");
        check(helper, Math.abs(boosted - normal * EffectRules.HOTATE_SPEED_MULTIPLIER) < 1.0E-6D,
                "hotate did not speed up the boat: " + boosted + " vs " + normal);
        helper.succeed();
    }

    /** ボートの操縦（Boat#controlBoat、前進キーだけ）を1回通し、前に押された速さを返す。 */
    private static double forwardPush(GameTestHelper helper, ServerPlayer rider, double x) {
        BlockPos abs = helper.absolutePos(new BlockPos(1, 1, 1));
        Boat boat = new Boat(helper.getLevel(), abs.getX() + x - 1.0D, abs.getY(), abs.getZ() + 0.5D);
        helper.getLevel().addFreshEntity(boat);
        rider.startRiding(boat, true);
        boat.setYRot(0.0F);
        boat.setDeltaMovement(0.0D, 0.0D, 0.0D);
        boat.setInput(false, false, true, false);
        try {
            java.lang.reflect.Method control = Boat.class.getDeclaredMethod("controlBoat");
            control.setAccessible(true);
            control.invoke(boat);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Boat#controlBoat was not found", e);
        }
        return boat.getDeltaMovement().horizontalDistance();
    }

    private static ServerPlayer eater(GameTestHelper helper, String path, Quality quality) {
        ServerPlayer player = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation("rice_to_meet_you:" + path));
        ItemStack stack = new ItemStack(item);
        ModDataComponents.set(stack, ModDataComponents.QUALITY, new QualityData(quality));
        DishEffects.apply(stack, player);
        return player;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
