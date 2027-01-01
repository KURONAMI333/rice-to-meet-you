package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.platform.services.IPlatformHelper;
import com.kuronami.ricetomeetyou.platform.services.ModBlockEntitySupplier;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
*///?} else {
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
//?}
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(ModBlockEntitySupplier<T> supplier, Block... blocks) {
        return FabricBlockEntityTypeBuilder.<T>create(supplier::create, blocks).build();
    }

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void openMenu(Player player, MenuProvider provider, BlockPos pos) {
        //? if >=26.1 {
        /*player.openMenu(new ExtendedMenuProvider<BlockPos>() {
            @Override
            public BlockPos getScreenOpeningData(ServerPlayer serverPlayer) {
                return pos;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player p) {
                return provider.createMenu(containerId, inventory, p);
            }
        });
        *///?} else if >=1.21 {
        player.openMenu(new ExtendedScreenHandlerFactory<BlockPos>() {
            @Override
            public BlockPos getScreenOpeningData(ServerPlayer serverPlayer) {
                return pos;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player p) {
                return provider.createMenu(containerId, inventory, p);
            }
        });
        //?} else {
        /*player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayer serverPlayer, FriendlyByteBuf buf) {
                buf.writeBlockPos(pos);
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player p) {
                return provider.createMenu(containerId, inventory, p);
            }
        });
        *///?}
    }

    @Override
    public boolean isFakePlayer(Player player) {
        return player.getClass().getName().toLowerCase().contains("fakeplayer");
    }

    //? if <1.21 {
    /*@Override
    public net.minecraft.world.item.Item createMusicDiscItem(int comparatorOutput,
            java.util.function.Supplier<net.minecraft.sounds.SoundEvent> soundSupplier,
            net.minecraft.world.item.Item.Properties properties, int lengthInSeconds) {
        return new net.minecraft.world.item.RecordItem(comparatorOutput, soundSupplier.get(), properties, lengthInSeconds) {};
    }
    *///?}
}
