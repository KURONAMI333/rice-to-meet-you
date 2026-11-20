package com.kuronami.ricetomeetyou.gametest;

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
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** P2-7c: 鯛・タコ・ホタテの握りの効果が付き、それぞれ「効く」ことを対照と一緒に見る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7cEffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void medetaiShortensBreedingCooldown(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "sea_bream_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.medetai()), "sea bream nigiri did not give medetai");
        AgeableMob a = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        AgeableMob b = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        a.setAge(6000);
        b.setAge(6000);
        check(helper, P2_7cBehaviors.medetaiShortensCooldown(eater, a, b), "medetai did not trigger");
        check(helper, a.getAge() == 600 && b.getAge() == 600,
                "parents still have the full breeding cooldown: " + a.getAge() + ", " + b.getAge());

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        AgeableMob control = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 1, 1));
        control.setAge(6000);
        check(helper, !P2_7cBehaviors.medetaiShortensCooldown(plain, control, control),
                "the cooldown changed without medetai");
        check(helper, control.getAge() == 6000, "the control parent lost its cooldown");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kyubanClimbsTheWallItTouches(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "octopus_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.kyuban()), "octopus nigiri did not give kyuban");
        eater.horizontalCollision = true;
        check(helper, P2_7cBehaviors.kyubanCanClimb(eater), "kyuban did not notice the wall");
        check(helper, eater.onClimbable(), "kyuban did not let the player cling to the wall");
        eater.horizontalCollision = false;
        check(helper, !eater.onClimbable(), "the player still climbed with no wall");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        plain.horizontalCollision = true;
        check(helper, !P2_7cBehaviors.kyubanCanClimb(plain), "the player climbed without kyuban");
        check(helper, !plain.onClimbable(), "the control player was treated as climbing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hotateMakesTheBoatFaster(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "scallop_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.hotate()), "scallop nigiri did not give hotate");
        Boat boat = new Boat(helper.getLevel(), 1.5D, 1.0D, 1.5D);
        eater.startRiding(boat);
        float base = 0.04F;
        float boosted = P2_7cBehaviors.hotateBoatAcceleration(boat, base);
        check(helper, boosted > base, "hotate did not speed up the boat");
        check(helper, Math.abs(boosted - base * 1.6F) < 1.0E-6D, "the boat speed was not the tuned multiplier");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        Boat control = new Boat(helper.getLevel(), 3.5D, 1.0D, 1.5D);
        plain.startRiding(control);
        check(helper, P2_7cBehaviors.hotateBoatAcceleration(control, base) == base,
                "the boat sped up without hotate");
        check(helper, P2_7cBehaviors.hotateBoatAcceleration(new Boat(helper.getLevel(), 5.5D, 1.0D, 1.5D), base) == base,
                "an empty boat sped up");
        helper.succeed();
    }

    private static ServerPlayer eater(GameTestHelper helper, String path, Quality quality) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("rice_to_meet_you:" + path));
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        DishEffects.apply(stack, player);
        return player;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
