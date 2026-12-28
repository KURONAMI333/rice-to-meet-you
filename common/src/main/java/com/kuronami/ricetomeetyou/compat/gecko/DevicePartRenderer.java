package com.kuronami.ricetomeetyou.compat.gecko;

//? if <1.21 {
/*import com.kuronami.ricetomeetyou.compat.RL;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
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
import java.util.EnumMap;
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
import java.util.EnumMap;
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
import com.kuronami.ricetomeetyou.device.DeviceKind;

/**
 * 可動 5 器具の動く部品を GeckoLib の {@code GeoObjectRenderer} で描くアダプタ（Layer 3）。
 * 器具本体の焼き込みブロックモデルは残し、この層は上臼・杵・フライホイール・鯛焼きの蓋・
 * 仕込み樽の重石だけを器具の向きに合わせた空間から描く。
 */
public final class DevicePartRenderer {

    private static final int MAX_STATES = 128;

    public enum Part {
        STONE_MILL("stone_mill_wheel",
                "animation.stone_mill_wheel.idle", "animation.stone_mill_wheel.spin"),
        MORTAR("mortar_mallet",
                "animation.mortar_mallet.idle", "animation.mortar_mallet.pound"),
        KAKIGORI_SHAVER("kakigori_flywheel",
                "animation.kakigori_flywheel.idle", "animation.kakigori_flywheel.spin"),
        TAIYAKI_MOLD("taiyaki_upper",
                "animation.taiyaki_upper.open", "animation.taiyaki_upper.closed", "animation.taiyaki_upper.work"),
        SHIKOMI_DARU("shikomi_weight",
                "animation.shikomi_weight.ajar", "animation.shikomi_weight.sealed", "animation.shikomi_weight.mix");

        private final String modelName;
        private final String[] animations;

        Part(String modelName, String... animations) {
            this.modelName = modelName;
            this.animations = animations;
        }

        public String modelName() {
            return this.modelName;
        }

        public int modeCount() {
            return this.animations.length;
        }

        public String animation(int mode) {
            return this.animations[Math.floorMod(mode, this.animations.length)];
        }
    }

    /** 器具の種類に対応する可動部品。動く部品を持たない器具は null。 */
    public static Part partFor(DeviceKind kind) {
        if (kind == null) {
            return null;
        }
        return switch (kind) {
            case STONE_MILL -> Part.STONE_MILL;
            case MORTAR -> Part.MORTAR;
            case KAKIGORI_SHAVER -> Part.KAKIGORI_SHAVER;
            case TAIYAKI_MOLD -> Part.TAIYAKI_MOLD;
            case SHIKOMI_DARU -> Part.SHIKOMI_DARU;
            default -> null;
        };
    }

    /**
     * 部品ごとのアニメーション番号。2 状態の部品は 0=待機 / 1=作業中、
     * 3 状態の部品は 0=空・作業外 / 1=具材か出来上がりあり・作業外 / 2=作業中。
     * 仕込み樽は手作業後も発酵中（{@code fermenting}）なら締めた状態を保つ。
     */
    public static int partMode(DeviceKind kind, boolean working, boolean hasContents, boolean fermenting) {
        Part part = partFor(kind);
        if (part == null) {
            return 0;
        }
        return switch (part) {
            case TAIYAKI_MOLD -> working ? 2 : (hasContents ? 1 : 0);
            case SHIKOMI_DARU -> working ? 2 : ((hasContents || fermenting) ? 1 : 0);
            default -> working ? 1 : 0;
        };
    }

