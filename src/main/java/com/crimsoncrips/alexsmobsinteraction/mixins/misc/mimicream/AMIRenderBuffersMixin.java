package com.crimsoncrips.alexsmobsinteraction.mixins.misc.mimicream;

import com.crimsoncrips.alexsmobsinteraction.client.glint.AMIGlintRenderTypes;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.SortedMap;

@Mixin(RenderBuffers.class)
public abstract class AMIRenderBuffersMixin {

    @Shadow
    private SortedMap<RenderType, BufferBuilder> fixedBuffers;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void alexsMobsInteraction$init(CallbackInfo ci) {
        for (RenderType type : new RenderType[]{AMIGlintRenderTypes.MIMIC_GLINT, AMIGlintRenderTypes.MIMIC_GLINT_TRANSLUCENT, AMIGlintRenderTypes.MIMIC_ENTITY_GLINT, AMIGlintRenderTypes.MIMIC_ENTITY_GLINT_DIRECT}) {
            this.fixedBuffers.put(type, new BufferBuilder(type.bufferSize()));
        }
    }
}
