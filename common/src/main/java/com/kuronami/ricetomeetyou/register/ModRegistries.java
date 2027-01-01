package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.dish.ExtraDishes;
import com.kuronami.ricetomeetyou.prep.ExtraPrepSetup;
import com.kuronami.ricetomeetyou.dish.P2_5aDishes;
import com.kuronami.ricetomeetyou.dish.P2_5dDishes;
import com.kuronami.ricetomeetyou.dish.P3cDishes;
import com.kuronami.ricetomeetyou.dish.P4bDishes;
import com.kuronami.ricetomeetyou.dish.P4cDishes;
import com.kuronami.ricetomeetyou.dish.P4dDishes;
import com.kuronami.ricetomeetyou.dish.P4eDishes;
import com.kuronami.ricetomeetyou.dish.P5bDishes;
import com.kuronami.ricetomeetyou.dish.P5cDishes;
import com.kuronami.ricetomeetyou.dish.P5dDishes;
import com.kuronami.ricetomeetyou.dish.P5eDishes;
import com.kuronami.ricetomeetyou.dish.R12Dishes;
import com.kuronami.ricetomeetyou.dish.W020Dishes;
import com.kuronami.ricetomeetyou.dish.W100Dishes;
import com.kuronami.ricetomeetyou.prep.PrepSetup;

public final class ModRegistries {

    private ModRegistries() {
    }

    public static void init() {
        ModArmorMaterials.init();
        ModSounds.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModDataComponents.init();
        ModMobEffects.init();
        ModRecipes.init();
        ModMenus.init();
        ModParticles.init();
        ModCreativeTab.init();
        com.kuronami.ricetomeetyou.village.ModVillagers.init();
        PrepSetup.init();
        ExtraPrepSetup.init();
        ExtraDishes.register();
        P2_5aDishes.register();
        P2_5dDishes.register();
        P3cDishes.register();
        P4bDishes.register();
        P4cDishes.register();
        P4dDishes.register();
        P4eDishes.register();
        P5bDishes.register();
        P5cDishes.register();
        P5dDishes.register();
        P5eDishes.register();
        R12Dishes.register();
        W020Dishes.register();
        W100Dishes.register();
    }
}
