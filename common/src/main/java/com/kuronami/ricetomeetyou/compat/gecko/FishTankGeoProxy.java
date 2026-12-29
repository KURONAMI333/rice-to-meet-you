package com.kuronami.ricetomeetyou.compat.gecko;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

//? if <1.21 {
/*import net.minecraft.client.renderer.MultiBufferSource;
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
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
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
 * 生け簀内で泳ぐ魚を魚種別の GeckoLib {@code GeoObjectRenderer} で代理描画するアダプタ。
 * {@code GeoObjectRenderer} の原点オフセット (+0.5, +0.51, +0.5) を打ち消しつつ、
 * 魚体の中心が泳ぐアンカー高さに揃うよう Y を補正する。
 */
public final class FishTankGeoProxy {

    private static final int MAX_STATES = 256;
    /** GeoObjectRenderer の (0.5, 0.51, 0.5) 平行移動を打ち消し、原寸魚体の上下中心を水柱中央へ揃えるオフセット。 */
    private static final double OFFSET_X = -0.5D;
    private static final double OFFSET_Y = -0.84D;
    private static final double OFFSET_Z = -0.5D;

    private static final Map<String, FishAnimatable> STATES = new LinkedHashMap<>(32, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, FishAnimatable> eldest) {
            return size() > MAX_STATES;
        }
    };

    private FishTankGeoProxy() {
    }

    private static FishAnimatable stateFor(BlockPos pos, int index, FishSpecies species) {
        Minecraft minecraft = Minecraft.getInstance();
        String world = minecraft.level == null ? "" : Integer.toHexString(System.identityHashCode(minecraft.level));
        return STATES.computeIfAbsent(world + "@" + pos.asLong() + "#" + index + ":" + species.id(),
                key -> new FishAnimatable(species));
    }

    //? if <1.21 {
    /*private static final EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> RENDERERS = createRenderers();

    private static EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> createRenderers() {
        EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> map = new EnumMap<>(FishSpecies.class);
        for (FishSpecies species : FishSpecies.values()) {
            map.put(species, new GeoObjectRenderer<>(new FishModel(species)));
        }
        return map;
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              FishSpecies species, BlockPos pos, int index) {
        FishAnimatable animatable = stateFor(pos, index, species);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
        RENDERERS.get(species).render(poseStack, animatable, buffer, null, null, light);
        poseStack.popPose();
    }

    private static final class FishAnimatable implements GeoAnimatable {
        private final RawAnimation swimAnim;
        private final AnimatableInstanceCache cache;
        private volatile float lastPartialTick;

        FishAnimatable(FishSpecies species) {
            this.swimAnim = RawAnimation.begin().thenLoop("animation." + species.id() + ".swim");
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<FishAnimatable>(this, "swim", 0,
                    state -> state.setAndContinue(this.swimAnim)));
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

    private static final class FishModel extends GeoModel<FishAnimatable> {
        private final FishSpecies species;

        FishModel(FishSpecies species) {
            this.species = species;
        }

        @Override
        public ResourceLocation getModelResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/entity/" + this.species.id() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/fish/" + this.species.id() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/entity/" + this.species.id() + ".animation.json");
        }
    }
    *///?} else if >=1.21.11 {
    /*private static final EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable, Object, GeoRenderState>> RENDERERS =
            createRenderers();

    private static EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable, Object, GeoRenderState>> createRenderers() {
        EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable, Object, GeoRenderState>> map =
                new EnumMap<>(FishSpecies.class);
        for (FishSpecies species : FishSpecies.values()) {
            map.put(species, new GeoObjectRenderer<>(new FishModel(species)));
        }
        return map;
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                              int light, float partialTick, FishSpecies species, BlockPos pos, int index) {
        FishAnimatable animatable = stateFor(pos, index, species);
        poseStack.pushPose();
        poseStack.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
        RENDERERS.get(species).performRenderPass(animatable, null, poseStack, collector, camera, light, partialTick);
        poseStack.popPose();
    }

    private static final class FishAnimatable implements GeoAnimatable {
        private final RawAnimation swimAnim;
        private final AnimatableInstanceCache cache;

        FishAnimatable(FishSpecies species) {
            this.swimAnim = RawAnimation.begin().thenLoop("animation." + species.id() + ".swim");
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<FishAnimatable>("swim", 0,
                    state -> state.setAndContinue(this.swimAnim)));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }

    private static final class FishModel extends GeoModel<FishAnimatable> {
        private final FishSpecies species;

        FishModel(FishSpecies species) {
            this.species = species;
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "entity/" + this.species.id());
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "textures/entity/fish/" + this.species.id() + ".png");
        }

        @Override
        public Identifier getAnimationResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "entity/" + this.species.id());
        }
    }
    *///?} else {
    private static final EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> RENDERERS = createRenderers();

    private static EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> createRenderers() {
        EnumMap<FishSpecies, GeoObjectRenderer<FishAnimatable>> map = new EnumMap<>(FishSpecies.class);
        for (FishSpecies species : FishSpecies.values()) {
            map.put(species, new GeoObjectRenderer<>(new FishModel(species)));
        }
        return map;
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, float partialTick,
                              FishSpecies species, BlockPos pos, int index) {
        FishAnimatable animatable = stateFor(pos, index, species);
        animatable.setPartialTick(partialTick);
        poseStack.pushPose();
        poseStack.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
        RENDERERS.get(species).render(poseStack, animatable, buffer, null, null, light, partialTick);
        poseStack.popPose();
    }

    private static final class FishAnimatable implements GeoAnimatable {
        private final RawAnimation swimAnim;
        private final AnimatableInstanceCache cache;
        private volatile float lastPartialTick;

        FishAnimatable(FishSpecies species) {
            this.swimAnim = RawAnimation.begin().thenLoop("animation." + species.id() + ".swim");
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }

        void setPartialTick(float partialTick) {
            this.lastPartialTick = partialTick;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<FishAnimatable>(this, "swim", 0,
                    state -> state.setAndContinue(this.swimAnim)));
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

    private static final class FishModel extends GeoModel<FishAnimatable> {
        private final FishSpecies species;

        FishModel(FishSpecies species) {
            this.species = species;
        }

        @Override
        public ResourceLocation getModelResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "geo/entity/" + this.species.id() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/fish/" + this.species.id() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(FishAnimatable animatable) {
            return RL.of("rice_to_meet_you", "animations/entity/" + this.species.id() + ".animation.json");
        }
    }
    //?}
}
