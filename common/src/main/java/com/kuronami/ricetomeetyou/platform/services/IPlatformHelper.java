package com.kuronami.ricetomeetyou.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface IPlatformHelper {

    <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(ModBlockEntitySupplier<T> supplier, Block... blocks);

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    /** ブロックの画面を開き、クライアント側のメニューにもその位置を渡す。 */
    void openMenu(Player player, MenuProvider provider, BlockPos pos);

    boolean isFakePlayer(Player player);

    default Item createHandWorkItem(Item.Properties properties) {
        return new Item(properties);
    }

    //? if <1.21 {
    /*default Item createMusicDiscItem(int comparatorOutput,
            java.util.function.Supplier<net.minecraft.sounds.SoundEvent> soundSupplier,
            Item.Properties properties, int lengthInSeconds) {
        return new Item(properties);
    }
    *///?}

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
