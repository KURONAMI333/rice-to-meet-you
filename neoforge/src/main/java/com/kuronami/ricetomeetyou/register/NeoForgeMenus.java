package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public final class NeoForgeMenus {

    private NeoForgeMenus() {
    }

    public static void register() {
        @SuppressWarnings("unchecked")
        RegistryHolder<MenuType<ServingVesselMenu>>[] holder = new RegistryHolder[1];
        holder[0] = ModMenus.MENUS.register("sushi_geta", () -> IMenuTypeExtension.create(
                (containerId, inventory, extraData) -> withPos(new ServingVesselMenu(
                        holder[0].get(), containerId, inventory, VesselCatalog.SUSHI_GETA), extraData)));
        ModMenus.setSushiGeta(holder[0]);

        @SuppressWarnings("unchecked")
        RegistryHolder<MenuType<ServingVesselMenu>>[] bowl = new RegistryHolder[1];
        bowl[0] = ModMenus.MENUS.register("donburi", () -> IMenuTypeExtension.create(
                (containerId, inventory, extraData) -> withPos(new ServingVesselMenu(
                        bowl[0].get(), containerId, inventory, VesselCatalog.DONBURI), extraData)));
        ModMenus.setDonburi(bowl[0]);
    }

    /** 画面を開く時の追加データ（器の位置）をクライアント側のメニューへ渡す。追加データが無い開き方では位置なし。 */
    private static ServingVesselMenu withPos(ServingVesselMenu menu, RegistryFriendlyByteBuf extraData) {
        if (extraData != null && extraData.isReadable()) {
            menu.attachPos(extraData.readBlockPos());
        }
        return menu;
    }
}
