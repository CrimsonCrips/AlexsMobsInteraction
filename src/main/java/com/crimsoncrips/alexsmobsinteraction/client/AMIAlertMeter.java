package com.crimsoncrips.alexsmobsinteraction.client;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.AMIElephantAlert;
import com.github.alexthe666.alexsmobs.entity.EntityElephant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

public class AMIAlertMeter {

    private static final int BAR_WIDTH = 4;
    private static final int BAR_HEIGHT = 11;
    private static final int DOT_GAP = 2;
    private static final int DOT_SIZE = 3;
    private static final int BACKGROUND = 0xAA000000;
    private static final int EMPTY_COLOR = 0xFFFFE14B;
    private static final int FULL_COLOR = 0xFFFF3B30;
    private static final float WORLD_SCALE = 0.04F;
    private static final double HEAD_OFFSET = 0.7D;
    private static final int EDGE_MARGIN = 16;
    private static final double EDGE_RANGE = 64.0D;
    private static final float SEE_THROUGH_ALPHA = 0.3F;
    private static final int FADE_TICKS = AMIUtils.seconds(0.3F);

    private static final Map<EntityElephant, Fade> FADES = new WeakHashMap<>();

    private static class Fade {
        private float opacity;
        private float prevOpacity;
        private float shownAlert;
        private int shownTarget = -1;
    }

    public static void tick(EntityElephant elephant) {
        float alert = AMIElephantAlert.getAlert(elephant);
        Fade fade = FADES.get(elephant);
        if (fade == null) {
            if (alert <= 0.0F)
                return;
            fade = new Fade();
            FADES.put(elephant, fade);
        }
        fade.prevOpacity = fade.opacity;
        if (alert > 0.0F) {
            fade.shownAlert = alert;
            fade.shownTarget = AMIElephantAlert.getAlertTarget(elephant);
            fade.opacity = Math.min(1.0F, fade.opacity + 1.0F / FADE_TICKS);
        } else {
            fade.opacity = Math.max(0.0F, fade.opacity - 1.0F / FADE_TICKS);
            if (fade.opacity <= 0.0F && fade.prevOpacity <= 0.0F)
                FADES.remove(elephant);
        }
    }

    private static float opacity(EntityElephant elephant, float partialTick) {
        Fade fade = FADES.get(elephant);
        return fade == null ? 0.0F : Mth.lerp(partialTick, fade.prevOpacity, fade.opacity);
    }

    private static float shownAlert(EntityElephant elephant) {
        float alert = AMIElephantAlert.getAlert(elephant);
        Fade fade = FADES.get(elephant);
        return alert > 0.0F || fade == null ? alert : fade.shownAlert;
    }

    private static int shownTarget(EntityElephant elephant) {
        Fade fade = FADES.get(elephant);
        return fade == null ? AMIElephantAlert.getAlertTarget(elephant) : fade.shownTarget;
    }

    private static int withOpacity(int color, float opacity) {
        return FastColor.ARGB32.color(Math.round(FastColor.ARGB32.alpha(color) * opacity), FastColor.ARGB32.red(color), FastColor.ARGB32.green(color), FastColor.ARGB32.blue(color));
    }

    private static int fillColor(float alert) {
        if (alert >= 1.0F && (Util.getMillis() / 150L) % 2L == 0L)
            return 0xFFFFFFFF;
        return FastColor.ARGB32.lerp(alert, EMPTY_COLOR, FULL_COLOR);
    }

    public static void drawGui(GuiGraphics guiGraphics, int centerX, int centerY, float alert, float opacity) {
        int left = centerX - BAR_WIDTH / 2;
        int top = centerY - (BAR_HEIGHT + DOT_GAP + DOT_SIZE) / 2;
        int dotTop = top + BAR_HEIGHT + DOT_GAP;
        int color = withOpacity(fillColor(alert), opacity);
        int background = withOpacity(BACKGROUND, opacity);
        guiGraphics.fill(left - 1, top - 1, left + BAR_WIDTH + 1, top + BAR_HEIGHT + 1, background);
        guiGraphics.fill(left - 1, dotTop - 1, left + BAR_WIDTH + 1, dotTop + DOT_SIZE + 1, background);
        int filled = Math.round(BAR_HEIGHT * alert);
        guiGraphics.fill(left, top + BAR_HEIGHT - filled, left + BAR_WIDTH, top + BAR_HEIGHT, color);
        if (alert >= 1.0F)
            guiGraphics.fill(left, dotTop, left + BAR_WIDTH, dotTop + DOT_SIZE, color);
    }

