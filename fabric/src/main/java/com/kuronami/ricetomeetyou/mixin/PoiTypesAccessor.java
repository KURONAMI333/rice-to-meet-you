package com.kuronami.ricetomeetyou.mixin;

import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Fabric 26.x 向け: PointOfInterestHelper 非同梱のため TYPE_BY_STATE へ安全に登録する。 */
@Mixin(PoiTypes.class)
public interface PoiTypesAccessor {

    @Accessor("TYPE_BY_STATE")
    static Map<BlockState, Holder<PoiType>> washoku$typeByState() {
        throw new AssertionError();
    }
}
