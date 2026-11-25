package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.mimicube;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIMimicubeMitosisRender;
import com.github.alexthe666.alexsmobs.client.model.ModelMimicube;
import com.github.alexthe666.alexsmobs.client.render.RenderMimicube;
import com.github.alexthe666.alexsmobs.entity.EntityMimicube;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderMimicube.class)
public abstract class AMIMimicubeRenderMixin extends MobRenderer<EntityMimicube, ModelMimicube> {

    public AMIMimicubeRenderMixin(EntityRendererProvider.Context context, ModelMimicube model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    protected void scale(EntityMimicube mimicube, PoseStack poseStack, float partialTick) {
        AMIMimicubeMitosisRender.applyScale(mimicube, poseStack, partialTick);
    }
}