    public static void renderAboveHead(EntityElephant elephant, PoseStack poseStack, MultiBufferSource buffer, float partialTick) {
        float opacity = opacity(elephant, partialTick);
        if (opacity <= 0.0F)
            return;
        float alert = shownAlert(elephant);
        poseStack.pushPose();
        poseStack.translate(0.0D, elephant.getBbHeight() + HEAD_OFFSET, 0.0D);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(WORLD_SCALE, -WORLD_SCALE, WORLD_SCALE);
        Matrix4f pose = poseStack.last().pose();
        drawBar(buffer.getBuffer(RenderType.textBackgroundSeeThrough()), pose, alert, opacity * SEE_THROUGH_ALPHA);
        drawBar(buffer.getBuffer(RenderType.textBackground()), pose, alert, opacity);
        poseStack.popPose();
    }

    private static void drawBar(VertexConsumer consumer, Matrix4f pose, float alert, float opacity) {
        float left = -BAR_WIDTH / 2.0F;
        float right = left + BAR_WIDTH;
        float top = -(BAR_HEIGHT + DOT_GAP + DOT_SIZE) / 2.0F;
        float bottom = top + BAR_HEIGHT;
        float fillTop = top + BAR_HEIGHT * (1.0F - alert);
        float dotTop = bottom + DOT_GAP;
        float dotBottom = dotTop + DOT_SIZE;
        int color = withOpacity(fillColor(alert), opacity);
        int background = withOpacity(BACKGROUND, opacity);
        frame(consumer, pose, left, top, right, bottom, background);
        if (fillTop > top)
            quad(consumer, pose, left, top, right, fillTop, background);
        quad(consumer, pose, left, fillTop, right, bottom, color);
        frame(consumer, pose, left, dotTop, right, dotBottom, background);
        quad(consumer, pose, left, dotTop, right, dotBottom, alert >= 1.0F ? color : background);
    }

    private static void frame(VertexConsumer consumer, Matrix4f pose, float x0, float y0, float x1, float y1, int background) {
        quad(consumer, pose, x0 - 1, y0 - 1, x1 + 1, y0, background);
        quad(consumer, pose, x0 - 1, y1, x1 + 1, y1 + 1, background);
        quad(consumer, pose, x0 - 1, y0, x0, y1, background);
        quad(consumer, pose, x1, y0, x1 + 1, y1, background);
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, float x0, float y0, float x1, float y1, int color) {
        consumer.vertex(pose, x0, y0, 0.0F).color(color).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(pose, x0, y1, 0.0F).color(color).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(pose, x1, y1, 0.0F).color(color).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(pose, x1, y0, 0.0F).color(color).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    public static void renderEdgeIndicators(GuiGraphics guiGraphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.options.hideGui)
            return;
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vector3f look = camera.getLookVector();
        Vector3f up = camera.getUpVector();
        Vector3f leftVector = camera.getLeftVector();
        int width = guiGraphics.guiWidth();
        int height = guiGraphics.guiHeight();
        double tanY = Math.tan(Math.toRadians(minecraft.options.fov().get()) / 2.0D);
        double tanX = tanY * width / height;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof EntityElephant elephant) || shownTarget(elephant) != minecraft.player.getId())
                continue;
            float opacity = opacity(elephant, partialTick);
            if (opacity <= 0.0F || elephant.distanceTo(minecraft.player) > EDGE_RANGE)
                continue;
            float alert = shownAlert(elephant);
            Vec3 offset = elephant.getPosition(partialTick).add(0.0D, elephant.getBbHeight(), 0.0D).subtract(camera.getPosition());
            double forward = offset.x * look.x() + offset.y * look.y() + offset.z * look.z();
            double side = -(offset.x * leftVector.x() + offset.y * leftVector.y() + offset.z * leftVector.z());
            double vertical = offset.x * up.x() + offset.y * up.y() + offset.z * up.z();
            if (forward > 0.0D && Math.abs(side / forward) < tanX * 0.9D && Math.abs(vertical / forward) < tanY * 0.9D)
                continue;
            double dirX = side;
            double dirY = -vertical;
            double length = Math.sqrt(dirX * dirX + dirY * dirY);
            if (length < 1.0E-4D) {
                dirX = 0.0D;
                dirY = 1.0D;
            } else {
                dirX /= length;
                dirY /= length;
            }
            double halfWidth = width / 2.0D - EDGE_MARGIN;
            double halfHeight = height / 2.0D - EDGE_MARGIN;
            double reach = Math.min(Math.abs(dirX) > 1.0E-4D ? halfWidth / Math.abs(dirX) : Double.MAX_VALUE, Math.abs(dirY) > 1.0E-4D ? halfHeight / Math.abs(dirY) : Double.MAX_VALUE);
            drawGui(guiGraphics, Mth.floor(width / 2.0D + dirX * reach), Mth.floor(height / 2.0D + dirY * reach), alert, opacity);
        }
    }
}
