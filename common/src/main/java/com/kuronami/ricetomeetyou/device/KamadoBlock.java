package com.kuronami.ricetomeetyou.device;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;

public class KamadoBlock extends Block {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}

    //? if >=1.21.11 {
    /*private static boolean isFuel(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.COOKING_FUEL);
    }
    *///?} else {
    private static boolean isFuel(ItemStack stack) {
        return AbstractFurnaceBlockEntity.isFuel(stack);
    }
    //?}

    public KamadoBlock() {
        super(Properties.of().strength(3.0F)
                .lightLevel(state -> state.getValue(LIT) ? 13 : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(LIT, false).setValue(FACING, Direction.SOUTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FACING);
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

    //? if >=1.21.11 {
    /* public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hitResult) {
        return useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hitResult);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        boolean lit = state.getValue(LIT);
        boolean creative = player.getAbilities().instabuild;
        if (stack.is(Items.FLINT_AND_STEEL)) {
            if (!lit) {
                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (!creative) {
                        damageFlintAndSteel(stack);
                    }
                }
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (!lit && isFuel(stack)) {
            // 燃料を入れると着火し、消火するまで燃え続ける。溶岩バケツ等の容器は返却する。
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7F, 1.0F);
                if (!creative) {
                    ItemStack remainder = fuelContainerRemainder(stack);
                    stack.shrink(1);
                    if (!remainder.isEmpty()) {
                        if (stack.isEmpty()) {
                            player.setItemInHand(hand, remainder);
                        } else if (!player.getInventory().add(remainder)) {
                            net.minecraft.world.Containers.dropItemStack(level,
                                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, remainder);
                        }
                    }
                }
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (lit && (stack.is(ItemTags.SHOVELS) || stack.is(Items.WATER_BUCKET))) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE,
                            pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                            12, 0.25D, 0.15D, 0.25D, 0.02D);
                }
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    private static ItemStack fuelContainerRemainder(ItemStack stack) {
        if (stack.is(Items.LAVA_BUCKET)) {
            return new ItemStack(Items.BUCKET);
        }
        //? if <1.21.11 {
        net.minecraft.world.item.Item rem = stack.getItem().getCraftingRemainingItem();
        if (rem != null) {
            return new ItemStack(rem);
        }
        //?}
        return ItemStack.EMPTY;
    }

    private static void damageFlintAndSteel(ItemStack stack) {
        int damage = stack.getDamageValue() + 1;
        if (damage >= stack.getMaxDamage()) {
            stack.shrink(1);
            stack.setDamageValue(0);
        } else {
            stack.setDamageValue(damage);
        }
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        // 炎は焚口（正面）から出す。焚口の上のあたりに，横位置を振って出る。
        double frontX = pos.getX() + 0.5D + facing.getStepX() * 0.3D;
        double frontZ = pos.getZ() + 0.5D + facing.getStepZ() * 0.3D;
        if (random.nextDouble() < 0.5D) {
            level.addParticle(ParticleTypes.FLAME,
                    frontX + (random.nextDouble() - 0.5D) * 0.3D,
                    pos.getY() + 0.3D + random.nextDouble() * 0.3D,
                    frontZ + (random.nextDouble() - 0.5D) * 0.3D,
                    0.0D, 0.02D, 0.0D);
        }
        // 火の粉。控えめに、焚口の手前へ散らす。
        if (random.nextDouble() < 0.08D) {
            level.addParticle(ParticleTypes.LAVA,
                    frontX + (random.nextDouble() - 0.5D) * 0.4D,
                    pos.getY() + 0.35D + random.nextDouble() * 0.25D,
                    frontZ + (random.nextDouble() - 0.5D) * 0.4D,
                    0.0D, 0.02D, 0.0D);
        }
        // 竈の煙は控えめに残す。
        if (random.nextDouble() < 0.15D) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
                    pos.getY() + 0.85D,
                    pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
                    0.0D, 0.02D, 0.0D);
        }
        if (random.nextDouble() < 0.1D) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
    }
}
