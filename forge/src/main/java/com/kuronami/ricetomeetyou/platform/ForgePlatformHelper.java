package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.platform.services.IPlatformHelper;
import com.kuronami.ricetomeetyou.client.HandWorkClientRenderer;
import com.kuronami.ricetomeetyou.platform.services.ModBlockEntitySupplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Consumer;

import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.minecraftforge.fml.ModList;
//? if >=26.1 {
/* import net.minecraftforge.fml.loading.FMLEnvironment;
*///?} else {
import net.minecraftforge.fml.loading.FMLLoader;
//?}
import net.minecraftforge.common.util.FakePlayer;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(ModBlockEntitySupplier<T> supplier, Block... blocks) {
        //? if >=26.1 {
        /* return new BlockEntityType<>(supplier::create, blocks);
        *///?} else {
        return BlockEntityType.Builder.<T>of(supplier::create, blocks).build(null);
        //?}
    }

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        //? if >=26.1 {
        /* return !FMLEnvironment.isProduction();
        *///?} else {
        return !FMLLoader.isProduction();
        //?}
    }

    @Override
    public void openMenu(Player player, MenuProvider provider, BlockPos pos) {
        // 位置を追加データで送る。送らないとクライアントのメニューに位置が無く、二郎・一蘭の注文票が開けなかった
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, provider, pos);
        } else {
            player.openMenu(provider);
        }
    }

    @Override
    public boolean isFakePlayer(Player player) {
        return player instanceof FakePlayer;
    }

    @Override
    public Item createHandWorkItem(Item.Properties properties) {
        return new Item(properties) {
            @Override
            public void initializeClient(Consumer<IClientItemExtensions> consumer) {
                consumer.accept(HandWorkClientRenderer.ToolExtensions.extension());
            }
        };
    }

    //? if <1.21 {
    /*@Override
    public Item createMusicDiscItem(int comparatorOutput,
            java.util.function.Supplier<net.minecraft.sounds.SoundEvent> soundSupplier,
            Item.Properties properties, int lengthInSeconds) {
        return new net.minecraft.world.item.RecordItem(comparatorOutput, soundSupplier, properties, lengthInSeconds * 20);
    }
    *///?}
}
