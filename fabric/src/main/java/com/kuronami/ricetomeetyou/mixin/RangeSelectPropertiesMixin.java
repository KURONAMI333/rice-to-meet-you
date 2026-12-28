package com.kuronami.ricetomeetyou.mixin;

//? if >=1.21.11 && <26.4 {
/*import com.kuronami.ricetomeetyou.client.OrderSheetProperties;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties.class)
public abstract class RangeSelectPropertiesMixin {

    @Accessor("ID_MAPPER")
    private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends RangeSelectItemModelProperty>> idMapper() {
        throw new AssertionError();
    }

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void riceToMeetYou$register(CallbackInfo ci) {
        OrderSheetProperties.registerAll(idMapper());
    }
}
*///?}
