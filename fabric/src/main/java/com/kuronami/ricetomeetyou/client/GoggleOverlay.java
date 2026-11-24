package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** 磯メガネを着けた時、水中の霧越しに貝・ウニのブロックの位置を輪郭で示す。 */
public final class GoggleOverlay {

    private static final ResourceLocation STYLE = com.kuronami.ricetomeetyou.compat.RL.of(
            RiceToMeetYou.MODID, "gather/outline.json");

    private static Integer color;
    private static int halfSize;
    private static int radius;

    private GoggleOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register((gui, tickDelta) -> onRender(gui, tickDelta));
    }

    //? if >=1.21 {
    public static void onRender(net.minecraft.client.gui.GuiGraphics gui, net.minecraft.client.DeltaTracker tickDelta) {
    //?} else {
    /*public static void onRender(net.minecraft.client.gui.GuiGraphics gui, float tickDelta) {
    *///?}
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null
                || !player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                || !player.isEyeInFluid(FluidTags.WATER)) {
            return;
        }
        if (!ensureStyle()) {
            return;
        }

        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 eye = camera.getPosition();
        Vector3f look = camera.getLookVector();
        Vector3f up = camera.getUpVector();
        Vector3f right = new Vector3f(look).cross(up).normalize();
        float tanHalf = (float) Math.tan(Math.toRadians(minecraft.options.fov().get()) * 0.5D);
        float aspect = (float) gui.guiWidth() / Math.max(1, gui.guiHeight());
        if (tanHalf <= 0.0F) {
            return;
        }

        BlockPos center = player.blockPosition();
        int reach = radius;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dy = -reach; dy <= reach; dy++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!minecraft.level.getBlockState(pos).getTags().anyMatch(DiveGearRules::isShellfishTag)) {
                        continue;
                    }
                    Vector3f relative = new Vector3f(
                            (float) (pos.getX() + 0.5D - eye.x),
                            (float) (pos.getY() + 0.5D - eye.y),
                            (float) (pos.getZ() + 0.5D - eye.z));
                    float depth = relative.dot(look);
                    if (depth <= 0.1F) {
                        continue;
                    }
                    float sx = relative.dot(right) / (depth * tanHalf * aspect);
                    float sy = relative.dot(up) / (depth * tanHalf);
                    if (sx < -1.0F || sx > 1.0F || sy < -1.0F || sy > 1.0F) {
                        continue;
                    }
                    int x = (int) ((sx * 0.5F + 0.5F) * gui.guiWidth());
                    int y = (int) ((0.5F - sy * 0.5F) * gui.guiHeight());
                    drawOutline(gui, x, y);
                }
            }
        }
    }
    private static void drawOutline(net.minecraft.client.gui.GuiGraphics gui, int x, int y) {
        int c = color;
        int h = halfSize;
        gui.fill(x - h, y - h, x + h, y - h + 1, c);
        gui.fill(x - h, y + h, x + h, y + h + 1, c);
        gui.fill(x - h, y - h, x - h + 1, y + h, c);
        gui.fill(x + h, y - h, x + h + 1, y + h, c);
    }

    private static boolean ensureStyle() {
        if (color != null) {
            return color != 0;
        }
        color = 0;
        var resource = Minecraft.getInstance().getResourceManager().getResource(STYLE);
        if (resource.isEmpty()) {
            return false;
        }
        try (InputStream stream = resource.get().open()) {
            JsonObject json = JsonParser.parseReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            color = (0xFF000000 | Integer.parseInt(json.get("color").getAsString().replace("#", ""), 16));
            halfSize = json.get("halfSize").getAsInt();
            radius = json.get("radius").getAsInt();
        } catch (Exception ignored) {
            color = 0;
        }
        return color != 0;
    }
}
