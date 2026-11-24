package com.kuronami.ricetomeetyou.platform.registry;

import java.util.function.Supplier;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public interface RegistryHolder<T> extends Supplier<T> {

    //? if >=1.21.11 {
    /*Identifier getId();
    *///?} else {
    ResourceLocation getId();
    //?}

    @Override
    T get();
}
