package com.kuronami.ricetomeetyou.slice;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;

import net.neoforged.neoforge.common.NeoForge;

public final class SliceRegistration {

    private static boolean registered;

    private SliceRegistration() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        SliceItems.PUFFERFISH_NIGIRI.getId();
        SliceItems.BROKEN_PUFFERFISH_NIGIRI.getId();
        SliceMobEffects.POISON_BINDER.getId();
        DishCatalog.registerFixed(SliceDishes.PUFFERFISH_NIGIRI);
        NigiriRecipes.registerOutput("rice_to_meet_you:pufferfish_fillet", "pufferfish_nigiri");
        NeoForge.EVENT_BUS.addListener(SliceEffectEvents::onMobEffectApplicable);
    }
}
