package com.kuronami.ricetomeetyou.gametest;

import java.util.UUID;

import com.kuronami.ricetomeetyou.furniture.SeatBlock;
import com.kuronami.ricetomeetyou.furniture.SeatEntity;
import com.kuronami.ricetomeetyou.furniture.ZabutonBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModEntities;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 座布団の座り方・降り方・片付け。 */
@GameTestHolder("rice_to_meet_you")
public class SeatGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zabutonSeatsOnePlayerAtATime(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        BlockState state = helper.getBlockState(pos);

        Player sitter = helper.makeMockPlayer(GameType.SURVIVAL);
        check(helper, sit(helper, state, pos, sitter) == InteractionResult.SUCCESS,
                "the zabuton did not seat a player");
        check(helper, sitter.isPassenger(), "the player is not riding the zabuton");
        check(helper, sitter.getVehicle() instanceof SeatEntity,
                "the player is riding something that is not a seat");
        SeatEntity seat = (SeatEntity) sitter.getVehicle();
        check(helper, seat.blockPosition().equals(helper.absolutePos(pos)),
                "the seat is not on the zabuton: " + seat.blockPosition());
        check(helper, near(seat.getY(), helper.absolutePos(pos).getY() + ZabutonBlock.SEAT_HEIGHT),
                "the seat is not on top of the zabuton: " + seat.getY());
        check(helper, !seat.shouldBeSaved(), "the seat would be written to the save");
        check(helper, !ModEntities.SEAT.get().canSerialize(), "the seat entity type can be written to the save");

        Player second = helper.makeMockPlayer(GameType.SURVIVAL);
        check(helper, sit(helper, state, pos, second) == InteractionResult.PASS,
                "a taken zabuton answered a second player");
        check(helper, !second.isPassenger(), "a second player sat on a taken zabuton");
        check(helper, seat.getPassengers().size() == 1, "the seat took more than one passenger");
        helper.succeed();
    }

    /** デプロイヤー等の偽プレイヤーは座らない（器から食べる時と同じ扱い）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aFakePlayerDoesNotSitOnTheZabuton(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        BlockState state = helper.getBlockState(pos);

        Player deployer = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "[deployer]"));
        check(helper, sit(helper, state, pos, deployer) == InteractionResult.PASS,
                "the zabuton answered a fake player");
        check(helper, !deployer.isPassenger(), "a fake player sat on the zabuton");
        check(helper, SeatBlock.seatAt(helper.getLevel(), helper.absolutePos(pos)) == null,
                "a fake player left a seat behind");

        Player sitter = helper.makeMockPlayer(GameType.SURVIVAL);
        check(helper, sit(helper, state, pos, sitter) == InteractionResult.SUCCESS,
                "a real player could not sit after a fake player tried");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zabutonPutsThePlayerOnTopAndTakesTheSeatAway(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        BlockState state = helper.getBlockState(pos);
        Player sitter = helper.makeMockPlayer(GameType.SURVIVAL);
        sit(helper, state, pos, sitter);
        SeatEntity seat = (SeatEntity) sitter.getVehicle();

        double top = helper.absolutePos(pos).getY() + ZabutonBlock.SEAT_HEIGHT;
        Vec3 leaving = seat.getDismountLocationForPassenger(sitter);
        check(helper, near(leaving.y, top, 0.01D),
                "getting up would not put the player on the zabuton: " + leaving);

        sitter.stopRiding();
        check(helper, !sitter.isPassenger(), "the player is still riding after getting up");
        seat.tick();
        check(helper, seat.isRemoved(), "the empty seat stayed in the world");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTheZabutonTakesTheSeatAway(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ZABUTON.get());
        BlockState state = helper.getBlockState(pos);
        Player sitter = helper.makeMockPlayer(GameType.SURVIVAL);
        sit(helper, state, pos, sitter);
        SeatEntity seat = (SeatEntity) sitter.getVehicle();

        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        check(helper, seat.isRemoved(), "breaking the zabuton left the seat in the world");
        check(helper, !sitter.isPassenger(), "breaking the zabuton left the player riding");
        helper.assertItemEntityPresent(ModBlocks.ZABUTON.get().asItem(), pos, 2.0);
        helper.succeed();
    }

    private static InteractionResult sit(GameTestHelper helper, BlockState state, BlockPos pos, Player player) {
        BlockPos absolute = helper.absolutePos(pos);
        player.moveTo(absolute.getX() + 0.5D, absolute.getY(), absolute.getZ() + 0.5D, 0.0F, 0.0F);
        return state.useWithoutItem(helper.getLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
    }

    private static boolean near(double a, double b) {
        return near(a, b, 1.0E-6D);
    }

    private static boolean near(double a, double b, double tolerance) {
        return Math.abs(a - b) < tolerance;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
