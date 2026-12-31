package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.platform.RecipeQueries;
import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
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
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class PrepTableBlock extends Block implements EntityBlock, TableSurfaceBlock {

    private static final long TOO_SHORT_NOTICE_COOLDOWN_TICKS = 40L;
    private static final java.util.Map<java.util.UUID, Long> LAST_TOO_SHORT_TICK =
            new java.util.concurrent.ConcurrentHashMap<>();

    //? if >=1.21.11 {
    /*public static final Identifier CUT_RECIPE =
    *///?} else {
    public static final ResourceLocation CUT_RECIPE =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "cut_fish");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "cut_fish");
            //?}
    //? if >=1.21.11 {
    /*public static final Identifier GRIP_RECIPE =
    *///?} else {
    public static final ResourceLocation GRIP_RECIPE =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "grip_nigiri");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "grip_nigiri");
            //?}

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public PrepTableBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).noOcclusion());
        registerDefaultState(this.stateDefinition.any()
                .setValue(HORIZONTAL_FACING, Direction.NORTH)
                .setValue(LEFT, false)
                .setValue(RIGHT, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, LEFT, RIGHT);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState().setValue(HORIZONTAL_FACING,
                context.getHorizontalDirection().getOpposite());
        return this.connected(state, context.getLevel(), context.getClickedPos());
    }

    private BlockState connected(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(HORIZONTAL_FACING);
        return state
                .setValue(LEFT, this.connects(level.getBlockState(pos.relative(facing.getClockWise())), facing))
                .setValue(RIGHT, this.connects(level.getBlockState(pos.relative(facing.getCounterClockWise())),
                        facing));
    }

    private boolean connects(BlockState neighbour, Direction facing) {
        return neighbour.getBlock() instanceof PrepTableBlock
                && neighbour.getValue(HORIZONTAL_FACING) == facing;
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        return connectedUpdate(state, direction, neighborState);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                   LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return connectedUpdate(state, direction, neighborState);
    }
    //?}

    private BlockState connectedUpdate(BlockState state, Direction direction, BlockState neighborState) {
        Direction facing = state.getValue(HORIZONTAL_FACING);
        if (direction == facing.getClockWise()) {
            return state.setValue(LEFT, this.connects(neighborState, facing));
        }
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(RIGHT, this.connects(neighborState, facing));
        }
        return state;
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HORIZONTAL_FACING, rotation.rotate(state.getValue(HORIZONTAL_FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(HORIZONTAL_FACING, mirror.mirror(state.getValue(HORIZONTAL_FACING)))
                .setValue(LEFT, state.getValue(RIGHT))
                .setValue(RIGHT, state.getValue(LEFT));
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.PREP_TABLE.get().create(pos, state);
    }

    //? if >=1.21.11 {
    /* protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hitResult) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player,
                hand, hitResult);
        if (result != InteractionResult.PASS || hand != InteractionHand.MAIN_HAND) {
            return result;
        }
        return useWithoutItem(state, level, pos, player, hitResult);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                           Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof PrepTableBlockEntity table)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        PrepTableActions.Held held = heldKind(stack);
        PrepTableActions.Hit hit = hitKind(state, table, level, pos, hitResult);
        boolean secondDish = PrepTags.isPrepSecondDish(stack);
        boolean emptySecondSlot = !table.material().isEmpty() && table.second().isEmpty()
                && hit != PrepTableActions.Hit.VESSEL;
        if (held == PrepTableActions.Held.DISH && secondDish
                && (hit == PrepTableActions.Hit.SECOND || (!player.isCrouching() && emptySecondSlot))) {
            held = PrepTableActions.Held.MATERIAL;
        }
        PrepTableActions.Action action = PrepTableActions.actionFor(held, player.isCrouching(), hit);
        if (held == PrepTableActions.Held.TOOL && !player.isCrouching() && !table.material().isEmpty()
                && hit != PrepTableActions.Hit.VESSEL) {
            action = PrepTableActions.Action.START_WORK;
        }
        if (held == PrepTableActions.Held.MATERIAL && !player.isCrouching()
                && table.material().isEmpty() && hit != PrepTableActions.Hit.VESSEL) {
            action = PrepTableActions.Action.PLACE_MATERIAL;
        }
        // 2つ目の材料は決まった隅を狙わなくても、1つ目が置いてあれば空いている2つ目の枠へ置ける。
        if (held == PrepTableActions.Held.MATERIAL && !player.isCrouching() && emptySecondSlot) {
            action = PrepTableActions.Action.PLACE_MATERIAL;
        }
        boolean auto = Services.PLATFORM.isFakePlayer(player);
        switch (action) {
            case PLACE_MATERIAL -> {
                if (!isValidPrepMaterial(level, stack)) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
                }
                boolean toSecond = !table.material().isEmpty()
                        && (hit == PrepTableActions.Hit.SECOND || !player.isCrouching());
                if (toSecond) {
                    if (!table.second().isEmpty()) {
                        //? if >=1.21.11 {
                        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                        *///?} else {
                        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        //?}
                    }
                    // 同じ魚・切り身をうっかり2回右クリックしても2枠目に重複配置しない（タコ等が残る事故防止）
                    if ((PrepTags.isFish(stack) || PrepTags.isFillet(stack))
                            && com.kuronami.ricetomeetyou.compat.ItemStacks.same(table.material(), stack)) {
                        //? if >=1.21.11 {
                        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                        *///?} else {
                        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        //?}
                    }
                    table.setSecond(oneOf(stack));
                } else {
                    if (!table.material().isEmpty()) {
                        //? if >=1.21.11 {
                        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                        *///?} else {
                        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        //?}
                    }
                    ItemStack placed = oneOf(stack);
                    if (PrepTags.isDango(stack) && stack.getCount() >= 3) {
                        placed.setCount(3);
                    }
                    table.setMaterial(placed);
                    com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,placed.getCount(), player);
                    //? if >=1.21.11 {
                    /* return InteractionResult.SUCCESS;
                    *///?} else {
                    return ItemInteractionResult.SUCCESS;
                    //?}
                }
                com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            case PLACE_LIVE_FISH -> {
                ItemStack fish = LiveFish.fishFromBucket(stack);
                if (fish.isEmpty()) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
                }
                if (hit == PrepTableActions.Hit.SECOND && !table.material().isEmpty()) {
                    if (!table.second().isEmpty()) {
                        //? if >=1.21.11 {
                        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                        *///?} else {
                        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        //?}
                    }
                    table.setSecond(fish);
                } else {
                    if (!table.material().isEmpty()) {
                        //? if >=1.21.11 {
                        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                        *///?} else {
                        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        //?}
                    }
                    table.setMaterial(fish);
                }
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.BUCKET));
                }
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            case TAKE_LIVE_FISH -> {
                if (hit != PrepTableActions.Hit.MATERIAL || !LiveFish.isLiveFish(table.material())) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
                }
                ItemStack bucket = LiveFish.bucketFromFish(table.material());
                if (bucket.isEmpty()) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
                }
                ItemStack heldBucket = player.getItemInHand(hand);
                table.clearMaterial();
                if (heldBucket.getCount() == 1) {
                    player.setItemInHand(hand, bucket);
                } else {
                    heldBucket.shrink(1);
                    giveToPlayer(player, bucket);
                }
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            case PLACE_TOOL -> {
                if ((!player.isCrouching() && hand != InteractionHand.MAIN_HAND)
                        || !table.tool().isEmpty() || !PrepTags.isPlaceableTool(stack)) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                    *///?} else {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                    //?}
                }
                table.setTool(oneOf(stack));
                com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            case START_WORK -> {
                if (tryPrepStroke(level, table, pos, stack)
                        || startCut(player, table, pos, stack, auto)) {
                    //? if >=1.21.11 {
                    /* return InteractionResult.SUCCESS;
                    *///?} else {
                    return ItemInteractionResult.SUCCESS;
                    //?}
                }
                Integer needed = tooShortNeeded(level, pos, table, stack);
                if (needed != null) {
                    if (!level.isClientSide() && !auto) {
                        long gameTime = level.getGameTime();
                        Long last = LAST_TOO_SHORT_TICK.get(player.getUUID());
                        if (last == null || gameTime - last >= TOO_SHORT_NOTICE_COOLDOWN_TICKS || gameTime < last) {
                            LAST_TOO_SHORT_TICK.put(player.getUUID(), gameTime);
                            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.VILLAGER_NO,
                                    net.minecraft.sounds.SoundSource.PLAYERS, 0.45F, 1.0F);
                            var tooShort = net.minecraft.network.chat.Component.translatable(
                                    "message.rice_to_meet_you.prep_table_too_short", needed);
                            //? if >=1.21.11 {
                            /*player.sendOverlayMessage(tooShort);
                            *///?} else {
                            player.displayClientMessage(tooShort, true);
                            //?}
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
            case START_GRIP -> {
                if (startGrip(player, level, table, pos, stack, auto)
                        || tryPrepStroke(level, table, pos, stack)) {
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
            case PLACE_ON_VESSEL, VESSEL_INTERACT -> {
                return com.kuronami.ricetomeetyou.serving.TableSurface.useWithItem(
                        level, pos, stack, player, hitResult);
            }
            default -> {
                //? if >=1.21.11 {
                /* return InteractionResult.TRY_WITH_EMPTY_HAND;
                *///?} else {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                //?}
            }
        }
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof PrepTableBlockEntity table)) {
            return InteractionResult.PASS;
        }
        boolean auto = Services.PLATFORM.isFakePlayer(player);
        if (!auto && !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        PrepTableActions.Action action = PrepTableActions.actionFor(
                PrepTableActions.Held.EMPTY, player.isCrouching(), hitKind(state, table, level, pos, hitResult));
        if (action == PrepTableActions.Action.TAKE_TOOL) {
            ItemStack taken = table.takeTool();
            if (taken.isEmpty()) {
                return InteractionResult.PASS;
            }
            giveToPlayer(player, taken);
            return InteractionResult.SUCCESS;
        }
        if (action == PrepTableActions.Action.TAKE_MATERIAL) {
            boolean second = hitKind(state, table, level, pos, hitResult) == PrepTableActions.Hit.SECOND;
            ItemStack onTable = second ? table.second() : table.material();
            if (onTable.isEmpty() || LiveFish.isLiveFish(onTable)) {
                return InteractionResult.PASS;
            }
            ItemStack prepResult = prepTake(level, pos, onTable, second ? ItemStack.EMPTY : table.second());
            if (second) {
                table.takeSecond();
            } else {
                table.takeMaterial();
            }
            giveToPlayer(player, prepResult.isEmpty() ? PrepTableBlockEntity.sanitizeForReturn(onTable) : prepResult);
            return InteractionResult.SUCCESS;
        }
        if (action == PrepTableActions.Action.START_WORK
                && (tryPrepStroke(level, table, pos, ItemStack.EMPTY)
                || startCut(player, table, pos, ItemStack.EMPTY, auto)
                || (!table.second().isEmpty()
                    && startGrip(player, level, table, pos, ItemStack.EMPTY, auto)))) {
            return InteractionResult.SUCCESS;
        }
        if (action == PrepTableActions.Action.START_GRIP
                && (startGrip(player, level, table, pos, ItemStack.EMPTY, auto)
                || tryPrepStroke(level, table, pos, ItemStack.EMPTY))) {
            return InteractionResult.SUCCESS;
        }
        if (!auto && bareHandTake(level, pos, player, table, hitKind(state, table, level, pos, hitResult))) {
            return InteractionResult.SUCCESS;
        }
        if (action == PrepTableActions.Action.VESSEL_INTERACT) {
            return com.kuronami.ricetomeetyou.serving.TableSurface.eatFromAbove(level, pos, player, hitResult)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (action == PrepTableActions.Action.TAKE_FROM_VESSEL) {
            return com.kuronami.ricetomeetyou.serving.TableSurface.takeVesselAbove(level, pos, player)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    private static Integer tooShortNeeded(Level level, BlockPos pos, PrepTableBlockEntity table, ItemStack held) {
        ItemStack material = table.material();
        if (material.isEmpty() || LiveFish.isLiveFish(material) || PrepTags.isFillet(material)
                || !PrepTags.isFish(material)
                || !(PrepTags.isKnife(held) || PrepTags.isKnife(table.tool()))) {
            return null;
        }
        if (!FilletRegistry.canProduce(material.getItem())) {
            return null;
        }
        int needed = FishSizeRules.boardLength(FishSizes.effectiveTier(material), FishParams.get());
        int length = PrepTableRun.connectedLength(level, pos, table.getBlockState().getBlock());
        return length < needed ? needed : null;
    }

    private static boolean bareHandTake(Level level, BlockPos pos, Player player,
                                        PrepTableBlockEntity table, PrepTableActions.Hit hit) {
        if (hit == PrepTableActions.Hit.VESSEL || player.isCrouching()
                || !player.getMainHandItem().isEmpty()) {
            return false;
        }
        // 叩いた場所 → 素材 → 2番目 → 道具 の順に、取れる物を探す。
        int[] order;
        if (hit == PrepTableActions.Hit.SECOND) {
            order = new int[]{1, 0, 2};
        } else if (hit == PrepTableActions.Hit.TOOL) {
            order = new int[]{2, 0, 1};
        } else {
            order = new int[]{0, 1, 2};
        }
        for (int slot : order) {
            ItemStack onTable = slot == 0 ? table.material() : slot == 1 ? table.second() : table.tool();
            if (onTable.isEmpty() || LiveFish.isLiveFish(onTable)) {
                continue;
            }
            if (level.isClientSide()) {
                return true;
            }
            ItemStack taken;
            if (slot == 2) {
                taken = table.takeTool();
            } else if (slot == 1) {
                taken = table.takeSecond();
            } else {
                ItemStack prepResult = prepTake(level, pos, onTable, table.second());
                table.takeMaterial();
                taken = prepResult.isEmpty() ? PrepTableBlockEntity.sanitizeForReturn(onTable) : prepResult;
            }
            if (!taken.isEmpty()) {
                giveToPlayer(player, taken);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                return true;
            }
        }
        return false;
    }

    //? if >=1.21.11 {
    /*private static boolean autoOrStart(Level level, java.util.UUID worker, BlockPos pos, Identifier recipe,
    *///?} else {
    private static boolean autoOrStart(Level level, java.util.UUID worker, BlockPos pos, ResourceLocation recipe,
    //?}
                                       PrepTableBlockEntity table, HandWorkType type, boolean auto) {
        if (!auto && level.isClientSide()) {
            return true;
        }
        if (auto) {
            return WorkRecordManager.auto(pos, recipe, table.currentMaterials(), type, table).result()
                    == WorkResult.COMPLETED;
        }
        WorkRecordManager.start(worker, level.dimension(), pos, recipe, table.currentMaterials(), type);
        return true;
    }

    private static boolean startGrip(Player player, Level level, PrepTableBlockEntity table, BlockPos pos,
                                     ItemStack held, boolean auto) {
        //? if >=1.21.11 {
        /*Identifier recipe;
        *///?} else {
        ResourceLocation recipe;
        //?}
        RecipeHolder<GripRecipe> grip = GripRecipes.find(level, table.material(), table.second(),
                held, table.tool());
        if (grip != null) {
            //? if >=1.21.11 {
            /*recipe = grip.id().identifier();
            *///?} else {
            recipe = grip.id();
            //?}
        } else {
            RecipeHolder<GripRecipe> any = GripRecipes.findAny(level, table.material(), table.second());
            if (any != null && any.value().needsTool()) {
                return false;
            }
            if (!table.hasRiceAndFillet()) {
                return false;
            }
            recipe = GRIP_RECIPE;
        }
        return autoOrStart(player.level(), player.getUUID(), pos, recipe, table, HandWorkType.GRIP, auto);
    }

    private static boolean prepRecipeMatchesPair(PrepTableRecipe recipe, ItemStack first, ItemStack second) {
        if (recipe.matchesInput(first) && recipe.matchesSecond(second)) {
            return true;
        }
        return !recipe.second().isEmpty() && !second.isEmpty()
                && recipe.matchesInput(second) && recipe.matchesSecond(first);
    }

    /** まな板に食材が載っており、包丁で右クリックすれば切れる状態か（Jade ヒント用）。 */
    public static boolean isReadyToCut(Level level, PrepTableBlockEntity table) {
        if (level == null || table == null) {
            return false;
        }
        ItemStack material = table.material();
        if (material.isEmpty()) {
            return false;
        }
        if (FilletRegistry.canProduce(material.getItem()) || PrepTags.isFillet(material)) {
            return true;
        }
        ItemStack second = table.second();
        for (RecipeHolder<PrepTableRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.PREP_TABLE_TYPE.get())) {
            PrepTableRecipe recipe = holder.value();
            if (recipe.needsTool() && prepRecipeMatchesPair(recipe, material, second)) {
                return true;
            }
        }
        return false;
    }

    private static List<PrepTableRecipe> matchingPrepRecipes(Level level, ItemStack material,
                                                             ItemStack second, ItemStack held,
                                                             ItemStack tableTool) {
        List<PrepTableRecipe> found = new ArrayList<>();
        for (RecipeHolder<PrepTableRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.PREP_TABLE_TYPE.get())) {
            PrepTableRecipe recipe = holder.value();
            if (prepRecipeMatchesPair(recipe, material, second)
                    && toolSatisfied(recipe, held, tableTool)) {
                found.add(recipe);
            }
        }
        return found;
    }

    private static boolean toolSatisfied(PrepTableRecipe recipe, ItemStack held, ItemStack tableTool) {
        if (!recipe.needsTool()) {
            return held.isEmpty();
        }
        var tag = recipe.toolTag();
        return (!held.isEmpty() && held.is(tag)) || (!tableTool.isEmpty() && tableTool.is(tag));
    }

    /** 調理台へ置いてよい材料か。魚・切り身・刺身・酢飯・氷と、調理台／握りのレシピ材料だけを受け付ける。 */
    private static boolean isValidPrepMaterial(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (PrepTags.isFish(stack) || PrepTags.isFillet(stack) || SashimiRules.isPiece(stack)
                || PrepTags.isSushiRice(stack)
                || PrepTags.isPrepSecondDish(stack)) {
            return true;
        }
        for (RecipeHolder<PrepTableRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.PREP_TABLE_TYPE.get())) {
            PrepTableRecipe recipe = holder.value();
            if (recipe.input().test(stack) || recipe.second().test(stack)) {
                return true;
            }
        }
        for (RecipeHolder<GripRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.GRIP_TYPE.get())) {
            GripRecipe recipe = holder.value();
            if (recipe.input().test(stack) || recipe.second().test(stack)) {
                return true;
            }
        }
        return false;
    }

    private static int strokesOf(ItemStack stack) {
        Integer count = ModDataComponents.get(stack, ModDataComponents.PREP_STROKES);
        return count == null ? 0 : count;
    }

    private static ItemStack resultOf(PrepTableRecipe recipe, ItemStack material) {
        ItemStack result = recipe.result().copy();
        if (result.getItem() == ModItems.KATSUOBUSHI.get()) {
            result.setCount(KatsuobushiRules.count(FishSizes.tier(material)));
        }
        LiveFish.carryIkejime(material, result);
        com.kuronami.ricetomeetyou.quality.Quality materialQuality = ModDataComponents.peekQuality(material);
        if (materialQuality != null && ModDataComponents.peekQuality(result) == null) {
            ModDataComponents.setQuality(result, materialQuality);
        }
        return result;
    }

    private static boolean tryPrepStroke(Level level, PrepTableBlockEntity table, BlockPos pos, ItemStack held) {
        ItemStack material = table.material();
        if (material.isEmpty() || LiveFish.isLiveFish(material)) {
            return false;
        }
        List<PrepTableRecipe> recipes = matchingPrepRecipes(level, material, table.second(), held, table.tool());
        if (recipes.isEmpty()) {
            return false;
        }
        int max = 0;
        for (PrepTableRecipe recipe : recipes) {
            max = Math.max(max, recipe.strokes());
        }
        PrepTableRecipe primary = recipes.get(0);
        ItemStack inputMaterial = primary.matchesInput(material) ? material : table.second();
        int current = strokesOf(inputMaterial);
        if (current >= max) {
            return false;
        }
        if (max == 1) {
            ItemStack result = resultOf(primary, inputMaterial);
            table.setSecond(ItemStack.EMPTY);
            table.setMaterial(ItemStack.EMPTY);
            if (!result.isEmpty() && !level.isClientSide()) {
                TableItemDrop.popTowardFront(level, pos, level.getBlockState(pos), result);
            }
            dropByproduct(level, pos, primary);
            return true;
        }
        int next = current + 1;
        ItemStack advanced = material.copy();
        ModDataComponents.set(advanced, ModDataComponents.PREP_STROKES, next);
        table.setMaterial(advanced);
        return true;
    }

    public static ItemStack prepTake(Level level, BlockPos pos, ItemStack onTable, ItemStack second) {
        PrepTableRecipe recipe = matchingTakeRecipe(level, onTable, second);
        if (recipe == null) {
            return ItemStack.EMPTY;
        }
        dropByproduct(level, pos, recipe);
        return resultOf(recipe, onTable);
    }

    /** 口が見せる出来上がり。右クリックの取出しと同じレシピを副作用なしで引く。 */
    public static ItemStack preparedResult(Level level, ItemStack onTable, ItemStack second) {
        PrepTableRecipe recipe = matchingTakeRecipe(level, onTable, second);
        return recipe == null ? ItemStack.EMPTY : resultOf(recipe, onTable);
    }

    private static PrepTableRecipe matchingTakeRecipe(Level level, ItemStack onTable, ItemStack second) {
        int count = strokesOf(onTable);
        if (count < 1) {
            return null;
        }
        for (RecipeHolder<PrepTableRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.PREP_TABLE_TYPE.get())) {
            PrepTableRecipe recipe = holder.value();
            if (recipe.strokes() == count && recipe.matchesInput(onTable) && recipe.matchesSecond(second)) {
                return recipe;
            }
        }
        return null;
    }

    private static void dropByproduct(Level level, BlockPos pos, PrepTableRecipe recipe) {
        if (!level.isClientSide() && !recipe.byproduct().isEmpty()) {
            TableItemDrop.popTowardFront(level, pos, level.getBlockState(pos), recipe.byproduct().copy());
        }
    }

    private static boolean startCut(Player player, PrepTableBlockEntity table, BlockPos pos, ItemStack held,
                                    boolean auto) {
        if (table.canCutHere(held)) {
            return autoOrStart(player.level(), player.getUUID(), pos, CUT_RECIPE, table, HandWorkType.CUT, auto);
        }
        // 包丁を台に置いて切る甘味（羊羹・寒天）。データの握りレシピを「切る」の型で始め、
        // 出来は仕上げの finish でレシピから付く（台に置いた包丁は finish でも同じレシピを引く）。
        var sweet = GripRecipes.find(table.getLevel(), table.material(), table.second(),
                ItemStack.EMPTY, table.tool());
        if (sweet != null && sweet.value().needsTool()
                && sweet.value().toolTag() == PrepTags.KNIVES) {
            //? if >=1.21.11 {
            /*return autoOrStart(player.level(), player.getUUID(), pos, sweet.id().identifier(), table, HandWorkType.CUT, auto);
            *///?} else {
            return autoOrStart(player.level(), player.getUUID(), pos, sweet.id(), table, HandWorkType.CUT, auto);
            //?}
        }
        return false;
    }

    private static ItemStack oneOf(ItemStack stack) {
        ItemStack one = stack.copy();
        one.setCount(1);
        return one;
    }

    private static void giveToPlayer(Player player, ItemStack stack) {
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

    //? if <1.21.11 {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof PrepTableBlockEntity table) {
            table.dropContents();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}


    private static PrepTableActions.Held heldKind(ItemStack stack) {
        if (stack.isEmpty()) {
            return PrepTableActions.Held.EMPTY;
        }
        if (PrepTags.isPlaceableTool(stack)) {
            return PrepTableActions.Held.TOOL;
        }
        if (PrepTags.isDish(stack)) {
            return PrepTableActions.Held.DISH;
        }
        if (LiveFish.isAnyBucket(stack)) {
            if (stack.is(net.minecraft.world.item.Items.BUCKET)) {
                return PrepTableActions.Held.EMPTY_BUCKET;
            }
            return LiveFish.isLiveFishBucket(stack)
                    ? PrepTableActions.Held.LIVE_BUCKET : PrepTableActions.Held.OTHER_BUCKET;
        }
        return PrepTableActions.Held.MATERIAL;
    }

    private static PrepTableActions.Hit hitKind(BlockState state, PrepTableBlockEntity table,
                                                 Level level, BlockPos pos, BlockHitResult hit) {
        if (com.kuronami.ricetomeetyou.serving.TableSurface.vesselAbove(level, pos) != null) {
            return PrepTableActions.Hit.VESSEL;
        }
        double localX = hit.getLocation().x - hit.getBlockPos().getX();
        double localZ = hit.getLocation().z - hit.getBlockPos().getZ();
        if (inToolArea(state.getValue(HORIZONTAL_FACING), localX, localZ)) {
            return table.tool().isEmpty() ? PrepTableActions.Hit.EMPTY : PrepTableActions.Hit.TOOL;
        }
        if (inSecondArea(state.getValue(HORIZONTAL_FACING), localX, localZ)) {
            return table.material().isEmpty() ? PrepTableActions.Hit.EMPTY : PrepTableActions.Hit.SECOND;
        }
        return table.material().isEmpty() ? PrepTableActions.Hit.EMPTY : PrepTableActions.Hit.MATERIAL;
    }

    private static boolean inToolArea(Direction facing, double localX, double localZ) {
        return switch (facing.getOpposite()) {
            case NORTH -> localZ < 0.25D;
            case SOUTH -> localZ > 0.75D;
            case WEST -> localX < 0.25D;
            case EAST -> localX > 0.75D;
            default -> false;
        };
    }

    private static boolean inSecondArea(Direction facing, double localX, double localZ) {
        return switch (facing.getOpposite()) {
            case NORTH -> localZ > 0.75D;
            case SOUTH -> localZ < 0.25D;
            case WEST -> localX > 0.75D;
            case EAST -> localX < 0.25D;
            default -> false;
        };
    }
}
