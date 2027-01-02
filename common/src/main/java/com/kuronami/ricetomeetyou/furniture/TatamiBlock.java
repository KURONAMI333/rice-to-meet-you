package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 畳。薄型の置き畳（{@code fullBlock=false}）とフルブロック畳（{@code fullBlock=true}）の両方を扱う。
 * 畳の縁（heri）は向かい合う2辺にだけ走り、ハサミ通常右クリックで軸方向の任意境界に短辺の区切り
 * （隣接同軸畳と自動連動・耐久消費なし）を出し入れできる。しゃがみ＋ハサミまたはしゃがみ素手で
 * 縁あり／縁なし（琉球畳）を切り替えられる。
 */
public final class TatamiBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty BORDERLESS = BooleanProperty.create("borderless");
    public static final EnumProperty<Seam> SEAM = EnumProperty.create("seam", Seam.class);

    /**
     * 畳の軸方向（{@code axis=x} なら西端/東端、{@code axis=z} なら北端/南端）の短辺区切り。
     */
    public enum Seam implements StringRepresentable {
        NONE("none", false, false),
        START("start", true, false),
        END("end", false, true),
        BOTH("both", true, true);

        private final String serializedName;
        private final boolean start;
        private final boolean end;

        Seam(String serializedName, boolean start, boolean end) {
            this.serializedName = serializedName;
            this.start = start;
            this.end = end;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }

        public boolean hasStart() {
            return this.start;
        }

        public boolean hasEnd() {
            return this.end;
        }

        public boolean hasSide(boolean endSide) {
            return endSide ? this.end : this.start;
        }

        public Seam withSide(boolean endSide, boolean enabled) {
            return endSide ? of(this.start, enabled) : of(enabled, this.end);
        }

        public Seam flipped() {
            return of(this.end, this.start);
        }

        public static Seam of(boolean start, boolean end) {
            if (start && end) {
                return BOTH;
            }
            if (start) {
                return START;
            }
            if (end) {
                return END;
            }
            return NONE;
        }
    }

    private final boolean fullBlock;

    public TatamiBlock() {
        this(false);
    }

    public TatamiBlock(boolean fullBlock) {
        super(fullBlock
                ? Properties.of().strength(0.6F).sound(BlockSounds.GRASS)
                : Properties.of().strength(0.4F).sound(BlockSounds.GRASS).noOcclusion());
        this.fullBlock = fullBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AXIS, Direction.Axis.X)
                .setValue(BORDERLESS, false)
                .setValue(SEAM, Seam.NONE));
    }

    public boolean isFullBlockTatami() {
        return this.fullBlock;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, BORDERLESS, SEAM);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.fullBlock
                ? Shapes.block()
                : com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("tatami");
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SHEARS)) {
            boolean ok = isSneaking(player)
                    ? toggleBorderless(level, pos, state, player)
                    : toggleSeamWithNeighbor(level, pos, state, player, hit);
            return ok ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SHEARS)) {
            boolean ok = isSneaking(player)
                    ? toggleBorderless(level, pos, state, player)
                    : toggleSeamWithNeighbor(level, pos, state, player, hit);
            return ok
                    ? ItemInteractionResult.sidedSuccess(level.isClientSide())
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS)) {
            boolean ok = isSneaking(player)
                    ? toggleBorderless(level, pos, state, player)
                    : toggleSeamWithNeighbor(level, pos, state, player, hit);
            return ok
                    ? InteractionResult.sidedSuccess(level.isClientSide())
                    : InteractionResult.PASS;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (isSneaking(player) && player.getMainHandItem().isEmpty()) {
            if (toggleBorderless(level, pos, state, player)) {
                //? if >=1.21.11 {
                /*return InteractionResult.SUCCESS;
                *///?} else {
                return InteractionResult.sidedSuccess(level.isClientSide());
                //?}
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * しゃがみ＋ハサミでの縁なし切替。バニラはアイテム所持＋しゃがみ時に {@code Block#useItemOn} を
     * スキップするため、各ローダーの右クリックブロックイベントからこの入口を呼ぶ（耐久消費なし）。
     */
    public static boolean tryToggleBorderlessWithShears(Level level, BlockPos pos, BlockState state,
                                                        Player player, ItemStack stack) {
        if (!(state.getBlock() instanceof TatamiBlock) || !isSneaking(player) || !stack.is(Items.SHEARS)) {
            return false;
        }
        return toggleBorderless(level, pos, state, player);
    }

    private static boolean isSneaking(Player player) {
        return player != null && (player.isSecondaryUseActive() || player.isShiftKeyDown());
    }

    private static boolean toggleBorderless(Level level, BlockPos pos, BlockState state, Player player) {
        if (player == null || !player.getAbilities().mayBuild) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(BORDERLESS, !state.getValue(BORDERLESS)), Block.UPDATE_ALL);
            BlockSounds.playGrassPlace(level, pos, 0.7F, 1.1F);
        }
        return true;
    }

    private boolean toggleSeamWithNeighbor(Level level, BlockPos pos, BlockState state,
                                           Player player, BlockHitResult hit) {
        if (player == null || !player.getAbilities().mayBuild || hit == null) {
            return false;
        }
        if (!level.isClientSide()) {
            Direction.Axis axis = state.getValue(AXIS);
            boolean endSide = isEndHalf(axis, pos, hit.getLocation());
            Seam current = state.getValue(SEAM);
            boolean nextEnabled = !current.hasSide(endSide);
            level.setBlock(pos, state.setValue(SEAM, current.withSide(endSide, nextEnabled)), Block.UPDATE_ALL);

            BlockPos neighborPos = pos.relative(edgeDirection(axis, endSide));
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof TatamiBlock neighborTatami
                    && neighborTatami.isFullBlockTatami() == this.fullBlock
                    && neighbor.getValue(AXIS) == axis) {
                Seam neighborSeam = neighbor.getValue(SEAM);
                level.setBlock(neighborPos,
                        neighbor.setValue(SEAM, neighborSeam.withSide(!endSide, nextEnabled)),
                        Block.UPDATE_ALL);
            }

            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS,
                    0.55F, nextEnabled ? 1.15F : 0.95F);
            BlockSounds.playGrassPlace(level, pos, 0.45F, nextEnabled ? 1.2F : 1.0F);
        }
        return true;
    }

    /** クリック座標が軸方向の終端側（{@code axis=x} は +X、{@code axis=z} は +Z）寄りかを返す。 */
    public static boolean isEndHalf(Direction.Axis axis, BlockPos pos, Vec3 hitLocation) {
        double local = axis == Direction.Axis.X
                ? hitLocation.x - pos.getX()
                : hitLocation.z - pos.getZ();
        return local >= 0.5D;
    }

    /** 軸と端（start/end）に対応する水平方向を返す。 */
    public static Direction edgeDirection(Direction.Axis axis, boolean endSide) {
        if (axis == Direction.Axis.X) {
            return endSide ? Direction.EAST : Direction.WEST;
        }
        return endSide ? Direction.SOUTH : Direction.NORTH;
    }

    public static Seam rotateSeam(Direction.Axis axis, Seam seam, Rotation rotation) {
        if (seam == Seam.NONE || seam == Seam.BOTH) {
            return seam;
        }
        return switch (rotation) {
            case CLOCKWISE_90 -> axis == Direction.Axis.X ? seam : seam.flipped();
            case CLOCKWISE_180 -> seam.flipped();
            case COUNTERCLOCKWISE_90 -> axis == Direction.Axis.X ? seam.flipped() : seam;
            default -> seam;
        };
    }

    public static Seam mirrorSeam(Direction.Axis axis, Seam seam, Mirror mirror) {
        if (seam == Seam.NONE || seam == Seam.BOTH) {
            return seam;
        }
        return switch (mirror) {
            case LEFT_RIGHT -> axis == Direction.Axis.Z ? seam.flipped() : seam;
            case FRONT_BACK -> axis == Direction.Axis.X ? seam.flipped() : seam;
            default -> seam;
        };
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        Direction.Axis axis = state.getValue(AXIS);
        Seam nextSeam = rotateSeam(axis, state.getValue(SEAM), rotation);
        Direction.Axis nextAxis = switch (rotation) {
            case CLOCKWISE_90, COUNTERCLOCKWISE_90 -> axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
            default -> axis;
        };
        return state.setValue(AXIS, nextAxis).setValue(SEAM, nextSeam);
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        Direction.Axis axis = state.getValue(AXIS);
        return state.setValue(SEAM, mirrorSeam(axis, state.getValue(SEAM), mirror));
    }
}
