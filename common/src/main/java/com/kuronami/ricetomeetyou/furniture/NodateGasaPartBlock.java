package com.kuronami.ricetomeetyou.furniture;

import java.util.EnumMap;
import java.util.Map;

import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 野点傘の上のマスに広がる、見えない当たり判定用のパーツ。
 *
 * <p>傘のモデルは根本のブロックから y 32 まで伸びるため、根本のマスだけでは傘に触れない。
 * 根本（{@link NodateGasaBlock}）の真上を CENTER、その周囲 8 マスを方角ごとのスロットにして、
 * モデルの傘と柱を 1 ブロック分ずつ切り出した当たり判定を持たせる。パーツの位置から
 * {@code (-dx, -1, -dz)} で根本の座標が一意に決まるので BlockEntity は要らない。
 */
public final class NodateGasaPartBlock extends Block {

    /** 根本からの相対位置（dx, dz）と、そのマスのモデル切り出し形状。 */
    public enum PartSlot implements StringRepresentable {
        CENTER("center", 0, 0),
        NORTH("north", 0, -1),
        SOUTH("south", 0, 1),
        EAST("east", 1, 0),
        WEST("west", -1, 0),
        NORTH_WEST("north_west", -1, -1),
        NORTH_EAST("north_east", 1, -1),
        SOUTH_WEST("south_west", -1, 1),
        SOUTH_EAST("south_east", 1, 1);

        private final String name;
        public final int dx;
        public final int dz;

