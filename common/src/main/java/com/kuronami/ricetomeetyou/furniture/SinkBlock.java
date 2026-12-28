package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.alchemy.PotionContents;
//?} else {
/*import net.minecraft.world.item.alchemy.PotionUtils;
*///?}
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 流し。上面が窪んだ1マスの箱で、右クリックで水を汲める。
 *
 * <p>空のバケツは水入りバケツに、ガラス瓶は水入りの瓶になる。バニラの無限水源と同じく条件なしで何度でも汲めるが、
 * 水バケツを置けない超高温の次元（ネザー）では水が出ない。水入りバケツなど他の物では何もしない。
 *
 * <p>{@code facing} は正面（置いた時にプレイヤーの側）。蛇口はその反対の奥側にある。
 */
public final class SinkBlock extends Block {

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 12, 16),
            Block.box(0, 12, 0, 16, 16, 2),
            Block.box(0, 12, 14, 16, 16, 16),
            Block.box(0, 12, 2, 2, 16, 14),
            Block.box(14, 12, 2, 16, 16, 14));

    public SinkBlock() {
        super(Properties.of().strength(2.0F).sound(BlockSounds.WOOD).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** 水を出してよいか。超高温の次元（ネザー）ではバニラの水バケツと同じく水が出ない。 */
    static boolean canPour(boolean ultraWarm) {
        return !ultraWarm;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("sink", state.getValue(FACING));
    }

    //? if >=1.21.11 {
    /* protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        return useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        //? if >=1.21.11 {
        /*if (!canPour(level.dimension() == net.minecraft.world.level.Level.NETHER)) {
        *///?} else {
        if (!canPour(level.dimensionType().ultraWarm())) {
        //?}
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (stack.is(Items.BUCKET)) {
            if (!level.isClientSide()) {
                ItemStack filled = new ItemStack(Items.WATER_BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            *///?} else {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!level.isClientSide()) {
                //? if >=1.21 {
                ItemStack filled = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                //?} else {
                /*ItemStack filled = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                *///?}
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            *///?} else {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }
}
