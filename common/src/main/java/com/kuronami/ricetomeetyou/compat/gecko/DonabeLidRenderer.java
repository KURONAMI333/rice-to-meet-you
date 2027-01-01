package com.kuronami.ricetomeetyou.compat.gecko;

import com.kuronami.ricetomeetyou.serving.VesselStyle;
import java.util.EnumMap;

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
 * 土鍋の蓋を GeckoLib の {@code GeoObjectRenderer} で描くアダプタ。
 * 1.20.1 は GeckoLib 4.8.6 の {@code core.*} パッケージ、1.21.1 は GeckoLib 4.8.4、
 * 26.3 / 26.4 は GeckoLib 5 の描画経路を使う。
 * 蓋の開閉状態と時刻は {@link BlockPos} ごとに持ち、開いた蓋はブロック1個分の内側へ収める。
 */
public final class DonabeLidRenderer {

    private static final int MAX_STATES = 128;

    private static final Map<String, LidAnimatable> STATES = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, LidAnimatable> eldest) {
            return size() > MAX_STATES;
        }
    };

    private DonabeLidRenderer() {
    }

    private static LidAnimatable stateFor(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        String world = minecraft.level == null ? "" : Integer.toHexString(System.identityHashCode(minecraft.level));
        return STATES.computeIfAbsent(world + "@" + pos.asLong(), key -> new LidAnimatable());
    }

    private static String texturePath(VesselStyle style) {
        if (style == null || style == VesselStyle.DEFAULT) {
            return "textures/entity/donabe_lid.png";
        }
        return "textures/entity/donabe_lid_" + style.getSerializedName() + ".png";
    }

    //? if <1.21 {
    /*private static final EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> RENDERERS = createRenderers();

    private static EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> createRenderers() {
        EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> map = new EnumMap<>(VesselStyle.class);
        for (VesselStyle style : VesselStyle.values()) {
            map.put(style, new GeoObjectRenderer<>(new LidModel(style)));
        }
        return map;
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean open, BlockPos pos) {
        render(poseStack, buffer, light, partialTick, open, pos, VesselStyle.DEFAULT);
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean open, BlockPos pos, VesselStyle style) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setOpen(open);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(style == null ? VesselStyle.DEFAULT : style)
                .render(poseStack, animatable, buffer, null, null, light);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean open;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        void setOpen(boolean nextOpen) {
            if (!this.initialized) {
                this.initialized = true;
                this.open = nextOpen;
                return;
            }
            if (this.open != nextOpen) {
                this.playingTransition = true;
                this.open = nextOpen;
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
                    return state.setAndContinue(this.open
                            ? RawAnimation.begin().thenPlay("animation.donabe_lid.open").thenLoop("animation.donabe_lid.open_idle")
                            : RawAnimation.begin().thenPlay("animation.donabe_lid.close").thenLoop("animation.donabe_lid.closed_idle"));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(
                            RawAnimation.begin().thenLoop(this.open
                                    ? "animation.donabe_lid.open_idle"
                                    : "animation.donabe_lid.closed_idle"));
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
        private final VesselStyle style;

        private LidModel(VesselStyle style) {
            this.style = style;
        }

        @Override
        public ResourceLocation getModelResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/donabe_lid.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", texturePath(this.style));
        }

        @Override
        public ResourceLocation getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/donabe_lid.animation.json");
        }
    }
    *///?} else if >=1.21.11 {
    /*private static final EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable, Object, GeoRenderState>> RENDERERS =
            createRenderers();

    private static EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable, Object, GeoRenderState>> createRenderers() {
        EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable, Object, GeoRenderState>> map =
                new EnumMap<>(VesselStyle.class);
        for (VesselStyle style : VesselStyle.values()) {
            map.put(style, new GeoObjectRenderer<>(new LidModel(style)));
        }
        return map;
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                              int light, float partialTick, boolean open, BlockPos pos) {
        submit(poseStack, collector, camera, light, partialTick, open, pos, VesselStyle.DEFAULT);
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                              int light, float partialTick, boolean open, BlockPos pos, VesselStyle style) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setOpen(open);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(style == null ? VesselStyle.DEFAULT : style)
                .performRenderPass(animatable, null, poseStack, collector, camera, light, partialTick);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean open;
        private volatile boolean playingTransition;

        void setOpen(boolean nextOpen) {
            if (!this.initialized) {
                this.initialized = true;
                this.open = nextOpen;
                return;
            }
            if (this.open != nextOpen) {
                this.playingTransition = true;
                this.open = nextOpen;
            }
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<LidAnimatable>("lid", 0, state -> {
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(this.open
                            ? RawAnimation.begin().thenPlay("animation.donabe_lid.open").thenLoop("animation.donabe_lid.open_idle")
                            : RawAnimation.begin().thenPlay("animation.donabe_lid.close").thenLoop("animation.donabe_lid.closed_idle"));
                }
                if (state.controller().getCurrentRawAnimation() == null) {
                    return state.setAndContinue(
                            RawAnimation.begin().thenLoop(this.open
                                    ? "animation.donabe_lid.open_idle"
                                    : "animation.donabe_lid.closed_idle"));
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
        private final VesselStyle style;

        private LidModel(VesselStyle style) {
            this.style = style;
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "part/donabe_lid");
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", texturePath(this.style));
        }

        @Override
        public Identifier getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "part/donabe_lid");
        }
    }
    *///?} else {
    private static final EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> RENDERERS = createRenderers();

    private static EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> createRenderers() {
        EnumMap<VesselStyle, GeoObjectRenderer<LidAnimatable>> map = new EnumMap<>(VesselStyle.class);
        for (VesselStyle style : VesselStyle.values()) {
            map.put(style, new GeoObjectRenderer<>(new LidModel(style)));
        }
        return map;
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean open, BlockPos pos) {
        render(poseStack, buffer, light, partialTick, open, pos, VesselStyle.DEFAULT);
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              boolean open, BlockPos pos, VesselStyle style) {
        LidAnimatable animatable = stateFor(pos);
        animatable.setOpen(open);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(style == null ? VesselStyle.DEFAULT : style)
                .render(poseStack, animatable, buffer, null, null, light, partialTick);
        poseStack.popPose();
    }

    private static final class LidAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile boolean open;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        void setOpen(boolean nextOpen) {
            if (!this.initialized) {
                this.initialized = true;
                this.open = nextOpen;
                return;
            }
            if (this.open != nextOpen) {
                this.playingTransition = true;
                this.open = nextOpen;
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
                    return state.setAndContinue(this.open
                            ? RawAnimation.begin().thenPlay("animation.donabe_lid.open").thenLoop("animation.donabe_lid.open_idle")
                            : RawAnimation.begin().thenPlay("animation.donabe_lid.close").thenLoop("animation.donabe_lid.closed_idle"));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(
                            RawAnimation.begin().thenLoop(this.open
                                    ? "animation.donabe_lid.open_idle"
                                    : "animation.donabe_lid.closed_idle"));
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
        private final VesselStyle style;

        private LidModel(VesselStyle style) {
            this.style = style;
        }

        @Override
        public ResourceLocation getModelResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/donabe_lid.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", texturePath(this.style));
        }

        @Override
        public ResourceLocation getAnimationResource(LidAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/donabe_lid.animation.json");
        }
    }
    //?}
}