    private static final Map<String, PartAnimatable> STATES = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PartAnimatable> eldest) {
            return size() > MAX_STATES;
        }
    };

    private DevicePartRenderer() {
    }

    private static PartAnimatable stateFor(Part part, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        String world = minecraft.level == null ? "" : Integer.toHexString(System.identityHashCode(minecraft.level));
        return STATES.computeIfAbsent(world + "@" + pos.asLong() + "@" + part.name(), key -> new PartAnimatable(part));
    }

    //? if <1.21 {
    /*private static final Map<Part, GeoObjectRenderer<PartAnimatable>> RENDERERS = new EnumMap<>(Part.class);

    static {
        for (Part part : Part.values()) {
            RENDERERS.put(part, new GeoObjectRenderer<>(new PartModel(part)));
        }
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              Part part, int mode, BlockPos pos) {
        PartAnimatable animatable = stateFor(part, pos);
        animatable.setMode(mode);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(part).render(poseStack, animatable, buffer, null, null, light);
        poseStack.popPose();
    }

    private static final class PartAnimatable implements GeoAnimatable {
        private final Part part;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile int mode;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        PartAnimatable(Part part) {
            this.part = part;
        }

        void setMode(int nextMode) {
            int clamped = Math.floorMod(nextMode, this.part.modeCount());
            if (!this.initialized) {
                this.initialized = true;
                this.mode = clamped;
                return;
            }
            if (this.mode != clamped) {
                this.playingTransition = true;
                this.mode = clamped;
            }
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<PartAnimatable>(this, "part", 0, state -> {
                String animation = this.part.animation(this.mode);
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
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

    private static final class PartModel extends GeoModel<PartAnimatable> {
        private final Part part;

        PartModel(Part part) {
            this.part = part;
        }

        @Override
        public ResourceLocation getModelResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/" + this.part.modelName() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/" + this.part.modelName() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/" + this.part.modelName() + ".animation.json");
        }
    }
    *///?} else if >=1.21.11 {
    /*private static final Map<Part, GeoObjectRenderer<PartAnimatable, Object, GeoRenderState>> RENDERERS =
            new EnumMap<>(Part.class);

    static {
        for (Part part : Part.values()) {
            RENDERERS.put(part, new GeoObjectRenderer<>(new PartModel(part)));
        }
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                              int light, float partialTick, Part part, int mode, BlockPos pos) {
        PartAnimatable animatable = stateFor(part, pos);
        animatable.setMode(mode);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(part).performRenderPass(animatable, null, poseStack, collector, camera, light, partialTick);
        poseStack.popPose();
    }

    private static final class PartAnimatable implements GeoAnimatable {
        private final Part part;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile int mode;
        private volatile boolean playingTransition;

        PartAnimatable(Part part) {
            this.part = part;
        }

        void setMode(int nextMode) {
            int clamped = Math.floorMod(nextMode, this.part.modeCount());
            if (!this.initialized) {
                this.initialized = true;
                this.mode = clamped;
                return;
            }
            if (this.mode != clamped) {
                this.playingTransition = true;
                this.mode = clamped;
            }
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<PartAnimatable>("part", 0, state -> {
                String animation = this.part.animation(this.mode);
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
                }
                if (state.controller().getCurrentRawAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
                }
                return com.geckolib.animation.object.PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }

    private static final class PartModel extends GeoModel<PartAnimatable> {
        private final Part part;

        PartModel(Part part) {
            this.part = part;
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "part/" + this.part.modelName());
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "textures/entity/" + this.part.modelName() + ".png");
        }

        @Override
        public Identifier getAnimationResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "part/" + this.part.modelName());
        }
    }
    *///?} else {
    private static final Map<Part, GeoObjectRenderer<PartAnimatable>> RENDERERS = new EnumMap<>(Part.class);

    static {
        for (Part part : Part.values()) {
            RENDERERS.put(part, new GeoObjectRenderer<>(new PartModel(part)));
        }
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              Part part, int mode, BlockPos pos) {
        PartAnimatable animatable = stateFor(part, pos);
        animatable.setMode(mode);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.51D, 0.0D);
        RENDERERS.get(part).render(poseStack, animatable, buffer, null, null, light, partialTick);
        poseStack.popPose();
    }

    private static final class PartAnimatable implements GeoAnimatable {
        private final Part part;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private volatile boolean initialized;
        private volatile int mode;
        private volatile boolean playingTransition;
        private volatile float lastPartialTick;

        PartAnimatable(Part part) {
            this.part = part;
        }

        void setMode(int nextMode) {
            int clamped = Math.floorMod(nextMode, this.part.modeCount());
            if (!this.initialized) {
                this.initialized = true;
                this.mode = clamped;
                return;
            }
            if (this.mode != clamped) {
                this.playingTransition = true;
                this.mode = clamped;
            }
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<PartAnimatable>(this, "part", 0, state -> {
                String animation = this.part.animation(this.mode);
                if (this.playingTransition) {
                    this.playingTransition = false;
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
                }
                if (state.getController().getCurrentAnimation() == null) {
                    return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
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

    private static final class PartModel extends GeoModel<PartAnimatable> {
        private final Part part;

        PartModel(Part part) {
            this.part = part;
        }

        @Override
        public ResourceLocation getModelResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/part/" + this.part.modelName() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/" + this.part.modelName() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(PartAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/part/" + this.part.modelName() + ".animation.json");
        }
    }
    //?}
}
