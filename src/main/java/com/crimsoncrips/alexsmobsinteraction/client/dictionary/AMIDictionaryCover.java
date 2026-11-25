package com.crimsoncrips.alexsmobsinteraction.client.dictionary;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AMIDictionaryCover {

    private static final ResourceLocation SPIN_TEXTURE = AlexsMobsInteraction.prefix("textures/gui/book_spin.png");
    private static final int SPIN_SIZE = 21;
    private static final int SPIN_X = 2;
    private static final int SPIN_Y = 206;
    public static final int BOOK_CENTER_X = 195;
    public static final int BOOK_CENTER_Y = 106;

    private static final long INTRO_TIME = 450L;
    private static final long SHRINK_TIME = 250L;
    private static final long FLIP_TIME = 800L;
    private static final long GROW_TIME = 250L;
    private static final float HOVER_SCALE = 1.25F;

    private static final Path SEEN_FLAG = FMLPaths.CONFIGDIR.get().resolve("alexsmobsinteraction-dictionary-seen");

    private static final String BASE_DIRECTORY = "alexsmobs:book/animal_dictionary/";
    public static final String INTERACTION_PATH = "alexsmobsinteraction:book/animal_interaction/";
    public static final ResourceLocation INTERACTION_DIRECTORY = new ResourceLocation(INTERACTION_PATH);
    public static final ResourceLocation INTERACTION_ROOT = new ResourceLocation(INTERACTION_PATH + "root.json");
    public static final ResourceLocation GENERAL_PAGE = new ResourceLocation(INTERACTION_PATH + "general.json");
    private static final ResourceLocation BASE_ROOT = new ResourceLocation(BASE_DIRECTORY + "root.json");
    public static final String HIGHLIGHTED_WORD = "interacting";
    private static final float TITLE_WAVE_HEIGHT = 0.4F;
    private static final double TITLE_WAVE_SPEED = 1.2D;

    private static final ItemStack CRAFTING_TABLE = new ItemStack(Items.CRAFTING_TABLE);
    private static final int TABLE_X = 90;
    private static final int TABLE_Y = 70;
    private static final float TABLE_SIZE = 64.0F;
    private static final float TABLE_SPIN_SPEED = 60.0F;

    private static final Map<ResourceLocation, Boolean> PAGE_EXISTS = new HashMap<>();

    public static boolean interactionCover = false;

    private static long introStart = -1L;
    private static long flipStart = -1L;
    private static boolean swapped = true;
    private static float hoverScale = 1.0F;
    private static float visibility = 0.0F;
    private static long lastFrame = -1L;

    public static void onOpen() {
        interactionCover = false;
        flipStart = -1L;
        swapped = true;
        hoverScale = 1.0F;
        visibility = 0.0F;
        lastFrame = -1L;
        introStart = -1L;
        if (!Files.exists(SEEN_FLAG)) {
            introStart = Util.getMillis();
            try {
                Files.createFile(SEEN_FLAG);
            } catch (IOException ignored) {
            }
        }
    }

    public static boolean isFlipping() {
        return flipStart >= 0L && Util.getMillis() - flipStart < SHRINK_TIME + FLIP_TIME + GROW_TIME;
    }

    public static void startFlip() {
        flipStart = Util.getMillis();
        swapped = false;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.8F));
    }

    public static ResourceLocation consumeSwap(ResourceLocation currentPage) {
        if (swapped || flipStart < 0L || Util.getMillis() - flipStart < SHRINK_TIME || spinProgress() < 0.5F)
            return null;
        ResourceLocation target = counterpart(currentPage);
        swapped = true;
        interactionCover = !interactionCover;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.2F));
        return target != null ? target : interactionCover ? INTERACTION_ROOT : BASE_ROOT;
    }

    public static ResourceLocation counterpart(ResourceLocation page) {
        if (page == null)
            return null;
        String path = page.toString();
        String from = interactionCover ? INTERACTION_PATH : BASE_DIRECTORY;
        if (!path.startsWith(from))
            return null;
        ResourceLocation other = new ResourceLocation((interactionCover ? BASE_DIRECTORY : INTERACTION_PATH) + path.substring(from.length()));
        return PAGE_EXISTS.computeIfAbsent(other, key -> Minecraft.getInstance().getResourceManager().getResource(key).isPresent()) ? other : null;
    }

    public static boolean canFlip(ResourceLocation page) {
        return counterpart(page) != null;
    }

    public static float contentScale() {
        if (flipStart < 0L)
            return 1.0F;
        long elapsed = Util.getMillis() - flipStart;
        if (elapsed < SHRINK_TIME)
            return 1.0F - ease(elapsed / (float) SHRINK_TIME);
        if (elapsed < SHRINK_TIME + FLIP_TIME)
            return 0.0F;
        return ease(Math.min(1.0F, (elapsed - SHRINK_TIME - FLIP_TIME) / (float) GROW_TIME));
    }

    private static float spinProgress() {
        if (flipStart < 0L)
            return 0.0F;
        long elapsed = Util.getMillis() - flipStart - SHRINK_TIME;
        if (elapsed <= 0L)
            return 0.0F;
        if (elapsed >= FLIP_TIME)
            return 1.0F;
        return easeOutBack(elapsed / (float) FLIP_TIME);
    }

    public static float bookRotation() {
        float progress = spinProgress();
        return progress <= 0.0F || progress >= 1.0F && Util.getMillis() - flipStart >= SHRINK_TIME + FLIP_TIME ? 0.0F : progress * 360.0F;
    }

    private static float ease(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158F;
        float c3 = c1 + 1.0F;
        float u = t - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }

    private static float introScale() {
        if (introStart < 0L)
            return 1.0F;
        float t = Math.min(1.0F, (Util.getMillis() - introStart) / (float) INTRO_TIME);
        return t < 1.0F ? ease(t) * (1.0F + 0.2F * Mth.sin((float) Math.PI * t)) : 1.0F;
    }

    public static boolean isOverSpin(double mouseX, double mouseY, int bookLeft, int bookTop) {
        double radius = SPIN_SIZE / 2.0D * hoverScale * introScale() * visibility * contentScale();
        double dx = mouseX - (bookLeft + SPIN_X);
        double dy = mouseY - (bookTop + SPIN_Y);
        return radius > 4.0D && dx * dx + dy * dy <= radius * radius;
    }

    public static void renderSpin(GuiGraphics guiGraphics, int mouseX, int mouseY, int bookLeft, int bookTop, boolean available) {
        long now = Util.getMillis();
        float frameTime = lastFrame < 0L ? 0.0F : Math.min(0.1F, (now - lastFrame) / 1000.0F);
        lastFrame = now;
        float target = !isFlipping() && isOverSpin(mouseX, mouseY, bookLeft, bookTop) ? HOVER_SCALE : 1.0F;
        hoverScale += (target - hoverScale) * Math.min(1.0F, frameTime * 12.0F);
        visibility += ((available ? 1.0F : 0.0F) - visibility) * Math.min(1.0F, frameTime * 12.0F);

        float scale = hoverScale * introScale() * visibility * contentScale();
        if (scale <= 0.01F)
            return;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(bookLeft + SPIN_X, bookTop + SPIN_Y, 400.0F);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.blit(SPIN_TEXTURE, -SPIN_SIZE / 2, -SPIN_SIZE / 2, 0.0F, 0.0F, SPIN_SIZE, SPIN_SIZE, SPIN_SIZE, SPIN_SIZE);
        guiGraphics.pose().popPose();
    }

    public static int drawInteractingWord(GuiGraphics guiGraphics, Font font, String text, int x, int y, boolean shadow) {
        double time = Util.getNanos() / 1.0E9D;
        int cursorX = x + Math.round((float) (Math.sin(time * 0.9D) * 2.0D));
        int baseY = y + Math.round((float) (Math.cos(time * 1.3D) * 1.5D));
        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));
            float wave = (float) Math.sin(time * 2.0D + i * 0.6D);
            float hue = 0.33F + 0.05F * (float) Math.sin(time * 1.5D + i * 0.6D);
            int color = Mth.hsvToRgb(hue, 0.85F, 0.55F + 0.25F * (0.5F + 0.5F * wave));
            guiGraphics.drawString(font, character, cursorX, baseY + Math.round(wave), color, shadow);
            cursorX += font.width(character);
        }
        return cursorX;
    }

    public static int drawInteractingTitle(GuiGraphics guiGraphics, Font font, String text, int x, int y, boolean shadow) {
        double time = Util.getNanos() / 1.0E9D;
        int cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));
            float wave = (float) Math.sin(time * TITLE_WAVE_SPEED + i * 0.5D);
            float hue = 0.33F + 0.05F * (float) Math.sin(time * 1.5D + i * 0.6D);
            int color = Mth.hsvToRgb(hue, 0.85F, 0.55F + 0.25F * (0.5F + 0.5F * wave));
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, wave * TITLE_WAVE_HEIGHT, 0.0F);
            guiGraphics.drawString(font, character, cursorX, y, color, shadow);
            guiGraphics.pose().popPose();
            cursorX += font.width(character);
        }
        return cursorX;
    }

    public static void renderCraftingTable(GuiGraphics guiGraphics, int bookLeft, int bookTop) {
        float scale = contentScale();
        if (scale <= 0.01F)
            return;
        float time = Util.getMillis() / 1000.0F;
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(bookLeft + TABLE_X, bookTop + TABLE_Y + Mth.sin(time * 2.0F) * 3.0F, 150.0F);
        poseStack.scale(TABLE_SIZE * scale, -TABLE_SIZE * scale, TABLE_SIZE * scale);
        poseStack.mulPose(Axis.XP.rotationDegrees(20.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(time * TABLE_SPIN_SPEED));
        Lighting.setupFor3DItems();
        Minecraft.getInstance().getItemRenderer().renderStatic(CRAFTING_TABLE, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poseStack, guiGraphics.bufferSource(), Minecraft.getInstance().level, 0);
        guiGraphics.flush();
        poseStack.popPose();
    }
}
