package com.kuronami.ricetomeetyou.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.items.IItemHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public final class ForgeTestSupport {

    private ForgeTestSupport() {
    }

    public static IItemHandler iitems(Level level, BlockPos pos, Direction side) {
        var blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null
                : blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
    }

    public static IFluidHandler fluids(Level level, BlockPos pos, Direction side) {
        var blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null
                : blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
    }

    public static ServerPlayer mockServerPlayerInLevel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        ServerPlayer player = new ServerPlayer(server, level,
                new GameProfile(java.util.UUID.randomUUID(), "test-mock-player")) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        attachChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player);
        return player;
    }

    private static void attachChannel(Connection connection) {
        try {
            java.lang.reflect.Field channel = Connection.class.getDeclaredField("channel");
            channel.setAccessible(true);
            channel.set(connection, new EmbeddedChannel());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("could not attach a channel to the mock connection", error);
        }
    }

    public static void setBiomeOf(GameTestHelper helper, ResourceKey<Biome> key) {
        ServerLevel level = helper.getLevel();
        Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        Holder<Biome> holder = biomes.getHolderOrThrow(key);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        int minQx = QuartPos.fromBlock(origin.getX() + 1);
        int maxQx = QuartPos.fromBlock(origin.getX() + 2);
        int minQz = QuartPos.fromBlock(origin.getZ() + 1);
        int maxQz = QuartPos.fromBlock(origin.getZ() + 2);
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        for (int cx = origin.getX() >> 4; cx <= (origin.getX() + 2) >> 4; cx++) {
            for (int cz = origin.getZ() >> 4; cz <= (origin.getZ() + 2) >> 4; cz++) {
                ChunkAccess chunk = level.getChunk(cx, cz);
                BiomeResolver resolver = (qx, qy, qz, climateSampler) -> {
                    if (qx >= minQx && qx <= maxQx && qz >= minQz && qz <= maxQz) {
                        return holder;
                    }
                    return chunk.getNoiseBiome(qx, qy, qz);
                };
                chunk.fillBiomesFromNoise(resolver, sampler);
                chunk.setUnsaved(true);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends BlockEntity> T blockEntity(GameTestHelper helper, BlockPos pos) {
        return (T) helper.getBlockEntity(pos);
    }

    public static InteractionResult useItemOn(BlockState state, ItemStack stack, Level level, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack saved = player.getItemInHand(hand);
        player.setItemInHand(hand, stack);
        try {
            return state.use(level, player, hand, hit);
        } finally {
            player.setItemInHand(hand, saved);
        }
    }

    private static final Map<Class<?>, Method> USE_ITEM_ON = new HashMap<>();

    public static InteractionResult useItemOnOnly(BlockState state, BlockPos pos, ItemStack stack, Level level,
            Player player, InteractionHand hand, BlockHitResult hit) {
        Method method = useItemOnMethod(state.getBlock().getClass());
        if (method == null) {
            throw new IllegalStateException("no useItemOn on " + state.getBlock().getClass().getName());
        }
        ItemStack saved = player.getItemInHand(hand);
        player.setItemInHand(hand, stack);
        try {
            return (InteractionResult) method.invoke(state.getBlock(), stack, state, level, pos, player, hand, hit);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("useItemOn failed on " + state.getBlock().getClass().getName(), e);
        } finally {
            player.setItemInHand(hand, saved);
        }
    }

    private static Method useItemOnMethod(Class<?> blockClass) {
        Method cached = USE_ITEM_ON.get(blockClass);
        if (cached != null) {
            return cached;
        }
        for (Class<?> c = blockClass; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method method = c.getDeclaredMethod("useItemOn", ItemStack.class, BlockState.class, Level.class,
                        BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class);
                method.setAccessible(true);
                USE_ITEM_ON.put(blockClass, method);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    public static InteractionResult noItemUse(BlockState state, Level level, Player player, BlockHitResult hit) {
        ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (main.isEmpty()) {
            return state.use(level, player, InteractionHand.MAIN_HAND, hit);
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).isEmpty()) {
            return state.use(level, player, InteractionHand.OFF_HAND, hit);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        try {
            return state.use(level, player, InteractionHand.MAIN_HAND, hit);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, main);
        }
    }
    public static net.minecraft.world.inventory.TransientCraftingContainer grid(java.util.List<ItemStack> stacks) {
        net.minecraft.world.inventory.TransientCraftingContainer container =
                new net.minecraft.world.inventory.TransientCraftingContainer(null, 3, 1);
        for (int i = 0; i < stacks.size() && i < 3; i++) {
            container.setItem(i, stacks.get(i));
        }
        return container;
    }
    public static java.util.List<ItemEntity> items(GameTestHelper helper) {
        java.util.List<BlockPos> blocks = new java.util.ArrayList<>();
        helper.forEveryBlockInStructure(pos -> blocks.add(pos.immutable()));
        if (blocks.isEmpty()) {
            return java.util.List.of();
        }
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BlockPos relative : blocks) {
            BlockPos absolute = helper.absolutePos(relative);
            minX = Math.min(minX, absolute.getX());
            minY = Math.min(minY, absolute.getY());
            minZ = Math.min(minZ, absolute.getZ());
            maxX = Math.max(maxX, absolute.getX());
            maxY = Math.max(maxY, absolute.getY());
            maxZ = Math.max(maxZ, absolute.getZ());
        }
        AABB box = new AABB(minX, minY - 1, minZ, maxX + 1, maxY + 2, maxZ + 1);
        return new java.util.ArrayList<>(helper.getLevel().getEntitiesOfClass(ItemEntity.class, box));
    }
}
