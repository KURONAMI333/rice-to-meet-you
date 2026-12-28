package com.kuronami.ricetomeetyou.entity;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.cow.Cow;
*///?} else if <1.21 {
/*import net.minecraft.world.entity.animal.Cow;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
*///?} else {
import net.minecraft.world.entity.animal.Cow;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
//?}
import net.minecraft.world.level.Level;

public class Wagyu extends Cow implements GeoEntity {

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.wagyu.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.wagyu.walk");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public Wagyu(EntityType<? extends Wagyu> type, Level level) {
        super(type, level);
    }

    public Wagyu getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        //? if >=1.21.11 {
        /*return ModEntities.WAGYU.get().create(level, EntitySpawnReason.BREEDING);
        *///?} else {
        return ModEntities.WAGYU.get().create(level);
        //?}
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        //? if >=1.21.11 {
        /*controllers.add(new AnimationController<Wagyu>("controller", 5,
                state -> state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM)));
        *///?} else {
        controllers.add(new AnimationController<>(this, "controller", 5,
                state -> state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM)));
        //?}
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
