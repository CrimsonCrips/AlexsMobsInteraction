package com.crimsoncrips.alexsmobsinteraction.mixins.misc.tick;

import com.crimsoncrips.alexsmobsinteraction.server.event.AMIEntityTickEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class AMIClientLevelTickMixin {

    @Inject(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void alexsMobsInteraction$tickNonPassenger(Entity entity, CallbackInfo ci) {
        AMIEntityTickEvent.firePre(entity);
    }

    @Inject(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER))
    private void alexsMobsInteraction$tickNonPassengerPost(Entity entity, CallbackInfo ci) {
        AMIEntityTickEvent.firePost(entity);
    }

    @Inject(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V"))
    private void alexsMobsInteraction$tickPassenger(Entity vehicle, Entity passenger, CallbackInfo ci) {
        AMIEntityTickEvent.firePre(passenger);
    }

    @Inject(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V", shift = At.Shift.AFTER))
    private void alexsMobsInteraction$tickPassengerPost(Entity vehicle, Entity passenger, CallbackInfo ci) {
        AMIEntityTickEvent.firePost(passenger);
    }
}
