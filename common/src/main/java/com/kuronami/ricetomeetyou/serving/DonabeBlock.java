package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 蓋付きの土鍋。閉蓋中は素手・アイテムとも開蓋だけを受け付け、ホッパーの入出力も拒否する。
 * 立てかけ開蓋時はクリック部位（蓋 vs 鍋本体・料理）で開閉・蓋外し・食べ分け・回収を振り分ける。
 */
public class DonabeBlock extends StyledVesselBlock {

    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final BooleanProperty LID_OFF = BooleanProperty.create("lid_off");

    private final EnumMap<Direction, VoxelShape> openShapes = new EnumMap<>(Direction.class);

    public DonabeBlock(VesselDefinition definition) {
        super(definition);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(OPEN, Boolean.FALSE)
                .setValue(LID_OFF, Boolean.FALSE)
                .setValue(FACING, Direction.NORTH)
                .setValue(SINK, 0)
                .setValue(VesselStyle.STYLE, VesselStyle.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN, LID_OFF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = super.getStateForPlacement(context);
        return base == null ? null : base.setValue(OPEN, Boolean.FALSE).setValue(LID_OFF, Boolean.FALSE);
    }

    @Override
    protected boolean isClosed(BlockState state) {
        return !state.getValue(OPEN);
    }

    @Override
    protected boolean useWhileClosed(BlockState state, Level level, BlockPos pos, Player player) {
        this.openLid(state, level, pos);
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        VoxelShape base;
        if (isClosed(state)) {
            base = DonabeLidHitbox.closedShape();
        } else if (!state.getValue(LID_OFF)) {
            base = openShape(facing);
        } else {
            base = potBodyShape(facing);
        }
        int sink = state.getValue(SINK);
        return sink == 0 ? base : base.move(0.0D, -sink / 16.0D, 0.0D);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape pot = potBodyShape(state.getValue(FACING));
        int sink = state.getValue(SINK);
        return sink == 0 ? pot : pot.move(0.0D, -sink / 16.0D, 0.0D);
    }

    private VoxelShape potBodyShape(Direction facing) {
        return BlockModelVoxelShapes.forModel(definition().id(), facing);
    }

    private VoxelShape openShape(Direction facing) {
        Direction dir = facing == null || facing.getAxis().isVertical() ? Direction.NORTH : facing;
        return this.openShapes.computeIfAbsent(dir,
                d -> Shapes.or(potBodyShape(d), DonabeLidHitbox.openLidShape(d)).optimize());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (isClosed(state)) {
            openLid(state, level, pos);
            return InteractionResult.SUCCESS;
        }
        boolean lidOff = state.getValue(LID_OFF);
        VesselBlockEntity vessel = level.getBlockEntity(pos) instanceof VesselBlockEntity be ? be : null;
        boolean hasContents = vessel != null && !vessel.contents().isEmpty();
        if (lidOff) {
            if (player.isCrouching() || !hasContents) {
                closeLid(state, level, pos);
                return InteractionResult.SUCCESS;
            }
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (DonabeLidHitbox.isLidHit(state, pos, hit)) {
            if (player.isCrouching()) {
                removeLid(state, level, pos);
            } else {
                closeLid(state, level, pos);
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isCrouching()) {
            if (!hasContents || vessel.contents().hasAnyPartiallyEaten()) {
                removeLid(state, level, pos);
                return InteractionResult.SUCCESS;
            }
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!hasContents) {
            closeLid(state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected boolean rejectItemOnOpen(BlockState state, Level level, BlockPos pos, Player player, ItemStack stack) {
        if (isClosed(state) || stack.isEmpty() || player.isCrouching()) {
            return false;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (definition().acceptsItem(itemId)) {
            return false;
        }
        notifyWrongVesselIfDish(level, player, stack, definition().id());
        if (level instanceof ServerLevel serverLevel) {
            double y = pos.getY() + sinkOffset(state) + definition().shape().maxY() / 16.0D + 0.02D;
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    pos.getX() + 0.5D, y, pos.getZ() + 0.5D, 3, 0.28D, 0.02D, 0.28D, 0.01D);
            SoundKit.play(level, pos, ModSounds.DONABE_LID_CLOSE.get(),
                    SoundSource.BLOCKS, 0.45F, 0.72F, SoundKit.SPREAD_MECHANISM);
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isClosed(state)) {
            super.animateTick(state, level, pos, random);
            if (hasWarmDish(level, pos) && random.nextDouble() < 0.14D) {
                double y = pos.getY() + sinkOffset(state) + definition().shape().serveY() + 0.12D;
                level.addParticle(ModParticles.WASHOKU_SIMMER_BUBBLE.get(),
                        pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.28D,
                        y,
                        pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.28D,
                        0.0D, 0.015D, 0.0D);
            }
            return;
        }
        if (!hasWarmDish(level, pos) || random.nextDouble() >= 0.22D) {
            return;
        }
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double radius = 0.30D + random.nextDouble() * 0.06D;
        double x = pos.getX() + 0.5D + Math.cos(angle) * radius;
        double z = pos.getZ() + 0.5D + Math.sin(angle) * radius;
        double y = pos.getY() + sinkOffset(state) + definition().shape().maxY() / 16.0D + 0.02D;
        level.addParticle(ModParticles.WASHOKU_STEAM.get(), x, y, z, 0.0D, 0.012D, 0.0D);
    }

    private static boolean hasWarmDish(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel) || vessel.contents().isEmpty()) {
            return false;
        }
        for (ItemStack stack : vessel.contents().placedItems()) {
            if (WarmDishCatalog.isWarmDish(stack)) {
                return true;
            }
        }
        return false;
    }

    private void openLid(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        level.setBlock(pos, state.setValue(OPEN, Boolean.TRUE).setValue(LID_OFF, Boolean.FALSE), Block.UPDATE_ALL);
        if (level instanceof ServerLevel serverLevel && hasWarmDish(level, pos)) {
            double y = pos.getY() + sinkOffset(state) + definition().shape().maxY() / 16.0D + 0.03D;
            serverLevel.sendParticles(ModParticles.WASHOKU_STEAM.get(),
                    pos.getX() + 0.5D, y, pos.getZ() + 0.5D, 12, 0.28D, 0.04D, 0.28D, 0.012D);
        }
        SoundKit.play(level, pos, ModSounds.DONABE_LID_OPEN.get(),
                SoundSource.BLOCKS, 0.85F, 1.0F, SoundKit.SPREAD_MECHANISM);
    }

    private void removeLid(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        level.setBlock(pos, state.setValue(OPEN, Boolean.TRUE).setValue(LID_OFF, Boolean.TRUE), Block.UPDATE_ALL);
        SoundKit.play(level, pos, ModSounds.DONABE_LID_OPEN.get(),
                SoundSource.BLOCKS, 0.72F, 1.18F, SoundKit.SPREAD_MECHANISM);
    }

    private void closeLid(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        level.setBlock(pos, state.setValue(OPEN, Boolean.FALSE).setValue(LID_OFF, Boolean.FALSE), Block.UPDATE_ALL);
        SoundKit.play(level, pos, ModSounds.DONABE_LID_CLOSE.get(),
                SoundSource.BLOCKS, 0.85F, 1.0F, SoundKit.SPREAD_MECHANISM);
    }
}
