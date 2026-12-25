package com.kuronami.ricetomeetyou.gather;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** R14-1: 天然海藻の増殖判定と、磯着で刈った海藻・貝のドロップ回収。 */
public final class SeaweedColumnCapture {

    private static final int MAX_CAPTURES_PER_PLAYER = 16;
    private static final long CAPTURE_LIFETIME_TICKS = 40L;

    private record Entry(ResourceKey<Level> dimension, int x, int z, int y, long expiresAt) {
    }

    private static final Map<UUID, List<Entry>> CAPTURES = new HashMap<>();

    private SeaweedColumnCapture() {
    }

    public static boolean isStackableSeaweed(BlockState state) {
        return state.is(ModBlocks.WAKAME.get())
                || state.is(ModBlocks.TENGUSA.get())
                || state.is(Blocks.KELP)
                || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.TALL_SEAGRASS);
    }

    public static boolean isSameSeaweedColumn(BlockState base, BlockState above) {
        if (base.is(ModBlocks.WAKAME.get()) && above.is(ModBlocks.WAKAME.get())) {
            return true;
        }
        if (base.is(ModBlocks.TENGUSA.get()) && above.is(ModBlocks.TENGUSA.get())) {
            return true;
        }
        boolean baseKelp = base.is(Blocks.KELP) || base.is(Blocks.KELP_PLANT);
        boolean aboveKelp = above.is(Blocks.KELP) || above.is(Blocks.KELP_PLANT);
        return baseKelp && aboveKelp;
    }

    public static boolean isSeaweedOrShellfishDrop(ItemStack stack) {
        return stack.is(ModItems.WAKAME.get())
                || stack.is(ModItems.TENGUSA.get())
                || stack.is(ModItems.AMANORI.get())
                || stack.is(Items.KELP)
                || stack.is(Items.SEAGRASS)
                || stack.is(ModItems.CLAM.get())
                || stack.is(ModItems.SCALLOP.get())
                || stack.is(ModItems.SEA_URCHIN.get());
    }

    public static boolean isWildHarvest(BlockState state) {
        return state.hasProperty(ShellfishBlock.NATURAL) && state.getValue(ShellfishBlock.NATURAL);
    }

    public static int wildSeaweedBonusCount(int wildSegments, RandomSource random) {
        if (wildSegments <= 0) {
            return 0;
        }
        int bonus = Math.max(1, (wildSegments + 1) / 2);
        if (random.nextFloat() < 0.35F) {
            bonus++;
        }
        return bonus;
    }

    public static boolean isWearingWetsuitInWater(Player player) {
        return player != null
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get())
                && (player.isInWater()
                        || player.level().getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER));
    }

    public static void deliverToWetsuitOrDrop(Level level, BlockPos dropPos, LivingEntity entity, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player && isWearingWetsuitInWater(player)) {
            ItemStack copy = stack.copy();
            player.getInventory().add(copy);
            if (!copy.isEmpty()) {
                Block.popResource(level, player.blockPosition(), copy);
            }
        } else {
            Block.popResource(level, dropPos, stack.copy());
        }
    }

    public static void recordBreak(Player player, BlockPos pos, BlockState brokenState) {
        if (player.level().isClientSide()
                || !isWearingWetsuitInWater(player)
                || !isStackableSeaweed(brokenState)) {
            return;
        }
        List<Entry> entries = CAPTURES.computeIfAbsent(player.getUUID(), id -> new ArrayList<>());
        while (entries.size() >= MAX_CAPTURES_PER_PLAYER) {
            entries.remove(0);
        }
        entries.add(new Entry(player.level().dimension(), pos.getX(), pos.getZ(), pos.getY(),
                player.level().getGameTime() + CAPTURE_LIFETIME_TICKS));
    }

    public static void sweepCapturedDrops(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        List<Entry> entries = CAPTURES.get(player.getUUID());
        if (entries == null || entries.isEmpty()) {
            return;
        }
        if (!player.isAlive() || !isWearingWetsuitInWater(player)) {
            CAPTURES.remove(player.getUUID());
            return;
        }
        long now = player.level().getGameTime();
        ResourceKey<Level> dimension = player.level().dimension();
        Iterator<Entry> iterator = entries.iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (now > entry.expiresAt() || !entry.dimension().equals(dimension)) {
                iterator.remove();
                continue;
            }
            AABB box = new AABB(
                    entry.x() - 0.85D, entry.y() - 0.5D, entry.z() - 0.85D,
                    entry.x() + 1.85D, entry.y() + 34.0D, entry.z() + 1.85D);
            for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, box)) {
                if (!item.isAlive() || !isSeaweedOrShellfishDrop(item.getItem())) {
                    continue;
                }
                ItemStack copy = item.getItem().copy();
                player.getInventory().add(copy);
                if (copy.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(copy);
                }
            }
        }
        if (entries.isEmpty()) {
            CAPTURES.remove(player.getUUID());
        }
    }
}
