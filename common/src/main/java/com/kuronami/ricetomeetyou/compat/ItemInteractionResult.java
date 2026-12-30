package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.InteractionResult;

/** 1.20.1 には ItemInteractionResult が無い。同じ定数を InteractionResult として提供する。 */
public final class ItemInteractionResult {

    public static final InteractionResult SUCCESS = InteractionResult.SUCCESS;
    public static final InteractionResult CONSUME = InteractionResult.CONSUME;
    public static final InteractionResult PASS_TO_DEFAULT_BLOCK_INTERACTION = InteractionResult.PASS;

    public static InteractionResult sidedSuccess(boolean isClientSide) {
        return isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    private ItemInteractionResult() {
    }
}
