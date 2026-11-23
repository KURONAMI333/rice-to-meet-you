package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VesselBlock extends Block implements EntityBlock {

    private final VesselDefinition definition;

    public VesselBlock(VesselDefinition definition) {
        super(Properties.of().strength(0.8F).noOcclusion());
        this.definition = definition;
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.definition.shape().box();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VesselBlockEntity(pos, state, this.definition);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (MatchaMixing.isChawan(vessel) && MatchaMixing.isHotWater(stack)) {
            return pourHotWater(level, pos, vessel, stack, player, hit)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (MatchaMixing.isChawan(vessel) && MatchaMixing.isWhisk(stack)) {
            return MatchaMixing.startMix(player, level, pos, vessel)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (vessel.definition().id().equals(VesselCatalog.DONBURI.id())
                && BowlAssembly.isBrothOnly(vessel.contents().placedItems())
                && BowlAssembly.isBoiledNoodles(stack)) {
            ItemStack refilled = BowlAssembly.refill(vessel.contents().placedItems().get(0), stack);
            if (!refilled.isEmpty()) {
                var cells = vessel.contents().cellsForPersistence();
                cells.clear();
                cells.put(0, refilled);
                stack.consume(1, player);
                vessel.markChanged();
                return ItemInteractionResult.SUCCESS;
            }
        }
        return placeOn(level, pos, vessel, stack, player, hit)
                ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean pourHotWater(Level level, BlockPos pos, VesselBlockEntity vessel, ItemStack stack,
                                        Player player, BlockHitResult hit) {
        float[] uv = uv(hit, pos);
        ItemStack portion = stack.copy();
        portion.setCount(1);
        if (!vessel.contents().place(uv[0], uv[1], portion)) {
            return false;
        }
        stack.consume(1, player);
        give(player, new ItemStack(Items.GLASS_BOTTLE));
        vessel.markChanged();
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return InteractionResult.PASS;
        }
        if (vessel.contents().isEmpty() && !player.isCrouching()) {
            openMenu(level, pos, vessel, player);
            return InteractionResult.SUCCESS;
        }
        if (player.isCrouching()) {
            return takeFrom(level, pos, vessel, player, hit) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return eatFrom(level, pos, vessel, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public static boolean placeOn(Level level, BlockPos pos, VesselBlockEntity vessel, ItemStack stack,
                                  Player player, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return false;
        }
        float[] uv = uv(hit, pos);
        ItemStack portion = stack.copyWithCount(1);
        if (!vessel.contents().place(uv[0], uv[1], portion)) {
            return false;
        }
        stack.consume(1, player);
        var fixed = BowlAssembly.match(vessel.definition().id(), vessel.contents().placedItems());
        if (fixed != null && !fixed.id().equals(vessel.selectedDish())
                && BowlAssembly.isPartwayTo(vessel.selectedDish(), vessel.contents().placedItems())) {
            // メニューで選んだ品の途中。途中の形が別の品と同じでも、まだ盛り付けを終えない。
            vessel.markChanged();
            return true;
        }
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

    public static boolean eatFrom(Level level, BlockPos pos, VesselBlockEntity vessel, Player player) {
        ItemStack eaten = vessel.contents().eatNext();
        if (eaten.isEmpty()) {
            return false;
        }
        if (!isEdible(eaten)) {
            // 器に置いた食べ物でない物（石など）は食べずに手元へ返す（R1 C: 無効果で消えていた）。
            give(player, eaten);
            if (vessel.contents().isEmpty()) {
                ItemStack returned = vessel.contents().returnVessel(new ItemStack(vessel.getBlockState().getBlock().asItem()));
                level.destroyBlock(pos, false);
                give(player, returned);
            }
            vessel.markChanged();
            return true;
        }
        DishEffects.apply(eaten, player);
        // 器から食べた分の満腹度。料理は手に持って食べる時と同じ食物成分（DishFood）、バニラの食べ物はその成分。
        net.minecraft.world.food.FoodProperties food = eaten.get(net.minecraft.core.component.DataComponents.FOOD);
        if (food == null && DishEffects.isCatalogDish(eaten)) {
            food = com.kuronami.ricetomeetyou.dish.DishFood.PROPERTIES;
        }
        if (food != null) {
            player.getFoodData().eat(food);
        }
        vessel.markChanged();
        if (BowlAssembly.isRamen(eaten)) {
            var cells = vessel.contents().cellsForPersistence();
            cells.clear();
            cells.put(0, BowlAssembly.brothRemnant(eaten));
            vessel.markChanged();
            return true;
        }
        if (vessel.contents().isEmpty()) {
            ItemStack returned = vessel.contents().returnVessel(new ItemStack(vessel.getBlockState().getBlock().asItem()));
            level.destroyBlock(pos, false);
            give(player, returned);
        }
        return true;
    }

    /** 器から「食べる」で口に入る物か。料理・具の記録を持つ物・バニラの食べ物が該当する。 */
    private static boolean isEdible(ItemStack stack) {
        return DishEffects.isCatalogDish(stack)
                || stack.has(net.minecraft.core.component.DataComponents.FOOD)
                || !com.kuronami.ricetomeetyou.register.ModDataComponents.getIngredients(stack).isEmpty();
    }

    public static boolean takeFrom(Level level, BlockPos pos, VesselBlockEntity vessel, Player player,
                                   BlockHitResult hit) {
        float[] uv = uv(hit, pos);
        ItemStack taken = vessel.contents().take(vessel.definition().grid().cellFor(uv[0], uv[1]));
        if (taken.isEmpty()) {
            return false;
        }
        vessel.markChanged();
        give(player, taken);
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
                    ServingVesselMenu menu = menuType.create(containerId, inventory);
                    menu.attachVessel(vessel);
                    return menu;
                },
                Component.translatable("block." + RiceToMeetYou.MODID + "." + definition.id())), pos);
    }

    private static float[] uv(BlockHitResult hit, BlockPos pos) {
        return new float[]{
                (float) (hit.getLocation().x - pos.getX()),
                (float) (hit.getLocation().z - pos.getZ())
        };
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof VesselBlockEntity vessel) {
            for (ItemStack stack : vessel.contents().placedItems()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
