package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import com.kuronami.ricetomeetyou.serving.TableSurface;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 縁台。座れる長椅子で、天板としても使える。挙動は天板の共通部品 {@link TableFurnitureBlock}。
 *
 * <p>既定は赤い毛氈（布掛け）付き。任意の染料で 16 色へ染め替えられ、ハサミで素の木の縁台へ戻せる。
 */
public final class EndaiBlock extends TableFurnitureBlock implements SeatBlock {

    /** 座面の高さ。座布団（3/16）より高い腰掛け。 */
    public static final double SEAT_HEIGHT = 8.0D / 16.0D;
    public static final BooleanProperty CLOTH = BooleanProperty.create("cloth");

    public EndaiBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), "endai", true);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(CLOTH, true)
                .setValue(FurnitureColors.COLOR, DyeColor.RED));
    }

    @Override
    protected String variantModel(BlockState state) {
        String base = super.variantModel(state);
        if (!state.getValue(CLOTH)) {
            return base.replaceFirst("^endai", "endai_wood");
        }
        return base;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CLOTH, FurnitureColors.COLOR);
    }

    public double seatHeight() {
        return SEAT_HEIGHT;
    }

    private static boolean tryToggleCloth(Level level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        if (player == null || !player.getAbilities().mayBuild) {
            return false;
        }
        DyeColor color = FurnitureColors.dyeOf(stack);
        if (color != null) {
            if (state.getValue(CLOTH) && state.getValue(FurnitureColors.COLOR) == color) {
                return false;
            }
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(CLOTH, true).setValue(FurnitureColors.COLOR, color),
                        Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return true;
        }
        if (stack.is(Items.SHEARS) && state.getValue(CLOTH)) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(CLOTH, false), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return true;
        }
        return false;
    }

    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryToggleCloth(level, pos, state, player, stack)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryToggleCloth(level, pos, state, player, stack)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (tryToggleCloth(level, pos, state, player, player.getItemInHand(hand))) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }
    *///?}

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return FurnitureColors.colorDrops(state, super.getDrops(state, params));
    }

    @Override
    //? if >=1.21.11 {
    /*public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return FurnitureColors.stackFromState(state);
    }
    *///?} elif >=1.21 {
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return FurnitureColors.stackFromState(state);
    }
    //?} else {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return FurnitureColors.stackFromState(state);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            // 物を持った時は座りもしない。素手の時だけ、器への給仕と座りの順に進む。
            return InteractionResult.PASS;
        }
        InteractionResult served = TableSurface.useWithBareHand(level, pos, player);
        if (served != InteractionResult.PASS) {
            return served;
        }
        return SeatBlock.sit(level, pos, player, SEAT_HEIGHT);
    }

    //? if >=1.21.11 {
    /*    @SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            SeatBlock.discardSeat(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            SeatBlock.discardSeat(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}

}
