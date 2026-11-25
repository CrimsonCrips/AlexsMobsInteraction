package com.crimsoncrips.alexsmobsinteraction.client.renderer;

import com.crimsoncrips.alexsmobsinteraction.client.AMIShaders;
import com.github.alexthe666.alexsmobs.client.gui.GUITransmutationTable;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ScreenEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class AMISingularityScreenEffect {

    private static final long CONSUME_MILLIS = 1500L;
    private static final long FORCE_CLOSE_MILLIS = 3000L;

    private static Screen screen;
    private static long startMillis;
    private static TextureTarget worldCopy;
    private static TextureTarget screenCopy;

    public static void begin() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof GUITransmutationTable transmutationScreen) {
            screen = transmutationScreen;
            startMillis = Util.getMillis();
        }
    }

    private static boolean isActive(Screen current) {
        return screen != null && current == screen;
    }

    @SubscribeEvent
    public static void onRenderPre(ScreenEvent.Render.Pre event) {
        if (!isActive(event.getScreen()))
            return;
        event.getGuiGraphics().flush();
        worldCopy = copyMainTarget(worldCopy);
    }

    @SubscribeEvent
    public static void onRenderPost(ScreenEvent.Render.Post event) {
        if (!isActive(event.getScreen()))
            return;
        GuiGraphics guiGraphics = event.getGuiGraphics();
        guiGraphics.flush();
        screenCopy = copyMainTarget(screenCopy);
        long elapsed = Util.getMillis() - startMillis;
        draw(guiGraphics, Mth.clamp(elapsed / (float) CONSUME_MILLIS, 0.0F, 1.0F));
        if (elapsed > FORCE_CLOSE_MILLIS) {
            Screen stuck = screen;
            screen = null;
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> {
                if (minecraft.player != null && minecraft.screen == stuck)
                    minecraft.player.closeContainer();
            });
        }
    }

    private static void draw(GuiGraphics guiGraphics, float progress) {
        ShaderInstance shader = AMIShaders.SCREEN_SINGULARITY;
        if (shader == null || worldCopy == null || screenCopy == null)
            return;
        shader.safeGetUniform("Progress").set(progress);
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, screenCopy.getColorTextureId());
        RenderSystem.setShaderTexture(1, worldCopy.getColorTextureId());
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        Matrix4f pose = guiGraphics.pose().last().pose();
        float width = guiGraphics.guiWidth();
        float height = guiGraphics.guiHeight();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(pose, 0.0F, height, 0.0F).uv(0.0F, 0.0F).endVertex();
        builder.vertex(pose, width, height, 0.0F).uv(1.0F, 0.0F).endVertex();
        builder.vertex(pose, width, 0.0F, 0.0F).uv(1.0F, 1.0F).endVertex();
        builder.vertex(pose, 0.0F, 0.0F, 0.0F).uv(0.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.enableDepthTest();
    }

    private static TextureTarget copyMainTarget(TextureTarget copy) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (copy == null) {
            copy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        } else if (copy.width != main.width || copy.height != main.height) {
            copy.resize(main.width, main.height, Minecraft.ON_OSX);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
        return copy;
    }

    @SubscribeEvent
    public static void onClosing(ScreenEvent.Closing event) {
        if (isActive(event.getScreen()))
            screen = null;
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onCharacterTyped(ScreenEvent.CharacterTyped.Pre event) {
        if (isActive(event.getScreen()))
            event.setCanceled(true);
    }
}
