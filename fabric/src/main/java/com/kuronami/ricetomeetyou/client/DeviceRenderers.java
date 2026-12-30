package com.kuronami.ricetomeetyou.client;

//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
//?}

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.client.DeviceRenderMath.FluidBounds;
import com.kuronami.ricetomeetyou.compat.gecko.DevicePartRenderer;
import com.kuronami.ricetomeetyou.compat.gecko.KamaLidRenderer;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceWorkPreview;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.kuronami.ricetomeetyou.work.DeviceIngredientMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;

public final class DeviceRenderers {

    private static final String OIL_ID = "rice_to_meet_you:soybean_oil";
    //? if >=1.21.11 {
    /* private static final Identifier OIL_SPRITE =
    *///?} else {
    private static final ResourceLocation OIL_SPRITE =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("rice_to_meet_you", "block/fryer_oil");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "block/fryer_oil");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "block/fryer_oil");
            *///?}
    /** 鍋の出来上がりの面。白に近い絵に出来上がり品の色を掛ける（灰色の水の絵に掛けると暗く濁る）。 */
    //? if >=1.21.11 {
    /* private static final Identifier COOKED_SPRITE =
    *///?} else {
    private static final ResourceLocation COOKED_SPRITE =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("rice_to_meet_you", "block/pot_surface");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "block/pot_surface");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "block/pot_surface");
            *///?}
    //? if >=1.21.11 {
    /* private static final Identifier WATER_SPRITE =
    *///?} else {
    private static final ResourceLocation WATER_SPRITE =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("minecraft", "block/water_still");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_still");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "block/water_still");
            *///?}

    /**
     * かき氷機の削り氷が載る受け皿の上面。kakigori_shaver.json の受け皿は y=0..2（1/16 単位）
     * なので、上面は 2/16 ブロック。ここに載せると皿に沈まず、刃（y=7.5/16）の真下に収まる。
     */
    private static final double KAKIGORI_PILE_BASE_Y = 2.0D / 16.0D;

    private DeviceRenderers() {
    }

    /** 設置向きに合わせて中身と道具を回す角度。blockstate の y 回転と逆符号にする。 */
    static float facingDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 0.0F;
            case WEST -> -90.0F;
            case NORTH -> 180.0F;
            default -> 0.0F;
        };
    }

    /** pan/takoyaki_plate はモデル自体が東向き基準なので、他の南向きモデルより 90 度ずらす。 */
    static float facingDegrees(Direction facing, DeviceKind kind) {
        float degrees = facingDegrees(facing);
        if (kind == DeviceKind.PAN || kind == DeviceKind.TAKOYAKI_PLATE) {
            degrees -= 90.0F;
        }
        return degrees;
    }

    static void rotateForFacing(PoseStack pose, Direction facing, DeviceKind kind) {
        float degrees = facingDegrees(facing, kind);
        if (degrees == 0.0F) {
            return;
        }
        pose.translate(0.5D, 0.0D, 0.5D);
        //? if >=1.21.11 {
        /*pose.rotate(Axis.YP.rotationDegrees(degrees));
        *///?} else {
        pose.mulPose(Axis.YP.rotationDegrees(degrees));
        //?}
        pose.translate(-0.5D, 0.0D, -0.5D);
    }

    /**
     * 器具の中に置いた道具の姿勢を、器具ごとの回転中心で掛ける。
     * まな板の CUT は HandWorkClientRenderer#applyDeviceTool を使い、器具はこちらを使う。
     */
    static void applyDeviceTool(PoseStack pose, DeviceKind kind, HandWorkType type, float progress) {
        if (type == null) {
            return;
        }
        DeviceToolMotion.Pose motion = DeviceToolMotion.pose(kind, type, progress);
        pose.translate(motion.translateX(), motion.translateY(), motion.translateZ());
        pose.translate(motion.pivotX(), motion.pivotY(), motion.pivotZ());
        //? if >=1.21.11 {
        /*pose.rotate(Axis.XP.rotationDegrees(motion.pitchDeg()));
        pose.rotate(Axis.YP.rotationDegrees(motion.yawDeg()));
        pose.rotate(Axis.ZP.rotationDegrees(motion.rollDeg()));
        *///?} else {
        pose.mulPose(Axis.XP.rotationDegrees(motion.pitchDeg()));
        pose.mulPose(Axis.YP.rotationDegrees(motion.yawDeg()));
        pose.mulPose(Axis.ZP.rotationDegrees(motion.rollDeg()));
        //?}
        pose.translate(-motion.pivotX(), -motion.pivotY(), -motion.pivotZ());
    }

    /**
     * 食材そのものの移動・回転・伸縮を、指定した回転中心まわりに掛ける。
     * 移動は回転・伸縮の前に掛けるので、ブロック単位の浮き上がり量のまま届く。
     */
    static void applyIngredientPose(PoseStack pose, DeviceIngredientMotion.Pose motion,
                                    double pivotX, double pivotY, double pivotZ) {
        if (motion == null) {
            return;
        }
        boolean identity = motion.translateX() == 0.0D && motion.translateY() == 0.0D
                && motion.translateZ() == 0.0D
                && motion.pitchDeg() == 0.0F && motion.rollDeg() == 0.0F && motion.yawDeg() == 0.0F
                && motion.scaleX() == 1.0F && motion.scaleY() == 1.0F && motion.scaleZ() == 1.0F;
        if (identity) {
            return;
        }
        pose.translate(motion.translateX(), motion.translateY(), motion.translateZ());
        pose.translate(pivotX, pivotY, pivotZ);
        //? if >=1.21.11 {
        /*pose.rotate(Axis.XP.rotationDegrees(motion.pitchDeg()));
        pose.rotate(Axis.YP.rotationDegrees(motion.yawDeg()));
        pose.rotate(Axis.ZP.rotationDegrees(motion.rollDeg()));
        *///?} else {
        pose.mulPose(Axis.XP.rotationDegrees(motion.pitchDeg()));
        pose.mulPose(Axis.YP.rotationDegrees(motion.yawDeg()));
        pose.mulPose(Axis.ZP.rotationDegrees(motion.rollDeg()));
        //?}
        pose.scale(motion.scaleX(), motion.scaleY(), motion.scaleZ());
        pose.translate(-pivotX, -pivotY, -pivotZ);
    }

    /**
     * かき氷機の氷を上から薄く縮める。底面（刃の位置）が動かないよう、
     * 氷の高さの中央を kakigoriIceYOffset の分だけ下げてから Y 方向に縮める。
     * iceBaseY は現在の姿勢原点から見た氷の底面の高さ。
     */
    static void applyIceShrink(PoseStack pose, double iceBaseY, float progress) {
        float scaleY = DeviceIngredientMotion.kakigoriIceScaleY(progress);
        if (scaleY >= 1.0F) {
            return;
        }
        double half = DeviceIngredientMotion.KAKIGORI_ICE_HEIGHT * 0.5D;
        double centerY = iceBaseY + half + DeviceIngredientMotion.kakigoriIceYOffset(progress);
        pose.translate(0.0D, centerY, 0.0D);
        pose.scale(1.0F, scaleY, 1.0F);
        pose.translate(0.0D, -(iceBaseY + half), 0.0D);
    }

    //? if >=1.21.11 {
    /*private static Identifier shavedIceId() {
        return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "shaved_ice");
    }
    *///?} else {
    private static ResourceLocation shavedIceId() {
        return com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "shaved_ice");
    }
    //?}

    /** 器具のいずれかのスロットに物が入っているか（可動部品のアニメ切替に使う）。 */
    private static boolean hasDeviceContents(DeviceBlockEntity device) {
        for (int slot = 0; slot < device.slotCount(); slot++) {
            if (!device.stackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * ローカルプレイヤーが一人称でその器具を手作業中の時、手元の道具と重複するブロック側の
     * 静的道具モデルは描かない（F5 の 3 人称や他プレイヤーからの見た目は残す）。
     * 回り続ける機構（かき氷機・石臼）はブロック側で動くので対象外。
     */
    private static boolean hidesStaticWorkingTool(DeviceBlockEntity device, DeviceKind kind, HandWorkType working) {
        if (working == null || kind == null || DeviceRenderMath.isPersistentMechanism(kind)) {
            return false;
        }
        if (!SkillCheckClient.isWorking() || !device.getBlockPos().equals(SkillCheckClient.workingPos())) {
            return false;
        }
        return Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    /** 立体食材モデルの回転中心高さ（平たい料理・具材の実高さ 1〜2px の中央付近）。 */
    private static final double ITEM_MODEL_PIVOT_Y = 1.0D / 16.0D;

    /** 鍋・揚げ鍋・フライパンの液体モデル（器いっぱいに広がるため移動・回転させない）。 */
    private static boolean isLiquidDeviceModel(DeviceKind kind, String itemPath) {
        return kind == DeviceKind.POT || kind == DeviceKind.FRYER
                || (kind == DeviceKind.PAN && ("dashi".equals(itemPath) || "soy_sauce".equals(itemPath)));
    }

    private static float[] cellFor(PlacementShape shape, int slot, int slotCount, int filledInputs) {
        if (shape == null) {
            return new float[]{0.5F + (slot - 1) * 0.28F, 0.5F};
        }
        if (filledInputs <= 1) {
            return new float[]{0.5F, 0.5F};
        }
        return shape.cell(slot, slotCount, 1);
    }

    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.blockEntityRenderer(ModBlockEntities.DEVICE_TYPE, DeviceItemRenderer::new);
        *///?} else {
        BlockEntityRendererRegistry.register(ModBlockEntities.DEVICE_TYPE.get(), DeviceItemRenderer::new);
        //?}
    }

    //? if >=1.21.11 {
    /*public static final class DeviceItemRenderer
            implements BlockEntityRenderer<DeviceBlockEntity, DeviceItemRenderer.State> {

        private record Draw(BlockStateModel model, ItemStackRenderState item, float[] at, double y,
                            float scale, float pitchDeg, boolean hand, boolean centered, boolean ice,
                            boolean animate) {
        }

        public static class State extends BlockEntityRenderState {
            public int light;
            public Direction facing = Direction.SOUTH;
            public DeviceKind kind;
            public boolean hasSurface;
            public boolean outputSurface;
            public FluidBounds bounds;
            public double surfaceY;
            public int surfaceColor;
            public float[] uv;
            public java.util.List<Draw> draws = java.util.List.of();
            public BlockStateModel tool;
            public HandWorkType working;
            public boolean hidesStaticTool;
            public float progress;
            public DeviceIngredientMotion.Pose motion = DeviceIngredientMotion.identity();
            public double pivotY = 0.5D;
            public boolean kakigori;
            public BlockStateModel pile;
            public ItemStackRenderState pileItem;
            public float pileScale;
            public boolean kamaCooking;
            public int partMode;
            public float partialTick;
        }

        private final Map<Identifier, Integer> outputColors = new HashMap<>();
        private final ItemModelResolver itemModelResolver;

        public DeviceItemRenderer(BlockEntityRendererProvider.Context context) {
            this.itemModelResolver = context.itemModelResolver();
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(DeviceBlockEntity device, State state, float partialTick,
                Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(device, state, partialTick, cameraPosition, breakProgress);
            state.light = TopLight.of(device, state.lightCoords);
            Level level = device.getLevel();
            if (level == null) {
                return;
            }
            state.pile = null;
            state.pileItem = null;
            state.pileScale = 0.0F;
            state.kakigori = false;
            state.motion = DeviceIngredientMotion.identity();
            state.facing = device.getBlockState().getValue(DeviceBlock.FACING);
            int seed = (int) device.getBlockPos().asLong();
            DeviceKind kind = device.deviceKind();
            state.kind = kind;
            state.partialTick = partialTick;
            state.kamaCooking = kind == DeviceKind.KAMA && device.progress() > 0;
            PlacementShape shape = kind == null ? null : kind.placement();
            FluidBounds bounds = DeviceRenderMath.fluidBounds(kind);
            boolean pot = kind == DeviceKind.POT;
            boolean covered = kind == DeviceKind.KAMA || kind == DeviceKind.SHIKOMI_DARU
                    || kind == DeviceKind.STEAMER;
            boolean hasFluid = bounds != null && device.fluidAmount() > 0;
            ItemStack output = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            boolean showOutput = pot && !output.isEmpty();

            if (bounds != null && (hasFluid || showOutput)) {
                state.hasSurface = true;
                state.bounds = bounds;
                state.outputSurface = showOutput;
                state.surfaceY = hasFluid
                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                        : bounds.bottomYBlock() + (bounds.topYBlock() - bounds.bottomYBlock()) * 0.5D;
                int color = showOutput
                        ? outputColor(Minecraft.getInstance().getResourceManager(), output.getItem())
                        : fluidColor(device, level);
                state.surfaceColor = color == 0 ? 0xFFFFFF : color;
                Identifier spriteId = showOutput ? COOKED_SPRITE
                        : OIL_ID.equals(String.valueOf(device.fluidId())) ? OIL_SPRITE : WATER_SPRITE;
                Identifier atlasId = net.minecraft.data.AtlasIds.BLOCKS;
                TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager()
                        .getAtlasOrThrow(atlasId).getSprite(spriteId);
                state.uv = new float[]{sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1()};
            }

            HandWorkType working = HandWorkClientRenderer.workingTypeAt(device.getBlockPos());
            state.working = working;
            state.hidesStaticTool = hidesStaticWorkingTool(device, kind, working);
            state.partMode = DevicePartRenderer.partMode(kind, working != null,
                    hasDeviceContents(device), device.progress() > 0);
            float progress = working == null ? 0.0F : SkillCheckClient.workProgress();
            state.progress = progress;
            DeviceIngredientMotion.Pose motion = working == null
                    ? DeviceIngredientMotion.identity()
                    : DeviceIngredientMotion.pose(kind, progress);
            state.motion = motion;
            state.pivotY = shape == null ? 0.5D : shape.surfaceY();
            boolean kakigori = working != null && kind == DeviceKind.KAKIGORI_SHAVER;
            state.kakigori = kakigori;

            long time = level.getGameTime();
            int filledInputs = 0;
            for (int slot = 0; slot < DeviceBlockEntity.OUTPUT; slot++) {
                if (pot && slot == DeviceBlockEntity.OUTPUT) {
                    continue;
                }
                if (!device.stackInSlot(slot).isEmpty()) {
                    filledInputs++;
                }
            }

            Identifier resultId = working != null && motion.useResultModel()
                    ? DeviceWorkPreview.resultItemId(device) : null;
            BlockStateModel resultModel = null;
            boolean resultBlock = false;
            if (resultId != null) {
                Identifier resultDeviceId = DeviceRenderMath.deviceModelId(kind, resultId);
                resultModel = resultDeviceId == null ? null : PlacedModels.baked(resultDeviceId);
                resultBlock = resultModel != null;
                if (resultModel == null) {
                    resultModel = PlacedModels.baked(resultId);
                }
            }
            var draws = new java.util.ArrayList<Draw>();
            if (resultModel != null) {
                // 仕上がりが近づいたら、複数入力を1つの完成モデル（中央）へ統合して見せる。
                if (resultBlock) {
                    boolean animate = !isLiquidDeviceModel(kind, resultId.getPath());
                    draws.add(new Draw(resultModel, null, null, 0.0D, 1.0F, 0.0F, false, false, false, animate));
                } else {
                    double baseY = hasFluid
                            ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                            : (shape == null ? 0.75D : shape.surfaceY());
                    draws.add(new Draw(resultModel, null, new float[]{0.5F, 0.5F}, baseY,
                            1.0F, 0.0F, true, true, false, true));
                }
            } else {
                Set<Identifier> drawnDeviceModels = new HashSet<>();
                for (int slot = 0; slot < device.slotCount(); slot++) {
                    ItemStack stack = device.stackInSlot(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    if (pot && slot == DeviceBlockEntity.OUTPUT) {
                        continue;
                    }
                    if (covered) {
                        continue;
                    }

                    boolean fryerOutput = kind == DeviceKind.FRYER && slot == DeviceBlockEntity.OUTPUT;
                    Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    Identifier deviceModelId = fryerOutput ? null : DeviceRenderMath.deviceModelId(kind, itemId);
                    BlockStateModel deviceModel = deviceModelId == null ? null : PlacedModels.baked(deviceModelId);
                    if (deviceModel != null) {
                        // 器具の中を満たすモデルはブロック座標で描いてあるので、同じ品は1回だけ描く。
                        // 液体モデル（だし・油・にがり等）は動かすと壁を貫通するため静止させる。
                        if (drawnDeviceModels.add(deviceModelId)) {
                            boolean animate = !isLiquidDeviceModel(kind, itemId.getPath());
                            draws.add(new Draw(deviceModel, null, null, 0.0D, 1.0F, 0.0F, false, false, kakigori, animate));
                        }
                        continue;
                    }

                    float[] at = fryerOutput
                            ? new float[]{0.5F, 4.65F / 16.0F}
                            : (slot == DeviceBlockEntity.OUTPUT
                                    ? new float[]{0.5F, 0.5F}
                                    : DeviceRenderMath.shallowSafePosition(kind, shape,
                                            cellFor(shape, slot, DeviceBlockEntity.OUTPUT, filledInputs)));
                    float bob = (hasFluid && slot < DeviceBlockEntity.OUTPUT)
                            ? DeviceRenderMath.bobbingY(time, partialTick, slot) : 0.0F;
                    BlockStateModel placed = PlacedModels.baked(itemId);
                    if (placed != null) {
                        double baseY = fryerOutput
                                ? (8.4D / 16.0D)
                                : (hasFluid
                                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                                        : (shape == null ? 0.75D : shape.surfaceY()));
                        draws.add(new Draw(placed, null, at, baseY + bob, 1.0F, 0.0F, true, true, kakigori, true));
                    } else {
                        double itemY = fryerOutput
                                ? (8.4D / 16.0D + 0.025D)
                                : (hasFluid
                                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity()) + bob
                                        : (shape == null ? 1.05D : shape.surfaceY() + 0.025D + slot * 0.004D));
                        float itemScale = fryerOutput ? 0.38F : DeviceRenderMath.ingredientScale(kind);
                        draws.add(new Draw(null, itemState(stack, seed + slot, level, device), at, itemY,
                                itemScale, 90.0F, true, false, kakigori, true));
                    }
                }
            }
            state.draws = draws;

            if (kakigori) {
                float pileScale = DeviceIngredientMotion.kakigoriPileScale(progress);
                if (pileScale > 0.0F) {
                    state.pileScale = pileScale;
                    BlockStateModel pileModel = PlacedModels.baked(shavedIceId());
                    if (pileModel != null) {
                        state.pile = pileModel;
                    } else {
                        ItemStackRenderState pileItem = new ItemStackRenderState();
                        itemModelResolver.updateForTopItem(pileItem, new ItemStack(ModItems.SHAVED_ICE.get()),
                                ItemDisplayContext.FIXED, level, null, seed);
                        state.pileItem = pileItem;
                    }
                }
            }

            Identifier toolId = DeviceRenderMath.toolModelId(kind);
            state.tool = toolId == null ? null : PlacedModels.bakedAt(toolId);
        }

        private ItemStackRenderState itemState(ItemStack stack, int seed, Level level, DeviceBlockEntity device) {
            ItemStackRenderState item = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.FIXED,
                    level, null, seed);
            return item;
        }

        @Override
        public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            poseStack.pushPose();
            rotateForFacing(poseStack, state.facing, state.kind);
            if (state.hasSurface) {
                renderSurface(state, poseStack, collector);
            }
            for (Draw draw : state.draws) {
                poseStack.pushPose();
                if (draw.at() != null) {
                    if (draw.centered()) {
                        poseStack.translate(draw.at()[0] - 0.5D, draw.y(), draw.at()[1] - 0.5D);
                    } else {
                        poseStack.translate(draw.at()[0], draw.y(), draw.at()[1]);
                    }
                }
                if (draw.ice() && state.kakigori) {
                    applyIceShrink(poseStack, state.pivotY - draw.y(), state.progress);
                }
                if (draw.animate()) {
                    if (draw.at() == null) {
                        applyIngredientPose(poseStack, state.motion, 0.5D, state.pivotY, 0.5D);
                    } else if (draw.centered()) {
                        applyIngredientPose(poseStack, state.motion, 0.5D, ITEM_MODEL_PIVOT_Y, 0.5D);
                    } else {
                        applyIngredientPose(poseStack, state.motion, 0.0D, 0.0D, 0.0D);
                    }
                }
                if (draw.pitchDeg() != 0.0F) {
                    poseStack.rotate(Axis.XP.rotationDegrees(draw.pitchDeg()));
                }
                if (draw.scale() != 1.0F) {
                    poseStack.scale(draw.scale(), draw.scale(), draw.scale());
                }
                if (draw.hand() && !DeviceRenderMath.hasToolModel(state.kind)) {
                    HandWorkClientRenderer.applyFor(poseStack, state.blockPos);
                }
                if (draw.model() != null) {
                    PlacedModels.submit(draw.model(), poseStack, collector, state.light, OverlayTexture.NO_OVERLAY);
                } else {
                    draw.item().submit(poseStack, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
                }
                poseStack.popPose();
            }
            if (state.kakigori && state.pileScale > 0.0F) {
                poseStack.pushPose();
                poseStack.translate(0.5D, KAKIGORI_PILE_BASE_Y, 0.5D);
                poseStack.scale(state.pileScale, state.pileScale, state.pileScale);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
                if (state.pile != null) {
                    PlacedModels.submit(state.pile, poseStack, collector, state.light, OverlayTexture.NO_OVERLAY);
                } else if (state.pileItem != null) {
                    state.pileItem.submit(poseStack, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
                }
                poseStack.popPose();
            }
            if (state.kind == DeviceKind.KAMA) {
                KamaLidRenderer.submit(poseStack, collector, camera, state.light, state.partialTick,
                        state.kamaCooking, state.blockPos);
            }
            DevicePartRenderer.Part part = DevicePartRenderer.partFor(state.kind);
            if (part != null) {
                DevicePartRenderer.submit(poseStack, collector, camera, state.light, state.partialTick,
                        part, state.partMode, state.blockPos);
            }
            poseStack.popPose();
            boolean drawTool = state.tool != null
                    && !state.hidesStaticTool
                    && (state.working != null
                            || (state.kind != null && DeviceRenderMath.isPersistentMechanism(state.kind)));
            if (drawTool) {
                poseStack.pushPose();
                rotateForFacing(poseStack, state.facing, null);
                HandWorkType toolType = state.working != null ? state.working : state.kind.handWorkType();
                applyDeviceTool(poseStack, state.kind, toolType, state.progress);
                PlacedModels.submit(state.tool, poseStack, collector, state.light, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
        }

        private static void renderSurface(State state, PoseStack pose, SubmitNodeCollector collector) {
            FluidBounds bounds = state.bounds;
            float x0 = bounds.minXBlock();
            float x1 = bounds.maxXBlock();
            float z0 = bounds.minZBlock();
            float z1 = bounds.maxZBlock();
            float y = (float) state.surfaceY;
            float u0 = state.uv[0];
            float u1 = state.uv[1];
            float v0 = state.uv[2];
            float v1 = state.uv[3];
            int red = (state.surfaceColor >>> 16) & 0xFF;
            int green = (state.surfaceColor >>> 8) & 0xFF;
            int blue = state.surfaceColor & 0xFF;
            int alpha = state.outputSurface ? 0xE0 : 0xC0;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS),
                    (p, buffer) -> {
                        vertex(buffer, p, x0, y, z0, red, green, blue, alpha, u0, v0, state.light);
                        vertex(buffer, p, x0, y, z1, red, green, blue, alpha, u0, v1, state.light);
                        vertex(buffer, p, x1, y, z1, red, green, blue, alpha, u1, v1, state.light);
                        vertex(buffer, p, x1, y, z0, red, green, blue, alpha, u1, v0, state.light);
                    });
        }

        private static void vertex(VertexConsumer consumer, PoseStack.Pose matrix,
                                   float x, float y, float z, int red, int green, int blue, int alpha,
                                   float u, float v, int light) {
            // entityTranslucent は色と法線が要る。欠けると器具を描いた時点で落ちる。
            consumer.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha)
                    .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(matrix, 0.0F, 1.0F, 0.0F);
        }

        private int outputColor(ResourceManager resources, Item item) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            Integer cached = this.outputColors.get(id);
            if (cached != null) {
                return cached;
            }
            int color = 0;
            Identifier texture = Identifier.fromNamespaceAndPath(
                    id.getNamespace(), "textures/item/" + id.getPath() + ".png");
            try {
                Optional<Resource> resource = resources.getResource(texture);
                if (resource.isPresent()) {
                    try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
                        int[] pixels = new int[image.getWidth() * image.getHeight()];
                        int index = 0;
                        for (int y = 0; y < image.getHeight(); y++) {
                            for (int x = 0; x < image.getWidth(); x++) {
                                pixels[index++] = image.getPixel(x, y);
                            }
                        }
                        color = DeviceRenderMath.averageOpaqueColor(pixels);
                    }
                }
            } catch (IOException ignored) {
                color = 0;
            }
            this.outputColors.put(id, color);
            return color;
        }

        private static int fluidColor(DeviceBlockEntity device, Level level) {
            if (OIL_ID.equals(String.valueOf(device.fluidId()))) {
                return 0xFFFFFF;
            }
            int biome = level.getBiome(device.getBlockPos()).value().getWaterColor();
            return biome == 0 ? 0xFFFFFF : biome | 0xFF000000;
        }
    }
}
*///?} else {
    public static final class DeviceItemRenderer implements BlockEntityRenderer<DeviceBlockEntity> {

        private final Map<ResourceLocation, Integer> outputColors = new HashMap<>();

        public DeviceItemRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public void render(DeviceBlockEntity device, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            packedLight = TopLight.of(device, packedLight);
            Level level = device.getLevel();
            if (level == null) {
                return;
            }
            poseStack.pushPose();
            DeviceKind kind = device.deviceKind();
            rotateForFacing(poseStack, device.getBlockState().getValue(DeviceBlock.FACING), kind);
            int seed = (int) device.getBlockPos().asLong();
            PlacementShape shape = kind == null ? null : kind.placement();
            FluidBounds bounds = DeviceRenderMath.fluidBounds(kind);
            boolean pot = kind == DeviceKind.POT;
            boolean covered = kind == DeviceKind.KAMA || kind == DeviceKind.SHIKOMI_DARU
                    || kind == DeviceKind.STEAMER;
            boolean hasFluid = bounds != null && device.fluidAmount() > 0;
            ItemStack output = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            boolean showOutput = pot && !output.isEmpty();

            if (bounds != null && (hasFluid || showOutput)) {
                double y = hasFluid
                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                        : bounds.bottomYBlock() + (bounds.topYBlock() - bounds.bottomYBlock()) * 0.5D;
                int color = showOutput
                        ? outputColor(Minecraft.getInstance().getResourceManager(), output.getItem())
                        : fluidColor(device, level);
                if (color == 0) {
                    color = 0xFFFFFF;
                }
                renderSurface(device, bounds, poseStack, buffer, packedLight, packedOverlay, y, color, showOutput);
            }

            HandWorkType working = HandWorkClientRenderer.workingTypeAt(device.getBlockPos());
            float progress = working == null ? 0.0F : SkillCheckClient.workProgress();
            DeviceIngredientMotion.Pose motion = working == null
                    ? DeviceIngredientMotion.identity()
                    : DeviceIngredientMotion.pose(kind, progress);
            double pivotY = shape == null ? 0.5D : shape.surfaceY();
            boolean kakigori = working != null && kind == DeviceKind.KAKIGORI_SHAVER;

            ResourceLocation resultId = working != null && motion.useResultModel()
                    ? DeviceWorkPreview.resultItemId(device) : null;
            BakedModel resultModel = null;
            boolean resultBlock = false;
            if (resultId != null) {
                ResourceLocation resultDeviceId = DeviceRenderMath.deviceModelId(kind, resultId);
                resultModel = resultDeviceId == null ? null : PlacedModels.baked(resultDeviceId);
                resultBlock = resultModel != null;
                if (resultModel == null) {
                    resultModel = PlacedModels.baked(resultId);
                }
            }

            long time = level.getGameTime();
            int filledInputs = 0;
            for (int slot = 0; slot < DeviceBlockEntity.OUTPUT; slot++) {
                if (pot && slot == DeviceBlockEntity.OUTPUT) {
                    continue;
                }
                if (!device.stackInSlot(slot).isEmpty()) {
                    filledInputs++;
                }
            }
            if (resultModel != null) {
                // 仕上がりが近づいたら、複数入力を1つの完成モデル（中央）へ統合して見せる。
                poseStack.pushPose();
                double pivotModelY = ITEM_MODEL_PIVOT_Y;
                boolean animate = true;
                if (resultBlock) {
                    pivotModelY = pivotY;
                    animate = !isLiquidDeviceModel(kind, resultId.getPath());
                } else {
                    double baseY = hasFluid
                            ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                            : (shape == null ? 0.75D : shape.surfaceY());
                    poseStack.translate(0.0D, baseY, 0.0D);
                }
                if (animate) {
                    applyIngredientPose(poseStack, motion, 0.5D, pivotModelY, 0.5D);
                }
                PlacedModels.render(resultModel, poseStack, buffer.getBuffer(RenderType.cutout()),
                        packedLight, packedOverlay);
                poseStack.popPose();
            } else {
                Set<ResourceLocation> drawnDeviceModels = new HashSet<>();
                for (int slot = 0; slot < device.slotCount(); slot++) {
                    ItemStack stack = device.stackInSlot(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    if (pot && slot == DeviceBlockEntity.OUTPUT) {
                        continue;
                    }
                    if (covered) {
                        continue;
                    }

                    boolean fryerOutput = kind == DeviceKind.FRYER && slot == DeviceBlockEntity.OUTPUT;
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    ResourceLocation deviceModelId = fryerOutput ? null : DeviceRenderMath.deviceModelId(kind, itemId);
                    BakedModel deviceModel = deviceModelId == null ? null : PlacedModels.baked(deviceModelId);
                    if (deviceModel != null) {
                        // 器具の中を満たすモデルはブロック座標で描いてあるので、同じ品は1回だけ描く。
                        // 液体モデル（だし・油・にがり等）は動かすと壁を貫通するため静止させる。
                        if (drawnDeviceModels.add(deviceModelId)) {
                            poseStack.pushPose();
                            if (kakigori) {
                                applyIceShrink(poseStack, pivotY, progress);
                            }
                            if (!isLiquidDeviceModel(kind, itemId.getPath())) {
                                applyIngredientPose(poseStack, motion, 0.5D, pivotY, 0.5D);
                            }
                            PlacedModels.render(deviceModel, poseStack, buffer.getBuffer(RenderType.cutout()),
                                    packedLight, packedOverlay);
                            poseStack.popPose();
                        }
                        continue;
                    }

                    float[] at = fryerOutput
                            ? new float[]{0.5F, 4.65F / 16.0F}
                            : (slot == DeviceBlockEntity.OUTPUT
                                    ? new float[]{0.5F, 0.5F}
                                    : DeviceRenderMath.shallowSafePosition(kind, shape,
                                            cellFor(shape, slot, DeviceBlockEntity.OUTPUT, filledInputs)));
                    float bob = (hasFluid && slot < DeviceBlockEntity.OUTPUT)
                            ? DeviceRenderMath.bobbingY(time, partialTick, slot) : 0.0F;
                    BakedModel placed = PlacedModels.baked(itemId);
                    poseStack.pushPose();
                    if (placed != null) {
                        double baseY = fryerOutput
                                ? (8.4D / 16.0D)
                                : (hasFluid
                                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity())
                                        : (shape == null ? 0.75D : shape.surfaceY()));
                        poseStack.translate(at[0] - 0.5D, baseY + bob, at[1] - 0.5D);
                        if (kakigori) {
                            applyIceShrink(poseStack, pivotY - (baseY + bob), progress);
                        }
                        applyIngredientPose(poseStack, motion, 0.5D, ITEM_MODEL_PIVOT_Y, 0.5D);
                        if (!DeviceRenderMath.hasToolModel(kind)) {
                            HandWorkClientRenderer.applyForModel(poseStack, device.getBlockPos());
                        }
                        PlacedModels.render(placed, poseStack, buffer.getBuffer(RenderType.cutout()),
                                packedLight, packedOverlay);
                    } else {
                        double itemY = fryerOutput
                                ? (8.4D / 16.0D + 0.025D)
                                : (hasFluid
                                        ? DeviceRenderMath.surfaceY(bounds, device.fluidAmount(), device.waterCapacity()) + bob
                                        : (shape == null ? 1.05D : shape.surfaceY() + 0.025D + slot * 0.004D));
                        poseStack.translate(at[0], itemY, at[1]);
                        if (kakigori) {
                            applyIceShrink(poseStack, pivotY - itemY, progress);
                        }
                        applyIngredientPose(poseStack, motion, 0.0D, 0.0D, 0.0D);
                        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                        float itemScale = fryerOutput ? 0.38F : DeviceRenderMath.ingredientScale(kind);
                        poseStack.scale(itemScale, itemScale, itemScale);
                        if (!DeviceRenderMath.hasToolModel(kind)) {
                            HandWorkClientRenderer.applyFor(poseStack, device.getBlockPos());
                        }
                        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                                packedLight, packedOverlay, poseStack, buffer, level, seed + slot);
                    }
                    poseStack.popPose();
                }
            }

            if (kakigori) {
                float pileScale = DeviceIngredientMotion.kakigoriPileScale(progress);
                if (pileScale > 0.0F) {
                    BakedModel pileModel = PlacedModels.baked(shavedIceId());
                    poseStack.pushPose();
                    poseStack.translate(0.5D, KAKIGORI_PILE_BASE_Y, 0.5D);
                    poseStack.scale(pileScale, pileScale, pileScale);
                    poseStack.translate(-0.5D, 0.0D, -0.5D);
                    if (pileModel != null) {
                        PlacedModels.render(pileModel, poseStack, buffer.getBuffer(RenderType.cutout()),
                                packedLight, packedOverlay);
                    } else {
                        Minecraft.getInstance().getItemRenderer().renderStatic(
                                new ItemStack(ModItems.SHAVED_ICE.get()), ItemDisplayContext.FIXED,
                                packedLight, packedOverlay, poseStack, buffer, level, seed);
                    }
                    poseStack.popPose();
                }
            }

            if (kind == DeviceKind.KAMA) {
                KamaLidRenderer.render(poseStack, buffer, packedLight, partialTick,
                        device.progress() > 0, device.getBlockPos());
            }
            DevicePartRenderer.Part part = DevicePartRenderer.partFor(kind);
            if (part != null) {
                DevicePartRenderer.render(poseStack, buffer, packedLight, partialTick, part,
                        DevicePartRenderer.partMode(kind, working != null, hasDeviceContents(device),
                                device.progress() > 0),
                        device.getBlockPos());
            }

            poseStack.popPose();
            poseStack.pushPose();
            rotateForFacing(poseStack, device.getBlockState().getValue(DeviceBlock.FACING), null);
            drawWorkingTool(device, kind, poseStack, buffer, packedLight, packedOverlay);
            poseStack.popPose();
        }

        /**
         * 手作業中は器具の中の道具を動かし、手を止めた後も回る機械（かき氷機・石臼）は
         * 止まった姿勢で描き続ける。作業外の回す機械は進み 0 の姿勢で置く。
         */
        private static void drawWorkingTool(DeviceBlockEntity device, DeviceKind kind, PoseStack poseStack,
                                            MultiBufferSource buffer, int light, int overlay) {
            ResourceLocation toolId = DeviceRenderMath.toolModelId(kind);
            BakedModel tool = toolId == null ? null : PlacedModels.bakedAt(toolId);
            if (tool == null) {
                return;
            }
            HandWorkType working = HandWorkClientRenderer.workingTypeAt(device.getBlockPos());
            if (working == null && !DeviceRenderMath.isPersistentMechanism(kind)) {
                return;
            }
            if (hidesStaticWorkingTool(device, kind, working)) {
                return;
            }
            HandWorkType toolType = working != null ? working : kind.handWorkType();
            float progress = working == null ? 0.0F : SkillCheckClient.workProgress();
            poseStack.pushPose();
            applyDeviceTool(poseStack, kind, toolType, progress);
            PlacedModels.render(tool, poseStack, buffer.getBuffer(RenderType.cutout()), light, overlay);
            poseStack.popPose();
        }

        private int outputColor(ResourceManager resources, Item item) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            Integer cached = this.outputColors.get(id);
            if (cached != null) {
                return cached;
            }
            int color = 0;
            ResourceLocation texture = com.kuronami.ricetomeetyou.compat.RL.of(
                    id.getNamespace(), "textures/item/" + id.getPath() + ".png");
            try {
                Optional<Resource> resource = resources.getResource(texture);
                if (resource.isPresent()) {
                    try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
                        int[] pixels = new int[image.getWidth() * image.getHeight()];
                        int index = 0;
                        for (int y = 0; y < image.getHeight(); y++) {
                            for (int x = 0; x < image.getWidth(); x++) {
                                pixels[index++] = DeviceRenderMath.abgrToArgb(image.getPixelRGBA(x, y));
                            }
                        }
                        color = DeviceRenderMath.averageOpaqueColor(pixels);
                    }
                }
            } catch (IOException ignored) {
                color = 0;
            }
            this.outputColors.put(id, color);
            return color;
        }

        private static int fluidColor(DeviceBlockEntity device, Level level) {
            if (OIL_ID.equals(String.valueOf(device.fluidId()))) {
                return 0xFFFFFF;
            }
            int biome = level.getBiome(device.getBlockPos()).value().getWaterColor();
            return biome == 0 ? 0xFFFFFF : biome | 0xFF000000;
        }

        private static void renderSurface(DeviceBlockEntity device, FluidBounds bounds, PoseStack pose,
                                          MultiBufferSource buffer, int light, int overlay,
                                          double y, int rgb, boolean outputSurface) {
            ResourceLocation spriteId = outputSurface ? COOKED_SPRITE
                    : OIL_ID.equals(String.valueOf(device.fluidId())) ? OIL_SPRITE : WATER_SPRITE;
            TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
            TextureAtlasSprite sprite = atlas.getSprite(spriteId);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
            PoseStack.Pose matrix = pose.last();
            float u0 = sprite.getU0();
            float u1 = sprite.getU1();
            float v0 = sprite.getV0();
            float v1 = sprite.getV1();
            float x0 = bounds.minXBlock();
            float x1 = bounds.maxXBlock();
            float z0 = bounds.minZBlock();
            float z1 = bounds.maxZBlock();
            int red = (rgb >>> 16) & 0xFF;
            int green = (rgb >>> 8) & 0xFF;
            int blue = rgb & 0xFF;
            int alpha = outputSurface ? 0xE0 : 0xC0;
            vertex(consumer, matrix, x0, (float) y, z0, red, green, blue, alpha, u0, v0, light, overlay);
            vertex(consumer, matrix, x0, (float) y, z1, red, green, blue, alpha, u0, v1, light, overlay);
            vertex(consumer, matrix, x1, (float) y, z1, red, green, blue, alpha, u1, v1, light, overlay);
            vertex(consumer, matrix, x1, (float) y, z0, red, green, blue, alpha, u1, v0, light, overlay);
        }

        private static void vertex(VertexConsumer consumer, PoseStack.Pose matrix,
                                   float x, float y, float z, int red, int green, int blue, int alpha,
                                   float u, float v, int light, int overlay) {
            // entityTranslucent は色と法線が要る。欠けると器具を描いた時点で落ちる。
            //? if >=1.21 {
            consumer.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha)
                    .setUv(u, v).setOverlay(overlay).setLight(light)
                    .setNormal(matrix, 0.0F, 1.0F, 0.0F);
            //?} else {
            /*consumer.vertex(matrix.pose(), x, y, z).color(red, green, blue, alpha)
                    .uv(u, v).overlayCoords(overlay).uv2(light)
                    .normal(matrix.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            *///?}
        }
    }
}
//?}
