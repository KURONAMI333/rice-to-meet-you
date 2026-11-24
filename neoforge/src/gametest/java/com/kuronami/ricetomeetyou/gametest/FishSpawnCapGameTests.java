package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.fish.FishSpawnCap;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 魚の湧き枠の上限。mixin は実行中のゲームにしか効かないので、単体試験ではなくここで読む。
 *
 * <p>{@code WATER_AMBIENT} だけを 28 にし、マグロの {@code WATER_CREATURE}（5）ほかのカテゴリは変えない。
 */
@GameTestHolder("rice_to_meet_you")
public class FishSpawnCapGameTests {

    private static final int VANILLA_WATER_AMBIENT_MAX = 20;
    private static final int VANILLA_WATER_CREATURE_MAX = 5;

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void waterAmbientCapIsRaised(GameTestHelper helper) {
        int cap = MobCategory.WATER_AMBIENT.getMaxInstancesPerChunk();
        check(helper, cap == FishSpawnCap.WATER_AMBIENT_MAX,
                "the water ambient cap is not " + FishSpawnCap.WATER_AMBIENT_MAX + ": cap=" + cap);
        check(helper, FishSpawnCap.WATER_AMBIENT_MAX > VANILLA_WATER_AMBIENT_MAX,
                "the water ambient cap is not wider than vanilla: cap=" + cap);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otherCategoriesKeepTheirVanillaCaps(GameTestHelper helper) {
        check(helper, MobCategory.WATER_CREATURE.getMaxInstancesPerChunk() == VANILLA_WATER_CREATURE_MAX,
                "the water creature cap (tuna) changed: "
                        + MobCategory.WATER_CREATURE.getMaxInstancesPerChunk());
        checkCap(helper, MobCategory.MONSTER, 70);
        checkCap(helper, MobCategory.CREATURE, 10);
        checkCap(helper, MobCategory.AMBIENT, 15);
        checkCap(helper, MobCategory.AXOLOTLS, 5);
        checkCap(helper, MobCategory.UNDERGROUND_WATER_CREATURE, 5);
        checkCap(helper, MobCategory.MISC, -1);
        helper.succeed();
    }

    private static void checkCap(GameTestHelper helper, MobCategory category, int vanilla) {
        check(helper, category.getMaxInstancesPerChunk() == vanilla,
                "the cap of " + category.getSerializedName() + " is not the vanilla " + vanilla
                        + ": cap=" + category.getMaxInstancesPerChunk());
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
