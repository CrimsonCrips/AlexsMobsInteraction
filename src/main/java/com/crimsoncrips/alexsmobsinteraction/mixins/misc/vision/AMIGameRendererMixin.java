package com.crimsoncrips.alexsmobsinteraction.mixins.misc.vision;

import com.crimsoncrips.alexsmobsinteraction.client.AMIPotooVision;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class AMIGameRendererMixin {

    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void alexsMobsInteraction$getNightVisionScale(LivingEntity livingEntity, float nanoTime, CallbackInfoReturnable<Float> cir) {
        if (livingEntity.getEffect(MobEffects.NIGHT_VISION) == null)
            cir.setReturnValue(AMIPotooVision.getScale(livingEntity, nanoTime));
    }
}
