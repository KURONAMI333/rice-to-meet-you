package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 器を上に置ける天板の共通部品。天板ブロックは「真上の器を探す」「台への操作を器へ渡す」だけを持ち、
 * 器そのものの扱いは {@link VesselBlock} に任せる。
 *
 * <p>調理台と家具の天板はどれも、台への右クリックを真上の {@link VesselBlockEntity} へ渡す。
 * 上の器が無い時は何もしない（バニラの設置を妨げない）。
 *
 * <p>{@link #TABLE_SURFACES} は天板として扱うブロックの一覧。自前の天板に加えて、他MODの机も入っている。
 */
public final class TableSurface {

    /**
     * 天板として扱うブロック。ここに入れたブロックは、右クリックを真上の器へ渡す
     * （自分の天板は {@link TableSurfaceBlock} で共通の振り分けから外す）。
     */
    public static final TagKey<Block> TABLE_SURFACES = TagKey.create(Registries.BLOCK,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "table_surfaces"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "table_surfaces"));
            //?}

    private TableSurface() {
    }

    /** 真上のマスに置かれた器。無ければ null。 */
    public static VesselBlockEntity vesselAbove(LevelAccessor level, BlockPos pos) {
        if (level.getBlockEntity(pos.above()) instanceof VesselBlockEntity vessel) {
            return vessel;
        }
        return null;
    }

    /** 手に持った物を真上の器へ1つ置く。器が無い・受け付けない時は false。 */
    public static boolean placeOnAbove(Level level, BlockPos pos, ItemStack stack, Player player,
                                       BlockHitResult hit) {
        VesselBlockEntity vessel = vesselAbove(level, pos);
        return vessel != null && VesselBlock.placeOn(level, pos.above(), vessel, stack, player, hit);
    }

    /** 真上の器から1つ取って食べる。器が無い・空の時は false。 */
    public static boolean eatFromAbove(Level level, BlockPos pos, Player player) {
        return eatFromAbove(level, pos, player, null);
    }

    /** 天板への右クリック位置を器へ渡して食べる。狙った升目があればそこから食べる。 */
    public static boolean eatFromAbove(Level level, BlockPos pos, Player player, BlockHitResult hit) {
        VesselBlockEntity vessel = vesselAbove(level, pos);
        return vessel != null && VesselBlock.eatFrom(level, pos.above(), vessel, player, hit);
    }

    /** 真上の器ごと回収する。器が無い時は false。 */
    public static boolean takeVesselAbove(Level level, BlockPos pos, Player player) {
        VesselBlockEntity vessel = vesselAbove(level, pos);
        if (vessel == null) {
            return false;
        }
        give(player, new ItemStack(vessel.getBlockState().getBlock().asItem()));
        level.destroyBlock(pos.above(), false);
        return true;
    }

    /**
     * 天板を壊した時の後始末。真上の器はバニラの支え無しの扱いに任せず、
     * 器のアイテムと中身を落とす（中身は {@link VesselBlock#onRemove} が落とす）。
     */
    public static void dropVesselAbove(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        VesselBlockEntity vessel = vesselAbove(level, pos);
        if (vessel == null) {
            return;
        }
        Block.popResource(level, pos.above(), new ItemStack(vessel.getBlockState().getBlock().asItem()));
        level.destroyBlock(pos.above(), false);
    }

    private static void give(Player player, ItemStack stack) {
        if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        } else if (!player.getInventory().add(stack)) {
            //? if >=1.21.11 {
            /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(stack, false);
            //?}
        }
    }

    /** 天板ブロックの右クリック（物を持つ）。真上の {@link VesselBlock} 本体のアイテム操作へ完全委譲する。 */
    //? if >=1.21.11 {
    /* public static InteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    *///?} else if >=1.21 {
    public static ItemInteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    //?} else {
    /*public static InteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    *///?}
                                                    BlockHitResult hit) {
        return useWithItem(level, pos, stack, player, InteractionHand.MAIN_HAND, hit);
    }

    /** 天板ブロックの右クリック（物を持つ・手指定版）。真上の {@link VesselBlock} へ完全委譲する。 */
    //? if >=1.21.11 {
    /* public static InteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    *///?} else if >=1.21 {
    public static ItemInteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    //?} else {
    /*public static InteractionResult useWithItem(Level level, BlockPos pos, ItemStack stack, Player player,
    *///?}
                                                    InteractionHand hand, BlockHitResult hit) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (!(aboveState.getBlock() instanceof VesselBlock vesselBlock)
                || !(level.getBlockEntity(above) instanceof VesselBlockEntity)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        BlockHitResult aboveHit = shiftHitAbove(hit, above);
        return vesselBlock.useItemOn(stack, aboveState, level, above, player, hand, aboveHit);
    }

    /** 天板ブロックの右クリック（素手）。土鍋の開閉や食べる操作を器へ委譲し、通常器のしゃがみは器ごと回収する。 */
    public static InteractionResult useWithBareHand(Level level, BlockPos pos, Player player) {
        return useWithBareHand(level, pos, player, null);
    }

    /** 天板ブロックの右クリック（素手・当たり位置つき）。 */
    public static InteractionResult useWithBareHand(Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (!(aboveState.getBlock() instanceof VesselBlock vesselBlock)
                || !(level.getBlockEntity(above) instanceof VesselBlockEntity)) {
            return InteractionResult.PASS;
        }
        BlockHitResult aboveHit = shiftHitAbove(hit, above);
        if (vesselBlock.isClosed(aboveState)) {
            return vesselBlock.useWithoutItem(aboveState, level, above, player, aboveHit);
        }
        if (player.isCrouching()) {
            if (vesselBlock instanceof DonabeBlock) {
                return vesselBlock.useWithoutItem(aboveState, level, above, player, aboveHit);
            }
            return takeVesselAbove(level, pos, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return vesselBlock.useWithoutItem(aboveState, level, above, player, aboveHit);
    }

    private static BlockHitResult shiftHitAbove(BlockHitResult hit, BlockPos above) {
        if (hit == null) {
            return new BlockHitResult(Vec3.atCenterOf(above), Direction.UP, above, false);
        }
        return hit.withPosition(above);
    }
}
