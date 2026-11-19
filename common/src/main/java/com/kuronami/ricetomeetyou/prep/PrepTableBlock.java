package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PrepTableBlock extends Block implements EntityBlock {

    public static final ResourceLocation CUT_RECIPE =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "cut_fish");

    public PrepTableBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.PREP_TABLE.get().create(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, net.minecraft.world.InteractionHand hand,
                                              BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof PrepTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        PrepTableActions.Held held = heldKind(stack);
        PrepTableActions.Hit hit = hitKind(table, hitResult);
        PrepTableActions.Action action = PrepTableActions.actionFor(held, player.isCrouching(), hit);
        switch (action) {
            case PLACE_MATERIAL -> {
                table.setMaterial(stack.copy());
                player.setItemInHand(hand, ItemStack.EMPTY);
                return ItemInteractionResult.SUCCESS;
            }
            case PLACE_TOOL -> {
                if (!PrepTags.isKnife(stack)) {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                }
                table.setTool(stack.copy());
                player.setItemInHand(hand, ItemStack.EMPTY);
                return ItemInteractionResult.SUCCESS;
            }
            case START_WORK -> {
                if (startCut(player, table, pos)) {
                    return ItemInteractionResult.SUCCESS;
                }
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            default -> {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof PrepTableBlockEntity table)) {
            return InteractionResult.PASS;
        }
        PrepTableActions.Action action = PrepTableActions.actionFor(
                PrepTableActions.Held.EMPTY, player.isCrouching(), hitKind(table, hitResult));
        if (action == PrepTableActions.Action.TAKE_TOOL) {
            ItemStack taken = table.takeTool();
            if (!taken.isEmpty()) {
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, taken);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        if (action == PrepTableActions.Action.START_WORK && startCut(player, table, pos)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static boolean startCut(Player player, PrepTableBlockEntity table, BlockPos pos) {
        if (!table.canCutHere()) {
            return false;
        }
        WorkRecordManager.start(player.getUUID(), pos, CUT_RECIPE,
                table.currentMaterials(), HandWorkType.CUT);
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof PrepTableBlockEntity table) {
                table.dropContents();
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    private static PrepTableActions.Held heldKind(ItemStack stack) {
        if (stack.isEmpty()) {
            return PrepTableActions.Held.EMPTY;
        }
        if (PrepTags.isKnife(stack)) {
            return PrepTableActions.Held.TOOL;
        }
        if (PrepTags.isDish(stack)) {
            return PrepTableActions.Held.DISH;
        }
        return PrepTableActions.Held.MATERIAL;
    }

    private static PrepTableActions.Hit hitKind(PrepTableBlockEntity table, BlockHitResult hit) {
        if (hit.getLocation().y - hit.getBlockPos().getY() > 0.5 && !table.tool().isEmpty()) {
            return PrepTableActions.Hit.TOOL;
        }
        if (!table.material().isEmpty()) {
            return PrepTableActions.Hit.MATERIAL;
        }
        return PrepTableActions.Hit.EMPTY;
    }
}
