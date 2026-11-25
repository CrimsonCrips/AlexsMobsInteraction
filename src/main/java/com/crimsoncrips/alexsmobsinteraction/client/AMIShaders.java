package com.crimsoncrips.alexsmobsinteraction.client;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public class AMIShaders {

	public static ShaderInstance FARSEER_EFFECTS;
	public static ShaderInstance SCREEN_SINGULARITY;

	public static void init(IEventBus bus) {
		bus.addListener(AMIShaders::registerShaders);
	}

	private static void registerShaders(RegisterShadersEvent event) {
		try {
			event.registerShader(new ShaderInstance(event.getResourceProvider(), AlexsMobsInteraction.prefix("farseer_effects/farseer_effects"), DefaultVertexFormat.POSITION_TEX),
					shader -> FARSEER_EFFECTS = shader);
			event.registerShader(new ShaderInstance(event.getResourceProvider(), AlexsMobsInteraction.prefix("singularity/screen_singularity"), DefaultVertexFormat.POSITION_TEX),
					shader -> SCREEN_SINGULARITY = shader);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