        PartSlot(String name, int dx, int dz) {
            this.name = name;
            this.dx = dx;
            this.dz = dz;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<PartSlot> SLOT = EnumProperty.create("slot", PartSlot.class);

    private static final Map<PartSlot, VoxelShape> SHAPES = createShapes();

    public NodateGasaPartBlock() {
        super(Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion().noLootTable()
                //? if >=26.1 {
                /*.pushReaction(PushReaction.IMMOVEABLE));
                *///?} else {
                .pushReaction(PushReaction.BLOCK).forceSolidOn());
                //?}
        this.registerDefaultState(this.stateDefinition.any().setValue(SLOT, PartSlot.CENTER));
    }

    private static Map<PartSlot, VoxelShape> createShapes() {
        EnumMap<PartSlot, VoxelShape> shapes = new EnumMap<>(PartSlot.class);
        // models/block/nodate_gasa.json の柱 [7,0,7]->[9,28,9] と傘の各段を y-16 で切り出した形。
        shapes.put(PartSlot.CENTER, Shapes.or(
                Block.box(7, 0, 7, 9, 12, 9),
                Block.box(0, 11, 0, 16, 13, 16),
                Block.box(1, 13, 1, 15, 14, 15),
                Block.box(5, 14, 5, 11, 15, 11),
                Block.box(7, 15, 7, 9, 16, 9)).optimize());
        shapes.put(PartSlot.NORTH, Shapes.or(
                Block.box(0, 11, 10, 16, 12, 16),
                Block.box(0, 12, 13, 16, 13, 16)).optimize());
        shapes.put(PartSlot.SOUTH, Shapes.or(
                Block.box(0, 11, 0, 16, 12, 6),
                Block.box(0, 12, 0, 16, 13, 3)).optimize());
        shapes.put(PartSlot.WEST, Shapes.or(
                Block.box(10, 11, 0, 16, 12, 16),
                Block.box(13, 12, 0, 16, 13, 16)).optimize());
        shapes.put(PartSlot.EAST, Shapes.or(
                Block.box(0, 11, 0, 6, 12, 16),
                Block.box(0, 12, 0, 3, 13, 16)).optimize());
        shapes.put(PartSlot.NORTH_WEST, Shapes.or(
                Block.box(10, 11, 10, 16, 12, 16),
                Block.box(13, 12, 13, 16, 13, 16)).optimize());
        shapes.put(PartSlot.NORTH_EAST, Shapes.or(
                Block.box(0, 11, 10, 6, 12, 16),
                Block.box(0, 12, 13, 3, 13, 16)).optimize());
        shapes.put(PartSlot.SOUTH_WEST, Shapes.or(
                Block.box(10, 11, 0, 16, 12, 6),
                Block.box(13, 12, 0, 16, 13, 3)).optimize());
        shapes.put(PartSlot.SOUTH_EAST, Shapes.or(
                Block.box(0, 11, 0, 6, 12, 6),
                Block.box(0, 12, 0, 3, 13, 3)).optimize());
        return shapes;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SLOT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(SLOT));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    /** パーツの位置から根本の座標を求める。 */
    public static BlockPos rootPos(BlockState state, BlockPos pos) {
        PartSlot slot = state.getValue(SLOT);
        return pos.offset(-slot.dx, -1, -slot.dz);
    }

    /** 根本が持つ野点傘のパーツだけを撤去する。別の野点傘のパーツは残す。 */
    public static void clearOwnParts(Level level, BlockPos rootPos) {
        for (PartSlot slot : PartSlot.values()) {
            BlockPos partPos = rootPos.offset(slot.dx, 1, slot.dz);
            if (level.isOutsideBuildHeight(partPos)) {
                continue;
            }
            BlockState partState = level.getBlockState(partPos);
            if (partState.getBlock() instanceof NodateGasaPartBlock && partState.getValue(SLOT) == slot) {
                level.setBlock(partPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    /** 根本と全パーツをアイテムを出さずに撤去する。 */
    public static void removeRootAndParts(Level level, BlockPos rootPos) {
        if (level.getBlockState(rootPos).getBlock() instanceof NodateGasaBlock) {
            // 根本の除去処理が clearOwnParts を呼ぶ。ここでもう一度呼んでも害はない。
            level.setBlock(rootPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        clearOwnParts(level, rootPos);
    }

    //? if >=1.21 {
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos rootPos = rootPos(state, pos);
            BlockState rootState = level.getBlockState(rootPos);
            if (rootState.getBlock() instanceof NodateGasaBlock) {
                if (!player.isCreative()) {
                    // 染め直した傘は、根本の色を保ったまま落とす。
                    Block.popResource(level, rootPos, FurnitureColors.stackFromState(rootState));
                }
                removeRootAndParts(level, rootPos);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    //?} else {
    /*@Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos rootPos = rootPos(state, pos);
            BlockState rootState = level.getBlockState(rootPos);
            if (rootState.getBlock() instanceof NodateGasaBlock) {
                if (!player.isCreative()) {
                    // 染め直した傘は、根本の色を保ったまま落とす。
                    Block.popResource(level, rootPos, FurnitureColors.stackFromState(rootState));
                }
                removeRootAndParts(level, rootPos);
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
            boolean movedByPiston) {
        if (level.getBlockState(pos).getBlock() instanceof NodateGasaPartBlock) {
            super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
            return;
        }
        BlockPos rootPos = rootPos(state, pos);
        BlockState rootState = level.getBlockState(rootPos);
        if (rootState.getBlock() instanceof NodateGasaBlock) {
            Block.popResource(level, rootPos, FurnitureColors.stackFromState(rootState));
            removeRootAndParts(level, rootPos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
    *///?} else {
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            BlockPos rootPos = rootPos(state, pos);
            BlockState rootState = level.getBlockState(rootPos);
            if (rootState.getBlock() instanceof NodateGasaBlock) {
                Block.popResource(level, rootPos, FurnitureColors.stackFromState(rootState));
                removeRootAndParts(level, rootPos);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

    /** パーツへの右クリックは根本の野点傘へ渡す（将来の染料色替えも傘のどこを押しても効くように）。 */
    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos rootPos = rootPos(state, pos);
        BlockState rootState = level.getBlockState(rootPos);
        if (!(rootState.getBlock() instanceof NodateGasaBlock)) {
            return InteractionResult.PASS;
        }
        return rootState.useItemOn(stack, level, player, hand, hit.withPosition(rootPos));
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos rootPos = rootPos(state, pos);
        BlockState rootState = level.getBlockState(rootPos);
        if (!(rootState.getBlock() instanceof NodateGasaBlock)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return rootState.useItemOn(stack, level, player, hand, hit.withPosition(rootPos));
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        BlockPos rootPos = rootPos(state, pos);
        BlockState rootState = level.getBlockState(rootPos);
        if (!(rootState.getBlock() instanceof NodateGasaBlock)) {
            return InteractionResult.PASS;
        }
        return rootState.use(level, player, hand, hit.withPosition(rootPos));
    }
    *///?}

    /** 中クリックでは、根本の野点傘の色を保ったアイテムを返す。 */
    private static ItemStack cloneStack(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState rootState = level.getBlockState(rootPos(state, pos));
        if (rootState.getBlock() instanceof NodateGasaBlock) {
            return FurnitureColors.stackFromState(rootState);
        }
        return new ItemStack(ModBlocks.NODATE_GASA.get());
    }

    @Override
    //? if >=1.21.11 {
    /*public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return cloneStack(level, pos, state);
    }
    *///?} elif >=1.21 {
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return cloneStack(level, pos, state);
    }
    //?} else {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return cloneStack(level, pos, state);
    }
    *///?}
}
