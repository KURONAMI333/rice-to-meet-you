package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {

    public static final RegistrationProvider<MenuType<?>> MENUS =
            RegistrationProvider.get(Registries.MENU, RiceToMeetYou.MODID);

    private static RegistryHolder<MenuType<ServingVesselMenu>> sushiGeta;
    private static RegistryHolder<MenuType<ServingVesselMenu>> plate;
    private static RegistryHolder<MenuType<ServingVesselMenu>> donburi;
    private static RegistryHolder<MenuType<ServingVesselMenu>> chawan;
    private static RegistryHolder<MenuType<ServingVesselMenu>> sanpou;

    private ModMenus() {
    }

    public static void init() {
    }

    public static void setSushiGeta(RegistryHolder<MenuType<ServingVesselMenu>> type) {
        sushiGeta = type;
    }

    public static void setPlate(RegistryHolder<MenuType<ServingVesselMenu>> type) {
        plate = type;
    }

    public static void setDonburi(RegistryHolder<MenuType<ServingVesselMenu>> type) {
        donburi = type;
    }

    public static void setChawan(RegistryHolder<MenuType<ServingVesselMenu>> type) {
        chawan = type;
    }

    public static void setSanpou(RegistryHolder<MenuType<ServingVesselMenu>> type) {
        sanpou = type;
    }

    public static RegistryHolder<MenuType<ServingVesselMenu>> menuHolder(VesselDefinition definition) {
        if (definition.id().equals(VesselCatalog.SUSHI_GETA.id())) {
            return sushiGeta;
        }
        if (definition.id().equals(VesselCatalog.PLATE.id())) {
            return plate;
        }
        if (definition.id().equals(VesselCatalog.DONBURI.id())) {
            return donburi;
        }
        if (definition.id().equals(VesselCatalog.CHAWAN.id())) {
            return chawan;
        }
        if (definition.id().equals(VesselCatalog.SANPOU.id())) {
            return sanpou;
        }
        return null;
    }

    public static MenuType<ServingVesselMenu> menuType(VesselDefinition definition) {
        RegistryHolder<MenuType<ServingVesselMenu>> holder = menuHolder(definition);
        return holder == null ? null : holder.get();
    }
}
