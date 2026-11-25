package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.mimicube;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIMimicubeMitosisRender;
import com.github.alexthe666.alexsmobs.entity.EntityMimicube;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class AMIMimicubeLobeRenderMixin<T extends LivingEntity> {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void alexsMobsInteraction$render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (AMIMimicubeMitosisRender.renderingLobe || !(entity instanceof EntityMimicube mimicube) || !AMIMimicubeMitosisRender.isSplittingApart(mimicube, partialTick))
            return;
        ci.cancel();
        Vec3 offset = AMIMimicubeMitosisRender.getLobeOffset(mimicube, partialTick);
        AMIMimicubeMitosisRender.renderingLobe = true;
        try {
            for (int side = -1; side <= 1; side += 2) {
                poseStack.pushPose();
                poseStack.translate(offset.x * side, 0.0D, offset.z * side);
                ((LivingEntityRenderer<T, ?>) (Object) this).render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
                poseStack.popPose();
            }
        } finally {
            AMIMimicubeMitosisRender.renderingLobe = false;
        }
    }
}
