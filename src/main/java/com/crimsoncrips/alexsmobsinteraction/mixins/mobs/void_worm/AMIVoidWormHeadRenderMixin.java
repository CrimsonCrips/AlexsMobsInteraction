package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.void_worm;

import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.server.AMIVoidWormBoss;
import com.github.alexthe666.alexsmobs.client.model.ModelVoidWorm;
import com.github.alexthe666.alexsmobs.client.render.RenderVoidWormHead;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWorm;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderVoidWormHead.class)
public abstract class AMIVoidWormHeadRenderMixin extends MobRenderer<EntityVoidWorm, ModelVoidWorm> {

    public AMIVoidWormHeadRenderMixin(EntityRendererProvider.Context context, ModelVoidWorm model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    protected void scale(EntityVoidWorm worm, PoseStack poseStack, float partialTick) {
        if (AMIAttachments.getData(worm, AMIAttachments.SPLITTER_SHRUNK)) {
            poseStack.scale(AMIVoidWormBoss.SPLITTER_SCALE, AMIVoidWormBoss.SPLITTER_SCALE, AMIVoidWormBoss.SPLITTER_SCALE);
        }
    }
}
