package com.crimsoncrips.alexsmobsinteraction.compat;

import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public class ACClientCompat {

    public static RenderType eyesAlphaEnabled(ResourceLocation texture) {
        return ACRenderTypes.getEyesAlphaEnabled(texture);
    }
}
