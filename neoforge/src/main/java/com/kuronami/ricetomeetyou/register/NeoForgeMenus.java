package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public final class NeoForgeMenus {

    private NeoForgeMenus() {
    }

    public static void register() {
        @SuppressWarnings("unchecked")
        RegistryHolder<MenuType<ServingVesselMenu>>[] holder = new RegistryHolder[1];
        holder[0] = ModMenus.MENUS.register("sushi_geta", () -> IMenuTypeExtension.create(
                (containerId, inventory, extraData) -> new ServingVesselMenu(
                        holder[0].get(), containerId, inventory, VesselCatalog.SUSHI_GETA)));
        ModMenus.setSushiGeta(holder[0]);
    }
}
