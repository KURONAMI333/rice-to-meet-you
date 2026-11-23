package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public final class NeoForgeMenus {

    private NeoForgeMenus() {
    }

    public static void register() {
        ModMenus.setSushiGeta(register("sushi_geta", VesselCatalog.SUSHI_GETA));
        ModMenus.setPlate(register("plate", VesselCatalog.PLATE));
        ModMenus.setDonburi(register("donburi", VesselCatalog.DONBURI));
        ModMenus.setChawan(register("chawan", VesselCatalog.CHAWAN));
        ModMenus.setSanpou(register("sanpou", VesselCatalog.SANPOU));
    }

    private static RegistryHolder<MenuType<ServingVesselMenu>> register(String id, VesselDefinition definition) {
        @SuppressWarnings("unchecked")
        RegistryHolder<MenuType<ServingVesselMenu>>[] holder = new RegistryHolder[1];
        holder[0] = ModMenus.MENUS.register(id, () -> IMenuTypeExtension.create(
                (containerId, inventory, extraData) -> withPos(new ServingVesselMenu(
                        holder[0].get(), containerId, inventory, definition), extraData)));
        return holder[0];
    }

    /** 画面を開く時の追加データ（器の位置）をクライアント側のメニューへ渡す。追加データが無い開き方では位置なし。 */
    private static ServingVesselMenu withPos(ServingVesselMenu menu, RegistryFriendlyByteBuf extraData) {
        if (extraData != null && extraData.isReadable()) {
            menu.attachPos(extraData.readBlockPos());
        }
        return menu;
    }
}
