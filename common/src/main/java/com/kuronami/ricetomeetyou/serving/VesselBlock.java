package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMenus;
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 料理を載せる器。皿・丼・茶碗などがこれ。
 *
 * <p>{@link #SINK} は「真下の台の上面まで、器を何ピクセル下げるか」。座卓のように上面が半マス以下の台の
 * 上では、器を置くマスの底に置くと台から浮くので、見た目・当たり・中身を台の上面まで下げる。
 */
public class VesselBlock extends Block implements EntityBlock {

    /** 上面がこの高さ（1/16）以下の台の上では、器を台の上面まで下げる。座卓（8/16）・縁台（9/16）・重ね座布団（最大12/16）に対応。 */
    public static final int LOW_TOP_PIXELS = 12;

    /** 下げる量の上限（1/16）。上面が 1/16 の敷物の上で 15。 */
    public static final int MAX_SINK = 15;

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final IntegerProperty SINK = IntegerProperty.create("sink", 0, MAX_SINK);

    private final VesselDefinition definition;

    public VesselBlock(VesselDefinition definition) {
        super(Properties.of().strength(0.8F).noOcclusion());
        this.definition = definition;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SINK, 0));
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SINK);
    }

    public static boolean canSupportVessel(BlockState support, BlockGetter level, BlockPos below) {
        if (support.isAir()) {
            return false;
        }
        VoxelShape shape = support.getShape(level, below);
        if (shape.isEmpty()) {
            return false;
        }
        Block block = support.getBlock();
        if (block instanceof com.kuronami.ricetomeetyou.device.DeviceBlock || block instanceof VesselBlock) {
            return false;
        }
        if (block instanceof com.kuronami.ricetomeetyou.gather.TrapBlock
                || block instanceof com.kuronami.ricetomeetyou.gather.IsoTubBlock
                || block instanceof com.kuronami.ricetomeetyou.storage.ToolRackBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.RedLanternBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.NorenBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.PlainNorenBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.PartitionBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.NodateGasaBlock
                || block instanceof com.kuronami.ricetomeetyou.furniture.NodateGasaPartBlock
                || block instanceof com.kuronami.ricetomeetyou.gather.ShellfishBlock
                || block instanceof com.kuronami.ricetomeetyou.world.UdonDoughBlock) {
            return false;
        }
        if (support.is(TableSurface.TABLE_SURFACES) || block instanceof TableSurfaceBlock) {
            return true;
        }
        if (support.isFaceSturdy(level, below, Direction.UP)) {
            return true;
        }
        if (block instanceof net.minecraft.world.level.block.FenceBlock
                || block instanceof net.minecraft.world.level.block.WallBlock) {
            return false;
        }
        net.minecraft.world.phys.AABB bounds = shape.bounds();
        return bounds.minY <= 0.001D
                && (bounds.maxX - bounds.minX) >= 12.0D / 16.0D
                && (bounds.maxZ - bounds.minZ) >= 12.0D / 16.0D;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos below = context.getClickedPos().below();
        BlockState support = context.getLevel().getBlockState(below);
        if (!canSupportVessel(support, context.getLevel(), below)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(SINK, sinkFor(support, context.getLevel(), below));
    }

    public BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        if (direction == Direction.DOWN) {
            int sink = sinkFor(neighborState, level, neighborPos);
            if (sink != state.getValue(SINK)) {
                return state.setValue(SINK, sink);
            }
        }
        return state;
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            int sink = sinkFor(neighborState, level, neighborPos);
            if (sink != state.getValue(SINK)) {
                return state.setValue(SINK, sink);
            }
        }
        return state;
    }
    //?}

    /**
     * コマンドや構造物で置かれた器も、真下の台に合わせて sink を決め直す。
     * 同じブロックの置き直しでは何もしないので、無限に更新しない。
     */
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(state.getBlock())) {
            int sink = sinkFor(level, pos.below());
            if (sink != state.getValue(SINK)) {
                level.setBlock(pos, state.setValue(SINK, sink), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** 真下の台の上面まで下げる量（1/16）。下げない台なら 0。 */
    public static int sinkFor(BlockGetter level, BlockPos below) {
        return sinkFor(level.getBlockState(below), level, below);
    }

    private static int sinkFor(BlockState support, BlockGetter level, BlockPos below) {
        if (support.isAir()) {
            return 0;
        }
        VoxelShape top = support.getShape(level, below);
        // 空気や、上面を持たない物（上端 0）では下げない。半マスより高い台は、器が台に埋まるので下げない。
        if (top.isEmpty()) {
            return 0;
        }
        int topPixels = (int) Math.round(top.max(Direction.Axis.Y) * 16.0D);
        if (topPixels <= 0 || topPixels > LOW_TOP_PIXELS) {
            return 0;
        }
        return 16 - topPixels;
    }

    /** 見た目と中身を下げる量（ブロック単位）。下げない時は 0。 */
    public static double sinkOffset(BlockState state) {
        return -state.getValue(SINK) / 16.0D;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        VoxelShape box = com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(this.definition.id(), facing);
        int sink = state.getValue(SINK);
        return sink == 0 ? box : box.move(0.0D, -sink / 16.0D, 0.0D);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return;
        }
        boolean superb = false;
        boolean warm = false;
        for (ItemStack stack : vessel.contents().placedItems()) {
            if (!superb && ModDataComponents.getQuality(stack) == Quality.SUPERB) {
                superb = true;
            }
            if (!warm && WarmDishCatalog.isWarmDish(stack)) {
                warm = true;
            }
            if (superb && warm) {
                break;
            }
        }
        double y = pos.getY() + sinkOffset(state) + this.definition.shape().serveY() + 0.15D;
        if (warm) {
            WarmDishCatalog.emitDishSteam(level, pos.getX() + 0.5D, y + 0.05D, pos.getZ() + 0.5D, random);
        }
        if (superb && random.nextDouble() < 0.08D) {
            level.addParticle(ModParticles.WASHOKU_SUPERB_GLINT.get(),
                    pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.35D,
                    y,
                    pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.35D,
                    0.0D, 0.01D, 0.0D);
        }
    }

    // 薄い器は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
    //? if >=1.21.11 {
    /*@Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }
    *///?} else {
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }
    //?}

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VesselBlockEntity(pos, state, this.definition);
    }

    /** 蓋付きの器が閉じているか。通常の器は常に開いている。 */
    protected boolean isClosed(BlockState state) {
        return false;
    }

    /** 閉じた蓋を開ける操作。開けたら true。 */
    protected boolean useWhileClosed(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    /**
     * 開蓋中の器が、受け付けないアイテムの右クリックを弾く。弾いた時は true を返し、
     * 盛り付けや食べる操作へ落ちないようにする。スニーク操作と素手は別経路のまま残す。
     */
    protected boolean rejectItemOnOpen(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack) {
        return false;
    }

    //? if >=1.21.11 {
    /* public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty()) {
            return useItemOn(held, state, level, pos, player, hand, hitResult);
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hitResult);
    }

    InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (isClosed(state) && useWhileClosed(state, level, pos, player)) {
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (rejectItemOnOpen(state, level, pos, player, stack)) {
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (MatchaMixing.isChawan(vessel) && MatchaMixing.isHotWater(stack)) {
            return pourHotWater(level, pos, vessel, stack, player, hit)
                    //? if >=1.21.11 {
                    /* ? InteractionResult.SUCCESS
                    *///?} else {
                    ? ItemInteractionResult.SUCCESS
                    //?}
                    //? if >=1.21.11 {
                    /* : InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
        }
        if (MatchaMixing.isChawan(vessel) && MatchaMixing.isWhisk(stack)) {
            boolean mixed = Services.PLATFORM.isFakePlayer(player)
                    ? MatchaMixing.hasIngredients(vessel) && WorkRecordManager.auto(pos, MatchaMixing.MIX_RECIPE, vessel.currentMaterials(),
                            HandWorkType.MIX, vessel).result() == WorkResult.COMPLETED
                    : MatchaMixing.startMix(player, level, pos, vessel);
            //? if >=1.21.11 {
            /* return mixed ? InteractionResult.SUCCESS
            *///?} else {
            return mixed ? ItemInteractionResult.SUCCESS
            //?}
                    //? if >=1.21.11 {
                    /* : InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
        }
        if (vessel.definition().id().equals(VesselCatalog.DONBURI.id())
                && BowlAssembly.isBrothOnly(vessel.contents().placedItems())
                && BowlAssembly.isBoiledNoodles(stack)) {
            ItemStack refilled = BowlAssembly.refill(vessel.contents().placedItems().get(0), stack);
            if (!refilled.isEmpty()) {
                vessel.contents().replaceAll(refilled);
                com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
                vessel.markChanged();
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        if (placeOn(level, pos, vessel, stack, player, hit)) {
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (notifyWrongVesselIfDish(level, player, stack, vessel.definition().id())) {
            //? if >=1.21.11 {
            /* return InteractionResult.CONSUME;
            *///?} else {
            return ItemInteractionResult.CONSUME;
            //?}
        }
        // アイテムを持ったまま配置を拒否された器に中身がある時は、素手扱いへ落ちて誤食しないようにする。
        if (!stack.isEmpty() && !vessel.contents().isEmpty()) {
            //? if >=1.21.11 {
            /* return InteractionResult.PASS;
            *///?} else if >=1.21 {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            //?} else {
            /* return InteractionResult.PASS;
            *///?}
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    /** カタログ料理を対応外の器へ盛ろうとした時、ActionBar へ正しい器を案内して true を返す。 */
    protected static boolean notifyWrongVesselIfDish(Level level, Player player, ItemStack stack, String clickedVesselId) {
        if (stack.isEmpty()) {
            return false;
        }
        String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String expectedVessel = VesselCatalog.preferredVesselIdForDish(itemId);
        if (expectedVessel == null || VesselCatalog.acceptsItem(clickedVesselId, itemId)) {
            return false;
        }
        if (!level.isClientSide()) {
            Component msg = Component.translatable(
                    "actionbar.rice_to_meet_you.wrong_vessel",
                    stack.getHoverName(),
                    Component.translatable("block.rice_to_meet_you." + expectedVessel))
                    .withStyle(net.minecraft.ChatFormatting.GOLD);
            //? if >=26.1 {
            /*player.sendOverlayMessage(msg);
            *///?} else {
            player.displayClientMessage(msg, true);
            //?}
        }
        return true;
    }

    private static boolean pourHotWater(Level level, BlockPos pos, VesselBlockEntity vessel, ItemStack stack,
                                        Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return vessel.contents().canPlace(stack);
        }
        float[] uv = uv(hit, pos, vessel.getBlockState().getValue(FACING));
        ItemStack portion = stack.copy();
        portion.setCount(1);
        if (!vessel.contents().place(uv[0], uv[1], portion)) {
            return false;
        }
        com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
        give(player, new ItemStack(Items.GLASS_BOTTLE));
        vessel.markChanged();
        return true;
    }

    protected static boolean isSneaking(Player player) {
        return player != null && (player.isSecondaryUseActive() || player.isCrouching());
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return InteractionResult.PASS;
        }
        if (vessel.contents().isEmpty()) {
            // 空の器を素手で右クリックしてもお品書き画面は開かない（料理や具材を直接盛り付ける）。
            return InteractionResult.PASS;
        }
        if (isSneaking(player)) {
            return takeFrom(level, pos, vessel, player, hit) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return eatFrom(level, pos, vessel, player, hit) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public static boolean placeOn(Level level, BlockPos pos, VesselBlockEntity vessel, ItemStack stack,
                                  Player player, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return false;
        }
        if (level.isClientSide()) {
            return vessel.contents().canPlace(stack);
        }
        float[] uv = uv(hit, pos, vessel.getBlockState().getValue(FACING));
        if (!placePortion(vessel, stack.copyWithCount(1), uv[0], uv[1])) {
            return false;
        }
        com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
        return true;
    }

    /** 右クリックと口から共有する盛り付け。1個を置き、選んだ料理も含めて同じ判定で組み立てる。 */
    public static boolean placePortion(ServingVesselBlockEntity vessel, ItemStack portion, float u, float v) {
        if (portion.isEmpty() || !vessel.contents().place(u, v, portion.copyWithCount(1))) {
            return false;
        }
        var fixed = BowlAssembly.match(vessel.definition().id(), vessel.contents().placedItems());
        ItemStack assembled = fixed != null
                ? BowlAssembly.assemble(fixed, vessel.contents().placedItems())
                : com.kuronami.ricetomeetyou.dish.VariableDishAssembly.assemble(
                        vessel.definition().id(), vessel.contents().placedItems(), vessel.selectedDish());
        if (!assembled.isEmpty()) {
            var order = vessel.ramenOrder();
            // 用紙はその品のためだけに書いた物。別の料理ができた時は載せず、載せたら器から消す。
            if (!order.form().isEmpty() && order.form().equals(BowlAssembly.idOf(assembled))) {
                ModDataComponents.setRamenOrder(assembled,
                        new com.kuronami.ricetomeetyou.dish.RamenOrderData(
                                BowlAssembly.idOf(assembled), order.form(), order.values()));
            }
            if (!order.form().isEmpty()) {
                vessel.selectOrder(com.kuronami.ricetomeetyou.dish.RamenOrderData.EMPTY);
            }
            vessel.contents().replaceAll(assembled);
        }
        vessel.markChanged();
        return true;
    }

    /** 口から1個入れる。升目は右クリックと同じ空きの決め方（先頭の空き）に丸める。 */
    public static ItemStack insertThroughPort(ServingVesselBlockEntity vessel, int slot, ItemStack stack,
                                              boolean simulate) {
        if (slot != 0 || stack.isEmpty() || !vessel.contents().canPlace(stack)) {
            return stack;
        }
        if (vessel.getBlockState().getBlock() instanceof VesselBlock block && block.isClosed(vessel.getBlockState())) {
            return stack;
        }
        ItemStack remainder = stack.getCount() == 1
                ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
        if (simulate) {
            return remainder;
        }
        float[] uv = firstFreeUv(vessel);
        if (uv == null || !placePortion(vessel, stack, uv[0], uv[1])) {
            return stack;
        }
        return remainder;
    }

    /** 口から見せる物。完成した料理だけを返し、途中の部品は見せない。 */
    public static ItemStack portDish(ServingVesselBlockEntity vessel) {
        if (vessel.getBlockState().getBlock() instanceof VesselBlock block && block.isClosed(vessel.getBlockState())) {
            return ItemStack.EMPTY;
        }
        int cell = dishCell(vessel);
        return cell < 0 ? ItemStack.EMPTY : vessel.contents().cellsForPersistence().get(cell).copy();
    }

    /** 口から取り出す物。見せる物と同じ物を、減らす前に写して返す。 */
    public static ItemStack extractThroughPort(ServingVesselBlockEntity vessel, int slot, int amount,
                                               boolean simulate) {
        if (slot != 0 || amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (vessel.getBlockState().getBlock() instanceof VesselBlock block && block.isClosed(vessel.getBlockState())) {
            return ItemStack.EMPTY;
        }
        int cell = dishCell(vessel);
        if (cell < 0) {
            return ItemStack.EMPTY;
        }
        var cells = vessel.contents().cellsForPersistence();
        ItemStack dish = cells.get(cell);
        int toTake = Math.min(Math.min(amount, dish.getMaxStackSize()), dish.getCount());
        ItemStack taken = dish.copyWithCount(toTake);
        if (!simulate) {
            if (toTake >= dish.getCount()) {
                cells.remove(cell);
            } else {
                dish.shrink(toTake);
            }
            vessel.markChanged();
        }
        return taken;
    }

    private static int dishCell(ServingVesselBlockEntity vessel) {
        var cells = vessel.contents().cellsForPersistence();
        int total = vessel.definition().grid().totalCells();
        for (int cell = 0; cell < total; cell++) {
            ItemStack stack = cells.get(cell);
            if (stack != null && !vessel.contents().isPartiallyEaten(cell)
                    && com.kuronami.ricetomeetyou.dish.DishEffects.isCatalogDish(stack)) {
                return cell;
            }
        }
        return -1;
    }

    private static float[] firstFreeUv(ServingVesselBlockEntity vessel) {
        VesselDefinition definition = vessel.definition();
        PlacementGrid grid = definition.grid();
        if (definition.isStacking()) {
            return new float[]{0.5F, 0.5F};
        }
        var cells = vessel.contents().cellsForPersistence();
        for (int cell = 0; cell < grid.totalCells(); cell++) {
            if (!cells.containsKey(cell)) {
                int column = cell % grid.columns();
                int row = cell / grid.columns();
                return new float[]{(column + 0.5F) / grid.columns(), (row + 0.5F) / grid.rows()};
            }
        }
        return null;
    }

    public static boolean eatFrom(Level level, BlockPos pos, VesselBlockEntity vessel, Player player) {
        return eatFrom(level, pos, vessel, player, null);
    }

    /**
     * 器から1つ食べる。狙った位置（{@code hit}）があればその升目を、無ければ次に食べる升目を取る。
     * 食べ終わっても器ブロックは壊さない。空の器はその場に残し、片付けたい時は普通に壊して回収する。
     */
    public static boolean eatFrom(Level level, BlockPos pos, VesselBlockEntity vessel, Player player,
                                  BlockHitResult hit) {
        // デプロイヤー等の偽プレイヤーは食べない。器の料理は口から取り出す（PENDING #150）。
        if (Services.PLATFORM.isFakePlayer(player)) {
            return false;
        }
        int targetCell = -1;
        if (hit != null) {
            float[] uv = uv(hit, pos, vessel.getBlockState().getValue(FACING));
            targetCell = vessel.definition().grid().cellFor(uv[0], uv[1]);
        }
        ItemStack peeked = targetCell >= 0
                ? vessel.contents().peekAt(targetCell)
                : vessel.contents().peekNext();
        if (peeked.isEmpty()) {
            return false;
        }
        if (level.isClientSide()) {
            // クライアント側で満腹度や残数を先行変更しない（サーバー同期とのデシンク防止）。
            return true;
        }
        if (!isEdible(peeked)) {
            ItemStack removed = targetCell >= 0
                    ? vessel.contents().eatAt(targetCell)
                    : vessel.contents().eatNext();
            // 注いだ熱湯（注いだ時点で空瓶を返却済み）やラーメンの残汁はアイテムとして返さず器から空けるだけにする。
            if (!MatchaMixing.isHotWater(removed) && !BowlAssembly.isBroth(removed)) {
                give(player, removed);
            }
            vessel.markChanged();
            return true;
        }
        VesselContents.BiteResult result = targetCell >= 0
                ? vessel.contents().biteAt(targetCell)
                : vessel.contents().biteNext();
        if (result.isEmpty()) {
            return false;
        }
        ItemStack eaten = result.eaten();
        DishEffects.apply(eaten, player);
        applyPortionFood(player, eaten, result);
        playEatFeedback(level, pos, vessel, eaten, hit);
        if (result.finished() && BowlAssembly.isRamen(eaten)) {
            vessel.contents().replaceAll(BowlAssembly.brothRemnant(eaten));
        }
        vessel.markChanged();
        return true;
    }

    /** 複数回食べ分け時の満腹度・サチュレーションを食数に応じて案分回復する。 */
    private static void applyPortionFood(Player player, ItemStack eaten, VesselContents.BiteResult result) {
        //? if >=1.21 {
        net.minecraft.world.food.FoodProperties food = eaten.get(net.minecraft.core.component.DataComponents.FOOD);
        //?} else {
        /*net.minecraft.world.food.FoodProperties food = eaten.getItem().getFoodProperties();
        *///?}
        if (food == null && DishEffects.isCatalogDish(eaten)) {
            food = com.kuronami.ricetomeetyou.dish.DishFood.PROPERTIES;
        }
        if (food == null) {
            return;
        }
        int max = result.maxPortions();
        if (max <= 1) {
            //? if >=1.21 {
            player.getFoodData().eat(food);
            //?} else {
            /*player.getFoodData().eat(food.getNutrition(), food.getSaturationModifier());
            *///?}
            return;
        }
        //? if >=1.21 {
        int fullNutrition = food.nutrition();
        float fullSaturation = food.saturation();
        float saturationModifier = fullNutrition > 0 ? fullSaturation / (fullNutrition * 2.0F) : 0.0F;
        //?} else {
        /*int fullNutrition = food.getNutrition();
        float saturationModifier = food.getSaturationModifier();
        *///?}
        int biteIndex = max - result.remainingAfter();
        int prevCum = Math.round(fullNutrition * (biteIndex - 1) / (float) max);
        int currCum = Math.round(fullNutrition * biteIndex / (float) max);
        int portionNutrition = Math.max(0, currCum - prevCum);
        if (portionNutrition > 0) {
            player.getFoodData().eat(portionNutrition, saturationModifier);
        }
    }

    /** 食べた手応え。音と、食べた物の粒（特上はさらに輝き）を出す。 */
    private static void playEatFeedback(Level level, BlockPos pos, VesselBlockEntity vessel, ItemStack eaten,
                                        BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        //? if >=1.21.11 {
        /*serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS,
                0.85F, 0.95F + serverLevel.getRandom().nextFloat() * 0.2F);
        *///?} else {
        serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS,
                0.85F, 0.95F + serverLevel.getRandom().nextFloat() * 0.2F);
        //?}
        double x;
        double y;
        double z;
        if (hit != null) {
            x = hit.getLocation().x;
            y = hit.getLocation().y;
            z = hit.getLocation().z;
        } else {
            BlockState state = vessel.getBlockState();
            x = pos.getX() + 0.5D;
            y = pos.getY() + sinkOffset(state) + vessel.definition().shape().serveY() + 0.1D;
            z = pos.getZ() + 0.5D;
        }
        //? if >=1.21.11 {
        /*serverLevel.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(eaten)),
                x, y, z, 6, 0.15D, 0.15D, 0.15D, 0.05D);
        *///?} else {
        serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, eaten),
                x, y, z, 6, 0.15D, 0.15D, 0.15D, 0.05D);
        //?}
        if (ModDataComponents.getQuality(eaten) == Quality.SUPERB) {
            serverLevel.sendParticles(ModParticles.WASHOKU_SUPERB_GLINT.get(),
                    x, y, z, 4, 0.2D, 0.15D, 0.2D, 0.02D);
        }
    }

    /** 器から「食べる」で口に入る物か。料理・具の記録を持つ物・バニラの食べ物が該当する。 */
    private static boolean isEdible(ItemStack stack) {
        return DishEffects.isCatalogDish(stack)
                //? if >=1.21 {
                || stack.has(net.minecraft.core.component.DataComponents.FOOD)
                //?} else {
                /*|| stack.isEdible()
                *///?}
                || !com.kuronami.ricetomeetyou.register.ModDataComponents.getIngredients(stack).isEmpty();
    }

    public static boolean takeFrom(Level level, BlockPos pos, VesselBlockEntity vessel, Player player,
                                   BlockHitResult hit) {
        float[] uv = uv(hit, pos, vessel.getBlockState().getValue(FACING));
        int cell = vessel.definition().grid().cellFor(uv[0], uv[1]);
        if (level.isClientSide()) {
            return vessel.contents().canTakeAt(cell);
        }
        ItemStack taken = vessel.contents().takeAt(cell);
        if (taken.isEmpty()) {
            return false;
        }
        vessel.markChanged();
        if (!MatchaMixing.isHotWater(taken) && !BowlAssembly.isBroth(taken)) {
            give(player, taken);
        }
        return true;
    }

    public static void openMenu(Level level, BlockPos pos, VesselBlockEntity vessel, Player player) {
        VesselDefinition definition = vessel.definition();
        var menuType = ModMenus.menuType(definition);
        if (menuType == null) {
            return;
        }
        com.kuronami.ricetomeetyou.platform.Services.PLATFORM.openMenu(player, new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) -> {
                    // サーバー側は型の create を通さず直接作る。Fabric の拡張メニュー型は追加データ無しの
                    // create(int, Inventory) を例外で拒み、器の画面が開かなかった
                    ServingVesselMenu menu = new ServingVesselMenu(menuType, containerId, inventory, definition);
                    menu.attachVessel(vessel);
                    return menu;
                },
                Component.translatable("block." + RiceToMeetYou.MODID + "." + definition.id())), pos);
    }

    private static float[] uv(BlockHitResult hit, BlockPos pos, Direction facing) {
        double wx = hit.getLocation().x - pos.getX();
        double wz = hit.getLocation().z - pos.getZ();
        return transformUv(wx, wz, facing);
    }

    public static float[] transformUv(double wx, double wz, Direction facing) {
        double u, v;
        switch (facing) {
            case EAST:
                u = wz;
                v = 1.0D - wx;
                break;
            case SOUTH:
                u = 1.0D - wx;
                v = 1.0D - wz;
                break;
            case WEST:
                u = 1.0D - wz;
                v = wx;
                break;
            case NORTH:
            default:
                u = wx;
                v = wz;
                break;
        }
        return new float[]{(float) u, (float) v};
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            //? if >=1.21.11 {
            /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(stack, false);
            //?}
        }
    }

    @Override
    //? if >=1.21.11 {
    /*public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return cloneStack(level, pos, state);
    }
    *///?} elif >=1.21 {
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return cloneStack(level, pos, state);
    }
    //?} else {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return cloneStack(level, pos, state);
    }
    *///?}

    private ItemStack cloneStack(BlockGetter level, BlockPos pos, BlockState state) {
        if (!isClosed(state) && level.getBlockEntity(pos) instanceof VesselBlockEntity vessel
                && !vessel.contents().isEmpty()) {
            ItemStack dish = portDish(vessel);
            if (!dish.isEmpty()) {
                return dish.copyWithCount(1);
            }
            var cells = new java.util.TreeMap<>(vessel.contents().cellsForPersistence());
            for (var entry : cells.entrySet()) {
                int cell = entry.getKey();
                ItemStack stack = entry.getValue();
                if (stack != null && !stack.isEmpty()
                        && !vessel.contents().isPartiallyEaten(cell)
                        && !BowlAssembly.isBroth(stack)
                        && !MatchaMixing.isHotWater(stack)) {
                    return stack.copyWithCount(1);
                }
            }
        }
        return new ItemStack(this);
    }

    //? if <1.21.11 {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof VesselBlockEntity vessel) {
            vessel.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

}
