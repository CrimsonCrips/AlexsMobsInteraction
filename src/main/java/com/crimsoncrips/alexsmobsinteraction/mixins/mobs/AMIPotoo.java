package com.crimsoncrips.alexsmobsinteraction.mixins.mobs;

import com.crimsoncrips.alexsmobsinteraction.server.AMIPotooForecast;
import com.github.alexthe666.alexsmobs.entity.EntityPotoo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(EntityPotoo.class)
public abstract class AMIPotoo extends Animal {


    protected AMIPotoo(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }



    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/alexsmobs/entity/EntityPotoo;gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;)V"))
    private void alexsMobsInteraction$tick(CallbackInfo ci) {
        AMIPotooForecast.tickVision((EntityPotoo)(Object)this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void alexsMobsInteraction$tick1(CallbackInfo ci) {
        AMIPotooForecast.tickForecast((EntityPotoo)(Object)this);
    }




}
