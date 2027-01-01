package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.alchemy.Potions;
//? if >=1.21 {
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponents;
//?} else {
/*import net.minecraft.world.item.alchemy.PotionUtils;
*///?}
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if >=1.21.11 {
/*import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeviceBlock extends Block implements EntityBlock {

    //? if >=1.21.11 {
    /*public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}

    private final DeviceKind kind;

    public DeviceBlock(DeviceKind kind) {
        this(kind, Properties.of().strength(2.5F).sound(BlockSounds.STONE).noOcclusion());
    }

    protected DeviceBlock(DeviceKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    public DeviceKind kind() {
        return this.kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // 外形モデルは南向き（pan/takoyaki_plate は東向き）を基準に作ってあり、
        // ブロックモデルの回転は北向き基準の変換と逆回りになる。
        Direction facing = state.getValue(FACING);
        Direction modelFacing = this.kind == DeviceKind.PAN || this.kind == DeviceKind.TAKOYAKI_PLATE
                ? facing.getCounterClockWise()
                : facing.getOpposite();
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(
                this.kind.modelName(), modelFacing);
    }

    // 開いた器具は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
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
        return new DeviceBlockEntity(pos, state);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                   BlockEntityType<T> type) {
        if (type != ModBlockEntities.DEVICE_TYPE.get()) {
            return null;
        }
        if (level.isClientSide()) {
            return (level1, pos1, state1, entity) -> DeviceLoopHook.onClientTick((DeviceBlockEntity) entity);
        }
        return (level1, pos1, state1, entity) -> ((DeviceBlockEntity) entity).serverTick();
    }

    //? if >=1.21.11 {
    /* public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player,
                hand, hit);
        if (result != InteractionResult.PASS || hand != InteractionHand.MAIN_HAND) {
            return result;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (!device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty()) {
            if (level.isClientSide()) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            ItemStack taken = device.extractItem(DeviceBlockEntity.OUTPUT, 64, false);
            if (!taken.isEmpty()) {
                giveToPlayer(player, taken);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.1F);
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        if (this.kind == DeviceKind.POT && DeviceTags.isNoodleStrainer(stack) && !level.isClientSide()) {
            boolean started = Services.PLATFORM.isFakePlayer(player)
                    ? device.autoWork() : device.startHandWork(player.getUUID());
            if (started) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        if (this.kind.holdsWater() && stack.is(Items.WATER_BUCKET) && device.fillFromBucket()) {
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            if (!level.isClientSide()) {
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (stack.is(Items.WATER_BUCKET)) {
            // 非水系器具および満水の水系器具へ水バケツを右クリックしても床へ水をぶちまけない。
            //? if >=1.21.11 {
            /* return InteractionResult.CONSUME;
            *///?} else {
            return ItemInteractionResult.CONSUME;
            //?}
        }
        if (this.kind == DeviceKind.POT && stack.is(Items.GLASS_BOTTLE) && device.isHeated()
                && DeviceBlockEntity.WATER_ID.equals(device.fluidId())
                && device.waterAmount() >= 250 && allInputsEmpty(device)) {
            // 鍋が加熱済みで水が250mB以上あるとき、水の瓶をすくって湯を得る。
            if (!level.isClientSide()) {
                device.drainWater(250, false);
                com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack, 1, player);
                giveToPlayer(player, new ItemStack(ModItems.HOT_WATER.get()));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (this.kind.holdsWater() && isWaterBottle(stack) && device.fillWater(250, true) == 250) {
            // 水を持つ器具に水の瓶を右クリックすると250mBの水が入り、空の瓶が戻る。
            if (!level.isClientSide()) {
                device.fillWater(250, false);
                com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack, 1, player);
                giveToPlayer(player, new ItemStack(Items.GLASS_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (this.kind == DeviceKind.FRYER && stack.is(DeviceTags.FRYER_OILS)) {
            if (device.fillFluid(DeviceBlockEntity.OIL_ID, DeviceBlockEntity.BUCKET_AMOUNT, true)
                    == DeviceBlockEntity.BUCKET_AMOUNT) {
                if (!level.isClientSide()) {
                    device.fillFluid(DeviceBlockEntity.OIL_ID, DeviceBlockEntity.BUCKET_AMOUNT, false);
                    ItemStack container = oilContainerRemainder(stack);
                    com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack, 1, player);
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.9F);
                    if (!container.isEmpty() && !player.isCreative()) {
                        giveToPlayer(player, container);
                    }
                }
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            // 揚げ鍋が満タンのときは油脂ボトルを材料スロットへ吸わない。
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (!stack.isEmpty() && !stack.is(Items.BUCKET) && device.acceptsPlayerInput(stack)) {
            int slot = selectInputSlot(device, stack);
            // 通常右クリックは1個ずつ投入、しゃがみ右クリックはスタックまとめて投入（KURA-055）。
            ItemStack toInsert = player.isCrouching() ? stack : stack.copyWithCount(1);
            ItemStack remainder = device.insertItem(slot, toInsert, false);
            int inserted = toInsert.getCount() - remainder.getCount();
            if (inserted > 0) {
                if (player.isCrouching()) {
                    player.setItemInHand(hand, remainder);
                } else {
                    com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack, inserted, player);
                }
                if (!level.isClientSide()) {
                    playInputSound(level, pos, device);
                }
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)) {
            return InteractionResult.PASS;
        }
        if (!device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty()) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            ItemStack taken = device.extractItem(DeviceBlockEntity.OUTPUT, 64, false);
            if (!taken.isEmpty()) {
                giveToPlayer(player, taken);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.1F);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        if (player.isCrouching() && player.getMainHandItem().isEmpty()) {
            int slot = retrievalSlot(device);
            if (slot >= 0) {
                if (level.isClientSide()) {
                    return InteractionResult.SUCCESS;
                }
                ItemStack taken = device.extractItem(slot, 64, false);
                if (!taken.isEmpty()) {
                    giveToPlayer(player, taken);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }
        }
        if (this.kind.usesHandWork() && this.kind != DeviceKind.POT
                && player.getMainHandItem().isEmpty()) {
            if (level.isClientSide()) {
                if (device.canStartHandWork()) {
                    return InteractionResult.SUCCESS;
                }
            } else {
                boolean started = Services.PLATFORM.isFakePlayer(player)
                        ? device.autoWork() : device.startHandWork(player.getUUID());
                if (started) {
                    return InteractionResult.SUCCESS;
                }
            }
        }
        if (!this.kind.usesHandWork() && !player.isCrouching() && player.getMainHandItem().isEmpty()
                && !Services.PLATFORM.isFakePlayer(player)
                && device.progress() == 0) {
            int slot = retrievalSlot(device);
            if (slot >= 0) {
                if (level.isClientSide()) {
                    return InteractionResult.SUCCESS;
                }
                ItemStack taken = device.extractItem(slot, 64, false);
                if (!taken.isEmpty()) {
                    giveToPlayer(player, taken);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    private static boolean allInputsEmpty(DeviceBlockEntity device) {
        for (int slot = DeviceBlockEntity.INPUT_A; slot < DeviceBlockEntity.OUTPUT; slot++) {
            if (!device.stackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static ItemStack oilContainerRemainder(ItemStack stack) {
        //? if >=1.21.11 {
        /*net.minecraft.world.item.ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
        *///?} else {
        net.minecraft.world.item.Item rem = stack.getItem().getCraftingRemainingItem();
        return rem == null ? ItemStack.EMPTY : new ItemStack(rem);
        //?}
    }

    private static boolean isWaterBottle(ItemStack stack) {
        if (!stack.is(Items.POTION)) {
            return false;
        }
        //? if >=1.21 {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
        //?} else {
        /*return PotionUtils.getPotion(stack) == Potions.WATER;
        *///?}
    }

    private static int selectInputSlot(DeviceBlockEntity device, ItemStack stack) {
        // 既に同じ食材が入っている空きのあるスロットがあればそこへ積む（1個ずつ投入でも別枠を汚さない）。
        for (int slot = DeviceBlockEntity.INPUT_A; slot < DeviceBlockEntity.OUTPUT; slot++) {
            ItemStack existing = device.stackInSlot(slot);
            if (!existing.isEmpty()
                    && existing.getCount() < Math.min(64, stack.getMaxStackSize())
                    && com.kuronami.ricetomeetyou.compat.ItemStacks.same(existing, stack)) {
                return slot;
            }
        }
        for (int slot = DeviceBlockEntity.INPUT_A; slot < DeviceBlockEntity.OUTPUT; slot++) {
            if (device.stackInSlot(slot).isEmpty()) {
                return slot;
            }
        }
        return DeviceBlockEntity.INPUT_A;
    }

    private void playInputSound(Level level, BlockPos pos, DeviceBlockEntity device) {
        RandomSource rand = level.getRandom();
        switch (this.kind) {
            case FRYER -> {
                if (device.fluidAmount() > 0 && DeviceBlockEntity.OIL_ID.equals(device.fluidId())
                        && device.isHeated()) {
                    level.playSound(null, pos, ModSounds.FRY_DROP.get(), SoundSource.BLOCKS,
                            0.95F, 0.96F + rand.nextFloat() * 0.10F);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ModParticles.WASHOKU_OIL_SPARK.get(),
                                pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                                6, 0.18D, 0.10D, 0.18D, 0.03D);
                    }
                } else {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.0F);
                }
            }
            case PAN, GRILL, TAKOYAKI_PLATE, TAIYAKI_MOLD -> {
                if (device.isHeated()) {
                    level.playSound(null, pos, ModSounds.FRY_DROP.get(), SoundSource.BLOCKS,
                            0.78F, 1.18F + rand.nextFloat() * 0.10F);
                } else {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.0F);
                }
            }
            case POT, KAMA -> {
                if (device.waterAmount() > 0) {
                    level.playSound(null, pos, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS,
                            0.45F, 1.32F + rand.nextFloat() * 0.12F);
                } else {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.0F);
                }
            }
            case STEAMER -> {
                if (device.isHeated()) {
                    level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                            0.26F, 1.55F + rand.nextFloat() * 0.10F);
                } else {
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.0F);
                }
            }
            case STONE_MILL, MORTAR -> BlockSounds.playStonePlace(level, pos, 0.45F, 1.15F);
            case KAKIGORI_SHAVER -> BlockSounds.playGlassHit(level, pos, 0.45F, 1.25F);
            case SUSHI_OKE, SHIKOMI_DARU, DRYING_BASKET -> BlockSounds.playWoodPlace(level, pos, 0.45F, 1.15F);
        }
    }

    private static int retrievalSlot(DeviceBlockEntity device) {
        for (int slot = DeviceBlockEntity.INPUT_C; slot >= DeviceBlockEntity.INPUT_A; slot--) {
            if (!device.stackInSlot(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    private static void giveToPlayer(Player player, ItemStack stack) {
        com.kuronami.ricetomeetyou.compat.PlayerInventoryHelper.give(player, stack);
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)
                || (device.progress() <= 0 && !device.isReadyForHandWork())) {
            return;
        }
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D;
        switch (this.kind) {
            case KAMA, POT -> {
                // 焚き火の煙ではなく、白い湯気を立てる。
                double steamY = pos.getY() + (this.kind == DeviceKind.KAMA ? 0.8D : 0.6D);
                if (random.nextDouble() < 0.35D) {
                    level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                            x, steamY, z, 0.0D, 0.0D, 0.0D);
                }
                if (random.nextDouble() < 0.12D) {
                    level.addParticle(ModParticles.WASHOKU_SIMMER_BUBBLE.get(),
                            x, steamY + 0.04D, z, 0.0D, 0.018D, 0.0D);
                }
            }
            case STEAMER -> {
                // 蒸し器は湯気多め。2粒目の判定で湯気が重なる。
                if (random.nextDouble() < 0.45D) {
                    level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                            x, pos.getY() + 0.85D, z, 0.0D, 0.0D, 0.0D);
                }
                if (random.nextDouble() < 0.25D) {
                    level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                            pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
                            pos.getY() + 0.85D,
                            pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
                            0.0D, 0.0D, 0.0D);
                }
            }
            case FRYER -> {
                if (random.nextDouble() < 0.35D) {
                    level.addParticle(ModParticles.WASHOKU_OIL_SPARK.get(),
                            x, pos.getY() + 0.52D, z,
                            (random.nextDouble() - 0.5D) * 0.02D,
                            0.03D + random.nextDouble() * 0.02D,
                            (random.nextDouble() - 0.5D) * 0.02D);
                }
            }
            case PAN, TAKOYAKI_PLATE, TAIYAKI_MOLD -> {
                if (random.nextDouble() < 0.35D) {
                    level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                            x, pos.getY() + 0.45D, z, 0.0D, 0.015D, 0.0D);
                }
            }
            case GRILL -> {
                if (random.nextDouble() < 0.35D) {
                    level.addParticle(ModParticles.WASHOKU_EMBER.get(),
                            x, pos.getY() + 0.45D, z, 0.0D, 0.018D, 0.0D);
                }
                if (random.nextDouble() < 0.14D) {
                    level.addParticle(ParticleTypes.FLAME,
                            x, pos.getY() + 0.45D, z, 0.0D, 0.015D, 0.0D);
                }
            }
            default -> {
            }
        }
    }

    //? if <1.21.11 {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DeviceBlockEntity device) {
            device.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

}
