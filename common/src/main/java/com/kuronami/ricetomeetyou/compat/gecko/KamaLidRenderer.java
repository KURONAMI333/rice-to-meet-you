package com.kuronami.ricetomeetyou.compat.gecko;

//? if <1.21 {
/*import com.kuronami.ricetomeetyou.compat.RL;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;
*///?} else if >=1.21.11 {
/*import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.GeckoLibUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.kuronami.ricetomeetyou.compat.RL;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import com.kuronami.ricetomeetyou.compat.RL;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;
//?}

/**
 * 羽釜の木蓋を GeckoLib の {@code GeoObjectRenderer} で描くアダプタ（Layer 3）。
 * 炊飯/稼働中は {@code animation.kama_lid.simmer}、待機中は {@code animation.kama_lid.idle} を再生し、
 * {@code kama.json} の口縁（y=9.2）へ着座させる。
 */
public final class KamaLidRenderer {

    private static final int MAX_STATES = 128;

    private static final Map<String, LidAnimatable> STATES = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, LidAnimatable> eldest) {
            return size() > MAX_STATES;
        }
    };

    private KamaLidRenderer() {
    }

    private static LidAnimatable stateFor(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        String world = minecraft.level == null ? "" : Integer.toHexString(System.identityHashCode(minecraft.level));
        return STATES.computeIfAbsent(world + "@" + pos.asLong(), key -> new LidAnimatable());
    }

    //? if <1.21 {
    /*private static final GeoObjectRenderer<LidAnimatable> RENDERER = new GeoObjectRenderer<>(new LidModel());

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean cooking, BlockPos pos) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setCooking(cooking);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERER.render(poseStack, animatable, buffer, null, null, light);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean cooking;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        void setCooking(boolean nextCooking) {
            if (!this.initialized) {
                this.initialized = true;
                this.cooking = nextCooking;
                return;
            }
            if (this.cooking != nextCooking) {
                this.playingTransition = true;
                this.cooking = nextCooking;
            }
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<LidAnimatable>(this, "lid", 0, state -> {
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                return software.bernie.geckolib.core.object.PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }

        @Override
        public double getTick(Object object) {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.level == null ? 0.0D : (double) minecraft.level.getGameTime() + this.lastPartialTick;
        }
    }

    private static final class LidModel extends GeoModel<LidAnimatable> {
        @Override
        public ResourceLocation getModelResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/kama_lid.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/kama_lid.png");
        }

        @Override
        public ResourceLocation getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/kama_lid.animation.json");
        }
    }
    *///?} else if >=1.21.11 {
    /*private static final GeoObjectRenderer<LidAnimatable, Object, GeoRenderState> RENDERER =
            new GeoObjectRenderer<>(new LidModel());

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                              int light, float partialTick, boolean cooking, BlockPos pos) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setCooking(cooking);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERER.performRenderPass(animatable, null, poseStack, collector, camera, light, partialTick);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean cooking;
        private volatile boolean playingTransition;

        void setCooking(boolean nextCooking) {
            if (!this.initialized) {
                this.initialized = true;
                this.cooking = nextCooking;
                return;
            }
            if (this.cooking != nextCooking) {
                this.playingTransition = true;
                this.cooking = nextCooking;
            }
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<LidAnimatable>("lid", 0, state -> {
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                if (state.controller().getCurrentRawAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                return com.geckolib.animation.object.PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }

    private static final class LidModel extends GeoModel<LidAnimatable> {
        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "part/kama_lid");
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "textures/entity/kama_lid.png");
        }

        @Override
        public Identifier getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "part/kama_lid");
        }
    }
    *///?} else {
    private static final GeoObjectRenderer<LidAnimatable> RENDERER = new GeoObjectRenderer<>(new LidModel());

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean cooking, BlockPos pos) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setCooking(cooking);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERER.render(poseStack, animatable, buffer, null, null, light, partialTick);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean cooking;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        void setCooking(boolean nextCooking) {
            if (!this.initialized) {
                this.initialized = true;
                this.cooking = nextCooking;
                return;
            }
            if (this.cooking != nextCooking) {
                this.playingTransition = true;
                this.cooking = nextCooking;
            }
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<LidAnimatable>(this, "lid", 0, state -> {
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(
                            this.cooking ? "animation.kama_lid.simmer" : "animation.kama_lid.idle"));
                }
                return software.bernie.geckolib.animation.PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }

        @Override
        public double getTick(Object object) {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.level == null ? 0.0D : (double) minecraft.level.getGameTime() + this.lastPartialTick;
        }
    }

    private static final class LidModel extends GeoModel<LidAnimatable> {
        @Override
        public ResourceLocation getModelResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/kama_lid.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/kama_lid.png");
        }

        @Override
        public ResourceLocation getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/kama_lid.animation.json");
        }
    }
    //?}
}
