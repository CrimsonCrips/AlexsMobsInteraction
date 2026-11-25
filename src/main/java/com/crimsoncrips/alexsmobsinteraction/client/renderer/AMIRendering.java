package com.crimsoncrips.alexsmobsinteraction.client.renderer;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.client.glint.AMIGlintRenderTypes;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.client.AMIShaders;
import com.crimsoncrips.alexsmobsinteraction.client.AMIAlertMeter;
import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.github.alexthe666.alexsmobs.client.event.ClientEvents.renderStaticScreenFor;
import static java.lang.Math.abs;

@Mod.EventBusSubscriber(modid = AlexsMobsInteraction.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AMIRendering {
	private static final ResourceLocation FARSEER_TEXT = AlexsMobsInteraction.prefix("textures/gui/farseer_text.png");

	private static final ResourceLocation FARSEER_TEXT_SHADOW = AlexsMobsInteraction.prefix("textures/gui/farseer_text_shadow.png");

	private static final ResourceLocation FARSEER_PORTAL = AlexsMobsInteraction.prefix("textures/gui/farseer_portal.png");

	//Thank you, Twilight Forest (aka Drullkus) for the help [and code]

	public static float ALTER_PROGRESS = 0.0F;

	public static float STALK_PROGRESS = 0.0F;

	private static final ResourceLocation VIGNETTE = new ResourceLocation("textures/misc/vignette.png");
	private static final float STABILIZED_VIGNETTE_TICKS = AMIUtils.seconds(1.5F);
	private static long stabilizedVignetteStart = Long.MIN_VALUE;

	public static void flashStabilizedVignette() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null) {
			stabilizedVignetteStart = minecraft.level.getGameTime();
		}
	}

	@SubscribeEvent
	public static void registerOverlays(RegisterGuiOverlaysEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		event.registerBelow(VanillaGuiOverlay.EXPERIENCE_BAR.id(), "ami_toasts", (gui, graphics, partialTick, width, height) -> AMIToastManager.render(graphics));
		event.registerAbove(VanillaGuiOverlay.EXPERIENCE_BAR.id(), "ursa_swipes", (gui, graphics, partialTick, width, height) -> renderSwipes(graphics, minecraft));
		event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "elephant_alert", (gui, graphics, partialTick, width, height) -> AMIAlertMeter.renderEdgeIndicators(graphics, partialTick));
		event.registerAbove(VanillaGuiOverlay.PORTAL.id(), "stabilized_vignette", (gui, graphics, partialTick, width, height) -> renderStabilizedVignette(graphics, minecraft, partialTick));
		event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "farseer_text", (gui, graphics, partialTick, width, height) -> {
			int screenWidth = graphics.guiWidth();
			int screenHeight = graphics.guiHeight();
			if (minecraft.player == null)
				return;
			if (AlexsMobsInteraction.CLIENT_CONFIG.PHOTOSENSITIVITY_ENABLED.get())
				return;
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  13 ,8,0.07,1,0,0,3);
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  -10 ,13,0.17,1,0,0,3);
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  8 ,-17,0.05,0, 1, 0,3);
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  17 ,-9,0.12,0 ,1, 0,3);
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  -13 ,-9,0.1,0, 0, 1,3);
			renderFarseerTextEffects(graphics, screenWidth,screenHeight,  -8 ,17,0.04,0, 0, 1,3);


			renderFarseerText(graphics, screenWidth,screenHeight);
		});

		//Thanks Drullkus for cooking
		final ResourceLocation farseerNoise = AlexsMobsInteraction.prefix("textures/gui/farseer_static.png");
		event.registerAbove(VanillaGuiOverlay.PORTAL.id(), "farseer_effects", (gui, graphics, partialTick, width, height) -> {
			int screenWidth = graphics.guiWidth();
			int screenHeight = graphics.guiHeight();
			if (minecraft.player == null)
				return;
			if (AlexsMobsInteraction.CLIENT_CONFIG.PHOTOSENSITIVITY_ENABLED.get() || STALK_PROGRESS <= 0.0F)
				return;

			renderStaticScreenFor = Math.max(renderStaticScreenFor, (int) (30 * STALK_PROGRESS));

			RenderSystem.setShaderColor(1F, 1F, 1F, STALK_PROGRESS);

			RenderSystem.setShaderTexture(0, farseerNoise);

			RenderSystem.disableDepthTest();
			RenderSystem.depthMask(false);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();

			RenderSystem.setShader(() -> AMIShaders.FARSEER_EFFECTS);
			AMIShaders.FARSEER_EFFECTS.GAME_TIME.set(RenderSystem.getShaderGameTime());

			BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
			bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
			bufferbuilder.vertex(0.0D, screenHeight, -90.0D).uv(0.0F, 1.0F).endVertex();
			bufferbuilder.vertex(screenWidth, screenHeight, -90.0D).uv(1.0F, 1.0F).endVertex();
			bufferbuilder.vertex(screenWidth, 0.0D, -90.0D).uv(1.0F, 0.0F).endVertex();
			bufferbuilder.vertex(0.0D, 0.0D, -90.0D).uv(0.0F, 0.0F).endVertex();
			BufferUploader.drawWithShader(bufferbuilder.end());
			RenderSystem.depthMask(true);
			RenderSystem.enableDepthTest();
			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		});

	}

	private static void renderSwipes(GuiGraphics graphics, Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.options.hideGui)
			return;
		int swipes = AMIAttachments.getData(player, AMIAttachments.SWIPES);
		if (swipes < 1)
			return;
		Font font = minecraft.font;
		String text = String.valueOf(swipes);
		int x = (graphics.guiWidth() - font.width(text)) / 2;
		int y = graphics.guiHeight() - 35 - (player.experienceLevel > 0 ? font.lineHeight + 1 : 0);
		graphics.drawString(font, text, x + 1, y, 0, false);
		graphics.drawString(font, text, x - 1, y, 0, false);
		graphics.drawString(font, text, x, y + 1, 0, false);
		graphics.drawString(font, text, x, y - 1, 0, false);
		graphics.drawString(font, text, x, y, 0xD1352B, false);
	}

	private static void renderStabilizedVignette(GuiGraphics graphics, Minecraft minecraft, float partialTick) {
		if (minecraft.level == null || stabilizedVignetteStart == Long.MIN_VALUE)
			return;
		float elapsed = minecraft.level.getGameTime() - stabilizedVignetteStart + partialTick;
		float strength = 1.0F - elapsed / STABILIZED_VIGNETTE_TICKS;
		if (strength <= 0.0F)
			return;
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
		graphics.setColor(0.0F, strength, strength, 1.0F);
		graphics.blit(VIGNETTE, 0, 0, -90, 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(), graphics.guiWidth(), graphics.guiHeight());
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
	}

	public static void renderFarseerText(GuiGraphics graphics, int screenWidth, int screenHeight) {
		float currentAlpha = Math.min((2-abs(4 * ALTER_PROGRESS -2)),1);
		if (currentAlpha <= 0.0F)
			return;
		int imageWidth = 500;
		int imageHeight = 191;
		double movement = Math.sin(2*Math.sin((double) (ALTER_PROGRESS) /2) * 300);
		double x1 = ((double) (screenWidth - imageWidth) / 2);
		double y2 = ((double) (screenHeight - imageHeight) / 2);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, currentAlpha);
		graphics.blit(FARSEER_PORTAL, (int) x1, (int) y2, 0,0, 0, 500, 191,500,191);
		graphics.blit(FARSEER_TEXT, (int) (x1 + movement), (int) (y2 + movement), 0,0, 0, 500, 191,500,191);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

	}

	public static void renderFarseerTextEffects(GuiGraphics graphics, int screenWidth, int screenHeight,int xRange, int yRange, double speed,float red, float green, float blue, int transparency) {
		float currentAlpha = Math.min((2-abs(4 * ALTER_PROGRESS -2)),1);
		if (currentAlpha <= 0.0F)
			return;
		int imageWidth = 500;
		int imageHeight = 191;
		double movementX = xRange * Math.sin(((double) (ALTER_PROGRESS))  / speed) * 2;
		double movementY = yRange * Math.sin(((double) (ALTER_PROGRESS))  / speed) * 2;

		double x1 = ((double) (screenWidth - imageWidth) / 2 ) + movementX;
		double y2 = ((double) (screenHeight - imageHeight) / 2 ) + movementY;
		RenderSystem.setShaderColor(red, green, blue, currentAlpha / transparency);
		graphics.blit(FARSEER_TEXT_SHADOW, (int)  x1, (int) y2, 0,0, 0, 500, 191,500,191);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		}

}

