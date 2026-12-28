package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.platform.services.IPlatformHelper;
import com.kuronami.ricetomeetyou.platform.services.ModBlockEntitySupplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.fml.ModList;
//? if >=26.1 {
/* import net.neoforged.fml.loading.FMLEnvironment;
*///?} else {
import net.neoforged.fml.loading.FMLLoader;
//?}
import net.neoforged.neoforge.common.util.FakePlayer;

public class NeoForgePlatformHelper implements IPlatformHelper {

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
        return "NeoForge";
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
        //? if >=26.4 {
        /*MenuProvider withPos = new MenuProvider() {
            @Override
            public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
                    net.minecraft.world.entity.player.Inventory inventory, Player owner) {
                return provider.createMenu(id, inventory, owner);
            }

            @Override
            public net.minecraft.network.chat.Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public void writeClientSideData(net.minecraft.world.inventory.AbstractContainerMenu menu,
                    net.minecraft.network.RegistryFriendlyByteBuf buffer) {
                provider.writeClientSideData(menu, buffer);
                buffer.writeBlockPos(pos);
            }
        };
        player.openMenu(withPos);
        *///?} else {
        player.openMenu(provider, pos);
        //?}
    }

    @Override
    public boolean isFakePlayer(Player player) {
        return player instanceof FakePlayer;
    }
}
