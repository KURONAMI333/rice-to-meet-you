//? if >=1.21.11 {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.resources.Identifier;

public final class RL {
    private RL() {
    }

    public static Identifier of(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static Identifier of(String value) {
        return Identifier.parse(value);
    }
}
*///?} else if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import net.minecraft.resources.ResourceLocation;

public final class RL {
    private RL() {
    }

    public static ResourceLocation of(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static ResourceLocation of(String value) {
        return ResourceLocation.parse(value);
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.resources.ResourceLocation;

public final class RL {
    private RL() {
    }

    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation of(String value) {
        return new ResourceLocation(value);
    }
}
*///?}
