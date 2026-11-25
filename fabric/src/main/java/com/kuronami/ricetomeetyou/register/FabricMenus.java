package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

//? if >=26.1 {
/*import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
*///?} else {
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;

public final class FabricMenus {

    private FabricMenus() {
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
        //? if >=26.1 {
        /*holder[0] = ModMenus.MENUS.register(id, () -> new ExtendedMenuType<>(
                (containerId, inventory, pos) -> {
                    ServingVesselMenu menu = new ServingVesselMenu(holder[0].get(), containerId, inventory, definition);
                    menu.attachPos(pos);
                    return menu;
                },
                BlockPos.STREAM_CODEC));
        *///?} else if >=1.21 {
        holder[0] = ModMenus.MENUS.register(id, () -> new ExtendedScreenHandlerType<>(
                (containerId, inventory, pos) -> {
                    ServingVesselMenu menu = new ServingVesselMenu(holder[0].get(), containerId, inventory, definition);
                    menu.attachPos(pos);
                    return menu;
                },
                BlockPos.STREAM_CODEC));
        //?} else {
        /*holder[0] = ModMenus.MENUS.register(id, () -> {
            return new ExtendedScreenHandlerType<>(
                    (containerId, inventory, buf) -> {
                        ServingVesselMenu menu = new ServingVesselMenu(holder[0].get(), containerId, inventory, definition);
                        menu.attachPos(buf.readBlockPos());
                        return menu;
                    });
        });
        *///?}
        return holder[0];
    }
}
