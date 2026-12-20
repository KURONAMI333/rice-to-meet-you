package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 0.6 の独立レビューで見つかった口の不具合（出来上がりの一部取出し・simulate の食い違い・継ぎ足しで作業が消える）を守る。 */
@GameTestHolder("rice_to_meet_you")
public class P6ReviewPortGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTablePortHandsOutEveryKatsuobushiOneByOne(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(POS);
        IItemHandler port = itemPort(helper, POS);
        ItemStack bonito = new ItemStack(ModItems.RAW_BONITO.get());
        FishSizes.attach(bonito, new FishSizeData(1.9f, FishTier.LARGE));
        bonito.set(ModDataComponents.PREP_STROKES, 1);
        check(helper, port.insertItem(0, bonito, false).isEmpty(), "the port refused the prepared bonito");
        check(helper, port.getStackInSlot(0).getCount() == 8, "the port did not show eight katsuobushi");

        int total = 0;
        for (int i = 0; i < 20 && !port.getStackInSlot(0).isEmpty(); i++) {
            ItemStack simulated = port.extractItem(0, 1, true);
            ItemStack taken = port.extractItem(0, 1, false);
            check(helper, taken.getItem() == ModItems.KATSUOBUSHI.get() && taken.getCount() == 1,
                    "a hopper-sized pull did not give one katsuobushi");
            check(helper, ItemStack.isSameItemSameComponents(simulated, taken) && simulated.getCount() == 1,
                    "simulate and the real pull differ");
            total += taken.getCount();
        }
        check(helper, total == 8, "one-by-one pulls lost katsuobushi: " + total);
        check(helper, table.material().isEmpty(), "katsuobushi stayed on the table after all were taken");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankSimulateMatchesTheRealInsertOverCapacity(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FISH_TANK.get().defaultBlockState());
        FishTankBlockEntity tank = helper.getBlockEntity(POS);
        tank.setWater(true);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(POS));
        IItemHandler port = itemPort(helper, POS);
        ItemStack fish = FishSpecies.SHRIMP.fishStack(new FishSizeData(0.4F, FishTier.SMALL));
        fish.set(ModDataComponents.LIVE_FISH, true);
        fish.setCount(9);
        ItemStack simulated = port.insertItem(0, fish.copy(), true);
        ItemStack real = port.insertItem(0, fish.copy(), false);
        check(helper, !real.isEmpty(), "a single tank took more fish than its capacity");
        check(helper, simulated.getCount() == real.getCount(),
                "simulate left " + simulated.getCount() + " but the real insert left " + real.getCount());
        check(helper, FishTankBlockEntity.fishCount(cluster) == 9 - real.getCount(), "the tank count is off");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toppingUpTheSameInputKeepsTheFinishedHandWork(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.setStackInSlot(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SQUID_GUTS.get()));
        barrel.setStackInSlot(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.RAW_SQUID.get()));
        barrel.setStackInSlot(DeviceBlockEntity.INPUT_C, new ItemStack(ModItems.SALT.get()));
        BlockPos abs = helper.absolutePos(POS);
        var deployer = FakePlayerFactory.get((ServerLevel) helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "[deployer]"));
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), deployer,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false)) == InteractionResult.SUCCESS,
                "a fake player did not start the fermentation barrel");
        check(helper, barrel.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "the fermentation barrel finished at once, so this test cannot see a reset");
        IItemHandler port = itemPort(helper, POS);
        check(helper, port.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(ModItems.SALT.get()), false)
                .isEmpty(), "the port did not top up the salt");
        WaitTime.setSpeedMultiplierOverride(40.0D);
        try {
            for (int i = 0; i < 60; i++) {
                barrel.serverTick();
            }
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack shiozuke = barrel.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, shiozuke.getItem() == ModItems.IKA_SHIOZUKE.get(),
                "topping up the salt threw away the finished hand work");
        check(helper, ModDataComponents.getQuality(shiozuke) == Quality.REGULAR, "the ika shiozuke was not regular");
        helper.succeed();
    }

    private static IItemHandler itemPort(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.NORTH);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
