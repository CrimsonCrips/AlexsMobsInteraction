package com.crimsoncrips.alexsmobsinteraction.mixins.misc.vision;

import com.crimsoncrips.alexsmobsinteraction.client.AMIPotooVision;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class AMILocalPlayerVisionMixin {

    @Inject(method = "hasEffect", at = @At("RETURN"), cancellable = true)
    private void alexsMobsInteraction$hasEffect(MobEffect effect, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && (Object) this instanceof LocalPlayer player && effect == MobEffects.NIGHT_VISION && AMIPotooVision.isActive(player))
            cir.setReturnValue(true);
    }
}
